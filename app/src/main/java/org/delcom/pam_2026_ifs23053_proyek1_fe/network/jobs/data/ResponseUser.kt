package org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseUser(
    val user: ResponseUserData
)

@Serializable
data class ResponseUserData(
    val id: String,
    val name: String,
    val username: String,
    val bio: String? = null,
    val photo: String? = null,
    val urlPhoto: String,
    val createdAt: String,
    val updatedAt: String
)