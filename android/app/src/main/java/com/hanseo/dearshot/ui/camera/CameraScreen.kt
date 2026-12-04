package com.hanseo.dearshot.ui.camera

import android.os.SystemClock
import com.hanseo.dearshot.analysis.scene.AppScene
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hanseo.dearshot.R
import com.hanseo.dearshot.camera.CameraLens
import com.hanseo.dearshot.data.local.AiAnalysisPreference
import com.hanseo.dearshot.data.local.photo.CapturedPhotoGuide
import com.hanseo.dearshot.domain.feedback.FeedbackRecommendation
import com.hanseo.dearshot.ui.camera.component.AiAnalysisConsentDialog
import com.hanseo.dearshot.ui.camera.component.CameraCaptureFeedbackHint
import com.hanseo.dearshot.ui.camera.component.CameraCaptureControls
import com.hanseo.dearshot.ui.camera.component.CameraCaptureErrorDialog
import com.hanseo.dearshot.ui.camera.component.CameraExampleIntro
import com.hanseo.dearshot.ui.camera.component.CameraGuideEditControls
import com.hanseo.dearshot.ui.camera.component.CameraGuideEditor
import com.hanseo.dearshot.ui.camera.component.CameraGuideTransformState
import com.hanseo.dearshot.ui.camera.component.CameraPermissionContent
import com.hanseo.dearshot.ui.camera.component.CameraPreview
import com.hanseo.dearshot.ui.camera.component.CameraRecommendationBanner
import com.hanseo.dearshot.ui.camera.component.CameraScanOverlay
import com.hanseo.dearshot.ui.camera.component.CameraScanStage
import com.hanseo.dearshot.ui.camera.component.CameraTopBar
import com.hanseo.dearshot.ui.camera.component.CameraZoomControls
import com.hanseo.dearshot.ui.camera.permission.rememberCameraPermissionState
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberUpdatedState
import com.hanseo.dearshot.ui.camera.component.CameraScanDetections
import com.hanseo.dearshot.ui.camera.component.cameraScanMessage
import com.hanseo.dearshot.ui.camera.component.cameraExplorationMessage
import com.hanseo.dearshot.ui.camera.component.CameraRecommendationSelectionCard
import com.hanseo.dearshot.ui.camera.component.CameraGuideSettingsSheet
import com.hanseo.dearshot.data.remote.template.TemplateSummaryResponse
import com.hanseo.dearshot.ui.camera.component.CameraTemplatePreviewDialog
import com.hanseo.dearshot.ui.camera.component.CameraTemplateSelectionSheet
import com.hanseo.dearshot.ui.camera.component.CameraTemplateExampleDialog
import com.hanseo.dearshot.ui.camera.component.CameraTemplateSummaryHint

