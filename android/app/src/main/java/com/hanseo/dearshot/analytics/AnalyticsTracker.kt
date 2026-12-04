package com.hanseo.dearshot.analytics

import android.content.Context
import com.hanseo.dearshot.DearShotApplication
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsTracker @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun track (
        eventName: String,
        properties: Map<String, Any?> = emptyMap()
    ) {
        val application = context as DearShotApplication
        application.amplitude?.track(eventName, properties)
    }
}