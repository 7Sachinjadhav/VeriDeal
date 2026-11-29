package com.verideal.app.data.model

data class BuyerProject(
    val id: String,
    val title: String,
    val buyerOrgId: String = "org_freshmart_01",
    val buyerOrgName: String = "FreshMart Global",
    val category: String = "Mobile & Cloud Engineering",
    val budget: Double = 4500.0,
    val timelineWeeks: Int = 6,
    val description: String,
    val requiredSkills: List<String> = emptyList(),
    val isInterested: Boolean = false,
    val interestedAgencyId: String = "",
    val interestedAgencyName: String = "",
    val interestedAgencySkills: String = "",
    val interestedAgencyTrustScore: Int = 95,
    val interestedAgencyProofDriveLink: String = "",
    val isAccepted: Boolean = false,
    val postedTime: String = "Today"
)
