package com.verideal.app.data.model

enum class HashVerificationStatus {
    VERIFIED_INTEGRITY,
    CONTENT_MISMATCH_DETECTED,
    PENDING_VERIFICATION
}

data class VerificationLog(
    val id: String,
    val timestamp: String,
    val computedSha256: String,
    val expectedSha256: String,
    val status: HashVerificationStatus,
    val verifiedBy: String
)

data class ContractRecord(
    val id: String,
    val proposalId: String,
    val proposalVersion: Int = 2,
    val title: String,
    val originalSha256: String,
    val currentSha256: String = originalSha256,
    val timestamp: String,
    val fileSizeFormatted: String,
    val status: HashVerificationStatus,
    val providerSignatory: String,
    val buyerSignatory: String,
    val verificationLogs: List<VerificationLog> = emptyList()
)
