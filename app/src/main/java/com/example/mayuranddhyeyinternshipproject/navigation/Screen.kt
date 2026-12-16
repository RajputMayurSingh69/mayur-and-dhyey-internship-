package com.example.mayuranddhyeyinternshipproject.navigation

/**
 * App navigation destinations.
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SignUp : Screen("sign_up")
    object VerifyEmail : Screen("verify_email")
    object OnboardingQuiz : Screen("onboarding_quiz?retake={retake}") {
        fun createRoute(retake: Boolean = false) = "onboarding_quiz?retake=$retake"
    }
    object Home : Screen("home")
    object History : Screen("history")
    object MedicineList : Screen("medicine_list")
    object MedicineDetails : Screen("medicine_details/{medicineId}") {
        fun createRoute(medicineId: String) = "medicine_details/$medicineId"
    }
    object Wellness : Screen("wellness")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object Notification : Screen("notification")
    object Terms : Screen("terms")
    object PrivacyPolicy : Screen("privacy_policy")
    object DawaiJaankari : Screen("dawai_jaankari")
    object MedicineInfoDetail : Screen("medicine_info_detail/{medicineId}") {
        fun createRoute(medicineId: String) = "medicine_info_detail/$medicineId"
    }
    object AiAssistant : Screen("ai_assistant")
    object Feedback : Screen("feedback")
}
