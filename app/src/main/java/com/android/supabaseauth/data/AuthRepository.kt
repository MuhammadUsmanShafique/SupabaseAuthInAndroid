package com.android.supabaseauth.data

import com.google.android.gms.auth.api.Auth
import io.github.jan.supabase.gotrue.OtpType
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.*
import io.github.jan.supabase.gotrue.providers.builtin.*
import io.github.jan.supabase.gotrue.user.UserSession
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


class AuthRepository {

    private val auth = SupabaseClientProvider.client.auth

    val sessionStatus = auth.sessionStatus

    /**
     * Sign up a new user with email and password
     * Returns AuthResponse containing user info and session (if logged in automatically)
     */
    suspend fun signUp(email: String, password: String, name: String, phone: String, redirectUrl: String? = null) {
        auth.signUpWith(provider = Email) {
            this.email = email
            this.password = password
            this.data = buildJsonObject {
                put("full_name", name)
                put("phone_number", phone)
            }
            // TODO: Find correct way to set redirectUrl for Email provider
            // this.redirectTo = redirectUrl 
        }
    }

    /**
     * Sign in an existing user with email and password
     * Returns AuthResponse containing user info and session
     */
    suspend fun signIn(email: String, password: String, redirectUrl: String? = null) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
            // TODO: Find correct way to set redirectUrl for Email provider
            // this.redirectTo = redirectUrl
        }
    }

    /**
     * Sign out the current user
     */
    suspend fun signOut() {
        auth.signOut()
    }

    /**
     * Get the currently logged-in user (or null if not logged in)
     */
    fun getCurrentUser() = auth.currentUserOrNull()

    /**
     * Send password reset email
     */
    suspend fun resetPassword(email: String) {
        auth.resetPasswordForEmail(
            email = email,
            redirectUrl = "myapp://reset-password"
        )
    }

    /**
     * Verify recovery token and update password
     */
    suspend fun verifyTokenAndUpdatePassword(
        accessToken: String,
        refreshToken: String,
        tokenType: String,
        expiresIn: Long,
        newPassword: String
    ) {
        // ✅ 1. Build UserSession object
        val session = UserSession(
            accessToken = accessToken,
            refreshToken = refreshToken,
            tokenType = tokenType,
            expiresIn = expiresIn
        )

        // ✅ 2. Import session correctly
        auth.importSession(session)

        // ✅ 3. Now update password
        auth.updateUser {
            password = newPassword
        }
    }



    /**
     * Verify an email OTP (for magic link or OTP login)
     */
    suspend fun verifyEmailOtp(email: String, token: String) {
        auth.verifyEmailOtp(
            type = OtpType.Email.EMAIL,
            email = email,
            token = token
        )
    }

    /**
     * Update user metadata (name and phone)
     */
    suspend fun updateUserMetadata(name: String, phone: String) {
        auth.updateUser {
            data = buildJsonObject {
                put("full_name", name)
                put("phone_number", phone)
            }
        }
    }
}