@Composable
fun CameraScreen(
    onOpenLogin: () -> Unit,
    onOpenPhotos: () -> Unit,
    onOpenMyPage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val permissionState = rememberCameraPermissionState()
    val cameraState = rememberCameraScreenState()
    val photoCount by cameraState.photoCount.collectAsStateWithLifecycle()
    val explorationState = resolveCameraExplorationState(
        isCameraReady = cameraState.isBound,
        scene = cameraState.recognizedScene,
        motionStatus = cameraState.motionStatus,
    )
    val recommendationViewModel: CameraRecommendationViewModel = hiltViewModel()
    val recommendationState by recommendationViewModel.uiState.collectAsStateWithLifecycle()
    val aiAnalysisPreference by recommendationViewModel.aiAnalysisPreference
        .collectAsStateWithLifecycle()
    val consentSaveState by recommendationViewModel.consentSaveState
        .collectAsStateWithLifecycle()
    val isAiAnalysisEnabled = aiAnalysisPreference == AiAnalysisPreference.Enabled

    LaunchedEffect(isAiAnalysisEnabled, cameraState.isBound) {
        if (isAiAnalysisEnabled && cameraState.isBound) {
            cameraState.session.resetRecommendation(onReset = {})
        }
    }

    val manualTemplateState by
        recommendationViewModel.manualTemplateState.collectAsStateWithLifecycle()

    val recommendedTemplate = manualTemplateState.template
        ?: (recommendationState as? CameraRecommendationUiState.Finished)?.template

    val guideTransforms = remember { mutableMapOf<Pair<String, Int>, CameraGuideTransformState>() }
    val guideTransform = remember(recommendedTemplate?.id, recommendedTemplate?.version) {
        recommendedTemplate?.let { template ->
            guideTransforms.getOrPut(template.id to template.version) { CameraGuideTransformState() }
        }
    }
    var isGuideEditRequested by remember(recommendedTemplate?.id, recommendedTemplate?.version) {
        mutableStateOf(false)
    }

    var showCurrentTemplateExample by remember(
        recommendedTemplate?.id,
        recommendedTemplate?.version,
    ) {
        mutableStateOf(false)
    }

    val templateSelectionViewModel: TemplateSelectionViewModel =
        hiltViewModel()

    val templateSelectionState by
    templateSelectionViewModel.uiState.collectAsStateWithLifecycle()

    val templateSceneState by
        templateSelectionViewModel.sceneState.collectAsStateWithLifecycle()

    var showTemplateSelection by remember {
        mutableStateOf(false)
    }

    var previewTemplate by remember {
        mutableStateOf<TemplateSummaryResponse?>(null)
    }

    var showGuideSettings by remember(
        recommendedTemplate?.id,
        recommendedTemplate?.version,
    ) {
        mutableStateOf(false)
    }

    fun openTemplateSelection(entryPoint: String) {
        if (showTemplateSelection) {
            return
        }

        showGuideSettings = false

        val detectedSceneKey = when (cameraState.recognizedScene) {
            AppScene.WATERFRONT -> "waterfront"
            AppScene.CAFE -> "cafe"
            AppScene.GREEN_SPACE -> "green-space"
            AppScene.URBAN_STREET -> "urban-street"
            AppScene.LIBRARY -> "library"
            AppScene.MUSEUM -> "museum"
            AppScene.GREENHOUSE -> "greenhouse"
            AppScene.UNKNOWN -> null
        }
        val initialSceneKey =
            (recommendationState as? CameraRecommendationUiState.Finished)
                ?.response?.result?.scene?.sceneKey
                ?.takeIf { it in (recommendedTemplate?.sceneKeys ?: emptyList()) }
                ?: recommendedTemplate?.sceneKeys?.firstOrNull()
                ?: detectedSceneKey
        templateSelectionViewModel.loadTemplates(scene = initialSceneKey)

        showTemplateSelection = true
        recommendationViewModel.onTemplatePickerOpened(entryPoint)
    }

    LaunchedEffect(manualTemplateState.applicationVersion) {
        if (manualTemplateState.template != null) {
            previewTemplate = null
            showTemplateSelection = false
            showGuideSettings = false
            cameraState.changeGuideVisibility(true)
        }
    }

    val finishedState =
        recommendationState as? CameraRecommendationUiState.Finished

    // 직접 선택한 구도를 사용 중이면 AI 추천 전환은 표시하지 않는다.
    val activeRecommendation = finishedState?.takeIf {
        manualTemplateState.template == null &&
                it.template != null &&
                it.recommendations.isNotEmpty()
    }

    val needsManualSelection =
        manualTemplateState.template == null &&
        finishedState?.response?.status == "NEEDS_USER_SELECTION" &&
                finishedState.response.result?.reasonCode ==
                "LOW_RECOMMENDATION_CONFIDENCE"

    var isResettingRecommendation by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(cameraState.isBound, recommendationState) {
        isResettingRecommendation = false
    }

    fun restartRecommendation() {
        // 초기화 중이거나 카메라가 연결되지 않았다면 실행하지 않는다.
        if (
            isResettingRecommendation ||
            !cameraState.isBound ||
            recommendationState == CameraRecommendationUiState.Loading
        ) {
            return
        }

        isResettingRecommendation = true

        val accepted = cameraState.session.resetRecommendation(
            onReset = {
                // 분석기의 추천 잠금이 풀린 뒤,
                // 기존 결과를 지우고 새 스냅샷을 받을 준비를 한다.
                recommendationViewModel.prepareForRetry()

                showGuideSettings = false
                isResettingRecommendation = false
            },
        )

        if (!accepted) {
            // 초기화 요청을 등록하지 못하면 기존 결과를 유지한다.
            isResettingRecommendation = false
        }
    }

    LaunchedEffect(
        recommendedTemplate?.id,
        recommendedTemplate?.version,
    ) {
        if (recommendedTemplate != null) {
            cameraState.changeGuideVisibility(true)
        }
    }

    // 카메라가 끊기거나 요청 상태가 바뀌면 재시도 버튼 잠금을 해제한다.
    LaunchedEffect(cameraState.isBound, recommendationState) {
        isResettingRecommendation = false
    }

    val initialScanStage = if (!isAiAnalysisEnabled || manualTemplateState.template != null) {
        null
    } else when (recommendationState) {
        CameraRecommendationUiState.Idle -> {
            if (cameraState.canCapture) CameraScanStage.STABILIZING else null
        }

        CameraRecommendationUiState.Loading -> CameraScanStage.RECOGNIZING

        is CameraRecommendationUiState.Finished -> {
            if (recommendedTemplate != null) CameraScanStage.COMPLETE else null
        }

        else -> null
    }

    var scanStage by remember { mutableStateOf<CameraScanStage?>(null) }
    var scanStartedAt by remember { mutableStateOf<Long?>(null) }


    var scanPresentation by remember {
        mutableStateOf<CameraScanPresentation?>(null)
    }

    val latestAnalysis by rememberUpdatedState(
        cameraState.analysisUiState,
    )

    LaunchedEffect(
        initialScanStage,
        finishedState?.response?.analysisId,
    ) {
        when (initialScanStage) {
            CameraScanStage.RECOGNIZING -> {
                // 요청이 시작되는 순간의 인식 결과를 저장한다.
                scanPresentation = CameraScanPresentation.from(
                    analysis = latestAnalysis,
                )

                scanStartedAt = SystemClock.elapsedRealtime()
                scanStage = CameraScanStage.RECOGNIZING

                delay(650)

                scanStage = CameraScanStage.RECOMMENDING
            }

            CameraScanStage.COMPLETE -> {
                scanStartedAt?.let { startedAt ->
                    val elapsed =
                        SystemClock.elapsedRealtime() - startedAt

                    delay(
                        (1_200L - elapsed).coerceAtLeast(0L),
                    )
                }

                scanStartedAt = null
                scanStage = CameraScanStage.COMPLETE

                delay(800)

                scanStage = null
                scanPresentation = null
            }

            else -> {
                scanStartedAt = null
                scanPresentation = null
                scanStage = initialScanStage
            }
        }
    }

    val isScanning = isAiAnalysisEnabled && manualTemplateState.template == null && (
        scanStage == CameraScanStage.RECOGNIZING ||
            scanStage == CameraScanStage.RECOMMENDING
        )
    val showTemplateGuide = cameraState.isGuideVisible && !isScanning
    val feedbackRequests by cameraState.firstShotFeedbackRequests.collectAsStateWithLifecycle()
    val activeFeedback = activeRecommendation?.takeIf { isAiAnalysisEnabled }?.let { recommendation ->
        recommendation.template?.let { template ->
            feedbackRequests[
                FeedbackRecommendation(recommendation.response.analysisId, template.id, template.version)
            ]?.state
        }
    }

    var presentedAnalysisId by rememberSaveable { mutableStateOf<String?>(null) }
    var presentedManualVersion by rememberSaveable { mutableStateOf(0L) }
    var thumbnailCenter by remember { mutableStateOf<Offset?>(null) }
    var screenOrigin by remember { mutableStateOf<Offset?>(null) }
    val introRecommendation = activeRecommendation?.takeIf {
        isAiAnalysisEnabled && permissionState.isGranted && !isScanning &&
            it.selectedIndex == 0 && !it.isSwitching &&
            it.response.analysisId != presentedAnalysisId
    }
    val manualIntroVersion = manualTemplateState.applicationVersion.takeIf {
        it > 0 && it != presentedManualVersion && permissionState.isGranted && !isScanning
    }
    val manualIntroTemplate = manualTemplateState.template?.takeIf { manualIntroVersion != null }
    val introTemplate = (manualIntroTemplate ?: introRecommendation?.template)?.takeIf {
        it.previewUrl.isNotBlank() && it.thumbnailUrl.isNotBlank()
    }
    val introAnalysisId = introRecommendation?.response?.analysisId
    var isDockingExample by remember(introAnalysisId, manualIntroVersion) { mutableStateOf(false) }

    LaunchedEffect(manualTemplateState.applicationVersion) {
        if (manualTemplateState.applicationVersion == 0L) presentedManualVersion = 0L
    }

    val canEditGuide = permissionState.isGranted && cameraState.canCapture &&
        !isScanning && introTemplate == null && recommendedTemplate?.guide?.isSupportedOverlay == true
    val isGuideEditing = canEditGuide && showTemplateGuide && isGuideEditRequested
    LaunchedEffect(canEditGuide, showTemplateGuide) {
        if (!canEditGuide || !showTemplateGuide) isGuideEditRequested = false
    }
    BackHandler(enabled = isGuideEditing) {
        isGuideEditRequested = false
    }

    LaunchedEffect(activeRecommendation?.response?.analysisId, activeRecommendation?.selectedIndex) {
        activeRecommendation?.takeIf { it.selectedIndex != 0 }?.let {
            presentedAnalysisId = it.response.analysisId
        }
    }

    Surface(
        modifier = modifier.fillMaxSize().onGloballyPositioned {
            screenOrigin = it.positionInRoot()
        },
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            CameraTopBar(
                templateName = recommendedTemplate?.title
                    ?.takeUnless { isScanning },
                thumbnailUrl = recommendedTemplate?.thumbnailUrl
                    ?.takeUnless { isScanning },
                showThumbnailImage = introTemplate == null,
                makeRoomForThumbnail = introTemplate == null || isDockingExample,
                onThumbnailCenterChanged = { thumbnailCenter = it },
                onExampleClick = {
                    val template = recommendedTemplate
                    if (template != null && !isScanning && !showCurrentTemplateExample) {
                        showCurrentTemplateExample = true
                        recommendationViewModel.onTemplateExampleOpened(
                            templateId = template.id,
                            isManual = manualTemplateState.template != null,
                        )
                    }
                },
                flashEnabled = cameraState.flashEnabled,
                flashAvailable =
                    permissionState.isGranted && cameraState.canChangeFlash,
                onFlashChange = cameraState::changeFlash,
                onCompositionClick = {
                    if (recommendedTemplate != null && !isScanning) {
                        showGuideSettings = true
                    } else {
                        openTemplateSelection(entryPoint = "camera_top_bar")
                    }
                },
                onMyPageClick = onOpenMyPage,
                recommendationCount = if (isScanning) {
                    0
                } else {
                    activeRecommendation?.recommendations?.size ?: 0
                },
                selectedIndex = activeRecommendation?.selectedIndex ?: 0,
                isSwitching =
                    activeRecommendation?.isSwitching == true ||
                            manualTemplateState.isApplying,
                onPreviousRecommendation =
                    recommendationViewModel::selectPreviousRecommendation,
                onNextRecommendation =
                    recommendationViewModel::selectNextRecommendation,
            )

            if (permissionState.isGranted) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    CameraPreview(
                        cameraSession = cameraState.session,
                        lens = cameraState.selectedLens,
                        onConnectionChanged = cameraState::updateConnection,
                        onZoomChanged = cameraState::updateZoom,
                        onMotionChanged = cameraState::updateMotion,
                        onSceneAnalyzed = cameraState::updateSceneAnalysis,
                        onObjectsAnalyzed = cameraState::updateObjectAnalysis,
                        onRecommendationSnapshot = recommendationViewModel::onSnapshotReady,
                        onPreviewTap = { tap, size ->
                            val hitGuide = canEditGuide && showTemplateGuide &&
                                guideTransform?.containsSubjectTap(recommendedTemplate.guide, tap, size) == true
                            if (hitGuide) isGuideEditRequested = true
                            hitGuide
                        },
                        focusEnabled = cameraState.canCapture && !isGuideEditing,
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (showTemplateGuide && recommendedTemplate != null && guideTransform != null) {
                        CameraGuideEditor(
                            guide = recommendedTemplate.guide,
                            state = guideTransform,
                            isEditing = isGuideEditing,
                            modifier = Modifier.matchParentSize(),
                        )
                    }

                    val stage = scanStage

                    if (isScanning) {
                        scanPresentation?.let { presentation ->
                            CameraScanDetections(
                                presentation = presentation,
                                mirror = cameraState.selectedLens == CameraLens.FRONT,
                                modifier = Modifier.matchParentSize(),
                            )
                        }
                    }

                    if (isGuideEditing && guideTransform != null) {
                        CameraGuideEditControls(
                            onReset = guideTransform::reset,
                            onDone = { isGuideEditRequested = false },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    } else if (stage != null) {
                        val messages = stringArrayResource(R.array.camera_scan_messages)

                        val fallbackMessage =
                            if (
                                stage == CameraScanStage.STABILIZING &&
                                cameraState.motionStatus ==
                                com.hanseo.dearshot.camera.motion.CameraMotionStatus.STABLE
                            ) {
                                stringResource(
                                    R.string.camera_scan_checking_place,
                                )
                            } else if (
                                stage == CameraScanStage.STABILIZING &&
                                cameraState.motionStatus ==
                                com.hanseo.dearshot.camera.motion.CameraMotionStatus.UNAVAILABLE
                            ) {
                                stringResource(
                                    R.string.camera_scan_sensor_unavailable,
                                )
                            } else {
                                messages[stage.ordinal]
                            }

                        val scanMessage =
                            if (stage == CameraScanStage.STABILIZING) {
                                cameraExplorationMessage(
                                    state = explorationState,
                                )
                            } else {
                                cameraScanMessage(
                                    stage = stage,
                                    presentation = scanPresentation,
                                    fallbackMessage = fallbackMessage,
                                )
                            }

                        CameraScanOverlay(
                            stage = stage,
                            message = scanMessage,
                            stepLabels = stringArrayResource(R.array.camera_scan_stages).toList(),
                            manualSelectionLabel = stringResource(
                                R.string.camera_scan_manual_selection,
                            ),
                            onManualSelection = {
                                openTemplateSelection(entryPoint = "scan_overlay")
                            },
                            modifier = Modifier.matchParentSize(),
                        )
                    } else {
                        if (needsManualSelection) {
                            CameraRecommendationSelectionCard(
                                onRetry = {
                                    restartRecommendation()
                                },
                                onSelectManually = {
                                    openTemplateSelection(entryPoint = "recommendation_banner")
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(
                                        horizontal = 16.dp,
                                        vertical = 12.dp,
                                    )
                                    .fillMaxWidth(),
                            )
                        } else {
                            cameraState.zoomInfo?.let { zoomInfo ->
                                CameraZoomControls(
                                    zoomInfo = zoomInfo,
                                    enabled = cameraState.canChangeZoom,
                                    onZoomSelected = cameraState::changeZoom,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp),
                                )
                            }

                            if (recommendedTemplate == null) {
                                CameraRecommendationBanner(
                                    state = recommendationState,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            } else if (showTemplateGuide && activeFeedback != null) {
                                CameraCaptureFeedbackHint(
                                    state = activeFeedback,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                            } else if (showTemplateGuide) {
                                CameraTemplateSummaryHint(
                                    templateId = recommendedTemplate.id,
                                    templateVersion = recommendedTemplate.version,
                                    summary = recommendedTemplate.summary,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                CameraPermissionContent(
                    wasDenied = permissionState.wasDenied,
                    onRequestPermission = permissionState.requestPermission,
                    onOpenSettings = permissionState.openSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            CameraCaptureControls(
                photoCount = photoCount,
                captureEnabled = permissionState.isGranted && cameraState.canCapture && !isGuideEditing,
                isCapturing = cameraState.isCapturing,
                switchCameraEnabled = permissionState.isGranted && cameraState.canSwitchCamera && !isGuideEditing,
                onOpenPhotos = onOpenPhotos,
                onCapture = {
                    val guide = recommendedTemplate?.let { template ->
                        CapturedPhotoGuide(
                            templateId = template.id,
                            templateVersion = template.version,
                            guideEnabled = showTemplateGuide && template.guide.isSupportedOverlay,
                            recommendationAnalysisId = activeRecommendation?.response?.analysisId
                                ?.takeIf { isAiAnalysisEnabled },
                        )
                    }
                    cameraState.capture(guide)
                },
                onSwitchCamera = cameraState::switchCamera,
            )
        }

        if (introTemplate != null) {
            val center = thumbnailCenter
            val origin = screenOrigin
            key(introAnalysisId, manualIntroVersion, introTemplate.id, introTemplate.version) {
                CameraExampleIntro(
                    previewUrl = introTemplate.previewUrl,
                    destination = if (center != null && origin != null) center - origin else null,
                    onDockingStarted = { isDockingExample = true },
                    onFinished = {
                        if (manualIntroVersion != null) presentedManualVersion = manualIntroVersion
                        else presentedAnalysisId = introAnalysisId
                    },
                )
            }
        }
    }

    if (aiAnalysisPreference == AiAnalysisPreference.NotDecided) {
        AiAnalysisConsentDialog(
            isSaving = consentSaveState == AiAnalysisConsentSaveState.Saving,
            saveFailed = consentSaveState == AiAnalysisConsentSaveState.Failed,
            onDecision = recommendationViewModel::saveAiAnalysisConsent,
        )
    }

    if (cameraState.captureFailed) {
        CameraCaptureErrorDialog(
            onDismiss = cameraState::dismissCaptureError,
        )
    }

    if (showGuideSettings && !isScanning) {
        recommendedTemplate?.let { template ->
            CameraGuideSettingsSheet(
                template = template,
                isGuideVisible = cameraState.isGuideVisible,
                onGuideVisibilityChange =
                    cameraState::changeGuideVisibility,
                onDismiss = {
                    showGuideSettings = false
                },
                onSelectTemplate = {
                    openTemplateSelection(entryPoint = "guide_settings")
                },
                onReanalyze = {
                    restartRecommendation()
                },
            )
        }
    }
    if (showTemplateSelection) {
        CameraTemplateSelectionSheet(
            uiState = templateSelectionState,
            sceneState = templateSceneState,
            onSceneSelected = templateSelectionViewModel::selectScene,
            onTemplateClick = {
                recommendationViewModel.clearTemplateApplyError()
                previewTemplate = it
            },
            onRetry = templateSelectionViewModel::retry,
            onLoadMore = templateSelectionViewModel::loadMore,
            onDismiss = {
                showTemplateSelection = false
                previewTemplate = null
            },
        )
    }

    if (showCurrentTemplateExample && !isScanning) {
        recommendedTemplate?.let { template ->
            CameraTemplateExampleDialog(
                title = template.title,
                previewUrl = template.previewUrl,
                onDismiss = { showCurrentTemplateExample = false },
            )
        }
    }

    previewTemplate?.let { template ->
        CameraTemplatePreviewDialog(
            template = template,
            isApplying = manualTemplateState.isApplying,
            hasError = manualTemplateState.error != null,
            onApply = {
                recommendationViewModel.applyTemplate(template.id, template.version)
            },
            onDismiss = {
                recommendationViewModel.clearTemplateApplyError()
                previewTemplate = null
            },
        )
    }

    if (
        manualTemplateState.template == null &&
        finishedState?.switchError != null
    ) {
        AlertDialog(
            onDismissRequest =
                recommendationViewModel::clearRecommendationSwitchError,
            title = {
                Text(
                    stringResource(
                        R.string.camera_recommendation_switch_error_title,
                    ),
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.camera_recommendation_switch_error_message,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick =
                        recommendationViewModel::clearRecommendationSwitchError,
                ) {
                    Text(
                        stringResource(
                            R.string.camera_recommendation_switch_error_confirm,
                        ),
                    )
                }
            },
        )
    }
}
