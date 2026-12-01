package com.hanseo.dearshot.ui.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.hanseo.dearshot.data.device.auth.GoogleLoginClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.annotation.StringRes
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hanseo.dearshot.R
import com.hanseo.dearshot.ui.start.SocialLoginProvider
import com.hanseo.dearshot.ui.start.StartScreen
import com.hanseo.dearshot.ui.start.StartViewModel
import kotlinx.serialization.Serializable
import com.hanseo.dearshot.ui.login.LoginViewModel
import com.hanseo.dearshot.ui.login.LoginScreen
import androidx.activity.compose.LocalActivity
import com.hanseo.dearshot.data.device.auth.KakaoLoginClient
import com.hanseo.dearshot.ui.camera.CameraScreen
import com.hanseo.dearshot.ui.mypage.MyPageScreen
import com.hanseo.dearshot.ui.mypage.MyPageAccountAction
import com.hanseo.dearshot.ui.mypage.MyPageAccountActionState
import com.hanseo.dearshot.ui.mypage.MyPageViewModel
import com.hanseo.dearshot.data.local.photo.CapturedPhoto
import com.hanseo.dearshot.ui.photos.PhotoListScreen
import com.hanseo.dearshot.ui.photos.PhotoListViewModel
import com.hanseo.dearshot.ui.photos.PhotoPreviewDialog
import com.hanseo.dearshot.ui.photos.PhotoGalleryViewModel
import com.hanseo.dearshot.ui.photos.PhotoListUiState

@Serializable
private data object StartRoute : NavKey

@Serializable
private data object CameraRoute : NavKey

@Serializable
private data object MyPageRoute : NavKey

@Serializable
private data object PhotoListRoute : NavKey

@Serializable
private data object TemplatesRoute : NavKey

@Serializable
private data class LoginRoute(
    val provider: SocialLoginProvider,
) : NavKey

private const val USER_GUIDE_URL = "https://shinhanseo.github.io/dearshot/"

