package com.verideal.app.data.repository

import android.content.Context
import com.verideal.app.data.model.*
import com.verideal.app.data.sample.SampleData
import com.verideal.app.util.PdfGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.UUID

class AppRepository private constructor(private val context: Context) {

    private val persistence = LocalPersistenceManager(context)

    // Observable In-Memory State backed by Persistent Storage
    private val _organization = MutableStateFlow(persistence.loadOrganization())
    val organization: StateFlow<Organization> = _organization.asStateFlow()

    private val _skills = MutableStateFlow(persistence.loadSkills())
    val skills: StateFlow<List<SkillItem>> = _skills.asStateFlow()

    private val _certifications = MutableStateFlow(persistence.loadCertifications())
    val certifications: StateFlow<List<CertificationItem>> = _certifications.asStateFlow()

    private val _caseStudies = MutableStateFlow(persistence.loadCaseStudies())
    val caseStudies: StateFlow<List<CaseStudy>> = _caseStudies.asStateFlow()

    private val _serviceBlocks = MutableStateFlow(persistence.loadServiceBlocks())
    val serviceBlocks: StateFlow<List<ServiceBlock>> = _serviceBlocks.asStateFlow()

    private val _proposals = MutableStateFlow(persistence.loadProposals())
    val proposals: StateFlow<List<Proposal>> = _proposals.asStateFlow()

    // -------------------------------------------------------------------------
    // Phase 2: Organization Profile & Capability Passport
    // -------------------------------------------------------------------------
    fun updateOrganizationProfile(
        name: String,
        tagline: String,
        description: String,
        industry: String,
        size: String,
        location: String,
        establishedYear: String,
        website: String,
        contactEmail: String,
        contactPhone: String,
        logoUrl: String = ""
    ) {
        val updated = _organization.value.copy(
            name = name.ifBlank { _organization.value.name },
            tagline = tagline.ifBlank { _organization.value.tagline },
            description = description.ifBlank { _organization.value.description },
            industry = industry.ifBlank { _organization.value.industry },
            size = size.ifBlank { _organization.value.size },
            location = location.ifBlank { _organization.value.location },
            establishedYear = establishedYear.ifBlank { _organization.value.establishedYear },
            website = website.ifBlank { _organization.value.website },
            contactEmail = contactEmail.ifBlank { _organization.value.contactEmail },
            contactPhone = contactPhone.ifBlank { _organization.value.contactPhone },
            logoUrl = logoUrl.ifBlank { _organization.value.logoUrl }
        )
        _organization.value = updated
        persistence.saveOrganization(updated)
    }

    fun addSkill(
        name: String,
        category: String,
        description: String,
        proficiency: ProficiencyLevel,
        yearsExperience: Int,
        status: VerificationStatus,
        evidenceCount: Int = 0,
        evidenceRefs: List<String> = emptyList()
    ): SkillItem {
        val newSkill = SkillItem(
            id = "skill_" + UUID.randomUUID().toString().take(8),
            name = name,
            category = category,
            description = description,
            proficiency = proficiency,
            proficiencyPercent = when (proficiency) {
                ProficiencyLevel.EXPERT -> 95
                ProficiencyLevel.ADVANCED -> 85
                ProficiencyLevel.INTERMEDIATE -> 70
                ProficiencyLevel.BEGINNER -> 50
            },
            yearsExperience = yearsExperience,
            status = status,
            evidenceDocumentCount = if (status == VerificationStatus.SELF_DECLARED) 0 else evidenceCount.coerceAtLeast(1),
            evidenceReferences = evidenceRefs
        )
        val updated = _skills.value + newSkill
        _skills.value = updated
        persistence.saveSkills(updated)
        return newSkill
    }

    fun updateSkill(skill: SkillItem) {
        val updated = _skills.value.map { if (it.id == skill.id) skill else it }
        _skills.value = updated
        persistence.saveSkills(updated)
    }

    fun deleteSkill(skillId: String) {
        val updated = _skills.value.filterNot { it.id == skillId }
        _skills.value = updated
        persistence.saveSkills(updated)
    }

    fun addCertification(
        title: String,
        issuer: String,
        issueYear: String,
        expirationDate: String,
        credentialId: String,
        credentialUrl: String,
        status: VerificationStatus
    ): CertificationItem {
        val newCert = CertificationItem(
            id = "cert_" + UUID.randomUUID().toString().take(8),
            title = title,
            issuer = issuer,
            issueYear = issueYear,
            expirationDate = expirationDate.ifBlank { "Never" },
            credentialId = credentialId,
            credentialUrl = credentialUrl,
            status = status
        )
        val updated = _certifications.value + newCert
        _certifications.value = updated
        persistence.saveCertifications(updated)
        return newCert
    }

    fun updateCertification(cert: CertificationItem) {
        val updated = _certifications.value.map { if (it.id == cert.id) cert else it }
        _certifications.value = updated
        persistence.saveCertifications(updated)
    }

    fun deleteCertification(certId: String) {
        val updated = _certifications.value.filterNot { it.id == certId }
        _certifications.value = updated
        persistence.saveCertifications(updated)
    }

