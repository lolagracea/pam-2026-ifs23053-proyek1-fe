package org.delcom.pam_2026_ifs23053_proyek1_fe.prefs

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthTokenPref @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("auth_token_prefs", Context.MODE_PRIVATE)

    fun saveAuthToken(token: String) = prefs.edit { putString("AUTH_TOKEN_KEY", token) }
    fun getAuthToken(): String? = prefs.getString("AUTH_TOKEN_KEY", null)
    fun clearAuthToken() = prefs.edit { remove("AUTH_TOKEN_KEY") }

    fun saveRefreshToken(token: String) = prefs.edit { putString("REFRESH_TOKEN_KEY", token) }
    fun getRefreshToken(): String? = prefs.getString("REFRESH_TOKEN_KEY", null)
    fun clearRefreshToken() = prefs.edit { remove("REFRESH_TOKEN_KEY") }
}