package com.recipeai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.recipeai.ui.*
import com.recipeai.ui.add_edit.AddEditRecipeScreen
import com.recipeai.ui.ai_chat.AiChatScreen
import com.recipeai.ui.auth.AuthScreen
import com.recipeai.ui.detail.RecipeDetailScreen
import com.recipeai.ui.home.HomeScreen
import com.recipeai.ui.profile.ProfileScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RecipeAITheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val startDestination = if (auth.currentUser != null) Screen.Home.route else Screen.Auth.route

                    NavHost(navController = navController, startDestination = startDestination) {

                        composable(Screen.Auth.route) {
                            AuthScreen(onAuthSuccess = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Auth.route) { inclusive = true }
                                }
                            })
                        }

                        composable(Screen.Home.route) {
                            HomeScreen(
                                onRecipeClick = { recipeId ->
                                    navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                                },
                                onAddRecipe = {
                                    navController.navigate(Screen.AddEditRecipe.createRoute())
                                },
                                onAiChatClick = { navController.navigate(Screen.AiChat.route) },
                                onProfileClick = { navController.navigate(Screen.Profile.route) }
                            )
                        }

                        composable(Screen.RecipeDetail.route) { backStackEntry ->
                            val recipeId = backStackEntry.arguments?.getString("recipeId") ?: return@composable
                            RecipeDetailScreen(
                                recipeId = recipeId,
                                onBack = { navController.popBackStack() },
                                onEdit = { navController.navigate(Screen.AddEditRecipe.createRoute(recipeId)) },
                                onAiChatClick = { navController.navigate(Screen.AiChat.route) }
                            )
                        }

                        composable(Screen.AddEditRecipe.route) { backStackEntry ->
                            val recipeId = backStackEntry.arguments?.getString("recipeId")
                            AddEditRecipeScreen(
                                recipeId = recipeId,
                                onBack = { navController.popBackStack() },
                                onSaved = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.AiChat.route) {
                            AiChatScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                onBack = { navController.popBackStack() },
                                onSignOut = {
                                    navController.navigate(Screen.Auth.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
