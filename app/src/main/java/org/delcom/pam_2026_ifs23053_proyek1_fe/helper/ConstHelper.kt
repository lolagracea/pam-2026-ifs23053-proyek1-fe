package org.delcom.pam_2026_ifs23053_proyek1_fe.helper

class ConstHelper {
    // Route Names
    enum class RouteNames(val path: String) {
        AuthLogin(path = "auth/login"),
        AuthRegister(path = "auth/register"),

        Home(path = "home"),

        Profile(path = "profile"),
        Jobs(path = "jobs"),
        JobAdd(path = "jobs/add"),
        JobDetail(path = "jobs/{jobId}"),
        JobEdit(path = "jobs/{jobId}/edit"),
    }
}