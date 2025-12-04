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
import com.android.supabaseauth.ui.EditProfileScreen
import com.android.supabaseauth.ui.HomeScreen
import com.android.supabaseauth.ui.NewPasswordScreen
import com.android.supabaseauth.ui.ResetPasswordScreen
import com.android.supabaseauth.ui.SignInScreen
import com.android.supabaseauth.ui.SignUpScreen
import com.android.supabaseauth.ui.theme.SupabaseAuthTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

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

                    // Store recovery token from deep link
// ✅ Store all recovery values
                    var recoveryAccessToken by remember { mutableStateOf<String?>(null) }
                    var recoveryRefreshToken by remember { mutableStateOf<String?>(null) }
                    var recoveryTokenType by remember { mutableStateOf<String?>(null) }
                    var recoveryExpiresIn by remember { mutableStateOf<Long?>(null) }

// ✅ Handle deep link
                    LaunchedEffect(intent) {
                        intent?.data?.let { uri ->
                            if (uri.scheme == "myapp" && uri.host == "reset-password") {

                                println("Uri = $uri")

                                val params = uri.fragment
                                    ?.split("&")
                                    ?.associate {
                                        val (key, value) = it.split("=")
                                        key to value
                                    }

                                val accessToken = params?.get("access_token")
                                val refreshToken = params?.get("refresh_token")
                                val tokenType = params?.get("token_type")
                                val expiresIn = params?.get("expires_in")?.toLongOrNull()

                                if (
                                    accessToken != null &&
                                    refreshToken != null &&
                                    tokenType != null &&
                                    expiresIn != null
                                ) {
                                    recoveryAccessToken = accessToken
                                    recoveryRefreshToken = refreshToken
                                    recoveryTokenType = tokenType
                                    recoveryExpiresIn = expiresIn

                                    navController.navigate("newpassword")
                                } else {
                                    println("❌ Missing recovery params")
                                }
                            }
                        }
                    }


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
                                onNavigateToResetPassword = { navController.navigate("resetpassword") },
                                authState = authState
                            )
                        }
                        composable("resetpassword") {
                            ResetPasswordScreen(
                                onResetPassword = { email -> viewModel.resetPassword(email) },
                                onNavigateBack = { navController.popBackStack() },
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
                                },
                                onEditProfile = { navController.navigate("editprofile") }
                            )
                        }
                        composable("editprofile") {
                            val authenticatedUser = authState as? AuthState.Authenticated
                            val currentName = authenticatedUser?.name ?: ""
                            val currentPhone = authenticatedUser?.phone ?: ""
                            EditProfileScreen(
                                currentName = currentName,
                                currentPhone = currentPhone,
                                onUpdateProfile = { name, phone -> viewModel.updateUserData(name, phone) },
                                onNavigateBack = { navController.popBackStack() },
                                authState = authState
                            )
                        }
                        composable("newpassword") {
                            NewPasswordScreen(
                                token = recoveryAccessToken ?: "",
                                onUpdatePassword = { token, newPassword ->
                                    viewModel.updatePasswordWithToken(recoveryAccessToken,recoveryRefreshToken , recoveryTokenType , recoveryExpiresIn,  newPassword)
                                },
                                onNavigateToSignIn = {
                                    navController.navigate("signin") {
                                        popUpTo("newpassword") { inclusive = true }
                                    }
                                },
                                authState = authState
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