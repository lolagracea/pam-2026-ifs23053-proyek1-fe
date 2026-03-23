package org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service

import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.data.ResponseMessage
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.*
import retrofit2.http.*

interface JobApiService {
    // ----------------------------------
    // Auth
    // ----------------------------------

    @POST("auth/register")
    suspend fun postRegister(
        @Body request: RequestAuthRegister
    ): ResponseMessage<ResponseAuthRegister?>

    @POST("auth/login")
    suspend fun postLogin(
        @Body request: RequestAuthLogin
    ): ResponseMessage<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(
        @Body request: RequestAuthLogout
    ): ResponseMessage<String?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(
        @Body request: RequestAuthRefreshToken
    ): ResponseMessage<ResponseAuthLogin?>

    // ----------------------------------
    // Users
    // ----------------------------------

    @GET("users/me")
    suspend fun getUserMe(
        @Header("Authorization") authToken: String
    ): ResponseMessage<ResponseUser?>

    @PUT("users/me")
    suspend fun putUserMe(
        @Header("Authorization") authToken: String,
        @Body request: RequestUserChange,
    ): ResponseMessage<String?>

    @PUT("users/me/password")
    suspend fun putUserMePassword(
        @Header("Authorization") authToken: String,
        @Body request: RequestUserChangePassword,
    ): ResponseMessage<String?>

    @Multipart
    @PUT("users/me/photo")
    suspend fun putUserMePhoto(
        @Header("Authorization") authToken: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<String?>

    // ----------------------------------
    // Jobs (dengan pagination & filter)
    // ----------------------------------

    @GET("jobs")
    suspend fun getJobs(
        @Header("Authorization") authToken: String,
        @Query("search") search: String? = null,
        @Query("isActive") isActive: Boolean? = null,
        @Query("location") location: String? = null,
        @Query("company") company: String? = null,
        @Query("offset") offset: Int? = null,
        @Query("limit") limit: Int? = null
    ): ResponseMessage<ResponseJobs?>

    @POST("jobs")
    suspend fun postJob(
        @Header("Authorization") authToken: String,
        @Body request: RequestJob
    ): ResponseMessage<ResponseJobAdd?>

    @GET("jobs/{jobId}")
    suspend fun getJobById(
        @Header("Authorization") authToken: String,
        @Path("jobId") jobId: String
    ): ResponseMessage<ResponseJob?>

    @PUT("jobs/{jobId}")
    suspend fun putJob(
        @Header("Authorization") authToken: String,
        @Path("jobId") jobId: String,
        @Body request: RequestJob
    ): ResponseMessage<String?>

    @Multipart
    @PUT("jobs/{jobId}/logo")
    suspend fun putJobLogo(
        @Header("Authorization") authToken: String,
        @Path("jobId") jobId: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<String?>

    @DELETE("jobs/{jobId}")
    suspend fun deleteJob(
        @Header("Authorization") authToken: String,
        @Path("jobId") jobId: String
    ): ResponseMessage<String?>
}