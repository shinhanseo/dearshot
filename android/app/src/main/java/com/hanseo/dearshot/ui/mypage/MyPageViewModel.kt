package com.hanseo.dearshot.ui.mypage

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hanseo.dearshot.data.local.AiAnalysisPreference
import com.hanseo.dearshot.data.local.AiAnalysisPreferencesStore
import com.hanseo.dearshot.data.local.TokenStore
import com.hanseo.dearshot.data.remote.ApiFailure
import com.hanseo.dearshot.data.remote.ApiResult
import com.hanseo.dearshot.data.remote.apiCall
import com.hanseo.dearshot.data.remote.auth.SessionApi
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MyPageAccount { Unknown, Guest, Member }

enum class MyPageSaveState { Idle, Saving, Failed, DisableFailed }

@HiltViewModel
class MyPageViewModel @Inject constructor(
    private val preferencesStore: AiAnalysisPreferencesStore,
    tokenStore: TokenStore,
    sessionApi: SessionApi,
) : ViewModel() {
    val aiAnalysisPreference = preferencesStore.preference.stateIn<AiAnalysisPreference?>(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    private val _account = MutableStateFlow(MyPageAccount.Unknown)
    val account = _account.asStateFlow()

    private val _saveState = MutableStateFlow(MyPageSaveState.Idle)
    val saveState = _saveState.asStateFlow()

    init {
        viewModelScope.launch {
            val tokens = try {
                tokenStore.getTokens()
            } catch (_: IOException) {
                return@launch
            }
            _account.value = if (tokens == null) {
                MyPageAccount.Guest
            } else {
                when (val result = apiCall { sessionApi.getMe("Bearer ${tokens.accessToken}") }) {
                    is ApiResult.Success -> MyPageAccount.Member
                    is ApiResult.Failure -> {
                        val error = result.error
                        if (error is ApiFailure.Http && error.status == 403 &&
                            error.code == "AUTH_REQUIRED"
                        ) {
                            MyPageAccount.Guest
                        } else {
                            MyPageAccount.Unknown
                        }
                    }
                }
            }
        }
    }

    @MainThread
    fun setAiAnalysisEnabled(enabled: Boolean) {
        if (_saveState.value == MyPageSaveState.Saving || aiAnalysisPreference.value == null) return

        _saveState.value = MyPageSaveState.Saving
        viewModelScope.launch {
            try {
                preferencesStore.setEnabled(enabled)
                aiAnalysisPreference.first {
                    it == if (enabled) AiAnalysisPreference.Enabled else AiAnalysisPreference.Disabled
                }
                _saveState.value = MyPageSaveState.Idle
            } catch (_: IOException) {
                _saveState.value = if (enabled) MyPageSaveState.Failed else MyPageSaveState.DisableFailed
            }
        }
    }
}
