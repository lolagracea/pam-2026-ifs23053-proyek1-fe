package org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseJobs (
    val jobs: List<ResponseJobData>
)

@Serializable
data class ResponseJob (
    val job: ResponseJobData
)

@Serializable
data class ResponseJobData(
    val id: String = "",
    val userId: String = "",
    val title: String,
    val description: String,
    val company: String,
    val location: String,
    val salary: String? = null,
    val isActive: Boolean = true,
    val logo: String? = null,
    val urlLogo: String,
    val createdAt: String = "",
    var updatedAt: String = ""
)

@Serializable
data class ResponseJobAdd (
    val jobId: String
)