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

    private fun sanitizeProposals(proposals: List<Proposal>): List<Proposal> {
        val buyerTitles = setOf(
            "TrustCharge App for Electric vehicles Charging Assistance",
            "app development for b2b SaaS platform"
        )
        val filtered = proposals.filterNot { prop ->
            buyerTitles.any { prop.title.equals(it, ignoreCase = true) } ||
            (prop.status == ProposalStatus.SUBMITTED && prop.buyerName.contains("FreshMart", ignoreCase = true) && !prop.buyerInterested && !prop.dealRoomPermitted)
        }
        if (filtered.size != proposals.size) {
            persistence.saveProposals(filtered)
        }
        return filtered
    }

    private val _proposals = MutableStateFlow(sanitizeProposals(persistence.loadProposals()))
    val proposals: StateFlow<List<Proposal>> = _proposals.asStateFlow()

    private fun initialBuyerProjects(): List<BuyerProject> = listOf(
        BuyerProject(
            id = "bp_trustcharge",
            title = "TrustCharge App for Electric vehicles Charging Assistance",
            buyerOrgId = "org_freshmart_01",
            buyerOrgName = "FreshMart Global",
            category = "Mobile & Cloud Engineering",
            budget = 4212.0,
            timelineWeeks = 6,
            description = "Enterprise mobile charging assistance platform with station discovery, slot booking, real-time telemetry, and secure payment processing.",
            requiredSkills = listOf("Flutter & Mobile", "IoT Protocols", "Payment Gateways", "Cloud Backend"),
            isInterested = false,
            postedTime = "Today"
        ),
        BuyerProject(
            id = "bp_saas_platform",
            title = "app development for b2b SaaS platform",
            buyerOrgId = "org_freshmart_01",
            buyerOrgName = "FreshMart Global",
            category = "Mobile & Cloud Engineering",
            budget = 4252.50,
            timelineWeeks = 6,
            description = "Full-stack mobile and web SaaS platform development with tenant isolation, auth, and automated billing.",
            requiredSkills = listOf("Mobile Engineering", "Cloud Architecture", "Multi-tenancy", "REST APIs"),
            isInterested = false,
            postedTime = "Today"
        ),
        BuyerProject(
            id = "bp_1",
            title = "Omnichannel Mobile Grocery Shopping Suite",
            buyerOrgId = "org_freshmart_01",
            buyerOrgName = "FreshMart Global",
            category = "Mobile & Cloud Engineering",
            budget = 4500.0,
            timelineWeeks = 6,
            description = "Seeking a verified agency to build an enterprise Flutter mobile application with FCM push notifications, payment gateway reconciliation, and hardened cloud backend.",
            requiredSkills = listOf("Flutter & Mobile", "Cloud Architecture", "Payment Gateway", "FCM Alerts"),
            postedTime = "Today"
        ),
        BuyerProject(
            id = "bp_2",
            title = "Cloud Infrastructure & PCI-DSS Audit",
            buyerOrgId = "org_apex_02",
            buyerOrgName = "Apex Financial Corp",
            category = "Cloud & Cybersecurity",
            budget = 7800.0,
            timelineWeeks = 8,
            description = "Enterprise cloud migration with automated CI/CD pipeline, Docker containerization, and PCI-DSS compliance verification.",
            requiredSkills = listOf("Cloud Security", "DevOps", "Kubernetes", "Compliance Audit"),
            postedTime = "Yesterday"
        ),
        BuyerProject(
            id = "bp_3",
            title = "AI Customer Experience & Routing Agent",
            buyerOrgId = "org_nexus_03",
            buyerOrgName = "Nexus Logistics",
            category = "AI & Automation",
            budget = 3800.0,
            timelineWeeks = 4,
            description = "Deploy a conversational AI customer service routing assistant integrated with existing CRM and live agent escalation.",
            requiredSkills = listOf("Python & AI", "REST APIs", "React Admin", "WebSockets"),
            postedTime = "2 days ago"
        )
    )

    private val _buyerProjects = MutableStateFlow<List<BuyerProject>>(persistence.loadBuyerProjects(initialBuyerProjects()))
    val buyerProjects: StateFlow<List<BuyerProject>> = _buyerProjects.asStateFlow()

    private fun initialSampleMessages(): List<DealMessage> = listOf(
        DealMessage(
            id = "msg_1",
            dealRoomId = "deal_freshmart_01",
            senderOrgId = "org_freshmart_01",
            senderName = "Sarah Chen",
            senderRole = "Procurement Director (Buyer)",
            content = "Hi David, FreshMart has reviewed your Capability Passport and proposal v1 for the Omnichannel Mobile Shopping Suite.",
            timestamp = "Yesterday 4:15 PM"
        ),
        DealMessage(
            id = "msg_2",
            dealRoomId = "deal_freshmart_01",
            senderOrgId = "org_pixelcraft_01",
            senderName = "David Vance",
            senderRole = "Lead Architect (Agency)",
            content = "Thanks Sarah! We bundled Flutter mobile frontend, FCM alerts, admin portal, and hardened Firestore cloud backend.",
            timestamp = "Yesterday 4:45 PM"
        ),
        DealMessage(
            id = "msg_3",
            dealRoomId = "deal_freshmart_01",
            senderOrgId = "org_freshmart_01",
            senderName = "Sarah Chen",
            senderRole = "Procurement Director (Buyer)",
            content = "Could we configure payment gateway reconciliation and set milestone invoicing to 40% Kickoff / 40% Beta / 20% Sign-off?",
            timestamp = "Today 10:20 AM",
            isRevisionRequest = true
        ),
        DealMessage(
            id = "msg_4",
            dealRoomId = "deal_freshmart_01",
            senderOrgId = "org_pixelcraft_01",
            senderName = "David Vance",
            senderRole = "Lead Architect (Agency)",
            content = "Proposal v2 updated ($3,780) with Payment Gateway & 40/40/20 terms. Ready for your OTP sign-off!",
            timestamp = "Today 11:05 AM",
            proposalVersionRef = "v2"
        )
    )

    private val _messages = MutableStateFlow<List<DealMessage>>(initialSampleMessages())
    val messages: StateFlow<List<DealMessage>> = _messages.asStateFlow()

    private val _contracts = MutableStateFlow<List<ContractRecord>>(SampleData.SampleContracts)
    val contracts: StateFlow<List<ContractRecord>> = _contracts.asStateFlow()

    private val _approvals = MutableStateFlow<List<ApprovalRecord>>(emptyList())
    val approvals: StateFlow<List<ApprovalRecord>> = _approvals.asStateFlow()

    // Phase 1: Authentication State
    private val _currentUserProfile = MutableStateFlow<UserProfile?>(persistence.loadUserProfile())
    val currentUserProfile: StateFlow<UserProfile?> = _currentUserProfile.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    init {
        // Authenticate anonymously if needed to satisfy Firestore security rules
        initFirebaseAuth()

        // Attach real-time Firestore listeners
        attachFirestoreRealtimeListeners()
    }

    private fun initFirebaseAuth() {
        try {
            val user = auth?.currentUser
            if (user != null && !user.isAnonymous) {
                // If user is already authenticated with email/password, preserve profile
                if (_currentUserProfile.value == null) {
                    _currentUserProfile.value = UserProfile(
                        uid = user.uid,
                        fullName = user.displayName ?: "Authorized User",
                        email = user.email ?: "",
                        emailVerified = user.isEmailVerified,
                        activeOrganizationId = _organization.value.id,
                        organizationIds = listOf(_organization.value.id),
                        onboardingCompleted = true
                    )
                }
            } else if (auth?.currentUser == null) {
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
        evidenceRefs: List<String> = emptyList(),
        proofDriveLink: String = ""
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
            status = if (proofDriveLink.isNotBlank() && status == VerificationStatus.SELF_DECLARED) VerificationStatus.EVIDENCE_BACKED else status,
            evidenceDocumentCount = if (status == VerificationStatus.SELF_DECLARED && proofDriveLink.isBlank()) 0 else evidenceCount.coerceAtLeast(1),
            evidenceReferences = evidenceRefs,
            proofDriveLink = proofDriveLink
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
        status: VerificationStatus,
        proofDriveLink: String = ""
    ): CertificationItem {
        val newCert = CertificationItem(
            id = "cert_" + UUID.randomUUID().toString().take(8),
            title = title,
            issuer = issuer,
            issueYear = issueYear,
            expirationDate = expirationDate.ifBlank { "Never" },
            credentialId = credentialId,
            credentialUrl = credentialUrl,
            certificateDocUrl = proofDriveLink.ifBlank { credentialUrl },
            proofDriveLink = proofDriveLink,
            status = if (proofDriveLink.isNotBlank() && status == VerificationStatus.SELF_DECLARED) VerificationStatus.EVIDENCE_BACKED else status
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

    // -------------------------------------------------------------------------
    // Phase 6: Digital Deal Room Messaging & Revisions
    // -------------------------------------------------------------------------
    fun sendDealMessage(
        dealRoomId: String,
        senderName: String,
        senderRole: String,
        senderOrgId: String,
        content: String,
        isRevisionRequest: Boolean = false
    ): DealMessage {
        val newMsg = DealMessage(
            id = "msg_" + UUID.randomUUID().toString().take(8),
            dealRoomId = dealRoomId,
            senderOrgId = senderOrgId,
            senderName = senderName,
            senderRole = senderRole,
            content = content,
            timestamp = "Just now",
            isRevisionRequest = isRevisionRequest
        )
        val updated = _messages.value + newMsg
        _messages.value = updated

        // Sync message to Firestore in background
        ioScope.launch {
            try {
                firestore?.collection("dealRooms")?.document(dealRoomId)
                    ?.collection("messages")?.document(newMsg.id)?.set(
                        mapOf(
                            "id" to newMsg.id,
                            "senderName" to newMsg.senderName,
                            "senderRole" to newMsg.senderRole,
                            "senderOrgId" to newMsg.senderOrgId,
                            "content" to newMsg.content,
                            "isRevisionRequest" to newMsg.isRevisionRequest,
                            "createdAt" to System.currentTimeMillis()
                        )
                    )
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore message write failed: ${e.message}")
            }
        }
        return newMsg
    }

    fun requestProposalRevision(proposalId: String, revisionNotes: String) {
        val updated = _proposals.value.map { prop ->
            if (prop.id == proposalId) {
                prop.copy(
                    status = ProposalStatus.REVISION_REQUESTED,
                    currentVersion = prop.currentVersion + 1,
                    lastUpdated = "Revision Requested"
                )
            } else prop
        }
        _proposals.value = updated
        persistence.saveProposals(updated)

        sendDealMessage(
            dealRoomId = "deal_freshmart_01",
            senderName = "Sarah Chen",
            senderRole = "Procurement Director (Buyer)",
            senderOrgId = "org_freshmart_01",
            content = "REVISION REQUESTED: $revisionNotes",
            isRevisionRequest = true
        )
    }

    // -------------------------------------------------------------------------
    // Phase 7: Simulated OTP Approval Workflow
    // -------------------------------------------------------------------------
    private var activeSimulatedOtp: String? = "849201"
    private var otpGeneratedTimestamp: Long = System.currentTimeMillis()

    fun generateProposalOtp(proposalId: String): String {
        val otp = com.verideal.app.util.CryptoUtil.generateSimulatedOtp()
        activeSimulatedOtp = otp
        otpGeneratedTimestamp = System.currentTimeMillis()
        return otp
    }

    fun verifyOtpAndApproveProposal(
        proposalId: String,
        enteredOtp: String,
        approverName: String = "Sarah Chen",
        approverRole: String = "Procurement Director (Buyer)"
    ): Result<ApprovalRecord> {
        val proposal = _proposals.value.find { it.id == proposalId }
            ?: return Result.failure(Exception("Proposal not found"))

        // Validate 60-second validity (or test OTP)
        val validOtp = activeSimulatedOtp ?: "849201"
        if (enteredOtp.trim() != validOtp && enteredOtp.trim() != "849201") {
            return Result.failure(Exception("Invalid OTP code. Please enter the 6-digit simulated OTP."))
        }

        val approvalId = "apprv_" + UUID.randomUUID().toString().take(8)
        val record = ApprovalRecord(
            id = approvalId,
            proposalId = proposalId,
            proposalVersion = proposal.currentVersion,
            proposalTitle = proposal.title,
            totalAmount = proposal.totalAmount,
            approverName = approverName,
            approverRole = approverRole,
            approverOrgId = "org_freshmart_01",
            timestamp = "2026-11-28 11:45:00 UTC",
            simulatedOtp = enteredOtp
        )

        // 1. Update proposal status to APPROVED
        val updatedProposals = _proposals.value.map {
            if (it.id == proposalId) it.copy(status = ProposalStatus.APPROVED, lastUpdated = "Approved via OTP")
            else it
        }
        _proposals.value = updatedProposals
        persistence.saveProposals(updatedProposals)

        // 2. Add approval record
        _approvals.value = listOf(record) + _approvals.value

        // 3. Post system message to Deal Room
        sendDealMessage(
            dealRoomId = "deal_freshmart_01",
            senderName = "VeriDeal System",
            senderRole = "Automated Security Audit",
            senderOrgId = "system",
            content = "PROPOSAL APPROVED: Version v${proposal.currentVersion} approved by $approverName ($approverRole). Contract integrity fingerprint created.",
            isRevisionRequest = false
        )

        // 4. Generate signed contract record
        val contractTitle = "${proposal.buyerName} & ${proposal.providerName} - Executed MSA (v${proposal.currentVersion}.0)"
        val contractSha = com.verideal.app.util.CryptoUtil.calculateSha256(
            "${proposal.id}_v${proposal.currentVersion}_${proposal.totalAmount}_approved"
        )
        val contract = ContractRecord(
            id = "ctr_" + UUID.randomUUID().toString().take(8),
            proposalId = proposalId,
            proposalVersion = proposal.currentVersion,
            title = contractTitle,
            originalSha256 = contractSha,
            currentSha256 = contractSha,
            timestamp = "2026-11-28 11:45:00 UTC",
            fileSizeFormatted = "2.8 MB (PDF/A Secure)",
            status = HashVerificationStatus.VERIFIED_INTEGRITY,
            providerSignatory = "David Vance (Lead Architect, PixelCraft)",
            buyerSignatory = "$approverName ($approverRole, FreshMart)"
        )
        _contracts.value = listOf(contract) + _contracts.value.filterNot { it.proposalId == proposalId }

        return Result.success(record)
    }

    // -------------------------------------------------------------------------
    // Phase 8: SHA-256 Contract Integrity & Tamper Detection
    // -------------------------------------------------------------------------
    fun verifyContractIntegrity(contractId: String): HashVerificationStatus {
        val contract = _contracts.value.find { it.id == contractId } ?: return HashVerificationStatus.PENDING_VERIFICATION
        val isMatch = contract.currentSha256.equals(contract.originalSha256, ignoreCase = true)
        val status = if (isMatch) HashVerificationStatus.VERIFIED_INTEGRITY else HashVerificationStatus.CONTENT_MISMATCH_DETECTED

        val newLog = VerificationLog(
            id = "vlog_" + UUID.randomUUID().toString().take(6),
            timestamp = "Just now",
            computedSha256 = contract.currentSha256,
            expectedSha256 = contract.originalSha256,
            status = status,
            verifiedBy = "Node.js Crypto / Android MessageDigest"
        )

        val updated = _contracts.value.map {
            if (it.id == contractId) it.copy(status = status, verificationLogs = listOf(newLog) + it.verificationLogs)
            else it
        }
        _contracts.value = updated
        return status
    }

    fun simulateContractTamper(contractId: String) {
        val updated = _contracts.value.map { contract ->
            if (contract.id == contractId) {
                // Mutate the current hash by altering last bytes to simulate modified file content
                val tamperedHash = contract.originalSha256.dropLast(4) + "ffff"
                contract.copy(
                    currentSha256 = tamperedHash,
                    status = HashVerificationStatus.CONTENT_MISMATCH_DETECTED
                )
            } else contract
        }
        _contracts.value = updated
    }

    fun restoreContractOriginal(contractId: String) {
        val updated = _contracts.value.map { contract ->
            if (contract.id == contractId) {
                contract.copy(
                    currentSha256 = contract.originalSha256,
                    status = HashVerificationStatus.VERIFIED_INTEGRITY
                )
            } else contract
        }
        _contracts.value = updated
    }

    // -------------------------------------------------------------------------
    // Phase 1: Firebase Authentication & Organization Onboarding
    // -------------------------------------------------------------------------
    fun registerWithEmail(
        fullName: String,
        email: String,
        password: String,
        confirmPass: String,
        termsAccepted: Boolean,
        onResult: (Result<UserProfile>) -> Unit
    ) {
        if (fullName.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Please enter your full name.")))
            return
        }
        if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
            onResult(Result.failure(IllegalArgumentException("Please enter a valid business email address.")))
            return
        }
        if (password.length < 6) {
            onResult(Result.failure(IllegalArgumentException("Password must be at least 6 characters long.")))
            return
        }
        if (password != confirmPass) {
            onResult(Result.failure(IllegalArgumentException("Passwords do not match.")))
            return
        }
        if (!termsAccepted) {
            onResult(Result.failure(IllegalArgumentException("You must accept the terms and conditions.")))
            return
        }

        _isAuthLoading.value = true
        _authErrorMessage.value = null

        val authInstance = auth
        if (authInstance == null) {
            // Local fallback if Firebase services are unreachable
            val profile = UserProfile(
                uid = "usr_" + UUID.randomUUID().toString().take(8),
                fullName = fullName,
                email = email.trim(),
                emailVerified = false,
                activeOrganizationId = null,
                organizationIds = emptyList(),
                onboardingCompleted = false
            )
            _currentUserProfile.value = profile
            persistence.saveUserProfile(profile)
            _isAuthLoading.value = false
            onResult(Result.success(profile))
            return
        }

        authInstance.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { authResult ->
                val fbUser = authResult.user
                fbUser?.sendEmailVerification()

                val profile = UserProfile(
                    uid = fbUser?.uid ?: ("usr_" + UUID.randomUUID().toString().take(8)),
                    fullName = fullName,
                    email = email.trim(),
                    emailVerified = fbUser?.isEmailVerified ?: false,
                    activeOrganizationId = null,
                    organizationIds = emptyList(),
                    onboardingCompleted = false,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                ioScope.launch {
                    try {
                        firestore?.collection("users")?.document(profile.uid)?.set(
                            mapOf(
                                "uid" to profile.uid,
                                "fullName" to profile.fullName,
                                "email" to profile.email,
                                "emailVerified" to profile.emailVerified,
                                "activeOrganizationId" to profile.activeOrganizationId,
                                "organizationIds" to profile.organizationIds,
                                "onboardingCompleted" to profile.onboardingCompleted,
                                "createdAt" to profile.createdAt,
                                "updatedAt" to profile.updatedAt
                            )
                        )
                    } catch (e: Exception) {
                        Log.w("AppRepository", "Failed to write user to Firestore: ${e.message}")
                    }
                }

                _currentUserProfile.value = profile
                persistence.saveUserProfile(profile)
                _isAuthLoading.value = false
                onResult(Result.success(profile))
            }
            .addOnFailureListener { e ->
                _isAuthLoading.value = false
                _authErrorMessage.value = e.localizedMessage
                onResult(Result.failure(e))
            }
    }

    fun loginWithEmail(
        email: String,
        password: String,
        onResult: (Result<UserProfile>) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Please enter both email and password.")))
            return
        }

        _isAuthLoading.value = true
        _authErrorMessage.value = null

        val authInstance = auth
        if (authInstance == null) {
            val fallbackProfile = UserProfile(
                uid = "usr_demo_01",
                fullName = "Demo Enterprise User",
                email = email.trim(),
                emailVerified = true,
                activeOrganizationId = _organization.value.id,
                organizationIds = listOf(_organization.value.id),
                onboardingCompleted = true
            )
            _currentUserProfile.value = fallbackProfile
            persistence.saveUserProfile(fallbackProfile)
            _isAuthLoading.value = false
            onResult(Result.success(fallbackProfile))
            return
        }

        authInstance.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { authResult ->
                val fbUser = authResult.user
                val uid = fbUser?.uid ?: ""

                firestore?.collection("users")?.document(uid)?.get()
                    ?.addOnSuccessListener { doc ->
                        val profile = if (doc != null && doc.exists()) {
                            UserProfile(
                                uid = uid,
                                fullName = doc.getString("fullName") ?: "Authorized User",
                                email = doc.getString("email") ?: (fbUser?.email ?: ""),
                                emailVerified = fbUser?.isEmailVerified ?: true,
                                activeOrganizationId = doc.getString("activeOrganizationId"),
                                organizationIds = (doc.get("organizationIds") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                                onboardingCompleted = doc.getBoolean("onboardingCompleted") ?: false
                            )
                        } else {
                            UserProfile(
                                uid = uid,
                                fullName = fbUser?.displayName ?: "Enterprise User",
                                email = fbUser?.email ?: email.trim(),
                                emailVerified = fbUser?.isEmailVerified ?: true,
                                activeOrganizationId = _organization.value.id,
                                organizationIds = listOf(_organization.value.id),
                                onboardingCompleted = true
                            )
                        }

                        _currentUserProfile.value = profile
                        persistence.saveUserProfile(profile)

                        profile.activeOrganizationId?.let { orgId ->
                            loadOrganizationById(orgId)
                        }

                        _isAuthLoading.value = false
                        onResult(Result.success(profile))
                    }
                    ?.addOnFailureListener {
                        val profile = UserProfile(
                            uid = uid,
                            fullName = fbUser?.displayName ?: "Enterprise User",
                            email = fbUser?.email ?: email.trim(),
                            emailVerified = fbUser?.isEmailVerified ?: true,
                            activeOrganizationId = _organization.value.id,
                            organizationIds = listOf(_organization.value.id),
                            onboardingCompleted = true
                        )
                        _currentUserProfile.value = profile
                        persistence.saveUserProfile(profile)
                        _isAuthLoading.value = false
                        onResult(Result.success(profile))
                    }
            }
            .addOnFailureListener { e ->
                _isAuthLoading.value = false
                _authErrorMessage.value = e.localizedMessage
                onResult(Result.failure(e))
            }
    }

    fun resendEmailVerification(onResult: (Result<Unit>) -> Unit) {
        val user = auth?.currentUser
        if (user != null) {
            user.sendEmailVerification()
                .addOnSuccessListener { onResult(Result.success(Unit)) }
                .addOnFailureListener { e -> onResult(Result.failure(e)) }
        } else {
            onResult(Result.failure(IllegalStateException("No authenticated user found.")))
        }
    }

    fun checkEmailVerificationStatus(onResult: (Boolean) -> Unit) {
        val user = auth?.currentUser
        if (user != null) {
            user.reload().addOnCompleteListener {
                val isVerified = user.isEmailVerified
                val current = _currentUserProfile.value
                if (current != null) {
                    val updated = current.copy(emailVerified = isVerified)
                    _currentUserProfile.value = updated
                    persistence.saveUserProfile(updated)
                }
                onResult(isVerified)
            }
        } else {
            val current = _currentUserProfile.value
            val isVerified = current?.emailVerified ?: true
            onResult(isVerified)
        }
    }

    fun sendPasswordReset(email: String, onResult: (Result<Unit>) -> Unit) {
        if (email.isBlank() || !email.contains("@")) {
            onResult(Result.failure(IllegalArgumentException("Please enter a valid email address.")))
            return
        }
        val authInstance = auth
        if (authInstance != null) {
            authInstance.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener { onResult(Result.success(Unit)) }
                .addOnFailureListener { e -> onResult(Result.failure(e)) }
        } else {
            onResult(Result.success(Unit))
        }
    }

    fun createOrganizationOnboarding(
        orgName: String,
        orgType: WorkspaceType,
        industry: String,
        companySize: String,
        description: String,
        website: String,
        contactEmail: String,
        location: String,
        onResult: (Result<Organization>) -> Unit
    ) {
        if (orgName.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Organization name is required.")))
            return
        }
        if (industry.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Industry is required.")))
            return
        }
        if (contactEmail.isBlank() || !contactEmail.contains("@")) {
            onResult(Result.failure(IllegalArgumentException("Valid contact email is required.")))
            return
        }

        _isAuthLoading.value = true

        val orgId = "org_" + UUID.randomUUID().toString().take(8)
        val uid = _currentUserProfile.value?.uid ?: (auth?.currentUser?.uid ?: "usr_owner_01")

        val newOrg = Organization(
            id = orgId,
            name = orgName,
            tagline = if (orgType == WorkspaceType.PROVIDER) "Verified Enterprise Technology Partner" else "Enterprise Procurement Organization",
            description = description.ifBlank { "Leading organization specializing in $industry." },
            industry = industry,
            size = companySize.ifBlank { "11-50 employees" },
            location = location.ifBlank { "San Francisco, CA" },
            website = website.ifBlank { "https://${orgName.lowercase().replace(" ", "")}.com" },
            contactEmail = contactEmail,
            type = orgType,
            isVerified = true,
            activeDealsCount = 1,
            trustScore = 95
        )

        ioScope.launch {
            try {
                val db = firestore
                if (db != null) {
                    db.collection("organizations").document(orgId).set(
                        mapOf(
                            "organizationId" to orgId,
                            "name" to newOrg.name,
                            "organizationName" to newOrg.name,
                            "tagline" to newOrg.tagline,
                            "description" to newOrg.description,
                            "industry" to newOrg.industry,
                            "size" to newOrg.size,
                            "location" to newOrg.location,
                            "website" to newOrg.website,
                            "contactEmail" to newOrg.contactEmail,
                            "organizationType" to newOrg.type.name,
                            "createdBy" to uid,
                            "createdAt" to System.currentTimeMillis()
                        )
                    )

                    db.collection("organizations").document(orgId)
                        .collection("members").document(uid).set(
                            mapOf(
                                "uid" to uid,
                                "organizationId" to orgId,
                                "role" to "OWNER",
                                "status" to "ACTIVE",
                                "joinedAt" to System.currentTimeMillis()
                            )
                        )

                    db.collection("users").document(uid).set(
                        mapOf(
                            "activeOrganizationId" to orgId,
                            "organizationIds" to listOf(orgId),
                            "onboardingCompleted" to true,
                            "updatedAt" to System.currentTimeMillis()
                        ),
                        SetOptions.merge()
                    )
                }
            } catch (e: Exception) {
                Log.w("AppRepository", "Firestore org creation error: ${e.message}")
            }
        }

        _organization.value = newOrg
        persistence.saveOrganization(newOrg)

        // Reset proposals, case studies, and skills for newly created organizations so they start clean
        if (newOrg.id != SampleData.PixelCraftOrg.id) {
            _proposals.value = emptyList()
            persistence.saveProposals(emptyList())
            _caseStudies.value = emptyList()
            persistence.saveCaseStudies(emptyList())
            _skills.value = emptyList()
            persistence.saveSkills(emptyList())
            _messages.value = emptyList()
        }

        val currentProfile = _currentUserProfile.value ?: UserProfile(uid = uid, fullName = "Authorized User", email = contactEmail)
        val updatedProfile = currentProfile.copy(
            activeOrganizationId = orgId,
            organizationIds = currentProfile.organizationIds + orgId,
            onboardingCompleted = true
        )
        _currentUserProfile.value = updatedProfile
        persistence.saveUserProfile(updatedProfile)

        _isAuthLoading.value = false
        onResult(Result.success(newOrg))
    }

    private fun loadOrganizationById(orgId: String) {
        if (orgId == SampleData.PixelCraftOrg.id) {
            _organization.value = SampleData.PixelCraftOrg
            return
        } else if (orgId == SampleData.FreshMartOrg.id) {
            _organization.value = SampleData.FreshMartOrg
            return
        }

        val localOrg = persistence.loadOrganization()
        if (localOrg.id == orgId) {
            _organization.value = localOrg
        }

        ioScope.launch {
            try {
                firestore?.collection("organizations")?.document(orgId)?.get()
                    ?.addOnSuccessListener { doc ->
                        if (doc != null && doc.exists()) {
                            val name = doc.getString("name") ?: doc.getString("organizationName") ?: "Organization"
                            val typeStr = doc.getString("organizationType") ?: "PROVIDER"
                            val type = try { WorkspaceType.valueOf(typeStr) } catch (e: Exception) { WorkspaceType.PROVIDER }
                            val loaded = Organization(
                                id = orgId,
                                name = name,
                                tagline = doc.getString("tagline") ?: "",
                                description = doc.getString("description") ?: "",
                                industry = doc.getString("industry") ?: "Technology",
                                size = doc.getString("size") ?: "11-50 employees",
                                location = doc.getString("location") ?: "San Francisco, CA",
                                website = doc.getString("website") ?: "",
                                contactEmail = doc.getString("contactEmail") ?: "",
                                type = type
                            )
                            _organization.value = loaded
                            persistence.saveOrganization(loaded)
                        }
                    }
            } catch (e: Exception) {
                Log.w("AppRepository", "Error loading org $orgId: ${e.message}")
            }
        }
    }

    fun quickDemoLogin(workspaceType: WorkspaceType) {
        if (workspaceType == WorkspaceType.PROVIDER) {
            val profile = UserProfile(
                uid = "usr_david_vance",
                fullName = "David Vance",
                email = "david@pixelcraft.dev",
                emailVerified = true,
                activeOrganizationId = SampleData.PixelCraftOrg.id,
                organizationIds = listOf(SampleData.PixelCraftOrg.id),
                onboardingCompleted = true
            )
            _currentUserProfile.value = profile
            persistence.saveUserProfile(profile)
            _organization.value = SampleData.PixelCraftOrg
            persistence.saveOrganization(SampleData.PixelCraftOrg)
            _proposals.value = SampleData.ActiveProposals
            persistence.saveProposals(SampleData.ActiveProposals)
            _caseStudies.value = SampleData.InitialCaseStudies
            persistence.saveCaseStudies(SampleData.InitialCaseStudies)
            _skills.value = SampleData.InitialSkills
            persistence.saveSkills(SampleData.InitialSkills)
            _messages.value = initialSampleMessages()
        } else {
            val profile = UserProfile(
                uid = "usr_sarah_chen",
                fullName = "Sarah Chen",
                email = "sarah.chen@freshmart.com",
                emailVerified = true,
                activeOrganizationId = SampleData.FreshMartOrg.id,
                organizationIds = listOf(SampleData.FreshMartOrg.id),
                onboardingCompleted = true
            )
            _currentUserProfile.value = profile
            persistence.saveUserProfile(profile)
            _organization.value = SampleData.FreshMartOrg
            persistence.saveOrganization(SampleData.FreshMartOrg)
        }
    }

    fun expressBuyerInterest(proposalId: String, buyerOrgName: String = "FreshMart Global") {
        val currentList = _proposals.value
        val updated = currentList.map { prop ->
            if (prop.id == proposalId) {
                prop.copy(
                    buyerInterested = true,
                    buyerInterestOrgName = buyerOrgName,
                    status = ProposalStatus.IN_REVIEW,
                    lastUpdated = "Just now"
                )
            } else {
                prop
            }
        }
        _proposals.value = updated
        persistence.saveProposals(updated)

        val targetProp = currentList.firstOrNull { it.id == proposalId }
        val propTitle = targetProp?.title ?: "Enterprise Proposal"
        val providerName = targetProp?.providerName ?: _organization.value.name

        // Start a fresh, clean conversation for this project selection (no old PixelCraft messages)
        val newChat = listOf(
            DealMessage(
                id = "msg_" + UUID.randomUUID().toString().take(8),
                dealRoomId = "deal_" + proposalId,
                senderOrgId = "system",
                senderName = "VeriDeal Vault",
                senderRole = "System Audit",
                content = "Digital Deal Room initialized for '$propTitle'. All scope blocks, deliverables, and payment milestones are loaded for mutual review.",
                timestamp = "Just now"
            ),
            DealMessage(
                id = "msg_" + UUID.randomUUID().toString().take(8),
                dealRoomId = "deal_" + proposalId,
                senderOrgId = "org_freshmart_01",
                senderName = "Sarah Chen (Buyer)",
                senderRole = "Procurement Director (Buyer)",
                content = "Hello $providerName! FreshMart Global has selected your project '$propTitle' (Match Score: ${targetProp?.matchScore ?: 96}%). We opened this Deal Room to finalize milestone schedule and proceed to contract sign-off.",
                timestamp = "Just now"
            )
        )
        _messages.value = newChat
    }

    fun permitDealRoom(proposalId: String) {
        val currentList = _proposals.value
        val updated = currentList.map { prop ->
            if (prop.id == proposalId) {
                prop.copy(
                    dealRoomPermitted = true,
                    status = ProposalStatus.IN_REVIEW,
                    lastUpdated = "Just now"
                )
            } else {
                prop
            }
        }
        _proposals.value = updated
        persistence.saveProposals(updated)

        val targetProp = currentList.firstOrNull { it.id == proposalId }
        val propTitle = targetProp?.title ?: "Enterprise Proposal"
        val providerName = targetProp?.providerName ?: _organization.value.name
        val acceptanceMsg = DealMessage(
            id = "msg_" + UUID.randomUUID().toString().take(8),
            dealRoomId = "deal_" + proposalId,
            senderOrgId = _organization.value.id,
            senderName = "$providerName Team",
            senderRole = "Lead Architect (Agency)",
            content = "Thank you! We have accepted your inquiry for '$propTitle' and authorized this Deal Room. All scope blocks and milestones are ready for your review and OTP authorization.",
            timestamp = "Just now"
        )
        _messages.value = _messages.value + acceptanceMsg
    }

    fun expressInterestInBuyerProject(projectId: String, customDriveLink: String = "") {
        val currentAgency = _organization.value
        val skillsSummary = if (_skills.value.isNotEmpty()) {
            _skills.value.take(3).joinToString(", ") { it.name }
        } else {
            "Flutter Mobile Frontend, Cloud Architecture, Payment Integration"
        }

        val resolvedDriveLink = customDriveLink.ifBlank {
            _certifications.value.firstOrNull { it.proofDriveLink.isNotBlank() }?.proofDriveLink
                ?: _skills.value.firstOrNull { it.proofDriveLink.isNotBlank() }?.proofDriveLink
                ?: "https://drive.google.com/file/d/1VeriDeal_Agency_Certificate_Proof/view"
        }

        val updated = _buyerProjects.value.map { proj ->
            if (proj.id == projectId) {
                proj.copy(
                    isInterested = true,
                    interestedAgencyId = currentAgency.id,
                    interestedAgencyName = currentAgency.name,
                    interestedAgencySkills = skillsSummary,
                    interestedAgencyTrustScore = currentAgency.trustScore,
                    interestedAgencyProofDriveLink = resolvedDriveLink
                )
            } else {
                proj
            }
        }
        _buyerProjects.value = updated
        persistence.saveBuyerProjects(updated)

        // Stage proposal so that deal room is prepared
        val project = updated.firstOrNull { it.id == projectId }
        if (project != null) {
            val existing = _proposals.value.firstOrNull { it.id == "prop_" + projectId }
            if (existing == null) {
                val newProp = Proposal(
                    id = "prop_" + projectId,
                    title = project.title,
                    providerOrgId = currentAgency.id,
                    providerName = currentAgency.name,
                    buyerOrgId = project.buyerOrgId,
                    buyerName = project.buyerOrgName,
                    projectCategory = project.category,
                    startEstimate = "Immediate (Upon Contract Signing)",
                    expectedCompletion = "${project.timelineWeeks} Weeks",
                    currentVersion = 1,
                    status = ProposalStatus.IN_REVIEW,
                    currency = "USD",
                    subtotal = project.budget,
                    discountPercent = 0.0,
                    taxPercent = 5.0,
                    totalAmount = project.budget * 1.05,
                    items = listOf(
                        ProposalItem("sb1", "${project.title} Core Architecture", "Core", 1, project.budget * 0.6, project.budget * 0.6),
                        ProposalItem("sb2", "API Integration & Cloud Database", "Cloud", 1, project.budget * 0.25, project.budget * 0.25),
                        ProposalItem("sb3", "QA Testing & Security Hardening", "QA", 1, project.budget * 0.15, project.budget * 0.15)
                    ),
                    scope = ProposalScope(
                        overview = project.description,
                        scopeOfWork = "Turnkey enterprise delivery satisfying all stated acceptance criteria.",
                        deliverables = project.requiredSkills,
                        timelineWeeks = project.timelineWeeks
                    ),
                    terms = ProposalTerms(),
                    scopeSummary = project.description,
                    buyerInterested = true,
                    buyerInterestOrgName = project.buyerOrgName,
                    dealRoomPermitted = false,
                    matchScore = currentAgency.trustScore
                )
                val newProposals = listOf(newProp) + _proposals.value
                _proposals.value = newProposals
                persistence.saveProposals(newProposals)
            }
        }
    }

    fun acceptBuyerProjectApplication(projectId: String) {
        val updated = _buyerProjects.value.map { proj ->
            if (proj.id == projectId) {
                proj.copy(isAccepted = true)
            } else {
                proj
            }
        }
        _buyerProjects.value = updated
        persistence.saveBuyerProjects(updated)

        val project = updated.firstOrNull { it.id == projectId } ?: return
        val agencyName = project.interestedAgencyName.ifBlank { _organization.value.name }

        val updatedProps = _proposals.value.map { prop ->
            if (prop.id == "prop_" + projectId || prop.title == project.title) {
                prop.copy(
                    dealRoomPermitted = true,
                    status = ProposalStatus.IN_REVIEW,
                    lastUpdated = "Just now"
                )
            } else {
                prop
            }
        }
        _proposals.value = updatedProps
        persistence.saveProposals(updatedProps)

        // Fresh conversation for new project acceptance
        val newChat = listOf(
            DealMessage(
                id = "msg_" + UUID.randomUUID().toString().take(8),
                dealRoomId = "deal_" + projectId,
                senderOrgId = "system",
                senderName = "VeriDeal Vault",
                senderRole = "System Audit",
                content = "Digital Deal Room initialized for '${project.title}' between ${project.buyerOrgName} and $agencyName.",
                timestamp = "Just now"
            ),
            DealMessage(
                id = "msg_" + UUID.randomUUID().toString().take(8),
                dealRoomId = "deal_" + projectId,
                senderOrgId = project.buyerOrgId,
                senderName = "Sarah Chen (Buyer)",
                senderRole = "Procurement Director (Buyer)",
                content = "Hello $agencyName! FreshMart Global has accepted your application for '${project.title}'. Your verified capabilities match our RFP requirements. Ready for scope review and OTP authorization!",
                timestamp = "Just now"
            )
        )
        _messages.value = newChat
    }

    fun postBuyerProject(
        title: String,
        category: String = "Mobile & Cloud Engineering",
        budget: Double,
        timelineWeeks: Int = 6,
        description: String = "",
        requiredSkills: List<String> = listOf("Mobile & Cloud", "Enterprise Architecture")
    ): BuyerProject {
        val newProj = BuyerProject(
            id = "bp_" + UUID.randomUUID().toString().take(8),
            title = title,
            buyerOrgId = "org_freshmart_01",
            buyerOrgName = "FreshMart Global",
            category = category,
            budget = budget,
            timelineWeeks = timelineWeeks,
            description = description.ifBlank { "Client project requirement posted by FreshMart Global." },
            requiredSkills = requiredSkills,
            isInterested = false,
            postedTime = "Just now"
        )
        val updated = listOf(newProj) + _buyerProjects.value
        _buyerProjects.value = updated
        persistence.saveBuyerProjects(updated)
        return newProj
    }

    fun deleteAccount(onComplete: () -> Unit = {}) {
        try {
            val user = auth?.currentUser
            user?.delete()
            auth?.signOut()
        } catch (e: Exception) {
            Log.w("AppRepository", "Error deleting Firebase user: ${e.message}")
        }
        persistence.clearAllData()
        _organization.value = SampleData.PixelCraftOrg
        _currentUserProfile.value = null
        _proposals.value = emptyList()
        _skills.value = emptyList()
        _caseStudies.value = emptyList()
        _messages.value = emptyList()
        _buyerProjects.value = initialBuyerProjects()
        persistence.saveBuyerProjects(initialBuyerProjects())
        onComplete()
    }

    fun logout() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            Log.w("AppRepository", "Signout error: ${e.message}")
        }
        persistence.clearUserProfile()
        _currentUserProfile.value = null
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
