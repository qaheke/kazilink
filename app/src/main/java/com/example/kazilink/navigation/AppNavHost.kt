package com.example.kazilink.navigation



import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kazilink.ui.theme.screens.login.LoginApp
import com.example.kazilink.ui.theme.screens.signup.RegisterScreen
import com.example.kazilink.ui.theme.screens.profile.ProfileScreen
import com.example.kazilink.ui.theme.screens.profile.EditProfileScreen
import com.example.kazilink.ui.theme.screens.home.HomeScreen
import com.example.kazilink.ui.theme.screens.forgotpassword.ForgotPasswordScreen
import com.example.kazilink.ui.theme.screens.postGig.PostJobScreen
import com.example.kazilink.ui.theme.screens.postGig.UpdateJobScreen
import com.example.kazilink.ui.theme.screens.splash.SplashScreen
import com.example.kazilink.ui.theme.screens.gigDetails.JobDetailScreen
import com.example.kazilink.ui.theme.screens.search.SearchScreen
import com.example.kazilink.ui.theme.screens.messages.MessagesScreen
import com.example.kazilink.ui.theme.screens.messages.ChatScreen
import com.example.kazilink.ui.theme.screens.notifications.NotificationsScreen
import com.example.kazilink.ui.theme.screens.applications.ViewApplicationsScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(ROUTE_LOGIN) {
            LoginApp(navController)
        }
        composable(ROUTE_SIGNUP) {
            RegisterScreen(navController)
        }
        composable(ROUTE_PROFILE) {
            ProfileScreen(navController)
        }
        composable("$ROUTE_PROFILE/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            ProfileScreen(navController, userId = userId)
        }
        composable(ROUTE_HOME) {
            HomeScreen(navController)
        }
        composable(
            route = "$ROUTE_SEARCH?category={category}&onlyMine={onlyMine}",
            arguments = listOf(
                navArgument("category") { 
                    defaultValue = ""
                    type = NavType.StringType 
                },
                navArgument("onlyMine") {
                    defaultValue = false
                    type = NavType.BoolType
                }
            )
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            val onlyMine = backStackEntry.arguments?.getBoolean("onlyMine") ?: false
            SearchScreen(navController, category, onlyMine)
        }
        composable(ROUTE_MESSAGES) {
            MessagesScreen(navController)
        }
        composable("$ROUTE_CHAT/{receiverId}") { backStackEntry ->
            val receiverId = backStackEntry.arguments?.getString("receiverId") ?: ""
            ChatScreen(navController, receiverId)
        }
        composable(ROUTE_NOTIFICATIONS) {
            NotificationsScreen(navController)
        }
        composable(ROUTE_FORGOT_PASSWORD) {
            ForgotPasswordScreen(navController)
        }
        composable(ROUTE_ADD_POST) {
            PostJobScreen(navController)
        }
        composable(ROUTE_EDIT_PROFILE) {
            EditProfileScreen(navController)
        }
        composable(ROUTE_SPLASH) {
            SplashScreen(navController)
        }
        composable("$ROUTE_JOB_DETAIL/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId")
            JobDetailScreen(navController, jobId)
        }
        composable("$ROUTE_VIEW_APPLICATIONS/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ViewApplicationsScreen(navController, jobId)
        }
        composable("$ROUTE_UPDATE_POST/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            UpdateJobScreen(navController, jobId)
        }
    }
}
