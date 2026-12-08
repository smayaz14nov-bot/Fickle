package com.example.data

import android.util.Log
import com.example.model.CreatorQuestionFormat
import com.example.model.Difficulty
import com.example.model.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiQuizRepository"

data class AiGeneratedQuizPayload(
    val title: String,
    val description: String,
    val tags: List<String>,
    val estimatedDurationMin: Int,
    val questions: List<QuizQuestion>
)

class AiQuizRepository {

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "quizTitle" to Schema.string(description = "An editorial, catchy title for the generated quiz"),
            "quizDescription" to Schema.string(description = "Short 1-2 sentence overview of what this quiz tests"),
            "tags" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 concise lowercase topic tags"
            ),
            "questions" to Schema.array(
                description = "List of verified unique quiz questions",
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Clear, unambiguous question text"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Answer options: 4 options for multiple choice/select, or 2 options [\"True\", \"False\"] for true/false"
                        ),
                        "correctIndices" to Schema.array(
                            items = Schema.integer(),
                            description = "0-based indices of correct answers (1 index for single/true-false, 2-3 indices for multiple-select)"
                        ),
                        "explanation" to Schema.string(description = "Concise 1-2 sentence explanation of why the answer is correct"),
                        "hint" to Schema.string(description = "Helpful clue without giving away the exact answer")
                    )
                )
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                temperature = 0.6f
            }
        )
    }

    suspend fun generateQuiz(
        topic: String,
        difficulty: Difficulty,
        questionCount: Int,
        questionFormat: CreatorQuestionFormat,
        language: String = "English",
        targetAudience: String = "General"
    ): Result<AiGeneratedQuizPayload> {
        val cleanTopic = topic.trim()
        if (cleanTopic.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter a topic (at least 2 characters)."))
        }
        val cleanLanguage = language.trim().ifBlank { "English" }
        val cleanAudience = targetAudience.trim().ifBlank { "General" }
        val clampedCount = questionCount.coerceIn(3, 20)

        return try {
            val formatRules = when (questionFormat) {
                CreatorQuestionFormat.TRUE_FALSE ->
                    "Format: True or False. Every question MUST have exactly 2 options: [\"True\", \"False\"], and correctIndices MUST contain exactly one index ([0] for True or [1] for False)."
                CreatorQuestionFormat.MULTIPLE_SELECT ->
                    "Format: Multiple-Select. Every question MUST have exactly 4 distinct options, and correctIndices MUST contain 2 or 3 valid indices (e.g. [0, 2]) where ALL indexed options are factually true."
                CreatorQuestionFormat.IMAGE_BASED ->
                    "Format: Visual / Scene-based Multiple Choice (4 options). Write vivid descriptive prompts suitable for pairing with an illustration, with exactly 4 options and 1 index in correctIndices."
                CreatorQuestionFormat.SINGLE_CHOICE ->
                    "Format: Single-Choice Multiple Choice. Every question MUST have exactly 4 distinct plausible options and exactly 1 index (0..3) in correctIndices."
            }

            val prompt = buildString {
                appendLine("Generate a high-quality, factually verified quiz about: \"$cleanTopic\".")
                appendLine("Difficulty level: ${difficulty.label}.")
                appendLine("Language: $cleanLanguage (write all prompts, options, explanations, hints, title, and description in $cleanLanguage).")
                appendLine("Target audience: $cleanAudience.")
                appendLine("Exact number of questions required: $clampedCount.")
                appendLine(formatRules)
                appendLine("Rules:")
                appendLine("1. Every question MUST be unique (no duplicates or rephrased repeats).")
                appendLine("2. Verify the factual accuracy of every answer key carefully.")
                appendLine("3. Include a clear 1-2 sentence explanation and a subtle hint for every question.")
            }

            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }

            val rawJson = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("AI model returned an empty response.")

            val root = JSONObject(rawJson)
            val title = root.optString("quizTitle", "$cleanTopic Quiz").take(100)
                .ifBlank { "$cleanTopic Quiz" }
            val description = root.optString("quizDescription", "Curated $cleanTopic quiz for $cleanAudience.")
                .take(300)
                .ifBlank { "Curated $cleanTopic quiz for $cleanAudience." }

            val tagsArr = root.optJSONArray("tags")
            val tags = if (tagsArr != null) {
                (0 until tagsArr.length()).mapNotNull { tagsArr.optString(it).trim().takeIf(String::isNotBlank) }.take(5)
            } else {
                listOf(cleanTopic.lowercase().take(20))
            }

            val questionsArr = root.getJSONArray("questions")
            val seenPrompts = mutableSetOf<String>()
            val parsed = mutableListOf<QuizQuestion>()

            for (i in 0 until questionsArr.length()) {
                val qObj = questionsArr.getJSONObject(i)
                val qPrompt = qObj.optString("prompt", "").trim()
                if (qPrompt.isBlank() || !seenPrompts.add(qPrompt.lowercase())) continue

                val optionsJson = qObj.optJSONArray("options") ?: continue
                val rawOptions = (0 until optionsJson.length())
                    .map { optionsJson.optString(it, "").trim() }
                    .filter { it.isNotBlank() }
                    .distinct()

                val finalOptions = if (questionFormat == CreatorQuestionFormat.TRUE_FALSE) {
                    listOf("True", "False")
                } else {
                    if (rawOptions.size < 4) continue
                    rawOptions.take(4)
                }

                val indicesJson = qObj.optJSONArray("correctIndices")
                val validIndices = if (indicesJson != null) {
                    (0 until indicesJson.length())
                        .map { indicesJson.optInt(it, -1) }
                        .filter { it in finalOptions.indices }
                        .distinct()
                } else {
                    emptyList()
                }

                val finalIndices = when {
                    validIndices.isEmpty() -> listOf(0)
                    questionFormat == CreatorQuestionFormat.MULTIPLE_SELECT -> validIndices
                    else -> listOf(validIndices.first())
                }

                val primaryIdx = finalIndices.first()
                val explanation = qObj.optString("explanation", "Verified answer: ${finalOptions[primaryIdx]}")
                    .trim()
                    .ifBlank { "Verified answer: ${finalOptions[primaryIdx]}" }
                val hint = qObj.optString("hint", "Think carefully about $cleanTopic.")
                    .trim()
                    .ifBlank { "Think carefully about $cleanTopic." }

                parsed.add(
                    QuizQuestion(
                        id = "ai_${UUID.randomUUID().toString().take(8)}",
                        prompt = qPrompt,
                        options = finalOptions,
                        correctIndex = primaryIdx,
                        correctIndices = finalIndices,
                        questionType = questionFormat.name,
                        timerSec = difficulty.secondsPerQuestion,
                        points = when (difficulty) {
                            Difficulty.Easy -> 100
                            Difficulty.Medium -> 120
                            Difficulty.Hard -> 150
                            Difficulty.Expert -> 200
                        },
                        explanation = explanation,
                        hint = hint,
                        categoryId = "general_knowledge",
                        difficulty = difficulty.label
                    )
                )
            }

            if (parsed.isEmpty()) {
                Result.failure(IllegalStateException("Could not extract valid questions. Please try another topic."))
            } else {
                val finalQs = parsed.take(clampedCount)
                val estMin = ((finalQs.size * difficulty.secondsPerQuestion) / 60).coerceAtLeast(2)
                Result.success(
                    AiGeneratedQuizPayload(
                        title = title,
                        description = description,
                        tags = tags,
                        estimatedDurationMin = estMin,
                        questions = finalQs
                    )
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI quiz generation timed out", e)
            Result.failure(Exception("Quiz generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI quiz generation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI quiz generation failed."))
        }
    }
}
