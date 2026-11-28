package com.verideal.app.data.model

enum class VerificationStatus {
    SELF_DECLARED,
    EVIDENCE_BACKED,
    VERIFIED
}

data class SkillItem(
    val id: String,
    val name: String,
    val category: String,
    val proficiencyPercent: Int,
    val yearsExperience: Int,
    val status: VerificationStatus,
    val evidenceDocumentCount: Int = 0
)

data class CertificationItem(
    val id: String,
    val title: String,
    val issuer: String,
    val issueYear: String,
    val credentialId: String,
    val status: VerificationStatus
)

data class CapabilityPassport(
    val orgId: String,
    val orgName: String,
    val overview: String,
    val skills: List<SkillItem>,
    val certifications: List<CertificationItem>,
    val totalCaseStudies: Int,
    val trustScore: Int
)
