package com.hanseo.dearshot.data.remote.template

import kotlinx.serialization.Serializable

@Serializable
data class TemplateDetailResponse(
    val id: String,
    val version: Int,
    val title: String,
    val summary: String,
    val sceneKeys: List<String>,
    val thumbnailUrl: String,
    val previewUrl: String,
    val supportedAspectRatios: List<String>,
    val guide: TemplateGuideResponse
)

@Serializable
data class TemplateGuideResponse(
    val type: String,
    val assetUrl: String,
    val coordinateSpace: String,
    val referenceWidth: Int,
    val referenceHeight: Int,
    val targetSubjectBox: TemplateGuideSubjectBox? = null,
) {
    val isSupportedOverlay: Boolean
        get() = type == "SVG_OVERLAY" || type == "RASTER_OVERLAY"
}

@Serializable
data class TemplateGuideSubjectBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
)
