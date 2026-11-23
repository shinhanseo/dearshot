package com.hanseo.dearshot.data.repository

import com.hanseo.dearshot.analysis.recommendation.RecommendationSnapshot
import com.hanseo.dearshot.data.remote.ApiResult
import com.hanseo.dearshot.data.remote.apiCall
import com.hanseo.dearshot.data.remote.upload.UploadResponse
import com.hanseo.dearshot.data.remote.upload.UploadsApi
import java.io.File
import javax.inject.Inject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class UploadRepository @Inject constructor(
    private val uploadsApi: UploadsApi
) {
    suspend fun uploadScreenSnapshot(
        snapshot: RecommendationSnapshot,
    ): ApiResult<UploadResponse> = upload(
        id = snapshot.id,
        purpose = "SCENE_ANALYSIS",
        image = snapshot.jpegBytes.toRequestBody("image/jpeg".toMediaType()),
    )

    suspend fun uploadFeedbackPhoto(file: File): ApiResult<UploadResponse> = upload(
        id = file.nameWithoutExtension,
        purpose = "PHOTO_FEEDBACK",
        image = file.asRequestBody("image/jpeg".toMediaType()),
    )

    private suspend fun upload(
        id: String,
        purpose: String,
        image: RequestBody,
    ): ApiResult<UploadResponse> = apiCall {
        uploadsApi.upload(
            idempotencyKey = id,
            purpose = purpose.toRequestBody("text/plain".toMediaType()),
            image = MultipartBody.Part.createFormData("image", "$id.jpg", image),
        )
    }
}
