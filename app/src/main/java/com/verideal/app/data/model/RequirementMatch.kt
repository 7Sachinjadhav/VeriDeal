package com.verideal.app.data.model

data class RequirementMatchResult(
    val queryText: String,
    val matchedAgency: Organization,
    val matchPercentage: Int,
    val matchedCapabilities: List<SkillItem>,
    val missingCapabilities: List<String>,
    val suggestedServiceBlocks: List<ServiceBlock>,
    val supportingCaseStudies: List<CaseStudy>,
    val clarifyingQuestions: List<String>,
    val aiRecommendations: List<String>
)
