package com.hanseo.dearshot.data.remote.auth

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

interface SessionApi {
    @GET("me")
    suspend fun getMe(
        @Header("Authorization") authorization: String,
    ) : Response<SessionProfileResponse>

    @PUT("me/ai-analysis-consent")
    suspend fun setAiAnalysisConsent(
        @Header("Authorization") authorization: String,
        @Body request: AiAnalysisConsentRequest,
    ): Response<Unit>

    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") authorization: String,
        @Body request: RefreshTokenRequest,
    ): Response<Unit>

    @DELETE("me")
    suspend fun requestAccountDeletion(
        @Header("Authorization") authorization: String,
    ): Response<Unit>
}

@Serializable
data class AiAnalysisConsentRequest(
    val enabled: Boolean,
    val noticeVersion: String,
)

@Serializable
data class SessionProfileResponse(
    val id: String,
)
