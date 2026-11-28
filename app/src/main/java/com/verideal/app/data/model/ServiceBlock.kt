package com.verideal.app.data.model

data class ServiceBlock(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val price: Double,
    val currency: String = "USD",
    val estimatedWeeks: Int,
    val deliverables: List<String>,
    val isActive: Boolean = true
)
