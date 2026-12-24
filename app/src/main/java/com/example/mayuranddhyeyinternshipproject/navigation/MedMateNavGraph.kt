package com.example.mayuranddhyeyinternshipproject.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mayuranddhyeyinternshipproject.ui.components.LocalNavAnimatedVisibilityScope
import com.example.mayuranddhyeyinternshipproject.ui.components.LocalSharedTransitionScope
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import com.example.mayuranddhyeyinternshipproject.ui.screens.ai.AiAssistantScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.auth.AuthTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.auth.AuthViewModel
import com.example.mayuranddhyeyinternshipproject.ui.screens.auth.LoginScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.feedback.FeedbackScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.history.HistoryViewModel
import com.example.mayuranddhyeyinternshipproject.ui.screens.history.MedicineHistoryScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.HomeScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.HomeViewModel
import com.example.mayuranddhyeyinternshipproject.ui.screens.medicine.MedicineDetailsScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.medicine.MedicineListScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.medicine.MedicineViewModel
import com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo.DawaiJaankariScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo.MedicineInfoDetailScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.notification.NotificationScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.onboarding.OnboardingQuizScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.onboarding.OnboardingQuizViewModel
import com.example.mayuranddhyeyinternshipproject.ui.screens.profile.ProfileScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.profile.ProfileViewModel
import com.example.mayuranddhyeyinternshipproject.ui.screens.settings.PrivacyPolicyScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.settings.SettingsScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.settings.TermsScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.splash.SplashScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.wellness.WellnessScreen
import com.example.mayuranddhyeyinternshipproject.ui.screens.wellness.WellnessViewModel
import kotlinx.coroutines.launch

