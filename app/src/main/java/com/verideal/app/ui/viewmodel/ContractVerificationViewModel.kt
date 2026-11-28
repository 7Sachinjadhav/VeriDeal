package com.verideal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.verideal.app.data.model.ApprovalRecord
import com.verideal.app.data.model.HashVerificationStatus
import com.verideal.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ContractVerificationViewModel(private val repository: AppRepository) : ViewModel() {

    val contracts = repository.contracts
    val proposals = repository.proposals
    val approvals = repository.approvals

    // Simulated OTP Approval State
    var showOtpDialog = MutableStateFlow(false)
    var simulatedGeneratedOtp = MutableStateFlow("849201")
    var enteredOtp = MutableStateFlow("")
    var otpError = MutableStateFlow<String?>(null)
    var approvalSuccess = MutableStateFlow<ApprovalRecord?>(null)

    // Verification Result Feedback
    var lastVerificationStatus = MutableStateFlow<HashVerificationStatus?>(null)
    var statusMessage = MutableStateFlow<String?>(null)

    fun startOtpApproval(proposalId: String) {
        val otp = repository.generateProposalOtp(proposalId)
        simulatedGeneratedOtp.value = otp
        enteredOtp.value = ""
        otpError.value = null
        approvalSuccess.value = null
        showOtpDialog.value = true
    }

    fun submitOtp(proposalId: String) {
        val result = repository.verifyOtpAndApproveProposal(
            proposalId = proposalId,
            enteredOtp = enteredOtp.value
        )
        if (result.isSuccess) {
            approvalSuccess.value = result.getOrNull()
            otpError.value = null
        } else {
            otpError.value = result.exceptionOrNull()?.message ?: "Invalid OTP."
        }
    }

    fun verifyContract(contractId: String) {
        val status = repository.verifyContractIntegrity(contractId)
        lastVerificationStatus.value = status
        statusMessage.value = if (status == HashVerificationStatus.VERIFIED_INTEGRITY) {
            "VERIFIED – File content matches original cryptographic fingerprint."
        } else {
            "WARNING – File content differs from the originally recorded document!"
        }
    }

    fun simulateTamper(contractId: String) {
        repository.simulateContractTamper(contractId)
        verifyContract(contractId)
    }

    fun restoreOriginal(contractId: String) {
        repository.restoreContractOriginal(contractId)
        verifyContract(contractId)
    }
}
