package com.hanseo.dearshot

import android.app.Application
import com.amplitude.android.Amplitude
import com.kakao.sdk.common.KakaoSdk
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DearShotApplication : Application() {

    var amplitude: Amplitude? = null
        private set

    override fun onCreate() {
        super.onCreate()

        val nativeAppKey = BuildConfig.KAKAO_NATIVE_APP_KEY

        require(nativeAppKey.isNotBlank()) {
            "KAKAO_NATIVE_APP_KEY is not configured"
        }

        KakaoSdk.init(
            context = this,
            appKey = nativeAppKey,
        )

        val amplitudeApiKey = BuildConfig.AMPLITUDE_API_KEY
        if (BuildConfig.DEBUG && amplitudeApiKey.isNotBlank()) {
            amplitude = Amplitude(amplitudeApiKey, this) {
                autocapture = emptySet()
                enableAutocaptureRemoteConfig = false
            }
        }
    }
}