package com.hanseo.dearshot.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hanseo.dearshot.data.remote.ApiResult
import com.hanseo.dearshot.data.remote.apiCall
import com.hanseo.dearshot.data.remote.auth.AiAnalysisConsentRequest
import com.hanseo.dearshot.data.remote.auth.SessionApi
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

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
    private val tokenStore: TokenStore,
    private val sessionApi: SessionApi,
) {
    private val dataStore = context.applicationContext.aiAnalysisDataStore
    private val writeMutex = Mutex()

    private val userId = tokenStore.tokens
        .retryWhen { error, _ ->
            if (error !is IOException) return@retryWhen false
            emit(null)
            delay(1_000)
            true
        }
        .map { it?.principalId() }
        .distinctUntilChanged()

    val preference: Flow<AiAnalysisPreference> = dataStore.data
        .retryWhen { error, _ ->
            if (error !is IOException) return@retryWhen false
            emit(emptyPreferences())
            delay(1_000)
            true
        }
        .combine(userId) { preferences, currentUserId ->
            when {
                preferences[AI_ANALYSIS_ENABLED] == false ->
                    AiAnalysisPreference.Disabled

                currentUserId != null &&
                    preferences[CONSENT_USER_ID] == currentUserId &&
                    preferences[NOTICE_VERSION] == CURRENT_NOTICE_VERSION &&
                    preferences[AI_ANALYSIS_ENABLED] == true ->
                    AiAnalysisPreference.Enabled

                else -> AiAnalysisPreference.NotDecided
            }
        }

    suspend fun isEnabled(): Boolean =
        preference.first() == AiAnalysisPreference.Enabled

    suspend fun setEnabled(enabled: Boolean) = writeMutex.withLock {
        if (!enabled) saveLocally(false, null)
        val tokens = tokenStore.getTokens()
        if (tokens == null && !enabled) return@withLock
        val principalId = tokens?.principalId() ?: throw IOException("No active AI consent account")

        val result = apiCall(emptyBodyValue = Unit) {
            sessionApi.setAiAnalysisConsent(
                authorization = "Bearer ${tokens.accessToken}",
                request = AiAnalysisConsentRequest(enabled, CURRENT_NOTICE_VERSION),
            )
        }
        if (result !is ApiResult.Success) throw IOException("Could not update server AI consent")
        if (enabled) {
            if (tokenStore.getTokens()?.principalId() != principalId) {
                throw IOException("AI consent account changed during the request")
            }
            saveLocally(true, principalId)
        }
    }

    private suspend fun saveLocally(enabled: Boolean, principalId: String?) {
        dataStore.edit { preferences ->
            preferences[NOTICE_VERSION] = CURRENT_NOTICE_VERSION
            preferences[AI_ANALYSIS_ENABLED] = enabled
            if (principalId == null) preferences.remove(CONSENT_USER_ID)
            else preferences[CONSENT_USER_ID] = principalId
        }
    }

    // The claim scopes the local preference. The server verifies the actual token.
    private fun AuthTokens.principalId(): String? = runCatching {
        val payload = Base64.getUrlDecoder().decode(accessToken.split('.')[1])
        Json.parseToJsonElement(payload.decodeToString()).jsonObject["sub"]?.jsonPrimitive?.content
    }.getOrNull()

    private companion object {
        const val CURRENT_NOTICE_VERSION = "camera-ai-v2"

        val NOTICE_VERSION = stringPreferencesKey("notice_version")
        val CONSENT_USER_ID = stringPreferencesKey("consent_user_id")
        val AI_ANALYSIS_ENABLED = booleanPreferencesKey("ai_analysis_enabled")
    }
}
