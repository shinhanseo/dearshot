package com.hanseo.dearshot.domain.feedback

import androidx.annotation.MainThread
import com.hanseo.dearshot.data.device.AppInfoProvider
import com.hanseo.dearshot.data.local.AiAnalysisPreferencesStore
import com.hanseo.dearshot.data.local.photo.CapturedPhotoGuide
import com.hanseo.dearshot.data.remote.ApiFailure
import com.hanseo.dearshot.data.remote.ApiResult
import com.hanseo.dearshot.data.remote.apiCall
import com.hanseo.dearshot.data.remote.feedback.PhotoFeedbackApi
import com.hanseo.dearshot.data.remote.feedback.PhotoFeedbackCapture
import com.hanseo.dearshot.data.remote.feedback.PhotoFeedbackCreated
import com.hanseo.dearshot.data.remote.feedback.PhotoFeedbackRequest
import com.hanseo.dearshot.data.remote.feedback.PhotoFeedbackTemplate
import com.hanseo.dearshot.data.remote.upload.UploadResponse
import com.hanseo.dearshot.data.repository.UploadRepository
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

sealed interface FirstShotFeedbackState {
    data object Requesting : FirstShotFeedbackState
    data class Checking(val feedbackId: String) : FirstShotFeedbackState
    data class Ready(val feedbackId: String, val actionCode: String) : FirstShotFeedbackState
    data class Failed(
        val feedbackId: String? = null,
        val error: ApiFailure? = null,
        val failureCode: String? = null,
    ) : FirstShotFeedbackState
}

data class FeedbackRecommendation(
    val analysisId: String,
    val templateId: String,
    val templateVersion: Int,
)

data class FirstShotFeedbackRequest(
    val photoId: String,
    val state: FirstShotFeedbackState,
)

/** Keeps the first-shot reservation and request alive for the capture session. */
@Singleton
class FirstShotFeedback @Inject constructor(
    private val uploadRepository: UploadRepository,
    private val api: PhotoFeedbackApi,
    private val appInfoProvider: AppInfoProvider,
    private val aiAnalysisPreferencesStore: AiAnalysisPreferencesStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _requests =
        MutableStateFlow<Map<FeedbackRecommendation, FirstShotFeedbackRequest>>(emptyMap())
    val requests = _requests.asStateFlow()

    @MainThread
    fun requestAfterSave(file: File, guide: CapturedPhotoGuide?) {
        if (guide == null || !guide.guideEnabled) return
        val analysisId = guide.recommendationAnalysisId ?: return
        val recommendation = FeedbackRecommendation(analysisId, guide.templateId, guide.templateVersion)
        scope.launch {
            if (!aiAnalysisPreferencesStore.isEnabled()) return@launch
            if (recommendation in _requests.value) return@launch

            val photoId = file.nameWithoutExtension
            setState(recommendation, photoId, FirstShotFeedbackState.Requesting)

            val result = when (val upload = uploadRepository.uploadFeedbackPhoto(file)) {
                is ApiResult.Failure -> upload
                is ApiResult.Success -> {
                    if (!aiAnalysisPreferencesStore.isEnabled()) {
                        _requests.update { it - recommendation }
                        return@launch
                    }
                    apiCall {
                        api.create(
                            idempotencyKey = photoId,
                            request = PhotoFeedbackRequest(
                                uploadId = upload.data.uploadId,
                                locale = appInfoProvider.getLocale(),
                                template = PhotoFeedbackTemplate(guide.templateId, guide.templateVersion),
                                capture = upload.data.captureMetadata(guide.guideEnabled),
                            ),
                        )
                    }
                }
            }
            val state = when (result) {
                is ApiResult.Success -> {
                    setState(recommendation, photoId, FirstShotFeedbackState.Checking(result.data.feedbackId))
                    withTimeoutOrNull(30.seconds) {
                        poll(result.data)
                    } ?: FirstShotFeedbackState.Failed(
                        feedbackId = result.data.feedbackId,
                        failureCode = "POLLING_TIMEOUT",
                    )
                }
                is ApiResult.Failure -> FirstShotFeedbackState.Failed(error = result.error)
            }
            setState(recommendation, photoId, state)
        }
    }

    private fun setState(
        recommendation: FeedbackRecommendation,
        photoId: String,
        state: FirstShotFeedbackState,
    ) {
        _requests.update { it + (recommendation to FirstShotFeedbackRequest(photoId, state)) }
    }

    private suspend fun poll(job: PhotoFeedbackCreated): FirstShotFeedbackState {
        var pollAfterMs = job.pollAfterMs
        while (true) {
            delay(pollAfterMs.coerceAtLeast(250L).milliseconds)
            if (!aiAnalysisPreferencesStore.isEnabled()) {
                return FirstShotFeedbackState.Failed(job.feedbackId)
            }
            when (val result = apiCall { api.get(job.feedbackId) }) {
                is ApiResult.Failure -> {
                    return FirstShotFeedbackState.Failed(job.feedbackId, error = result.error)
                }
                is ApiResult.Success -> {
                    val response = result.data
                    when (response.status) {
                        "QUEUED", "PROCESSING" -> pollAfterMs = response.pollAfterMs ?: job.pollAfterMs
                        "COMPLETED" -> {
                            val action = response.result?.primary
                                ?: return FirstShotFeedbackState.Failed(
                                    job.feedbackId,
                                    failureCode = "MISSING_FEEDBACK_RESULT",
                                )
                            return FirstShotFeedbackState.Ready(job.feedbackId, action.actionCode)
                        }
                        else -> return FirstShotFeedbackState.Failed(
                            job.feedbackId,
                            failureCode = response.failureCode ?: response.status,
                        )
                    }
                }
            }
        }
    }

    private fun UploadResponse.captureMetadata(guideEnabled: Boolean): PhotoFeedbackCapture {
        // The upload response gives the JPEG dimensions after EXIF rotation.
        val landscape = width > height
        val ratio = maxOf(width, height).toDouble() / minOf(width, height)
        val supportedRatios = mapOf("1:1" to 1.0, "4:3" to 4.0 / 3, "9:16" to 16.0 / 9)
        val closestRatio = supportedRatios.minBy { (_, value) -> abs(value - ratio) }.key
        return PhotoFeedbackCapture(
            aspectRatio = closestRatio,
            orientation = if (landscape) "LANDSCAPE" else "PORTRAIT",
            guideEnabled = guideEnabled,
        )
    }
}
