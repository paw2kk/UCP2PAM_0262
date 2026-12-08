package com.ternakku.app.model.repository

import android.content.Context
import com.google.gson.Gson
import com.example.ucp2pam_0262.R
import com.example.ucp2pam_0262.model.local.TokenManager
import com.example.ucp2pam_0262.model.remote.TernakApiService
import com.example.ucp2pam_0262.model.ErrorResponse
import com.example.ucp2pam_0262.model.LoginRequest
import com.example.ucp2pam_0262.model.LoginResponse
import com.example.ucp2pam_0262.model.RegisterRequest
import com.example.ucp2pam_0262.model.RegisterResponse
import retrofit2.Response

class AuthRepository(
    private val context: Context,
    private val apiService: TernakApiService,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username
                )
                Result.success(body)
            } else {
                Result.failure(
                    Exception(parseErrorMessage(response, context.getString(R.string.err_login_failed)))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(context.getString(R.string.err_network_connection, e.localizedMessage ?: ""))
            )
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(
                    Exception(parseErrorMessage(response, context.getString(R.string.err_register_failed)))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(context.getString(R.string.err_network_connection, e.localizedMessage ?: ""))
            )
        }
    }

    fun logout() {
        tokenManager.clearSession()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getUsername(): String =
        tokenManager.getUsername() ?: context.getString(R.string.default_username)

    private fun <T> parseErrorMessage(response: Response<T>, fallback: String): String {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val err = gson.fromJson(errorJson, ErrorResponse::class.java)
                val firstValidation = err.errors?.firstOrNull()?.msg
                firstValidation ?: err.message ?: fallback
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
