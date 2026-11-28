package com.verideal.app.data.model

data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val emailVerified: Boolean = false,
    val activeOrganizationId: String? = null,
    val organizationIds: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class MemberRole {
    OWNER,
    ADMIN,
    MEMBER
}

enum class MemberStatus {
    ACTIVE,
    PENDING,
    SUSPENDED
}

data class OrganizationMember(
    val uid: String = "",
    val organizationId: String = "",
    val role: MemberRole = MemberRole.OWNER,
    val status: MemberStatus = MemberStatus.ACTIVE,
    val joinedAt: Long = System.currentTimeMillis(),
    val invitedBy: String = ""
)

data class OrganizationInvitation(
    val id: String = "",
    val organizationId: String = "",
    val organizationName: String = "",
    val intendedEmail: String = "",
    val role: MemberRole = MemberRole.MEMBER,
    val status: String = "PENDING",
    val expiresAt: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L),
    val createdBy: String = ""
)
