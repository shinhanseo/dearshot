package com.hanseo.dearshot.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen

private val Context.aiAnalysisDataStore by
    preferencesDataStore(name = "ai_analysis")

enum class AiAnalysisPreference {
    NotDecided,
    Disabled,
    Enabled,
}

@Singleton
class AiAnalysisPreferencesStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.applicationContext.aiAnalysisDataStore

    val preference: Flow<AiAnalysisPreference> = dataStore.data
        .retryWhen { error, _ ->
            if (error !is IOException) return@retryWhen false
            emit(emptyPreferences())
            delay(1_000)
            true
        }
        .map { preferences ->
            when {
                preferences[NOTICE_VERSION] != CURRENT_NOTICE_VERSION ->
                    AiAnalysisPreference.NotDecided

                preferences[AI_ANALYSIS_ENABLED] == true ->
                    AiAnalysisPreference.Enabled

                preferences[AI_ANALYSIS_ENABLED] == false ->
                    AiAnalysisPreference.Disabled

                else -> AiAnalysisPreference.NotDecided
            }
        }

    suspend fun isEnabled(): Boolean =
        preference.first() == AiAnalysisPreference.Enabled

    suspend fun setEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[NOTICE_VERSION] = CURRENT_NOTICE_VERSION
            preferences[AI_ANALYSIS_ENABLED] = enabled
        }
    }

    private companion object {
        const val CURRENT_NOTICE_VERSION = "v1"

        val NOTICE_VERSION = stringPreferencesKey("notice_version")
        val AI_ANALYSIS_ENABLED = booleanPreferencesKey("ai_analysis_enabled")
    }
}
