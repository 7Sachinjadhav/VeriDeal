package com.verideal.app.data.model

enum class ProposalStatus {
    DRAFT,
    SUBMITTED,
    IN_REVIEW,
    REVISION_REQUESTED,
    APPROVED,
    CONTRACT_SIGNED
}

data class ProposalItem(
    val serviceBlockId: String,
    val title: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)

data class Proposal(
    val id: String,
    val title: String,
    val providerOrgId: String,
    val providerName: String,
    val buyerOrgId: String,
    val buyerName: String,
    val currentVersion: Int,
    val status: ProposalStatus,
    val subtotal: Double,
    val discountPercent: Double = 0.0,
    val taxPercent: Double = 5.0,
    val totalAmount: Double,
    val items: List<ProposalItem>,
    val scopeSummary: String,
    val lastUpdated: String
)
