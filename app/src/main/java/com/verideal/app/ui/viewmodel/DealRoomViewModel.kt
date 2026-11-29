package com.verideal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.verideal.app.data.model.DealMessage
import com.verideal.app.data.model.Proposal
import com.verideal.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DealRoomViewModel(private val repository: AppRepository) : ViewModel() {

    val messages = repository.messages
    val proposals = repository.proposals
    val currentOrg = repository.organization

    var messageInput = MutableStateFlow("")
    var showRevisionDialog = MutableStateFlow(false)
    var showVersionDiffModal = MutableStateFlow(false)
    var showOtpApprovalDialog = MutableStateFlow(false)

    // Current proposal being negotiated
    val currentProposal: Proposal?
        get() = proposals.value.firstOrNull { it.dealRoomPermitted }
            ?: proposals.value.firstOrNull { it.buyerInterested }
            ?: proposals.value.firstOrNull()

    fun sendMessage(senderName: String, senderRole: String, senderOrgId: String, isRevision: Boolean = false) {
        val text = messageInput.value.trim()
        if (text.isNotBlank()) {
            repository.sendDealMessage(
                dealRoomId = "deal_freshmart_01",
                senderName = senderName,
                senderRole = senderRole,
                senderOrgId = senderOrgId,
                content = text,
                isRevisionRequest = isRevision
            )
            messageInput.value = ""
        }
    }

    fun requestRevision(notes: String) {
        val prop = currentProposal ?: return
        repository.requestProposalRevision(prop.id, notes)
        showRevisionDialog.value = false
    }
}
