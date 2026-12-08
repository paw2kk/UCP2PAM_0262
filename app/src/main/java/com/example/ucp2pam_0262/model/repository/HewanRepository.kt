package com.example.ucp2pam_0262.model.repository

import android.content.Context
import com.google.gson.Gson
import com.example.ucp2pam_0262.R
import com.example.ucp2pam_0262.model.remote.TernakApiService
import com.example.ucp2pam_0262.model.ErrorResponse
import com.example.ucp2pam_0262.model.Hewan
import com.example.ucp2pam_0262.model.HewanRequest
import retrofit2.Response

class UnauthorizedException(message: String) : Exception(message)

class HewanRepository(
    private val context: Context,
    private val apiService: TernakApiService
) {
    private val gson = Gson()

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(mapHttpError(response, context.getString(R.string.err_load_catalog)))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(context.getString(R.string.err_connection_failed, e.localizedMessage ?: ""))
            )
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(mapHttpError(response, context.getString(R.string.err_load_detail)))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(context.getString(R.string.err_connection_failed, e.localizedMessage ?: ""))
            )
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(mapHttpError(response, context.getString(R.string.err_create_hewan)))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(context.getString(R.string.err_connection_failed, e.localizedMessage ?: ""))
            )
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(mapHttpError(response, context.getString(R.string.err_update_hewan)))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(context.getString(R.string.err_connection_failed, e.localizedMessage ?: ""))
            )
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(mapHttpError(response, context.getString(R.string.err_delete_hewan)))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(context.getString(R.string.err_connection_failed, e.localizedMessage ?: ""))
            )
        }
    }

    private fun <T> mapHttpError(response: Response<T>, fallback: String): Exception {
        val msg = try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val err = gson.fromJson(errorJson, ErrorResponse::class.java)
                err.errors?.firstOrNull()?.msg ?: err.message ?: fallback
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }

        return if (response.code() == 401 || response.code() == 403) {
            UnauthorizedException(msg)
        } else {
            Exception(msg)
        }
    }
}
