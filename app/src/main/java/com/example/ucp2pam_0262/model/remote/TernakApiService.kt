package com.example.ucp2pam_0262.model.remote

import com.example.ucp2pam_0262.model.HewanDetailResponse
import com.example.ucp2pam_0262.model.HewanListResponse
import com.example.ucp2pam_0262.model.HewanRequest
import com.example.ucp2pam_0262.model.LoginRequest
import com.example.ucp2pam_0262.model.LoginResponse
import com.example.ucp2pam_0262.model.MessageResponse
import com.example.ucp2pam_0262.model.RegisterRequest
import com.example.ucp2pam_0262.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TernakApiService {

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/v1/hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanDetailResponse>

    @POST("api/v1/hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanDetailResponse>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<MessageResponse>
}
