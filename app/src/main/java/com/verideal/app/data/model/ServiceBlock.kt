package com.verideal.app.data.model

data class ServiceBlock(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val price: Double,
    val currency: String = "USD",
    val pricingUnit: String = "Fixed Project",
    val estimatedWeeks: Int = 2,
    val durationDays: Int = 14,
    val deliverables: List<String> = emptyList(),
    val technologies: List<String> = emptyList(),
    val linkedCapabilityIds: List<String> = emptyList(),
    val linkedCaseStudyIds: List<String> = emptyList(),
    val isActive: Boolean = true,
    val createdAt: String = "2026-01-15",
    val updatedAt: String = "2026-11-20"
)
