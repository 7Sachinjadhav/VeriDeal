package com.verideal.app.data.model

enum class WorkspaceType {
    PROVIDER,
    BUYER
}

data class Organization(
    val id: String,
    val name: String,
    val tagline: String,
    val description: String = "",
    val industry: String,
    val size: String,
    val location: String = "San Francisco, CA",
    val establishedYear: String = "2019",
    val website: String = "https://pixelcraft.dev",
    val contactEmail: String = "contact@pixelcraft.dev",
    val contactPhone: String = "+1 (555) 234-5678",
    val logoUrl: String = "",
    val type: WorkspaceType,
    val isVerified: Boolean = true,
    val activeDealsCount: Int = 0,
    val memberCount: Int = 1,
    val trustScore: Int = 98
)
