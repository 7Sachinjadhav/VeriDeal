package com.verideal.app.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.verideal.app.data.model.*
import com.verideal.app.data.sample.SampleData
import com.verideal.app.util.PdfGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class AppRepository private constructor(private val context: Context) {

    private val persistence = LocalPersistenceManager(context)
    private val ioScope = CoroutineScope(Dispatchers.IO)

    // Firebase instances (safely initialized)
    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w("AppRepository", "FirebaseFirestore not available: ${e.message}")
            null
        }
    }

    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.w("AppRepository", "FirebaseAuth not available: ${e.message}")
            null
        }
    }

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

    init {
        // Authenticate anonymously if needed to satisfy Firestore security rules
        initFirebaseAuth()

        // Attach real-time Firestore listeners
        attachFirestoreRealtimeListeners()
    }

    private fun initFirebaseAuth() {
        try {
            if (auth?.currentUser == null) {
                auth?.signInAnonymously()?.addOnSuccessListener {
                    Log.d("AppRepository", "Firebase authenticated anonymously: ${it.user?.uid}")
                }?.addOnFailureListener {
                    Log.w("AppRepository", "Firebase auth failed: ${it.message}")
                }
            }
        } catch (e: Exception) {
            Log.w("AppRepository", "Auth exception: ${e.message}")
        }
    }

    private fun attachFirestoreRealtimeListeners() {
        val db = firestore ?: return
        val orgId = _organization.value.id

        try {
            // 1. Organization Listener
            db.collection("organizations").document(orgId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("AppRepository", "Org listener error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        val name = snapshot.getString("name") ?: _organization.value.name
                        val tagline = snapshot.getString("tagline") ?: _organization.value.tagline
                        val desc = snapshot.getString("description") ?: _organization.value.description
                        val updated = _organization.value.copy(name = name, tagline = tagline, description = desc)
                        _organization.value = updated
                        persistence.saveOrganization(updated)
                    }
                }

            // 2. Capabilities Listener
            db.collection("organizations").document(orgId).collection("capabilities")
                .addSnapshotListener { snapshots, error ->
                    if (error != null) return@addSnapshotListener
                    if (snapshots != null && !snapshots.isEmpty) {
                        val remoteSkills = snapshots.documents.mapNotNull { doc ->
                            try {
                                val name = doc.getString("name") ?: return@mapNotNull null
                                val category = doc.getString("category") ?: "General"
                                val description = doc.getString("description") ?: ""
                                val profStr = doc.getString("proficiency") ?: "EXPERT"
                                val proficiency = try { ProficiencyLevel.valueOf(profStr) } catch (e: Exception) { ProficiencyLevel.EXPERT }
                                val yearsExp = doc.getLong("yearsExperience")?.toInt() ?: 3
                                val statusStr = doc.getString("status") ?: "SELF_DECLARED"
                                val status = try { VerificationStatus.valueOf(statusStr) } catch (e: Exception) { VerificationStatus.SELF_DECLARED }
                                val evidenceCount = doc.getLong("evidenceDocumentCount")?.toInt() ?: 0

                                SkillItem(
                                    id = doc.id,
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
                                    yearsExperience = yearsExp,
                                    status = status,
                                    evidenceDocumentCount = evidenceCount
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        if (remoteSkills.isNotEmpty()) {
                            _skills.value = remoteSkills
                            persistence.saveSkills(remoteSkills)
                        }
                    }
                }

            // 3. Proposals Listener (Real-time updates between Buyer and Provider)
            db.collection("proposals")
                .addSnapshotListener { snapshots, error ->
                    if (error != null) return@addSnapshotListener
                    if (snapshots != null && !snapshots.isEmpty) {
                        val remoteProposals = snapshots.documents.mapNotNull { doc ->
                            try {
                                val title = doc.getString("title") ?: return@mapNotNull null
                                val providerName = doc.getString("providerName") ?: "PixelCraft Studios"
                                val buyerName = doc.getString("buyerName") ?: "FreshMart Global"
                                val statusStr = doc.getString("status") ?: "SUBMITTED"
                                val status = try { ProposalStatus.valueOf(statusStr) } catch (e: Exception) { ProposalStatus.SUBMITTED }
                                val subtotal = doc.getDouble("subtotal") ?: 0.0
                                val total = doc.getDouble("totalAmount") ?: 0.0
                                val version = doc.getLong("currentVersion")?.toInt() ?: 1

                                Proposal(
                                    id = doc.id,
                                    title = title,
                                    providerOrgId = doc.getString("providerOrgId") ?: orgId,
                                    providerName = providerName,
                                    buyerOrgId = doc.getString("buyerOrgId") ?: "org_freshmart_01",
                                    buyerName = buyerName,
                                    currentVersion = version,
                                    status = status,
                                    subtotal = subtotal,
                                    totalAmount = total,
                                    scopeSummary = doc.getString("scopeSummary") ?: "",
                                    lastUpdated = "Live Cloud Sync"
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        if (remoteProposals.isNotEmpty()) {
                            // Merge remote proposals with existing local list
                            val merged = (remoteProposals + _proposals.value).distinctBy { it.id }
                            _proposals.value = merged
                            persistence.saveProposals(merged)
                        }
                    }
                }
        } catch (e: Exception) {
            Log.w("AppRepository", "Error setting up Firestore listeners: ${e.message}")
        }
    }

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

        // Sync to Cloud Firestore in background
        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(updated.id)?.set(
                    mapOf(
                        "name" to updated.name,
                        "tagline" to updated.tagline,
                        "description" to updated.description,
                        "industry" to updated.industry,
                        "size" to updated.size,
                        "location" to updated.location,
                        "website" to updated.website,
                        "contactEmail" to updated.contactEmail,
                        "contactPhone" to updated.contactPhone,
                        "trustScore" to updated.trustScore
                    ),
                    SetOptions.merge()
                )
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore write failed: ${e.message}")
            }
        }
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

        // Sync to Cloud Firestore
        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("capabilities")?.document(newSkill.id)?.set(
                        mapOf(
                            "name" to newSkill.name,
                            "category" to newSkill.category,
                            "description" to newSkill.description,
                            "proficiency" to newSkill.proficiency.name,
                            "yearsExperience" to newSkill.yearsExperience,
                            "status" to newSkill.status.name,
                            "evidenceDocumentCount" to newSkill.evidenceDocumentCount
                        )
                    )
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore capability write failed: ${e.message}")
            }
        }

        return newSkill
    }

    fun updateSkill(skill: SkillItem) {
        val updated = _skills.value.map { if (it.id == skill.id) skill else it }
        _skills.value = updated
        persistence.saveSkills(updated)

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("capabilities")?.document(skill.id)?.set(
                        mapOf(
                            "name" to skill.name,
                            "category" to skill.category,
                            "description" to skill.description,
                            "proficiency" to skill.proficiency.name,
                            "yearsExperience" to skill.yearsExperience,
                            "status" to skill.status.name,
                            "evidenceDocumentCount" to skill.evidenceDocumentCount
                        ),
                        SetOptions.merge()
                    )
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore capability update failed: ${e.message}")
            }
        }
    }

    fun deleteSkill(skillId: String) {
        val updated = _skills.value.filterNot { it.id == skillId }
        _skills.value = updated
        persistence.saveSkills(updated)

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("capabilities")?.document(skillId)?.delete()
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore capability delete failed: ${e.message}")
            }
        }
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

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("certifications")?.document(newCert.id)?.set(
                        mapOf(
                            "title" to newCert.title,
                            "issuer" to newCert.issuer,
                            "issueYear" to newCert.issueYear,
                            "expirationDate" to newCert.expirationDate,
                            "credentialId" to newCert.credentialId,
                            "status" to newCert.status.name
                        )
                    )
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore cert write failed: ${e.message}")
            }
        }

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

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("certifications")?.document(certId)?.delete()
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore cert delete failed: ${e.message}")
            }
        }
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

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("caseStudies")?.document(newCase.id)?.set(
                        mapOf(
                            "title" to newCase.title,
                            "clientName" to newCase.clientName,
                            "clientIndustry" to newCase.clientIndustry,
                            "problemStatement" to newCase.problemStatement,
                            "solutionDelivered" to newCase.solutionDelivered,
                            "technologies" to newCase.technologies,
                            "duration" to newCase.duration,
                            "measurableOutcome" to newCase.measurableOutcome,
                            "isPublic" to newCase.isPublic
                        )
                    )
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore case study write failed: ${e.message}")
            }
        }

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

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("caseStudies")?.document(caseId)?.delete()
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore case study delete failed: ${e.message}")
            }
        }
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

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("serviceBlocks")?.document(newBlock.id)?.set(
                        mapOf(
                            "name" to newBlock.name,
                            "category" to newBlock.category,
                            "description" to newBlock.description,
                            "price" to newBlock.price,
                            "currency" to newBlock.currency,
                            "pricingUnit" to newBlock.pricingUnit,
                            "durationDays" to newBlock.durationDays,
                            "deliverables" to newBlock.deliverables,
                            "isActive" to newBlock.isActive
                        )
                    )
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore service block write failed: ${e.message}")
            }
        }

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

        ioScope.launch {
            val block = updated.find { it.id == blockId } ?: return@launch
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("serviceBlocks")?.document(blockId)?.update("isActive", block.isActive)
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore service block toggle failed: ${e.message}")
            }
        }
    }

    fun deleteServiceBlock(blockId: String) {
        val updated = _serviceBlocks.value.filterNot { it.id == blockId }
        _serviceBlocks.value = updated
        persistence.saveServiceBlocks(updated)

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(_organization.value.id)
                    ?.collection("serviceBlocks")?.document(blockId)?.delete()
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore service block delete failed: ${e.message}")
            }
        }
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

        // Sync proposal and immutable version 1 to Cloud Firestore
        ioScope.launch {
            try {
                val db = firestore ?: return@launch
                val propDoc = db.collection("proposals").document(proposalId)

                // 1. Write parent proposal
                propDoc.set(
                    mapOf(
                        "proposalId" to proposalId,
                        "title" to newProposal.title,
                        "providerOrgId" to newProposal.providerOrgId,
                        "providerName" to newProposal.providerName,
                        "buyerOrgId" to newProposal.buyerOrgId,
                        "buyerName" to newProposal.buyerName,
                        "projectCategory" to newProposal.projectCategory,
                        "currency" to newProposal.currency,
                        "subtotal" to newProposal.subtotal,
                        "discount" to newProposal.discountPercent,
                        "tax" to newProposal.taxPercent,
                        "totalAmount" to newProposal.totalAmount,
                        "status" to newProposal.status.name,
                        "currentVersion" to 1,
                        "scopeSummary" to newProposal.scopeSummary,
                        "createdAt" to System.currentTimeMillis()
                    )
                )

                // 2. Write immutable version 1 subcollection document
                propDoc.collection("versions").document("v1").set(
                    mapOf(
                        "versionNumber" to 1,
                        "subtotal" to initialVersion.subtotal,
                        "discount" to initialVersion.discountPercent,
                        "tax" to initialVersion.taxPercent,
                        "totalAmount" to initialVersion.totalAmount,
                        "createdBy" to initialVersion.createdBy,
                        "createdAt" to initialVersion.createdAt,
                        "status" to initialVersion.status.name
                    )
                )

                Log.d("AppRepository", "Proposal and Version 1 successfully synced to Cloud Firestore!")
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore proposal write failed: ${e.message}")
            }
        }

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
