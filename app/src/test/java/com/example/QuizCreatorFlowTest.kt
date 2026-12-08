package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.data.SampleQuestionBank
import com.example.data.SoundEffectsManager
import com.example.model.CreatorQuestionFormat
import com.example.model.CustomQuizDoc
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.QuizAnalyticsAttempt
import com.example.model.QuizQuestion
import com.example.model.QuizStatus
import com.example.model.QuizVisibility
import com.example.ui.screens.CreateHubScreen
import com.example.ui.screens.CreatorInitialSeed
import com.example.ui.screens.QuizAnalyticsScreen
import com.example.ui.screens.QuizCreatorWorkspaceScreen
import com.example.ui.theme.FicKleTheme
import com.example.viewmodel.AutosaveStatus
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuizGameViewModel
import com.example.viewmodel.UiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuizCreatorFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `quizQuestion roundtrips creator fields via firestore map`() {
        val original = QuizQuestion(
            id = "q_img_1",
            prompt = "Identify the two noble gases",
            options = listOf("Helium", "Oxygen", "Neon", "Nitrogen"),
            correctIndex = 0,
            explanation = "Helium and Neon sit in Group 18.",
            hint = "Look at the rightmost column.",
            categoryId = "science_tech",
            difficulty = "Hard",
            correctIndices = listOf(0, 2),
            questionType = CreatorQuestionFormat.MULTIPLE_SELECT.name,
            imageUri = "data:image/jpeg;base64,AAAA",
            timerSec = 45,
            points = 250
        )

        val restored = QuizQuestion.fromMap(original.toFirestoreMap())
        assertEquals(original.id, restored.id)
        assertEquals(original.prompt, restored.prompt)
        assertEquals(original.options, restored.options)
        assertEquals(listOf(0, 2), restored.correctIndices)
        assertEquals(setOf(0, 2), restored.effectiveCorrectIndices)
        assertEquals(CreatorQuestionFormat.MULTIPLE_SELECT, restored.formatEnum)
        assertEquals("data:image/jpeg;base64,AAAA", restored.imageUri)
        assertEquals(45, restored.timerSec)
        assertEquals(250, restored.points)
        assertEquals("Helium and Neon sit in Group 18.", restored.explanation)
    }

    @Test
    fun `quizGameViewModel evaluates multipleSelect trueFalse customTimer and customPoints`() {
        val sound = SoundEffectsManager().apply { enabled = false }
        val vm = QuizGameViewModel(sound)

        val q1 = QuizQuestion(
            id = "q_multi",
            prompt = "Pick all even numbers",
            options = listOf("2", "3", "4", "7"),
            correctIndex = 0,
            correctIndices = listOf(0, 2),
            questionType = CreatorQuestionFormat.MULTIPLE_SELECT.name,
            timerSec = 45,
            points = 200
        )
        val q2 = QuizQuestion(
            id = "q_tf",
            prompt = "Water boils at 100C at sea level.",
            options = listOf("True", "False"),
            correctIndex = 0,
            correctIndices = listOf(0),
            questionType = CreatorQuestionFormat.TRUE_FALSE.name,
            timerSec = 15,
            points = 150
        )

        vm.startQuiz(
            quizId = "custom_1",
            quizTitle = "Creator Pack",
            categoryId = "science_tech",
            gameMode = GameMode.QUICK_PLAY,
            difficulty = Difficulty.Medium,
            rawQuestions = listOf(q1, q2),
            quizCreatorId = "creator_abc",
            preserveQuestionOrder = true
        )

        val stateStart = vm.state.value
        assertEquals(45, stateStart.secondsRemaining)
        assertEquals("creator_abc", stateStart.quizCreatorId)

        val q1Shuffled = stateStart.currentQuestion!!
        // Partial selection should evaluate as wrong
        val firstCorrectIdx = q1Shuffled.correctShuffledIndices.first()
        vm.selectAnswer(firstCorrectIdx)
        assertFalse(vm.state.value.isAnswerRevealed)
        vm.submitMultiSelectAnswer()
        assertTrue(vm.state.value.isAnswerRevealed)
        assertEquals(0, vm.state.value.correctCount)
        assertEquals(1, vm.state.value.incorrectCount)

        vm.nextQuestion()
        val stateQ2 = vm.state.value
        assertEquals(1, stateQ2.currentIndex)
        assertEquals(15, stateQ2.secondsRemaining)
        assertEquals(listOf("True", "False"), stateQ2.currentQuestion!!.shuffledOptions)

        // Correct True/False selection
        vm.selectAnswer(0)
        assertTrue(vm.state.value.isAnswerRevealed)
        assertEquals(1, vm.state.value.correctCount)
        assertTrue(vm.state.value.score >= 150)

        vm.nextQuestion()
        val summary = vm.state.value.resultSummary
        assertNotNull(summary)
        assertEquals(2, summary!!.totalQuestions)
        assertEquals(1, summary.correctCount)
        assertEquals(50, summary.accuracyPercent)
        assertEquals("creator_abc", summary.quizCreatorId)
    }

    @Test
    fun `endToEnd_quizCreator_create_preview_draft_edit_publish_share_attempt_analytics`() {
        val storedQuizzes = mutableStateListOf<CustomQuizDoc>()
        val storedAttempts = mutableStateListOf<QuizAnalyticsAttempt>()
        var activeRoute by mutableStateOf("hub")
        var currentSeed by mutableStateOf(CreatorInitialSeed())
        var analyticsQuiz by mutableStateOf<CustomQuizDoc?>(null)
        var toastMessages by mutableStateOf(listOf<String>())
        var clipboardTextCapture = ""

        composeRule.setContent {
            val clipboard = LocalClipboardManager.current
            FicKleTheme(darkTheme = false) {
                when (activeRoute) {
                    "hub" -> CreateHubScreen(
                        myQuizzesState = UiState.Success(storedQuizzes.toList()),
                        analyticsMap = MainViewModel.computeAnalyticsMap(storedQuizzes, storedAttempts),
                        categories = SampleQuestionBank.categories,
                        onCreateManual = {
                            currentSeed = CreatorInitialSeed()
                            activeRoute = "studio"
                        },
                        onOpenAiGenerator = {},
                        onEditQuiz = { quiz ->
                            currentSeed = CreatorInitialSeed(
                                existingQuizId = quiz.id,
                                existingShareCode = quiz.shareCode,
                                title = quiz.title,
                                description = quiz.description,
                                categoryId = quiz.categoryId,
                                difficulty = Difficulty.safeValueOf(quiz.difficulty),
                                tagsText = quiz.tags.joinToString(", "),
                                estimatedDurationMin = quiz.estimatedDurationMin.toInt(),
                                visibility = quiz.resolvedVisibility,
                                status = quiz.resolvedStatus,
                                language = quiz.language,
                                targetAudience = quiz.targetAudience,
                                questions = quiz.parsedQuestions()
                            )
                            activeRoute = "studio"
                        },
                        onPlayOrPreviewQuiz = {},
                        onOpenAnalytics = { quiz ->
                            analyticsQuiz = quiz
                            activeRoute = "analytics"
                        },
                        onChangeStatus = { quiz, newStatus, newVis ->
                            val idx = storedQuizzes.indexOfFirst { it.id == quiz.id }
                            if (idx >= 0) {
                                storedQuizzes[idx] = quiz.copy(
                                    status = newStatus.name,
                                    visibility = newVis.name,
                                    published = newStatus == QuizStatus.PUBLISHED
                                )
                            }
                        },
                        onDeleteQuiz = { quiz -> storedQuizzes.removeAll { it.id == quiz.id } },
                        onOpenByLinkOrCode = {},
                        onShowMessage = { msg ->
                            toastMessages = toastMessages + msg
                            clipboardTextCapture = clipboard.getText()?.text.orEmpty()
                        }
                    )

                    "studio" -> QuizCreatorWorkspaceScreen(
                        initialSeed = currentSeed,
                        categories = SampleQuestionBank.categories,
                        autosaveStatus = AutosaveStatus.SAVED,
                        onSaveOrPublish = { existingId, existingCode, title, desc, cover, catId, diff, tags, dur, status, vis, lang, audience, questions, silentAutosave, onResult ->
                            if (!silentAutosave) {
                                val qId = existingId ?: "quiz_e2e_1"
                                val code = existingCode?.takeIf { it.isNotBlank() } ?: "FKE2E99"
                                val doc = CustomQuizDoc(
                                    id = qId,
                                    creatorId = "creator_1",
                                    creatorName = "StudioAuthor",
                                    title = title.trim(),
                                    description = desc.trim(),
                                    coverImageUrl = cover,
                                    categoryId = catId,
                                    difficulty = diff.label,
                                    tags = tags,
                                    estimatedDurationMin = dur.toLong(),
                                    status = status.name,
                                    visibility = vis.name,
                                    shareCode = code,
                                    language = lang,
                                    targetAudience = audience,
                                    published = status == QuizStatus.PUBLISHED,
                                    questionCount = questions.size.toLong(),
                                    questions = questions.map { it.toFirestoreMap() }
                                )
                                val idx = storedQuizzes.indexOfFirst { it.id == qId }
                                if (idx >= 0) storedQuizzes[idx] = doc else storedQuizzes.add(0, doc)
                                onResult(Result.success(qId to code))
                            }
                        },
                        onShowMessage = { msg ->
                            toastMessages = toastMessages + msg
                            clipboardTextCapture = clipboard.getText()?.text.orEmpty()
                        },
                        onBack = { activeRoute = "hub" }
                    )

                    "analytics" -> analyticsQuiz?.let { quiz ->
                        val analytics = MainViewModel.computeAnalyticsMap(storedQuizzes, storedAttempts)[quiz.id]
                        QuizAnalyticsScreen(
                            quiz = quiz,
                            analytics = analytics,
                            onEditQuiz = {},
                            onPlayQuiz = {},
                            onShowMessage = { toastMessages = toastMessages + it },
                            onBack = { activeRoute = "hub" }
                        )
                    }
                }
            }
        }

        // 1. Open Manual Quiz Creator from Hub
        composeRule.onNodeWithTag("create_manual_button").performClick()
        composeRule.waitForIdle()

        // 2. Fill Quiz Title & Description in Outline Pane
        composeRule.onNodeWithTag("creator_title_input").performTextInput("Architecture Sprint")
        composeRule.onNodeWithTag("creator_description_input").performTextInput("Classical columns & domes")

        // 3. Switch to Editor Pane and craft Question 1 (Single Choice)
        composeRule.onNodeWithTag("studio_pane_editor").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("question_prompt_input").performTextInput("Which order features scroll volutes?")
        composeRule.onNodeWithTag("option_input_0").performScrollTo().performTextInput("Doric")
        composeRule.onNodeWithTag("option_input_1").performScrollTo().performTextInput("Ionic")
        composeRule.onNodeWithTag("option_input_2").performScrollTo().performTextInput("Corinthian")
        composeRule.onNodeWithTag("option_input_3").performScrollTo().performTextInput("Tuscan")
        composeRule.onNodeWithTag("option_correct_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("question_explanation_input").performScrollTo().performTextInput("Ionic capitals are known for twin volutes.")

        // 4. Add Question 2 (Multiple Select)
        composeRule.onNodeWithTag("studio_pane_outline").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_question_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("format_multiple_select").performClick()
        composeRule.onNodeWithTag("question_prompt_input").performTextInput("Select the two prime numbers")
        composeRule.onNodeWithTag("option_input_0").performScrollTo().performTextInput("2")
        composeRule.onNodeWithTag("option_input_1").performScrollTo().performTextInput("4")
        composeRule.onNodeWithTag("option_input_2").performScrollTo().performTextInput("5")
        composeRule.onNodeWithTag("option_input_3").performScrollTo().performTextInput("9")
        // Index 0 starts checked; click index 2 so {0, 2} are correct
        composeRule.onNodeWithTag("option_correct_2").performScrollTo().performClick()

        // 5. Add Question 3 (True / False)
        composeRule.onNodeWithTag("studio_pane_outline").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_question_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("format_true_false").performClick()
        composeRule.onNodeWithTag("question_prompt_input").performTextInput("The Pantheon dome contains a central oculus.")

        // 6. Toggle Live Preview Mode and verify Q1 interactive check
        composeRule.onNodeWithTag("studio_preview_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("LIVE PREVIEW MODE").assertIsDisplayed()
        composeRule.onNodeWithText("Ionic").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Explanation: Ionic capitals are known for twin volutes.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Back to Editor").performClick()
        composeRule.waitForIdle()

        // 7. Save Draft -> return to Hub -> open Drafts tab -> verify saved
        composeRule.onNodeWithTag("studio_save_draft").performClick()
        composeRule.waitForIdle()
        assertEquals(1, storedQuizzes.size)
        assertEquals(QuizStatus.DRAFT, storedQuizzes.first().resolvedStatus)

        activeRoute = "hub"
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_hub_list").performScrollToNode(hasTestTag("tab_my_drafts"))
        composeRule.onNodeWithTag("tab_my_drafts").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_hub_list").performScrollToNode(hasTestTag("my_quiz_card_quiz_e2e_1"))
        composeRule.onNodeWithText("Architecture Sprint").assertIsDisplayed()

        // 8. Edit the existing draft -> rename -> Publish -> verify Share dialog & Copy Link
        composeRule.onNodeWithTag("edit_quiz_quiz_e2e_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_pane_outline").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("creator_title_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("creator_title_input").performScrollTo().performTextInput("Architecture Sprint Pro")

        composeRule.onNodeWithTag("studio_publish_button").performClick()
        composeRule.waitForIdle()

        assertEquals(QuizStatus.PUBLISHED, storedQuizzes.first().resolvedStatus)
        assertEquals("Architecture Sprint Pro", storedQuizzes.first().title)

        composeRule.onNodeWithText("Share Quiz").assertIsDisplayed()
        composeRule.onNodeWithText("https://fickle.app/quiz/FKE2E99").assertIsDisplayed()
        composeRule.onNodeWithTag("copy_quiz_link_button").performClick()
        composeRule.waitForIdle()
        assertEquals("https://fickle.app/quiz/FKE2E99", clipboardTextCapture)
        composeRule.onNodeWithText("Done").performClick()
        composeRule.waitForIdle()

        // 9. Attempt the published quiz via QuizGameViewModel & log attempts for Analytics
        val publishedQuiz = storedQuizzes.first()
        val gameVm = QuizGameViewModel(SoundEffectsManager().apply { enabled = false })

        // Attempt 1 (Player A answers all 3 questions right)
        gameVm.startQuiz(
            quizId = publishedQuiz.id,
            quizTitle = publishedQuiz.title,
            categoryId = publishedQuiz.categoryId,
            gameMode = GameMode.QUICK_PLAY,
            difficulty = Difficulty.safeValueOf(publishedQuiz.difficulty),
            rawQuestions = publishedQuiz.parsedQuestions(),
            quizCreatorId = publishedQuiz.creatorId,
            preserveQuestionOrder = true
        )
        // Q1
        gameVm.selectAnswer(gameVm.state.value.currentQuestion!!.correctShuffledIndex)
        gameVm.nextQuestion()
        // Q2 (Multi-select: toggle both correct indices)
        gameVm.state.value.currentQuestion!!.correctShuffledIndices.forEach { idx ->
            gameVm.selectAnswer(idx)
        }
        gameVm.submitMultiSelectAnswer()
        gameVm.nextQuestion()
        // Q3 (True/False)
        gameVm.selectAnswer(gameVm.state.value.currentQuestion!!.correctShuffledIndex)
        gameVm.nextQuestion()

        val summaryA = gameVm.state.value.resultSummary!!
        assertEquals(3, summaryA.correctCount)
        assertEquals(100, summaryA.accuracyPercent)

        storedAttempts.add(
            QuizAnalyticsAttempt(
                id = "att_1",
                quizId = publishedQuiz.id,
                quizCreatorId = publishedQuiz.creatorId,
                userId = "player_a",
                username = "Alex",
                scorePercent = summaryA.accuracyPercent.toLong(),
                scorePoints = summaryA.score.toLong(),
                correctCount = summaryA.correctCount.toLong(),
                totalQuestions = summaryA.totalQuestions.toLong(),
                timeTakenSec = 24L,
                questionResults = summaryA.reviews.map { r ->
                    mapOf("questionId" to r.question.id, "prompt" to r.question.prompt, "isCorrect" to r.isCorrect)
                }
            )
        )

        // Attempt 2 (Player B gets Q1 & Q3 right, misses Q2 multi-select)
        val qs = publishedQuiz.parsedQuestions()
        storedAttempts.add(
            QuizAnalyticsAttempt(
                id = "att_2",
                quizId = publishedQuiz.id,
                quizCreatorId = publishedQuiz.creatorId,
                userId = "player_b",
                username = "Jordan",
                scorePercent = 66L,
                scorePoints = 320L,
                correctCount = 2L,
                totalQuestions = 3L,
                timeTakenSec = 36L,
                questionResults = listOf(
                    mapOf("questionId" to qs[0].id, "prompt" to qs[0].prompt, "isCorrect" to true),
                    mapOf("questionId" to qs[1].id, "prompt" to qs[1].prompt, "isCorrect" to false),
                    mapOf("questionId" to qs[2].id, "prompt" to qs[2].prompt, "isCorrect" to true)
                )
            )
        )

        // 10. Open Hub -> Published tab -> Analytics Screen and verify metrics
        activeRoute = "hub"
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_hub_list").performScrollToNode(hasTestTag("analytics_quiz_quiz_e2e_1"))
        composeRule.onNodeWithTag("analytics_quiz_quiz_e2e_1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("QUIZ ANALYTICS").assertIsDisplayed()
        composeRule.onNodeWithTag("analytics_list").performScrollToNode(hasTestTag("analytics_total_attempts"))
        composeRule.onNode(hasText("2") and hasAnyAncestor(hasTestTag("analytics_total_attempts"))).assertIsDisplayed()
        composeRule.onNode(hasText("2") and hasAnyAncestor(hasTestTag("analytics_unique_participants"))).assertIsDisplayed()
        composeRule.onNode(hasText("83%") and hasAnyAncestor(hasTestTag("analytics_avg_score"))).assertIsDisplayed()
        composeRule.onNode(hasText("30s") and hasAnyAncestor(hasTestTag("analytics_avg_time"))).assertIsDisplayed()
        composeRule.onNodeWithTag("analytics_list").performScrollToNode(hasTestTag("analytics_hardest_question"))
        composeRule.onNodeWithTag("analytics_hardest_question").assertIsDisplayed()
        composeRule.onNodeWithText("MOST DIFFICULT QUESTION (50% CORRECT)").assertIsDisplayed()
    }
}
