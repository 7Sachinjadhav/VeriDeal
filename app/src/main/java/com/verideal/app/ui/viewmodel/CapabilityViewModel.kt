package com.verideal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.verideal.app.data.model.*
import com.verideal.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

class CapabilityViewModel(private val repository: AppRepository) : ViewModel() {

    val organization = repository.organization
    val skills = repository.skills
    val certifications = repository.certifications

    // Search and Category Filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    // Filtered Skills Stream
    val filteredSkills = combine(skills, _searchQuery, _selectedCategory) { list, query, category ->
        list.filter { skill ->
            val matchesQuery = query.isBlank() || skill.name.contains(query, ignoreCase = true) ||
                    skill.description.contains(query, ignoreCase = true) ||
                    skill.category.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || skill.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }

    // Dialog & Edit States
    var showEditProfileDialog = MutableStateFlow(false)
    var showAddSkillDialog = MutableStateFlow(false)
    var showAddCertDialog = MutableStateFlow(false)
    var showBuyerPreview = MutableStateFlow(false)

    var skillToEdit = MutableStateFlow<SkillItem?>(null)
    var certToEdit = MutableStateFlow<CertificationItem?>(null)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun saveProfile(
        name: String,
        tagline: String,
        description: String,
        industry: String,
        size: String,
        location: String,
        establishedYear: String,
        website: String,
        contactEmail: String,
        contactPhone: String
    ) {
        repository.updateOrganizationProfile(
            name = name,
            tagline = tagline,
            description = description,
            industry = industry,
            size = size,
            location = location,
            establishedYear = establishedYear,
            website = website,
            contactEmail = contactEmail,
            contactPhone = contactPhone
        )
        showEditProfileDialog.value = false
    }

    fun addOrUpdateSkill(
        id: String?,
        name: String,
        category: String,
        description: String,
        proficiency: ProficiencyLevel,
        yearsExperience: Int,
        status: VerificationStatus,
        evidenceCount: Int = 0,
        proofDriveLink: String = ""
    ) {
        if (id == null) {
            repository.addSkill(
                name = name,
                category = category,
                description = description,
                proficiency = proficiency,
                yearsExperience = yearsExperience,
                status = status,
                evidenceCount = evidenceCount,
                proofDriveLink = proofDriveLink
            )
        } else {
            val existing = skills.value.find { it.id == id }
            if (existing != null) {
                val updated = existing.copy(
                    name = name,
                    category = category,
                    description = description,
                    proficiency = proficiency,
                    yearsExperience = yearsExperience,
                    status = if (proofDriveLink.isNotBlank() && status == VerificationStatus.SELF_DECLARED) VerificationStatus.EVIDENCE_BACKED else status,
                    evidenceDocumentCount = if (status == VerificationStatus.SELF_DECLARED && proofDriveLink.isBlank()) 0 else evidenceCount.coerceAtLeast(1),
                    proofDriveLink = proofDriveLink
                )
                repository.updateSkill(updated)
            }
        }
        showAddSkillDialog.value = false
        skillToEdit.value = null
    }

    fun deleteSkill(skillId: String) {
        repository.deleteSkill(skillId)
    }

    fun addOrUpdateCertification(
        id: String?,
        title: String,
        issuer: String,
        issueYear: String,
        expirationDate: String,
        credentialId: String,
        credentialUrl: String,
        status: VerificationStatus,
        proofDriveLink: String = ""
    ) {
        if (id == null) {
            repository.addCertification(
                title = title,
                issuer = issuer,
                issueYear = issueYear,
                expirationDate = expirationDate,
                credentialId = credentialId,
                credentialUrl = credentialUrl,
                status = status,
                proofDriveLink = proofDriveLink
            )
        } else {
            val existing = certifications.value.find { it.id == id }
            if (existing != null) {
                val updated = existing.copy(
                    title = title,
                    issuer = issuer,
                    issueYear = issueYear,
                    expirationDate = expirationDate,
                    credentialId = credentialId,
                    credentialUrl = credentialUrl,
                    certificateDocUrl = proofDriveLink.ifBlank { credentialUrl },
                    proofDriveLink = proofDriveLink,
                    status = if (proofDriveLink.isNotBlank() && status == VerificationStatus.SELF_DECLARED) VerificationStatus.EVIDENCE_BACKED else status
                )
                repository.updateCertification(updated)
            }
        }
        showAddCertDialog.value = false
        certToEdit.value = null
    }

    fun deleteCertification(certId: String) {
        repository.deleteCertification(certId)
    }
}
