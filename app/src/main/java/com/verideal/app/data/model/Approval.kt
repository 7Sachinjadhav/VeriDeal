package com.verideal.app.data.model

data class ApprovalRecord(
    val id: String,
    val proposalId: String,
    val proposalVersion: Int,
    val proposalTitle: String,
    val totalAmount: Double,
    val approverName: String,
    val approverRole: String,
    val approverOrgId: String,
    val timestamp: String,
    val simulatedOtp: String,
    val status: String = "APPROVED"
)