    // -------------------------------------------------------------------------
    // Phase 3: Case Studies & Service Blocks
    // -------------------------------------------------------------------------
    fun addCaseStudy(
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
    ): CaseStudy {
        val newCase = CaseStudy(
            id = "cs_" + UUID.randomUUID().toString().take(8),
            title = title,
            clientName = clientName,
            clientIndustry = clientIndustry,
            description = description,
            problemStatement = problemStatement,
            solutionDelivered = solutionDelivered,
            technologies = technologies,
            duration = duration,
            measurableOutcome = measurableOutcome,
            evidenceFilesCount = 2,
            completionDate = "2026",
            isPublic = isPublic,
            linkedCapabilityIds = linkedSkillIds
        )
        val updated = _caseStudies.value + newCase
        _caseStudies.value = updated
        persistence.saveCaseStudies(updated)
        return newCase
    }

    fun updateCaseStudy(caseStudy: CaseStudy) {
        val updated = _caseStudies.value.map { if (it.id == caseStudy.id) caseStudy else it }
        _caseStudies.value = updated
        persistence.saveCaseStudies(updated)
    }

    fun deleteCaseStudy(caseId: String) {
        val updated = _caseStudies.value.filterNot { it.id == caseId }
        _caseStudies.value = updated
        persistence.saveCaseStudies(updated)
    }

    fun addServiceBlock(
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
    ): ServiceBlock {
        val newBlock = ServiceBlock(
            id = "sb_" + UUID.randomUUID().toString().take(8),
            name = name,
            category = category,
            description = description,
            price = price,
            currency = currency,
            pricingUnit = pricingUnit,
            estimatedWeeks = (durationDays / 7).coerceAtLeast(1),
            durationDays = durationDays,
            deliverables = deliverables,
            technologies = technologies,
            linkedCapabilityIds = linkedCapabilityIds,
            isActive = true
        )
        val updated = _serviceBlocks.value + newBlock
        _serviceBlocks.value = updated
        persistence.saveServiceBlocks(updated)
        return newBlock
    }

    fun updateServiceBlock(block: ServiceBlock) {
        val updated = _serviceBlocks.value.map { if (it.id == block.id) block else it }
        _serviceBlocks.value = updated
        persistence.saveServiceBlocks(updated)
    }

    fun toggleServiceBlockStatus(blockId: String) {
        val updated = _serviceBlocks.value.map {
            if (it.id == blockId) it.copy(isActive = !it.isActive) else it
        }
        _serviceBlocks.value = updated
        persistence.saveServiceBlocks(updated)
    }

    fun deleteServiceBlock(blockId: String) {
        val updated = _serviceBlocks.value.filterNot { it.id == blockId }
        _serviceBlocks.value = updated
        persistence.saveServiceBlocks(updated)
    }

    // -------------------------------------------------------------------------
    // Phase 4: Proposal Builder & PDF Engine
    // -------------------------------------------------------------------------
    fun saveDraftProposal(proposal: Proposal): Proposal {
        val existingIndex = _proposals.value.indexOfFirst { it.id == proposal.id }
        val updated = if (existingIndex >= 0) {
            _proposals.value.toMutableList().apply { set(existingIndex, proposal) }
        } else {
            _proposals.value + proposal
        }
        _proposals.value = updated
        persistence.saveProposals(updated)
        return proposal
    }

    fun submitProposal(
        title: String,
        buyerOrg: Organization,
        items: List<ProposalItem>,
        scope: ProposalScope,
        terms: ProposalTerms,
        discountPercent: Double,
        taxPercent: Double,
        projectCategory: String = "Mobile & Cloud Engineering"
    ): Proposal {
        // Authoritative backend validation of calculations
        val subtotal = items.sumOf { it.totalPrice }
        val discountAmount = subtotal * (discountPercent.coerceIn(0.0, 100.0) / 100.0)
        val taxableSubtotal = subtotal - discountAmount
        val taxAmount = taxableSubtotal * (taxPercent.coerceIn(0.0, 100.0) / 100.0)
        val grandTotal = taxableSubtotal + taxAmount

        val proposalId = "prop_" + UUID.randomUUID().toString().take(8)

        // Version 1 snapshot (immutable)
        val initialVersion = ProposalVersion(
            versionNumber = 1,
            items = items,
            subtotal = subtotal,
            discountPercent = discountPercent,
            taxPercent = taxPercent,
            totalAmount = grandTotal,
            scope = scope,
            terms = terms,
            createdBy = "David Vance (Lead Architect)",
            createdAt = "Just now",
            status = ProposalStatus.SUBMITTED
        )

        val newProposal = Proposal(
            id = proposalId,
            title = title,
            providerOrgId = _organization.value.id,
            providerName = _organization.value.name,
            buyerOrgId = buyerOrg.id,
            buyerName = buyerOrg.name,
            projectCategory = projectCategory,
            startEstimate = "Immediate (Upon Contract Execution)",
            expectedCompletion = "${scope.timelineWeeks} Weeks",
            currentVersion = 1,
            status = ProposalStatus.SUBMITTED,
            currency = "USD",
            subtotal = subtotal,
            discountPercent = discountPercent,
            taxPercent = taxPercent,
            totalAmount = grandTotal,
            items = items,
            scope = scope,
            terms = terms,
            scopeSummary = scope.scopeOfWork.ifBlank { "Turnkey software deliverables with SLA guarantees." },
            versions = listOf(initialVersion),
            lastUpdated = "Just now"
        )

        val updated = listOf(newProposal) + _proposals.value
        _proposals.value = updated
        persistence.saveProposals(updated)
        return newProposal
    }

    fun generatePdfForProposal(proposal: Proposal): File {
        return PdfGenerator.generateProposalPdf(context, proposal)
    }

    companion object {
        @Volatile
        private var instance: AppRepository? = null

        fun getInstance(context: Context): AppRepository {
            return instance ?: synchronized(this) {
                instance ?: AppRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