@Composable
fun MedMateNavGraph(
    navController: NavHostController,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    isEyeComfortEnabled: Boolean = false,
    onToggleEyeComfort: (Boolean) -> Unit = {},
    isScreenPrivacy: Boolean = false,
    onToggleScreenPrivacy: (Boolean) -> Unit = {},
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onNavigateToTerms: () -> Unit = {},
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }
    val userRepository = remember { UserRepository() }
    val securityPreferences = remember { SecurityPreferences(context) }

    val isUserLoggedIn = authRepository.isUserLoggedIn()
    val isEmailVerified = authRepository.isEmailVerified()

    fun navigateAfterAuth(popRoute: String) {
        val uid = authRepository.getCurrentUserId()
        if (uid.isNullOrBlank()) {
            navController.navigate(Screen.Login.route) {
                popUpTo(popRoute) { inclusive = true }
            }
            return
        }
        coroutineScope.launch {
            val serverResult = userRepository.fetchUserProfileFromServer(uid)
            val missingServerProfile = serverResult.isSuccess && serverResult.getOrNull() == null
            if (missingServerProfile) {
                authRepository.signOut(context)
                navController.navigate(Screen.Login.route) {
                    popUpTo(popRoute) { inclusive = true }
                }
                return@launch
            }
            val done = serverResult.fold(
                onSuccess = { profile ->
                    val dbDone = profile?.onboardingCompleted == true
                    securityPreferences.setOnboardingCompleted(uid, dbDone)
                    dbDone
                },
                onFailure = {
                    securityPreferences.isOnboardingCompleted(uid)
                }
            )
            if (done) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(popRoute) { inclusive = true }
                }
            } else {
                navController.navigate(Screen.OnboardingQuiz.createRoute(retake = false)) {
                    popUpTo(popRoute) { inclusive = true }
                }
            }
        }
    }

    val mainTabRoutes = remember {
        setOf(
            Screen.Home.route,
            Screen.History.route,
            Screen.MedicineList.route,
            Screen.Wellness.route,
            Screen.DawaiJaankari.route,
            Screen.Profile.route
        )
    }

    fun navigateToMainTab(route: String) {
        if (navController.currentDestination?.route == route) return
        navController.navigate(route) {
            popUpTo(Screen.Home.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val reducedMotion = LocalReducedMotion.current
    val pushDuration = if (reducedMotion) MedMateMotion.REDUCED_FEEDBACK_MS else MedMateMotion.NAV_PUSH_MS
    val fadeDuration = if (reducedMotion) 120 else MedMateMotion.NAV_TAB_CROSSFADE_MS

    @OptIn(ExperimentalSharedTransitionApi::class)
    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this@SharedTransitionLayout) {
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route,
                enterTransition = {
                    val fromRoute = initialState.destination.route
                    val toRoute = targetState.destination.route
                    when {
                        fromRoute == Screen.Splash.route || (fromRoute in mainTabRoutes && toRoute in mainTabRoutes) ->
                            fadeIn(animationSpec = tween(fadeDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        fromRoute == Screen.DawaiJaankari.route && toRoute == Screen.MedicineInfoDetail.route ->
                            fadeIn(animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        else ->
                            slideInHorizontally(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                initialOffsetX = { it / 14 }
                            ) + fadeIn(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel)
                            ) + scaleIn(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                initialScale = 0.988f
                            )
                    }
                },
                exitTransition = {
                    val fromRoute = initialState.destination.route
                    val toRoute = targetState.destination.route
                    when {
                        fromRoute == Screen.Splash.route || (fromRoute in mainTabRoutes && toRoute in mainTabRoutes) ->
                            fadeOut(animationSpec = tween(fadeDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        fromRoute == Screen.DawaiJaankari.route && toRoute == Screen.MedicineInfoDetail.route ->
                            fadeOut(animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        else ->
                            slideOutHorizontally(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                targetOffsetX = { -it / 16 }
                            ) + fadeOut(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel)
                            ) + scaleOut(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                targetScale = 0.988f
                            )
                    }
                },
                popEnterTransition = {
                    val fromRoute = initialState.destination.route
                    val toRoute = targetState.destination.route
                    when {
                        fromRoute in mainTabRoutes && toRoute in mainTabRoutes ->
                            fadeIn(animationSpec = tween(fadeDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        fromRoute == Screen.MedicineInfoDetail.route && toRoute == Screen.DawaiJaankari.route ->
                            fadeIn(animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        else ->
                            slideInHorizontally(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                initialOffsetX = { -it / 16 }
                            ) + fadeIn(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel)
                            ) + scaleIn(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                initialScale = 0.988f
                            )
                    }
                },
                popExitTransition = {
                    val fromRoute = initialState.destination.route
                    val toRoute = targetState.destination.route
                    when {
                        fromRoute in mainTabRoutes && toRoute in mainTabRoutes ->
                            fadeOut(animationSpec = tween(fadeDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        fromRoute == Screen.MedicineInfoDetail.route && toRoute == Screen.DawaiJaankari.route ->
                            fadeOut(animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel))
                        else ->
                            slideOutHorizontally(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                targetOffsetX = { it / 14 }
                            ) + fadeOut(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel)
                            ) + scaleOut(
                                animationSpec = tween(pushDuration, easing = MedMateMotionSpecs.SmoothDecel),
                                targetScale = 0.988f
                            )
                    }
                }
            ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                isUserLoggedIn = isUserLoggedIn,
                isEmailVerified = isEmailVerified,
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboardingQuiz = {
                    navController.navigate(Screen.OnboardingQuiz.createRoute(retake = false)) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToVerifyEmail = {
                    navController.navigate(Screen.VerifyEmail.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Login Screen
        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = viewModel()
            LoginScreen(
                authViewModel = authViewModel,
                initialTab = AuthTab.SIGN_IN,
                onNavigateToVerifyEmail = {
                    navController.navigate(Screen.VerifyEmail.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navigateAfterAuth(Screen.Login.route)
                }
            )
        }

        // Sign Up Screen
        composable(Screen.SignUp.route) {
            val authViewModel: AuthViewModel = viewModel()
            LoginScreen(
                authViewModel = authViewModel,
                initialTab = AuthTab.CREATE_ACCOUNT,
                onNavigateToVerifyEmail = {
                    navController.navigate(Screen.VerifyEmail.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navigateAfterAuth(Screen.SignUp.route)
                }
            )
        }

        // Verify Email Screen
        composable(Screen.VerifyEmail.route) {
            val authViewModel: AuthViewModel = viewModel()
            com.example.mayuranddhyeyinternshipproject.ui.screens.auth.VerifyEmailScreen(
                authViewModel = authViewModel,
                onVerified = {
                    navigateAfterAuth(Screen.VerifyEmail.route)
                },
                onSignOut = {
                    authRepository.signOut(context)
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 10-Question Personalized Health Q&A
        composable(
            route = Screen.OnboardingQuiz.route,
            arguments = listOf(navArgument("retake") {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { backStackEntry ->
            val isRetake = backStackEntry.arguments?.getBoolean("retake") ?: false
            val onboardingViewModel: OnboardingQuizViewModel = viewModel()
            OnboardingQuizScreen(
                viewModel = onboardingViewModel,
                isRetake = isRetake,
                onCompleted = {
                    if (isRetake) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.OnboardingQuiz.route) { inclusive = true }
                        }
                    }
                },
                onNavigateBack = if (isRetake) { { navController.popBackStack() } } else null
            )
        }

        // Home Screen
        composable(Screen.Home.route) {
            val homeViewModel: HomeViewModel = viewModel()
            HomeScreen(
                homeViewModel = homeViewModel,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                onNavigateToMedicineList = { navigateToMainTab(Screen.MedicineList.route) },
                onNavigateToWellness = { navigateToMainTab(Screen.Wellness.route) },
                onNavigateToProfile = { navigateToMainTab(Screen.Profile.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notification.route) },
                onNavigateToDawaiJaankari = { navigateToMainTab(Screen.DawaiJaankari.route) },
                onNavigateToAiAssistant = { navController.navigate(Screen.AiAssistant.route) },
                onNavigateToFeedback = { navController.navigate(Screen.Feedback.route) },
                onAddMedicine = {
                    navController.navigate(Screen.MedicineDetails.createRoute("new"))
                },
                onExitApp = onExitApp
            )
        }

        // History Screen
        composable(Screen.History.route) {
            val historyViewModel: HistoryViewModel = viewModel()
            MedicineHistoryScreen(
                historyViewModel = historyViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navigateToMainTab(Screen.Home.route) },
                onNavigateToMedicines = { navigateToMainTab(Screen.MedicineList.route) },
                onNavigateToWellness = { navigateToMainTab(Screen.Wellness.route) },
                onNavigateToMediInfo = { navigateToMainTab(Screen.DawaiJaankari.route) },
                onNavigateToProfile = { navigateToMainTab(Screen.Profile.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notification.route) }
            )
        }

        // Medicine List Screen
        composable(Screen.MedicineList.route) {
            val medicineViewModel: MedicineViewModel = viewModel()
            MedicineListScreen(
                medicineViewModel = medicineViewModel,
                onNavigateBack = { navController.popBackStack() },
                onAddMedicine = {
                    navController.navigate(Screen.MedicineDetails.createRoute("new"))
                },
                onEditMedicine = { medId ->
                    navController.navigate(Screen.MedicineDetails.createRoute(medId))
                },
                onNavigateToHome = { navigateToMainTab(Screen.Home.route) },
                onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                onNavigateToWellness = { navigateToMainTab(Screen.Wellness.route) },
                onNavigateToMediInfo = { navigateToMainTab(Screen.DawaiJaankari.route) },
                onNavigateToProfile = { navigateToMainTab(Screen.Profile.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notification.route) }
            )
        }

        // Medicine Details / Add Screen
        composable(
            route = Screen.MedicineDetails.route,
            arguments = listOf(navArgument("medicineId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medicineId = backStackEntry.arguments?.getString("medicineId") ?: "new"
            val medicineViewModel: MedicineViewModel = viewModel()
            MedicineDetailsScreen(
                medicineId = medicineId,
                medicineViewModel = medicineViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Wellness & Care Plan Screen
        composable(Screen.Wellness.route) {
            val wellnessViewModel: WellnessViewModel = viewModel()
            WellnessScreen(
                wellnessViewModel = wellnessViewModel,
                onRetakeQuestionnaire = {
                    navController.navigate(Screen.OnboardingQuiz.createRoute(retake = true))
                },
                onNavigateToHome = { navigateToMainTab(Screen.Home.route) },
                onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                onNavigateToMedicines = { navigateToMainTab(Screen.MedicineList.route) },
                onNavigateToMediInfo = { navigateToMainTab(Screen.DawaiJaankari.route) },
                onNavigateToProfile = { navigateToMainTab(Screen.Profile.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notification.route) }
            )
        }

        // Profile Screen
        composable(Screen.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel()
            ProfileScreen(
                profileViewModel = profileViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onRetakeQuestionnaire = {
                    navController.navigate(Screen.OnboardingQuiz.createRoute(retake = true))
                },
                onNavigateToHome = { navigateToMainTab(Screen.Home.route) },
                onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                onNavigateToMedicines = { navigateToMainTab(Screen.MedicineList.route) },
                onNavigateToWellness = { navigateToMainTab(Screen.Wellness.route) },
                onNavigateToMediInfo = { navigateToMainTab(Screen.DawaiJaankari.route) }
            )
        }

        // Settings Screen
        composable(Screen.Settings.route) {
            SettingsScreen(
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                isEyeComfortEnabled = isEyeComfortEnabled,
                onToggleEyeComfort = onToggleEyeComfort,
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                onNavigateToTerms = { navController.navigate(Screen.Terms.route) },
                onNavigateToPrivacy = { navController.navigate(Screen.PrivacyPolicy.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notification.route) },
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    authRepository.signOut(context)
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Notification Screen
        composable(Screen.Notification.route) {
            NotificationScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Terms Screen
        composable(Screen.Terms.route) {
            TermsScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Privacy Policy Screen
        composable(Screen.PrivacyPolicy.route) {
            PrivacyPolicyScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Medi info Screen (Bottom Navigation Tab)
        composable(Screen.DawaiJaankari.route) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                DawaiJaankariScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onMedicineClick = { medId ->
                        navController.navigate(Screen.MedicineInfoDetail.createRoute(medId))
                    },
                    onNavigateToHome = { navigateToMainTab(Screen.Home.route) },
                    onNavigateToHistory = { navigateToMainTab(Screen.History.route) },
                    onNavigateToMedicines = { navigateToMainTab(Screen.MedicineList.route) },
                    onNavigateToWellness = { navigateToMainTab(Screen.Wellness.route) },
                    onNavigateToProfile = { navigateToMainTab(Screen.Profile.route) }
                )
            }
        }

        // Medi info: Medicine Info Detail Screen
        composable(
            route = Screen.MedicineInfoDetail.route,
            arguments = listOf(navArgument("medicineId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medId = backStackEntry.arguments?.getString("medicineId") ?: ""
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                MedicineInfoDetailScreen(
                    medicineId = medId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        // MedMate AI Health Assistant & Prescription Scanner
        composable(Screen.AiAssistant.route) {
            AiAssistantScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddMedicineWithPrefill = {
                    navController.navigate(Screen.MedicineDetails.createRoute("new"))
                }
            )
        }

        // Feedback Screen
        composable(Screen.Feedback.route) {
            FeedbackScreen(
                onNavigateBack = { navController.popBackStack() },
                onFeedbackSubmitted = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                }
            )
        }
            }
        }
    }
}
