package org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service

import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.data.ResponseMessage
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.*

interface IJobRepository {
    // Auth
    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    // Users
    suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?>
    suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?>
    suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?>
    suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?>

    // Jobs
    suspend fun getJobs(
        authToken: String,
        search: String? = null,
        isActive: Boolean? = null,
        location: String? = null,
        company: String? = null,
        offset: Int? = null,
        limit: Int? = null
    ): ResponseMessage<ResponseJobs?>

    suspend fun postJob(authToken: String, request: RequestJob): ResponseMessage<ResponseJobAdd?>
    suspend fun getJobById(authToken: String, jobId: String): ResponseMessage<ResponseJob?>
    suspend fun putJob(authToken: String, jobId: String, request: RequestJob): ResponseMessage<String?>
    suspend fun putJobLogo(authToken: String, jobId: String, file: MultipartBody.Part): ResponseMessage<String?>
    suspend fun deleteJob(authToken: String, jobId: String): ResponseMessage<String?>
}