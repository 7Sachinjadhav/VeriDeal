package com.verideal.app.data.model

enum class HashVerificationStatus {
    VERIFIED_INTEGRITY,
    CONTENT_MISMATCH_DETECTED,
    PENDING_VERIFICATION
}

data class ContractRecord(
    val id: String,
    val proposalId: String,
    val title: String,
    val originalSha256: String,
    val timestamp: String,
    val fileSizeFormatted: String,
    val status: HashVerificationStatus,
    val providerSignatory: String,
    val buyerSignatory: String
)
