package com.verideal.app.data.model

data class CaseStudy(
    val id: String,
    val title: String,
    val clientIndustry: String,
    val problemStatement: String,
    val solutionDelivered: String,
    val technologies: List<String>,
    val duration: String,
    val measurableOutcome: String,
    val evidenceFilesCount: Int = 2
)
