package com.hanseo.dearshot.data.remote.feedback

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface PhotoFeedbackApi {
    @POST("photo-feedbacks")
    suspend fun create(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: PhotoFeedbackRequest,
    ): Response<PhotoFeedbackCreated>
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
