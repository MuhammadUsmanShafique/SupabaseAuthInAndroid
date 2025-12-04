package com.android.supabaseauth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.android.supabaseauth.ui.AuthState
import com.android.supabaseauth.ui.AuthViewModel
import com.android.supabaseauth.ui.HomeScreen
import com.android.supabaseauth.ui.SignInScreen
import com.android.supabaseauth.ui.SignUpScreen
import com.android.supabaseauth.ui.theme.SupabaseAuthTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SupabaseAuthTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: AuthViewModel = viewModel()
                    val authState by viewModel.authState.collectAsState()

                    NavHost(navController = navController, startDestination = if(authState is AuthState.Authenticated) "home" else "signin") {
                        composable("signup") {
                            SignUpScreen(
                                onSignUp = { email, password, name, phone -> viewModel.signUp(email, password, name, phone) },
                                onNavigateToSignIn = { navController.navigate("signin") },
                                authState = authState
                            )
                        }
                        composable("signin") {
                            SignInScreen(
                                onSignIn = { email, password -> viewModel.signIn(email, password) },
                                onNavigateToSignUp = { navController.navigate("signup") },
                                authState = authState
                            )
                        }
                        composable("home") {
                            val authenticatedUser = authState as? AuthState.Authenticated
                            val email = authenticatedUser?.email ?: ""
                            val name = authenticatedUser?.name ?: ""
                            val phone = authenticatedUser?.phone ?: ""
                            HomeScreen(
                                email = email,
                                name = name,
                                phone = phone,
                                onSignOut = {
                                    viewModel.signOut()
                                    navController.navigate("signin") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    // Observe auth state for navigation
                    if (authState is AuthState.Authenticated) {
                        if (navController.currentBackStackEntry?.destination?.route != "home") {
                            navController.navigate("home") {
                                popUpTo("signin") { inclusive = true }
                                popUpTo("signup") { inclusive = true }
                            }
                        }
                    }
                }
            }
        }
    }
}