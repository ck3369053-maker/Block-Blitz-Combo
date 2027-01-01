package com.ck3369053.blockblitzcombo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ck3369053.blockblitzcombo.ui.screens.GameScreen
import com.ck3369053.blockblitzcombo.ui.screens.MainMenuScreen
import com.ck3369053.blockblitzcombo.ui.screens.PrivacyPolicyScreen
import com.ck3369053.blockblitzcombo.ui.screens.SettingsScreen
import com.ck3369053.blockblitzcombo.ui.screens.SplashScreen
import com.ck3369053.blockblitzcombo.ui.screens.ThemesScreen
import com.ck3369053.blockblitzcombo.ui.theme.BlockBlitzTheme
import com.ck3369053.blockblitzcombo.viewmodel.GameViewModel
import com.ck3369053.blockblitzcombo.viewmodel.MainViewModel

object Routes {
    const val SPLASH = "splash"
    const val MENU = "menu"
    const val GAME = "game"
    const val THEMES = "themes"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
}

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appContainer = AppContainer(applicationContext)
        appContainer.adManager.initialize()

        setContent {
            BlockBlitzApp(appContainer = appContainer)
        }
    }
}

@Composable
private fun BlockBlitzApp(appContainer: AppContainer) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(
            preferencesRepository = appContainer.preferencesRepository,
            feedbackManager = appContainer.feedbackManager
        )
    )

    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()

    BlockBlitzTheme(activeTheme = preferences.activeTheme) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            enterTransition = {
                fadeIn(animationSpec = tween(260)) + slideInHorizontally(
                    animationSpec = tween(260),
                    initialOffsetX = { it / 8 }
                )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(220)) + slideOutHorizontally(
                    animationSpec = tween(220),
                    targetOffsetX = { -it / 10 }
                )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(240)) + slideInHorizontally(
                    animationSpec = tween(240),
                    initialOffsetX = { -it / 10 }
                )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(220)) + slideOutHorizontally(
                    animationSpec = tween(220),
                    targetOffsetX = { it / 8 }
                )
            }
        ) {
            composable(
                route = Routes.SPLASH,
                exitTransition = { fadeOut(animationSpec = tween(320)) }
            ) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.MENU) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.MENU) {
                MainMenuScreen(
                    preferences = preferences,
                    dailyMission = mainViewModel.todayMission,
                    adManager = appContainer.adManager,
                    onPlay = { navController.navigate(Routes.GAME) },
                    onOpenThemes = { navController.navigate(Routes.THEMES) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onClaimDailyMission = mainViewModel::claimDailyMission,
                    onGrantBonusPowerUp = mainViewModel::grantPowerUp,
                    onShowMessage = { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            }

            composable(Routes.GAME) {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.Factory(
                        preferencesRepository = appContainer.preferencesRepository,
                        feedbackManager = appContainer.feedbackManager
                    )
                )

                GameScreen(
                    viewModel = gameViewModel,
                    adManager = appContainer.adManager,
                    onNavigateThemes = { navController.navigate(Routes.THEMES) },
                    onNavigateMainMenu = {
                        navController.navigate(Routes.MENU) {
                            popUpTo(Routes.MENU) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.THEMES) {
                ThemesScreen(
                    activeTheme = preferences.activeTheme,
                    unlockedThemes = preferences.unlockedThemes,
                    highScore = preferences.highScore,
                    bannerAdUnitId = appContainer.adManager.bannerAdUnitId,
                    onSelectTheme = mainViewModel::selectTheme,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    preferences = preferences,
                    isAdTestMode = appContainer.adManager.isTestMode,
                    onToggleSound = mainViewModel::setSoundEnabled,
                    onToggleVibration = mainViewModel::setVibrationEnabled,
                    onSavePrivacyUrl = mainViewModel::setPrivacyPolicyUrl,
                    onOpenThemes = { navController.navigate(Routes.THEMES) },
                    onOpenPrivacyPolicy = { navController.navigate(Routes.PRIVACY) },
                    onResetProgress = mainViewModel::resetAllProgress,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PRIVACY) {
                PrivacyPolicyScreen(
                    privacyPolicyUrl = preferences.privacyPolicyUrl,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
