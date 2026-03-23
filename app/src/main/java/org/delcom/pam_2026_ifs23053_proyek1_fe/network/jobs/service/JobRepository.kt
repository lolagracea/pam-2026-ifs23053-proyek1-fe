package org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service

import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.SuspendHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.data.ResponseMessage
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.*

class JobRepository(
    private val apiService: JobApiService
) : IJobRepository {

    // Auth
    override suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?> {
        return SuspendHelper.safeApiCall { apiService.postRegister(request) }
    }

    override suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?> {
        return SuspendHelper.safeApiCall { apiService.postLogin(request) }
    }

    override suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.postLogout(request) }
    }

    override suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?> {
        return SuspendHelper.safeApiCall { apiService.postRefreshToken(request) }
    }

    // Users
    override suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?> {
        return SuspendHelper.safeApiCall { apiService.getUserMe("Bearer $authToken") }
    }

    override suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putUserMe("Bearer $authToken", request) }
    }

    override suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putUserMePassword("Bearer $authToken", request) }
    }

    override suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putUserMePhoto("Bearer $authToken", file) }
    }

    // Jobs
    override suspend fun getJobs(
        authToken: String,
        search: String?,
        isActive: Boolean?,
        location: String?,
        company: String?,
        offset: Int?,
        limit: Int?
    ): ResponseMessage<ResponseJobs?> {
        return SuspendHelper.safeApiCall {
            apiService.getJobs(
                authToken = "Bearer $authToken",
                search = search,
                isActive = isActive,
                location = location,
                company = company,
                offset = offset,
                limit = limit
            )
        }
    }

    override suspend fun postJob(authToken: String, request: RequestJob): ResponseMessage<ResponseJobAdd?> {
        return SuspendHelper.safeApiCall { apiService.postJob("Bearer $authToken", request) }
    }

    override suspend fun getJobById(authToken: String, jobId: String): ResponseMessage<ResponseJob?> {
        return SuspendHelper.safeApiCall { apiService.getJobById("Bearer $authToken", jobId) }
    }

    override suspend fun putJob(authToken: String, jobId: String, request: RequestJob): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putJob("Bearer $authToken", jobId, request) }
    }

    override suspend fun putJobLogo(authToken: String, jobId: String, file: MultipartBody.Part): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putJobLogo("Bearer $authToken", jobId, file) }
    }

    override suspend fun deleteJob(authToken: String, jobId: String): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.deleteJob("Bearer $authToken", jobId) }
    }
}