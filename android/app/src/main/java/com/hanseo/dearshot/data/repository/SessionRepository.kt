package com.hanseo.dearshot.data.repository

import com.hanseo.dearshot.data.local.AuthTokens
import com.hanseo.dearshot.data.local.TokenStore
import com.hanseo.dearshot.data.remote.ApiFailure
import com.hanseo.dearshot.data.remote.ApiResult
import com.hanseo.dearshot.data.remote.apiCall
import com.hanseo.dearshot.data.remote.auth.RefreshTokenRequest
import com.hanseo.dearshot.data.remote.auth.SessionApi
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import retrofit2.Response

sealed interface SessionRestoreResult {

    data object Restored : SessionRestoreResult

    data object LoginRequired : SessionRestoreResult

    data class Failure(
        val error: ApiFailure,
    ) : SessionRestoreResult
}

@Singleton
class SessionRepository @Inject constructor(
    private val api: SessionApi,
    private val tokenStore: TokenStore,
) {
    private val mutex = Mutex()

    suspend fun restoreSession(): SessionRestoreResult =
        mutex.withLock {
            try {
                restoreStoredSession()
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                SessionRestoreResult.Failure(ApiFailure.Network)
            } catch (e: Exception) {
                SessionRestoreResult.Failure(ApiFailure.Unexpected)
            }
        }

    suspend fun logout(): ApiResult<Unit> = finishSession(allowMissing = true) { tokens ->
        val response = sendLogout(tokens)
        val current = tokenStore.getTokens()
        if (response.code() == 401 &&
            current != null && current != tokens &&
            response.raw().request.header("Authorization") == current.authorization
        ) {
            // The authenticator refreshed the header. Retry with the matching refresh token.
            response.errorBody()?.close()
            sendLogout(current)
        } else {
            response
        }
    }

    suspend fun requestAccountDeletion(): ApiResult<Unit> = finishSession { tokens ->
        api.requestAccountDeletion(tokens.authorization)
    }

    private suspend fun sendLogout(tokens: AuthTokens): Response<Unit> =
        api.logout(tokens.authorization, RefreshTokenRequest(tokens.refreshToken))

    private suspend fun finishSession(
        allowMissing: Boolean = false,
        request: suspend (AuthTokens) -> Response<Unit>,
    ): ApiResult<Unit> = mutex.withLock {
        try {
            val tokens = tokenStore.getTokens()
            if (tokens == null) {
                return@withLock if (allowMissing) ApiResult.Success(Unit)
                else ApiResult.Failure(ApiFailure.SessionRecoveryRequired)
            }

            var requestAuthorization: String? = null
            val result = apiCall(emptyBodyValue = Unit) {
                request(tokens).also { response ->
                    requestAuthorization = response.raw().request.header("Authorization")
                }
            }

            val current = tokenStore.getTokens()
            if (current == null && allowMissing) return@withLock ApiResult.Success(Unit)
            val error = (result as? ApiResult.Failure)?.error
            val sessionAlreadyInvalid = allowMissing && error is ApiFailure.Http &&
                error.status == 401 && error.code == "INVALID_TOKEN"
            if (result is ApiResult.Failure && !sessionAlreadyInvalid) return@withLock result
            if (current == null) return@withLock result

            if (current.authorization == requestAuthorization &&
                tokenStore.replaceIfCurrent(expected = current, replacement = null)
            ) {
                ApiResult.Success(Unit)
            } else {
                ApiResult.Failure(ApiFailure.SessionRecoveryRequired)
            }
        } catch (e: IOException) {
            ApiResult.Failure(ApiFailure.Unexpected)
        }
    }

    private val AuthTokens.authorization get() = "Bearer $accessToken"

    private suspend fun restoreStoredSession(): SessionRestoreResult {
        val originalTokens = tokenStore.getTokens() ?: return SessionRestoreResult.LoginRequired

        val result = apiCall {
            api.getMe(
                authorization = "Bearer ${originalTokens.accessToken}",
            )
        }

        // 자동 갱신 과정에서 세션이 삭제되었거나,
        // 요청 중 로그아웃했다면 로그인 화면으로 이동한다.
        if (tokenStore.getTokens() == null) {
            return SessionRestoreResult.LoginRequired
        }

        return when (result) {
            is ApiResult.Success -> {
                SessionRestoreResult.Restored
            }

            is ApiResult.Failure -> {
                val error = result.error

                when {
                    // 현재 /me는 유효한 비회원에게 이 오류를 반환한다.
                    error is ApiFailure.Http &&
                            error.status == 403 &&
                            error.code == "AUTH_REQUIRED" -> {
                        SessionRestoreResult.Restored
                    }

                    // 서버가 세션을 명확히 거절한 경우.
                    error is ApiFailure.Http &&
                            error.status == 401 &&
                            error.code == "INVALID_TOKEN" -> {
                        val cleared = tokenStore.replaceIfCurrent(
                            expected = originalTokens,
                            replacement = null,
                        )

                        if (cleared) {
                            SessionRestoreResult.LoginRequired
                        } else {
                            // 요청 중 토큰이 바뀌었다면
                            // 새 토큰을 삭제하거나 로그아웃시키지 않는다.
                            SessionRestoreResult.Failure(error)
                        }
                    }

                    else -> {
                        SessionRestoreResult.Failure(error)
                    }
                }
            }
        }
    }
}
