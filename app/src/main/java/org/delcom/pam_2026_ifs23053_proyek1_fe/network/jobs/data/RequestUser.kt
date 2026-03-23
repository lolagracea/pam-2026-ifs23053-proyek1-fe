package org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestUserChange(
    val name: String,
    val username: String,
    val bio: String? = null
)

@Serializable
data class RequestUserChangePassword(
    val newPassword: String,
    val password: String
)