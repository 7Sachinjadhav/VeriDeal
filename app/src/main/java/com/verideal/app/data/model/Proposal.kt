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
    val category: String = "General",
    val quantity: Int = 1,
    val unitPrice: Double,
    val totalPrice: Double
)

data class ProposalScope(
    val overview: String = "",
    val objectives: List<String> = emptyList(),
    val scopeOfWork: String = "",
    val deliverables: List<String> = emptyList(),
    val technologies: List<String> = emptyList(),
    val timelineWeeks: Int = 6,
    val exclusions: String = "",
    val assumptions: String = ""
)

data class ProposalTerms(
    val paymentMilestones: List<String> = listOf("40% Upfront Kickoff", "40% Beta Delivery", "20% Final Sign-off"),
    val paymentTermsDays: Int = 15,
    val validityDays: Int = 30,
    val revisionPolicy: String = "Up to 2 revision rounds within Deal Room",
    val warrantyMonths: Int = 3,
    val additionalConditions: String = ""
)

data class ProposalVersion(
    val versionNumber: Int,
    val items: List<ProposalItem>,
    val subtotal: Double,
    val discountPercent: Double,
    val taxPercent: Double,
    val totalAmount: Double,
    val scope: ProposalScope,
    val terms: ProposalTerms,
    val createdBy: String,
    val createdAt: String,
    val status: ProposalStatus = ProposalStatus.SUBMITTED
)

data class Proposal(
    val id: String,
    val title: String,
    val providerOrgId: String,
    val providerName: String,
    val buyerOrgId: String,
    val buyerName: String,
    val projectCategory: String = "Mobile & Cloud Engineering",
    val startEstimate: String = "Immediate",
    val expectedCompletion: String = "6 Weeks",
    val currentVersion: Int = 1,
    val status: ProposalStatus = ProposalStatus.DRAFT,
    val currency: String = "USD",
    val subtotal: Double,
    val discountPercent: Double = 0.0,
    val taxPercent: Double = 5.0,
    val totalAmount: Double,
    val items: List<ProposalItem> = emptyList(),
    val scope: ProposalScope = ProposalScope(),
    val terms: ProposalTerms = ProposalTerms(),
    val scopeSummary: String = "",
    val versions: List<ProposalVersion> = emptyList(),
    val lastUpdated: String = "Just now",
    val buyerInterested: Boolean = false,
    val buyerInterestOrgName: String = "",
    val dealRoomPermitted: Boolean = false,
    val matchScore: Int = 96
)
