package com.verideal.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.verideal.app.data.model.*
import com.verideal.app.data.repository.AppRepository
import com.verideal.app.data.sample.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class ProposalBuilderViewModel(private val repository: AppRepository) : ViewModel() {

    val proposals = repository.proposals
    val availableServiceBlocks = repository.serviceBlocks

    // Guided Workflow Step (1 to 6)
    // 1: Basic Info, 2: Select Blocks, 3: Pricing Breakdown, 4: Scope, 5: Terms, 6: Preview & Submit
    var currentStep = MutableStateFlow(1)

    // Step 1: Basic Info
    var proposalTitle = MutableStateFlow("Omnichannel Mobile & Cloud Infrastructure Suite")
    var selectedBuyer = MutableStateFlow<Organization>(SampleData.FreshMartOrg)
    var projectCategory = MutableStateFlow("Mobile & Cloud Engineering")
    var projectDescription = MutableStateFlow("Complete turnkey enterprise development covering mobile shopping frontend, FCM alerts, admin dashboard, and scalable cloud database.")
    var timelineWeeks = MutableStateFlow(6)

    // Step 2 & 3: Selected Blocks & Quantities
    var selectedLineItems = MutableStateFlow<List<ProposalItem>>(
        listOf(
            ProposalItem("sb1", "Flutter Mobile Application", "Mobile Engineering", 1, 2000.0, 2000.0),
            ProposalItem("sb2", "Push Notification Integration", "Cloud Computing", 1, 500.0, 500.0),
            ProposalItem("sb3", "Admin Dashboard Development", "Web & Admin", 1, 800.0, 800.0),
            ProposalItem("sb4", "Cloud Deployment", "Cloud Computing", 1, 300.0, 300.0)
        )
    )

    // Pricing Calculations
    var discountPercent = MutableStateFlow(0.0)
    var taxPercent = MutableStateFlow(5.0)

    val subtotal: Double
        get() = selectedLineItems.value.sumOf { it.totalPrice }

    val discountAmount: Double
        get() = subtotal * (discountPercent.value / 100.0)

    val taxableSubtotal: Double
        get() = subtotal - discountAmount

    val taxAmount: Double
        get() = taxableSubtotal * (taxPercent.value / 100.0)

    val grandTotal: Double
        get() = taxableSubtotal + taxAmount

    // Step 4: Scope of Work
    var scopeOverview = MutableStateFlow("End-to-end architecture, mobile UI implementation, Firestore backend, and staging validation.")
    var scopeDeliverables = MutableStateFlow(
        listOf(
            "Production-ready mobile builds (Android APK/AAB)",
            "Web Admin Dashboard console",
            "Real-time FCM push notification pipeline",
            "Hardened Firestore security rules & index configs",
            "Technical architecture documentation & handover"
        )
    )

    // Step 5: Terms & Conditions
    var paymentTerms = MutableStateFlow(
        listOf("40% Upfront Kickoff", "40% Beta Delivery", "20% Final Sign-off")
    )
    var validityDays = MutableStateFlow(30)
    var revisionPolicy = MutableStateFlow("Up to 2 revision rounds within Deal Room")

    // Step 6: Generated PDF state
    var generatedPdfFile = MutableStateFlow<File?>(null)
    var submissionSuccessProposal = MutableStateFlow<Proposal?>(null)
    var isSubmitting = MutableStateFlow(false)

    fun toggleServiceBlockSelection(block: ServiceBlock) {
        val existing = selectedLineItems.value.find { it.serviceBlockId == block.id }
        if (existing != null) {
            selectedLineItems.value = selectedLineItems.value.filterNot { it.serviceBlockId == block.id }
        } else {
            val newItem = ProposalItem(
                serviceBlockId = block.id,
                title = block.name,
                category = block.category,
                quantity = 1,
                unitPrice = block.price,
                totalPrice = block.price
            )
            selectedLineItems.value = selectedLineItems.value + newItem
        }
    }

    fun updateItemQuantity(serviceBlockId: String, delta: Int) {
        selectedLineItems.value = selectedLineItems.value.mapNotNull { item ->
            if (item.serviceBlockId == serviceBlockId) {
                val newQty = item.quantity + delta
                if (newQty <= 0) null
                else item.copy(quantity = newQty, totalPrice = newQty * item.unitPrice)
            } else item
        }
    }

    fun addCustomLineItem(title: String, category: String, price: Double, quantity: Int = 1) {
        val newItem = ProposalItem(
            serviceBlockId = "custom_" + System.currentTimeMillis(),
            title = title,
            category = category,
            quantity = quantity,
            unitPrice = price,
            totalPrice = price * quantity
        )
        selectedLineItems.value = selectedLineItems.value + newItem
    }

    fun removeItem(serviceBlockId: String) {
        selectedLineItems.value = selectedLineItems.value.filterNot { it.serviceBlockId == serviceBlockId }
    }

    fun generatePdf(context: Context) {
        val previewProposal = buildCurrentProposal()
        val file = repository.generatePdfForProposal(previewProposal)
        generatedPdfFile.value = file
    }

    fun saveDraft(): Proposal {
        val draftProposal = buildCurrentProposal().copy(
            status = ProposalStatus.DRAFT
        )
        return repository.saveDraftProposal(draftProposal)
    }

    fun submitProposal(isBuyerMode: Boolean = false): Proposal {
        isSubmitting.value = true
        if (isBuyerMode) {
            val buyerProject = repository.postBuyerProject(
                title = proposalTitle.value,
                category = projectCategory.value,
                budget = grandTotal,
                timelineWeeks = timelineWeeks.value,
                description = projectDescription.value,
                requiredSkills = selectedLineItems.value.map { it.title }.ifEmpty { listOf("Mobile Engineering", "Cloud Architecture") }
            )
            val proposalPreview = buildCurrentProposal().copy(
                id = buyerProject.id,
                buyerName = "FreshMart Global",
                providerName = "Verified Agencies",
                status = ProposalStatus.SUBMITTED
            )
            submissionSuccessProposal.value = proposalPreview
            isSubmitting.value = false
            return proposalPreview
        } else {
            val proposal = repository.submitProposal(
                title = proposalTitle.value,
                buyerOrg = selectedBuyer.value,
                items = selectedLineItems.value,
                scope = ProposalScope(
                    overview = scopeOverview.value,
                    scopeOfWork = projectDescription.value,
                    deliverables = scopeDeliverables.value,
                    timelineWeeks = timelineWeeks.value
                ),
                terms = ProposalTerms(
                    paymentMilestones = paymentTerms.value,
                    validityDays = validityDays.value,
                    revisionPolicy = revisionPolicy.value
                ),
                discountPercent = discountPercent.value,
                taxPercent = taxPercent.value,
                projectCategory = projectCategory.value
            )
            submissionSuccessProposal.value = proposal
            isSubmitting.value = false
            return proposal
        }
    }

    private fun buildCurrentProposal(): Proposal {
        return Proposal(
            id = "prop_draft_" + System.currentTimeMillis(),
            title = proposalTitle.value,
            providerOrgId = repository.organization.value.id,
            providerName = repository.organization.value.name,
            buyerOrgId = selectedBuyer.value.id,
            buyerName = selectedBuyer.value.name,
            projectCategory = projectCategory.value,
            startEstimate = "Immediate (Within 5 days)",
            expectedCompletion = "${timelineWeeks.value} Weeks",
            currentVersion = 1,
            status = ProposalStatus.DRAFT,
            currency = "USD",
            subtotal = subtotal,
            discountPercent = discountPercent.value,
            taxPercent = taxPercent.value,
            totalAmount = grandTotal,
            items = selectedLineItems.value,
            scope = ProposalScope(
                overview = scopeOverview.value,
                scopeOfWork = projectDescription.value,
                deliverables = scopeDeliverables.value,
                timelineWeeks = timelineWeeks.value
            ),
            terms = ProposalTerms(
                paymentMilestones = paymentTerms.value,
                validityDays = validityDays.value,
                revisionPolicy = revisionPolicy.value
            ),
            scopeSummary = projectDescription.value,
            lastUpdated = "Just now"
        )
    }

    fun nextStep() {
        if (currentStep.value < 6) currentStep.value += 1
    }

    fun previousStep() {
        if (currentStep.value > 1) currentStep.value -= 1
    }

    fun resetBuilder() {
        currentStep.value = 1
        submissionSuccessProposal.value = null
        generatedPdfFile.value = null
    }
}
