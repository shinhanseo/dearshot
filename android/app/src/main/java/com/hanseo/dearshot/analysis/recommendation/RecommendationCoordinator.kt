package com.hanseo.dearshot.analysis.recommendation

import com.hanseo.dearshot.analysis.scene.AppScene
import com.hanseo.dearshot.camera.motion.CameraMotionState
import com.hanseo.dearshot.camera.motion.CameraMotionStatus

data class RecommendationReady(
    val scene: AppScene,
    val decidedAtMs: Long,
)

/** FrameAnalyzer와 같은 단일 분석 스레드에서 사용한다. */
class RecommendationCoordinator(
    private val requiredSceneObservations: Int = 2,
    private val sceneResultTtlMs: Long = 1_500L,
    private val stabilityResultTtlMs: Long = 750L,
    private val unknownSceneStableMs: Long = 2_000L,
) {
    init {
        require(requiredSceneObservations >= 2)
        require(sceneResultTtlMs > 0)
        require(stabilityResultTtlMs > 0)
        require(unknownSceneStableMs > 0)
    }

    private var latestScene = AppScene.UNKNOWN
    private var latestSceneAtMs: Long? = null
    private var sceneObservationCount = 0
    private var triggered = false
    private var unknownObservations = 0
    private var lastUnknownAtMs: Long? = null
    private var stableSinceMs: Long? = null
    private var lastStableCheckAtMs: Long? = null

    fun updateScene(scene: AppScene, analyzedAtMs: Long) {
        if (scene == AppScene.UNKNOWN) {
            lastUnknownAtMs = analyzedAtMs
            unknownObservations += 1
            val previousTime = latestSceneAtMs
            if (unknownObservations > 1 || previousTime == null ||
                analyzedAtMs - previousTime !in 0L..2_600L
            ) clearSceneConsensus()
            return
        }
        lastUnknownAtMs = null
        val allowedGap = if (unknownObservations == 1) 2_600L else sceneResultTtlMs
        unknownObservations = 0
        val previousTime = latestSceneAtMs
        val isContinuous = previousTime != null &&
            analyzedAtMs > previousTime &&
            analyzedAtMs - previousTime <= allowedGap

        sceneObservationCount = when {
            scene == latestScene && isContinuous ->
                (sceneObservationCount + 1).coerceAtMost(requiredSceneObservations)
            else -> 1
        }
        latestScene = scene
        latestSceneAtMs = analyzedAtMs
    }

    fun invalidateScene() {
        clearSceneConsensus()
        lastUnknownAtMs = null
        clearStability()
    }

    private fun clearSceneConsensus() {
        latestScene = AppScene.UNKNOWN
        latestSceneAtMs = null
        sceneObservationCount = 0
        unknownObservations = 0
    }

    fun onScreenUnstable() {
        invalidateScene()
    }

    /** 센서 사용 불가·준비 중·움직임 상태에서는 추천을 보류한다. */
    fun evaluate(nowMs: Long, motion: CameraMotionState): RecommendationReady? {
        val measuredAt = motion.measuredAtNanos
        if (motion.status != CameraMotionStatus.STABLE || measuredAt == null || measuredAt < 0L) {
            clearStability()
            return null
        }
        return evaluate(
            nowMs = nowMs,
            isStable = true,
            stabilityAnalyzedAtMs = measuredAt / 1_000_000L,
        )
    }

    fun evaluate(
        nowMs: Long,
        isStable: Boolean,
        stabilityAnalyzedAtMs: Long,
    ): RecommendationReady? {
        if (triggered) return null
        if (!isStable || !isFresh(nowMs, stabilityAnalyzedAtMs, stabilityResultTtlMs)) {
            clearStability()
            return null
        }

        // 프레임 분석이 비어 있던 시간은 연속 안정 시간에 포함하지 않는다.
        val lastStableCheck = lastStableCheckAtMs
        if (lastStableCheck == null || !isFresh(nowMs, lastStableCheck, stabilityResultTtlMs)) {
            stableSinceMs = nowMs
        }
        lastStableCheckAtMs = nowMs

        val sceneTime = latestSceneAtMs
        val unknownTime = lastUnknownAtMs
        val stableSince = stableSinceMs ?: nowMs
        val scene = when {
            unknownObservations == 0 && latestScene != AppScene.UNKNOWN &&
                sceneObservationCount >= requiredSceneObservations && sceneTime != null &&
                isFresh(nowMs, sceneTime, sceneResultTtlMs) -> latestScene
            unknownTime != null && isFresh(nowMs, unknownTime, sceneResultTtlMs) &&
                nowMs - stableSince >= unknownSceneStableMs -> AppScene.UNKNOWN
            else -> return null
        }
        triggered = true
        return RecommendationReady(scene, nowMs)
    }

    fun reset() {
        triggered = false
        onScreenUnstable()
    }

    private fun clearStability() {
        stableSinceMs = null
        lastStableCheckAtMs = null
    }

    private fun isFresh(nowMs: Long, analyzedAtMs: Long, ttlMs: Long): Boolean =
        nowMs - analyzedAtMs in 0L..ttlMs
}
