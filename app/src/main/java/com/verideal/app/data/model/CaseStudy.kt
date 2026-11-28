package com.verideal.app.data.model

data class CaseStudy(
    val id: String,
    val title: String,
    val clientName: String = "",
    val clientIndustry: String,
    val description: String = "",
    val problemStatement: String,
    val solutionDelivered: String,
    val technologies: List<String> = emptyList(),
    val duration: String,
    val teamSize: String = "4 Engineers",
    val measurableOutcome: String,
    val imageUrls: List<String> = emptyList(),
    val evidenceFilesCount: Int = 2,
    val completionDate: String = "2025",
    val isPublic: Boolean = true,
    val linkedCapabilityIds: List<String> = emptyList()
)
