package com.verideal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.verideal.app.data.model.CaseStudy
import com.verideal.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

class CaseStudiesViewModel(private val repository: AppRepository) : ViewModel() {

    val caseStudies = repository.caseStudies
    val skills = repository.skills

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val filteredCaseStudies = combine(caseStudies, _searchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.problemStatement.contains(query, ignoreCase = true) ||
            it.solutionDelivered.contains(query, ignoreCase = true) ||
            it.technologies.any { t -> t.contains(query, ignoreCase = true) }
        }
    }

    var showAddCaseDialog = MutableStateFlow(false)
    var selectedCaseForDetail = MutableStateFlow<CaseStudy?>(null)
    var caseStudyToEdit = MutableStateFlow<CaseStudy?>(null)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun addOrUpdateCaseStudy(
        id: String?,
        title: String,
        clientName: String,
        clientIndustry: String,
        description: String,
        problemStatement: String,
        solutionDelivered: String,
        technologies: List<String>,
        duration: String,
        measurableOutcome: String,
        isPublic: Boolean = true,
        linkedSkillIds: List<String> = emptyList()
    ) {
        if (id == null) {
            repository.addCaseStudy(
                title = title,
                clientName = clientName,
                clientIndustry = clientIndustry,
                description = description,
                problemStatement = problemStatement,
                solutionDelivered = solutionDelivered,
                technologies = technologies,
                duration = duration,
                measurableOutcome = measurableOutcome,
                isPublic = isPublic,
                linkedSkillIds = linkedSkillIds
            )
        } else {
            val existing = caseStudies.value.find { it.id == id }
            if (existing != null) {
                val updated = existing.copy(
                    title = title,
                    clientName = clientName,
                    clientIndustry = clientIndustry,
                    description = description,
                    problemStatement = problemStatement,
                    solutionDelivered = solutionDelivered,
                    technologies = technologies,
                    duration = duration,
                    measurableOutcome = measurableOutcome,
                    isPublic = isPublic,
                    linkedCapabilityIds = linkedSkillIds
                )
                repository.updateCaseStudy(updated)
            }
        }
        showAddCaseDialog.value = false
        caseStudyToEdit.value = null
    }

    fun deleteCaseStudy(caseId: String) {
        repository.deleteCaseStudy(caseId)
        if (selectedCaseForDetail.value?.id == caseId) {
            selectedCaseForDetail.value = null
        }
    }
}
