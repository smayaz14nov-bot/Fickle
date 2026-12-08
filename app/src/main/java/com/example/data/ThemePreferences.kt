package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fickleDataStore by preferencesDataStore(name = "fickle_prefs")

class ThemePreferences(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val soundEnabledKey = booleanPreferencesKey("sound_enabled")
    private val lastActiveQuizIdKey = stringPreferencesKey("last_active_quiz_id")
    private val lastActiveQuizTitleKey = stringPreferencesKey("last_active_quiz_title")
    private val lastActiveCategoryKey = stringPreferencesKey("last_active_category")

    val isDarkMode: Flow<Boolean> = context.fickleDataStore.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val isSoundEnabled: Flow<Boolean> = context.fickleDataStore.data.map { prefs ->
        prefs[soundEnabledKey] ?: true
    }

    val continuePlayingInfo: Flow<Triple<String, String, String>?> = context.fickleDataStore.data.map { prefs ->
        val id = prefs[lastActiveQuizIdKey]
        val title = prefs[lastActiveQuizTitleKey]
        val cat = prefs[lastActiveCategoryKey]
        if (!id.isNullOrBlank() && !title.isNullOrBlank() && !cat.isNullOrBlank()) {
            Triple(id, title, cat)
        } else null
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.fickleDataStore.edit { it[darkModeKey] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.fickleDataStore.edit { it[soundEnabledKey] = enabled }
    }

    suspend fun saveInProgressQuiz(quizId: String, title: String, categoryId: String) {
        context.fickleDataStore.edit {
            it[lastActiveQuizIdKey] = quizId
            it[lastActiveQuizTitleKey] = title
            it[lastActiveCategoryKey] = categoryId
        }
    }

    suspend fun clearInProgressQuiz() {
        context.fickleDataStore.edit {
            it.remove(lastActiveQuizIdKey)
            it.remove(lastActiveQuizTitleKey)
            it.remove(lastActiveCategoryKey)
        }
    }
}
