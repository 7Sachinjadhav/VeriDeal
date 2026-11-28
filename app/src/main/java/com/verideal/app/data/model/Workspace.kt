package com.verideal.app.data.model

enum class WorkspaceType {
    PROVIDER,
    BUYER
}

data class Organization(
    val id: String,
    val name: String,
    val tagline: String,
    val industry: String,
    val size: String,
    val type: WorkspaceType,
    val isVerified: Boolean = true,
    val activeDealsCount: Int = 0,
    val memberCount: Int = 1
)
