package com.hanseo.dearshot.data.remote.feedback

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface PhotoFeedbackApi {
    @POST("photo-feedbacks")
    suspend fun create(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: PhotoFeedbackRequest,
    ): Response<PhotoFeedbackCreated>

    @GET("photo-feedbacks/{feedbackId}")
    suspend fun get(
        @Path("feedbackId") feedbackId: String,
    ): Response<PhotoFeedbackStatus>
}

@Serializable
data class PhotoFeedbackRequest(
    val uploadId: String,
    val locale: String,
    val template: PhotoFeedbackTemplate,
    val capture: PhotoFeedbackCapture,
)

@Serializable
data class PhotoFeedbackTemplate(val id: String, val version: Int)

@Serializable
data class PhotoFeedbackCapture(
    val aspectRatio: String,
    val orientation: String,
    val guideEnabled: Boolean,
)

@Serializable
data class PhotoFeedbackCreated(
    val feedbackId: String,
    val status: String,
    val pollAfterMs: Long,
    val expiresAt: String,
)

@Serializable
data class PhotoFeedbackStatus(
    val status: String,
    val pollAfterMs: Long? = null,
    val result: PhotoFeedbackResult? = null,
    val failureCode: String? = null,
)

@Serializable
data class PhotoFeedbackResult(val primary: PhotoFeedbackAction)

@Serializable
data class PhotoFeedbackAction(val actionCode: String)