private fun Context.openWebPage(uri: Uri, @StringRes errorMessage: Int) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun AppNavigation(
    kakaoLoginClient: KakaoLoginClient,
    googleLoginClient: GoogleLoginClient,
) {
    val backStack = rememberNavBackStack(StartRoute)
    val context = LocalContext.current
    val activity = LocalActivity.current
    val configuration = LocalConfiguration.current

    val loginProvider = if (
        configuration.locales[0].language == "ko"
    ) {
        SocialLoginProvider.KAKAO
    } else {
        SocialLoginProvider.GOOGLE
    }

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryProvider = entryProvider {
            entry<StartRoute> {
                val viewModel: StartViewModel = hiltViewModel()
                val uiState by viewModel.uiState
                    .collectAsStateWithLifecycle()

                StartScreen(
                    uiState = uiState,
                    onRetry = viewModel::retry,
                    onUpdate = {
                        val storeUri =
                            "https://play.google.com/store/apps/details?id=${context.packageName}"
                                .toUri()

                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, storeUri)
                            )
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(
                                context,
                                R.string.start_update_open_failed,
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                    onReady = {
                        backStack.clear()
                        backStack.add(CameraRoute)
                    },
                    onLoginRequired = { provider ->
                        backStack.clear()
                        backStack.add(
                            LoginRoute(provider = provider)
                        )
                    },
                )
            }

            entry<CameraRoute> {
                CameraScreen(
                    onOpenMyPage = {
                        if (backStack.lastOrNull() == CameraRoute) {
                            backStack.add(MyPageRoute)
                        }
                    },
                    onOpenPhotos = {
                        if (backStack.lastOrNull() == CameraRoute) {
                            backStack.add(PhotoListRoute)
                        }
                    },
                    onOpenLogin = {
                        backStack.add(
                            LoginRoute(provider = loginProvider)
                        )
                    },
                    modifier = Modifier
                )
            }

            entry<MyPageRoute> {
                val viewModel: MyPageViewModel = hiltViewModel()
                val account by viewModel.account.collectAsStateWithLifecycle()
                val preference by viewModel.aiAnalysisPreference.collectAsStateWithLifecycle()
                val saveState by viewModel.saveState.collectAsStateWithLifecycle()
                val accountActionState by viewModel.accountActionState.collectAsStateWithLifecycle()
                val privacyPolicyUrl = stringResource(R.string.mypage_privacy_policy_url)
                val guideLanguage = if (configuration.locales[0].language == "ko") "ko" else "en"

                LaunchedEffect(accountActionState) {
                    val finished = accountActionState as? MyPageAccountActionState.Finished
                        ?: return@LaunchedEffect
                    if (backStack.lastOrNull() != MyPageRoute) return@LaunchedEffect
                    if (finished.action == MyPageAccountAction.Delete) {
                        Toast.makeText(context, R.string.mypage_delete_account_requested, Toast.LENGTH_LONG).show()
                    }
                    backStack.clear()
                    backStack.add(LoginRoute(provider = loginProvider))
                }

                MyPageScreen(
                    account = account,
                    aiAnalysisPreference = preference,
                    saveState = saveState,
                    accountActionState = accountActionState,
                    onAiAnalysisChange = viewModel::setAiAnalysisEnabled,
                    onAccountAction = viewModel::runAccountAction,
                    onDismissAccountActionError = viewModel::dismissAccountActionError,
                    onOpenPhotos = {
                        if (backStack.lastOrNull() == MyPageRoute) {
                            backStack.add(PhotoListRoute)
                        }
                    },
                    onOpenLogin = {
                        if (backStack.lastOrNull() == MyPageRoute) {
                            backStack.add(LoginRoute(provider = loginProvider))
                        }
                    },
                    onOpenUserGuide = {
                        val guideUri = USER_GUIDE_URL.toUri().buildUpon()
                            .appendQueryParameter("lang", guideLanguage)
                            .build()
                        context.openWebPage(guideUri, R.string.mypage_user_guide_open_failed)
                    },
                    onOpenPrivacyPolicy = {
                        context.openWebPage(
                            privacyPolicyUrl.toUri(),
                            R.string.mypage_privacy_policy_open_failed,
                        )
                    },
                    onBack = {
                        if (backStack.lastOrNull() == MyPageRoute) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }

            entry<PhotoListRoute> {
                val viewModel: PhotoListViewModel = hiltViewModel()
                val galleryViewModel: PhotoGalleryViewModel = hiltViewModel()
                val saveStates by galleryViewModel.saveStates.collectAsStateWithLifecycle()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                // 열었던 순서가 조회 갱신으로 바뀌지 않도록 목록을 고정한다.
                var previewPhotos by remember { mutableStateOf<List<CapturedPhoto>>(emptyList()) }
                var previewPhotoId by remember { mutableStateOf<String?>(null) }

                PhotoListScreen(
                    uiState = uiState,
                    onBack = {
                        if (backStack.lastOrNull() == PhotoListRoute) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onPhotoClick = {
                        previewPhotos = (uiState as? PhotoListUiState.Success)?.photos.orEmpty()
                        previewPhotoId = it.id
                    },
                    onRetry = viewModel::refresh,
                )

                previewPhotoId?.let { photoId ->
                    PhotoPreviewDialog(
                        photos = previewPhotos,
                        initialPhotoId = photoId,
                        saveStates = saveStates,
                        onPhotoOpened = galleryViewModel::onPhotoOpened,
                        onSave = galleryViewModel::savePhoto,
                        onDismiss = {
                            previewPhotoId = null
                            previewPhotos = emptyList()
                        },
                    )
                }
            }

            entry<TemplatesRoute> {
                PlaceholderScreen(
                    title = stringResource(R.string.screen_templates),
                ) {
                    Button(
                        onClick = {
                            if (backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        },
                    ) {
                        Text(stringResource(R.string.go_back))
                    }
                }
            }

            entry<LoginRoute> { route ->
                val loginScope = rememberCoroutineScope()
                val viewModel: LoginViewModel = hiltViewModel()

                val uiState by viewModel.uiState
                    .collectAsStateWithLifecycle()

                val openedFromCamera =
                    backStack.contains(CameraRoute)

                LoginScreen(
                    provider = route.provider,
                    uiState = uiState,
                    onGuestLogin = viewModel::loginGuest,
                    onSocialLogin = {
                        if (
                            route.provider == SocialLoginProvider.KAKAO &&
                            activity != null &&
                            viewModel.beginKakaoLogin()
                        ) {
                            kakaoLoginClient.login(
                                activity = activity,
                            ) { result ->
                                viewModel.onKakaoLoginResult(
                                    result = result,
                                    linkGuestSession = openedFromCamera,
                                )
                            }
                        } else if (
                            route.provider == SocialLoginProvider.GOOGLE &&
                            activity != null && viewModel.beginGoogleLogin()
                        ) {
                            loginScope.launch {
                                try {
                                    viewModel.onGoogleLoginResult(
                                        googleLoginClient.login(activity),
                                        linkGuestSession = openedFromCamera,
                                    )
                                } finally {
                                    // Leaving the screen cancels the picker without leaving Loading stuck.
                                    viewModel.cancelGoogleLogin()
                                }
                            }
                        }
                    },
                    onLoggedIn = {
                        backStack.clear()
                        backStack.add(CameraRoute)
                    },
                    showGuestLogin = !openedFromCamera,
                    socialLoginEnabled = activity != null,
                )
            }
        },
    )
}

@Composable
private fun PlaceholderScreen(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(
            space = 12.dp,
            alignment = Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title)
        content()
    }
}
