package org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestJob (
    val title: String,
    val description: String,
    val company: String,
    val location: String,
    val salary: String? = null,
    val isActive: Boolean = true
)