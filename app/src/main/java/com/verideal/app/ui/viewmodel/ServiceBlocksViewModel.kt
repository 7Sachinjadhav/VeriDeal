package com.verideal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.verideal.app.data.model.ServiceBlock
import com.verideal.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

class ServiceBlocksViewModel(private val repository: AppRepository) : ViewModel() {

    val serviceBlocks = repository.serviceBlocks
    val skills = repository.skills

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    val filteredBlocks = combine(serviceBlocks, _searchQuery, _selectedCategory) { list, query, category ->
        list.filter { block ->
            val matchesQuery = query.isBlank() || block.name.contains(query, ignoreCase = true) ||
                    block.description.contains(query, ignoreCase = true) ||
                    block.category.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || block.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }

    var showAddBlockDialog = MutableStateFlow(false)
    var blockToEdit = MutableStateFlow<ServiceBlock?>(null)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun addOrUpdateServiceBlock(
        id: String?,
        name: String,
        category: String,
        description: String,
        price: Double,
        currency: String = "USD",
        pricingUnit: String = "Fixed Project",
        durationDays: Int = 14,
        deliverables: List<String> = emptyList(),
        technologies: List<String> = emptyList(),
        linkedCapabilityIds: List<String> = emptyList()
    ) {
        if (id == null) {
            repository.addServiceBlock(
                name = name,
                category = category,
                description = description,
                price = price,
                currency = currency,
                pricingUnit = pricingUnit,
                durationDays = durationDays,
                deliverables = deliverables,
                technologies = technologies,
                linkedCapabilityIds = linkedCapabilityIds
            )
        } else {
            val existing = serviceBlocks.value.find { it.id == id }
            if (existing != null) {
                val updated = existing.copy(
                    name = name,
                    category = category,
                    description = description,
                    price = price,
                    currency = currency,
                    pricingUnit = pricingUnit,
                    durationDays = durationDays,
                    estimatedWeeks = (durationDays / 7).coerceAtLeast(1),
                    deliverables = deliverables,
                    technologies = technologies,
                    linkedCapabilityIds = linkedCapabilityIds
                )
                repository.updateServiceBlock(updated)
            }
        }
        showAddBlockDialog.value = false
        blockToEdit.value = null
    }

    fun toggleBlockActive(blockId: String) {
        repository.toggleServiceBlockStatus(blockId)
    }

    fun deleteBlock(blockId: String) {
        repository.deleteServiceBlock(blockId)
    }
}
