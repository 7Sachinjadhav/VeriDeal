package com.verideal.app.data.model

enum class VerificationStatus {
    SELF_DECLARED,
    EVIDENCE_BACKED,
    VERIFIED
}

enum class ProficiencyLevel(val displayName: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    EXPERT("Expert")
}

data class SkillItem(
    val id: String,
    val name: String,
    val category: String,
    val description: String = "",
    val proficiency: ProficiencyLevel = ProficiencyLevel.EXPERT,
    val proficiencyPercent: Int = 90,
    val yearsExperience: Int = 4,
    val status: VerificationStatus = VerificationStatus.SELF_DECLARED,
    val evidenceDocumentCount: Int = 0,
    val evidenceReferences: List<String> = emptyList(),
    val supportingCaseStudies: List<String> = emptyList(),
    val proofDriveLink: String = ""
)

data class CertificationItem(
    val id: String,
    val title: String,
    val issuer: String,
    val issueYear: String,
    val expirationDate: String = "Never",
    val credentialId: String,
    val credentialUrl: String = "",
    val certificateDocUrl: String = "",
    val proofDriveLink: String = "",
    val status: VerificationStatus = VerificationStatus.SELF_DECLARED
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
