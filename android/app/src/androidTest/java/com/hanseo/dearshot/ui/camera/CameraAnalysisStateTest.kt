package com.hanseo.dearshot.ui.camera

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hanseo.dearshot.analysis.CameraAnalysisSession
import javax.inject.Provider
import com.hanseo.dearshot.analysis.detection.*
import com.hanseo.dearshot.analysis.scene.*
import com.hanseo.dearshot.camera.*
import com.hanseo.dearshot.data.device.AppInfoProvider
import com.hanseo.dearshot.data.local.AiAnalysisPreferencesStore
import com.hanseo.dearshot.data.local.TokenStore
import com.hanseo.dearshot.data.local.photo.CaptureSessionStore
import com.hanseo.dearshot.data.local.photo.CapturedPhotoStore
import com.hanseo.dearshot.data.remote.auth.SessionApi
import com.hanseo.dearshot.data.remote.feedback.PhotoFeedbackApi
import com.hanseo.dearshot.data.remote.upload.UploadsApi
import com.hanseo.dearshot.data.repository.UploadRepository
import com.hanseo.dearshot.domain.feedback.FirstShotFeedback
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit

@RunWith(AndroidJUnit4::class)
class CameraAnalysisStateTest {
    private fun detection(objects: Boolean = true) = ObjectDetection(
        objects = if (objects) listOf(DetectedObject(0,"person",.9f,DetectionBox(10f,20f,100f,200f))) else emptyList(),
        imageWidth = 300, imageHeight = 400, processingTimeMs = 80.0,
    )
    private fun scene() = SceneClassification(listOf(SceneCandidate(99,"coffee_shop",.7f)),60.0)

    private fun createState(context: Context, scope: CoroutineScope): CameraScreenState {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://localhost/")
            .callFactory { error("UI state test must not make network requests") }
            .build()
        val feedback = FirstShotFeedback(
            UploadRepository(retrofit.create(UploadsApi::class.java)),
            retrofit.create(PhotoFeedbackApi::class.java),
            AppInfoProvider(context),
            AiAnalysisPreferencesStore(context, TokenStore(context), retrofit.create(SessionApi::class.java)),
        )
        return CameraScreenState(
            session = CameraSession(context, Provider {
                CameraAnalysisSession(
                    Provider { error("UI state test must not load scene model") },
                    Provider { error("UI state test must not load object model") },
                )
            }),
            lensState = mutableStateOf(CameraLens.BACK),
            photoStore = CapturedPhotoStore(context, CaptureSessionStore()),
            firstShotFeedback = feedback,
            scope = scope,
        )
    }

    private fun withState(block: (CameraScreenState) -> Unit) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            val context = instrumentation.targetContext
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
            val state = createState(context, scope)
            try { state.updateConnection(true,false,false); block(state) } finally { scope.cancel() }
        }
    }
    @Test fun sceneAndObjectsDoNotOverwriteEachOther() = withState { state ->
        state.updateObjectAnalysis(detection())
        state.updateSceneAnalysis(scene())
        assertEquals("person",state.analysisUiState.objectAnalysis!!.objects.single().label)
        assertEquals("coffee_shop",state.analysisUiState.sceneCandidates.single().label)
        state.updateObjectAnalysis(detection(false))
        assertTrue(state.analysisUiState.objectAnalysis!!.objects.isEmpty())
        assertEquals(1,state.analysisUiState.sceneCandidates.size)
    }
    @Test fun failureAndDisconnectClearOldBoxes() = withState { state ->
        state.updateObjectAnalysis(detection())
        state.updateObjectAnalysis(null)
        assertNull(state.analysisUiState.objectAnalysis)
        state.updateObjectAnalysis(detection())
        state.updateConnection(false,false,false)
        state.updateObjectAnalysis(detection())
        assertNull(state.analysisUiState.objectAnalysis)
        assertTrue(state.analysisUiState.sceneCandidates.isEmpty())
    }
    @Test fun objectsExpireWhenUpdatesStop() {
        val instrumentation=InstrumentationRegistry.getInstrumentation()
        val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
        lateinit var state:CameraScreenState
        try {
            instrumentation.runOnMainSync {
                val context=instrumentation.targetContext
                state = createState(context, scope)
                state.updateConnection(true,false,false)
                state.updateSceneAnalysis(scene())
                state.updateObjectAnalysis(detection())
            }
            Thread.sleep(1_800L)
            instrumentation.runOnMainSync {
                assertNull(state.analysisUiState.objectAnalysis)
                assertEquals(1,state.analysisUiState.sceneCandidates.size)
            }
        } finally { scope.cancel() }
    }
}
