package com.android.supabaseauth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.supabaseauth.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.sessionStatus.collect { status ->
                when (status) {
                    is io.github.jan.supabase.gotrue.SessionStatus.Authenticated -> {
                        val user = repository.getCurrentUser()
                        if (user != null) {
                            val name = user.userMetadata?.get("full_name")?.toString()?.removeSurrounding("\"") ?: ""
                            val phone = user.userMetadata?.get("phone_number")?.toString()?.removeSurrounding("\"") ?: ""
                            _authState.value = AuthState.Authenticated(user.email ?: "", name, phone)
                        } else {
                             // Should not happen if status is Authenticated, but handle gracefully
                            _authState.value = AuthState.Unauthenticated
                        }
                    }
                    is io.github.jan.supabase.gotrue.SessionStatus.NotAuthenticated -> {
                        _authState.value = AuthState.Unauthenticated
                    }
                    else -> {
                        // Handle other statuses if needed (e.g. RefreshFailure)
                    }
                }
            }
        }
    }

    // Helper to refresh metadata manually if needed, but main flow is via sessionStatus
    private fun checkUserStatus() {
        viewModelScope.launch {
            val user = repository.getCurrentUser()
            println("user = $user")
            if (user != null) {
                val name = user.userMetadata?.get("full_name")?.toString()?.removeSurrounding("\"") ?: ""
                val phone = user.userMetadata?.get("phone_number")?.toString()?.removeSurrounding("\"") ?: ""
                _authState.value = AuthState.Authenticated(user.email ?: "", name, phone)
            } else {
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    fun signUp(email: String, password: String, name: String, phone: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.signUp(email, password, name, phone)
                _authState.value = AuthState.Message("Sign up successful! Please check your email.")
                checkUserStatus()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Sign up failed")
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.signIn(email, password)
                checkUserStatus()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Sign in failed")
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _authState.value = AuthState.Unauthenticated
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.resetPassword(email)
                _authState.value = AuthState.Message("Password reset email sent! Check your inbox.")
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to send reset email")
            }
        }
    }

    fun updateUserData(name: String, phone: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.updateUserMetadata(name, phone)
                _authState.value = AuthState.Message("Profile updated successfully!")
                checkUserStatus() // Refresh to show updated data
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to update profile")
            }
        }
    }

    fun updatePasswordWithToken(accessToken: String?, refreshToken: String?, tokenType: String?, expiresIn: Long?, newPassword: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                if(accessToken!=null && refreshToken!= null && tokenType!=null && expiresIn!=null)
                {repository.verifyTokenAndUpdatePassword(accessToken, refreshToken , tokenType , expiresIn , newPassword)
                _authState.value = AuthState.Message("Password updated successfully!") }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to update password")
            }
        }
    }

    fun setError(message: String) {
        _authState.value = AuthState.Error(message)
    }
}

sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val email: String, val name: String, val phone: String) : AuthState()
    data class Error(val message: String) : AuthState()
    data class Message(val message: String) : AuthState()
}
