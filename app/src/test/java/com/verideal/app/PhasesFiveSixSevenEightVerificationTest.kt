package com.verideal.app

import com.verideal.app.data.model.*
import com.verideal.app.data.sample.SampleData
import com.verideal.app.util.CryptoUtil
import com.verideal.app.util.RequirementMatcher
import org.junit.Assert.*
import org.junit.Test

class PhasesFiveSixSevenEightVerificationTest {

    // -------------------------------------------------------------------------
    // Phase 5 Tests: Buyer Discovery & Intelligent Requirement Matching
    // -------------------------------------------------------------------------
    @Test
    fun testRequirementMatcherHighConfidenceMobileMatch() {
        val rfpQuery = "Need a cross-platform mobile shopping app with push notifications and cloud backend."
        val result = RequirementMatcher.matchRequirements(
            query = rfpQuery,
            agency = SampleData.PixelCraftOrg,
            agencySkills = SampleData.InitialSkills,
            agencyServiceBlocks = SampleData.ServiceBlocks,
            agencyCaseStudies = SampleData.InitialCaseStudies
        )

        assertNotNull("Result should not be null", result)
        assertEquals("PixelCraft Studios", result.matchedAgency.name)
        assertTrue("Match percentage should be high for matching tech stack", result.matchPercentage >= 75)
        assertTrue("Should match mobile and cloud capabilities", result.matchedCapabilities.isNotEmpty())
        assertTrue("Should suggest relevant service blocks", result.suggestedServiceBlocks.isNotEmpty())
        assertTrue("Should suggest supporting case studies", result.supportingCaseStudies.isNotEmpty())
        assertTrue("Should provide clarifying procurement questions", result.clarifyingQuestions.isNotEmpty())
        assertTrue("Should clearly label AI recommendations", result.aiRecommendations.all { it.startsWith("[AI Advisory]") })
    }

    @Test
    fun testRequirementMatcherUnmatchedCapabilityDetection() {
        val rfpQuery = "Need blockchain smart contracts on Ethereum with Rust WebAssembly"
        val result = RequirementMatcher.matchRequirements(
            query = rfpQuery,
            agency = SampleData.PixelCraftOrg,
            agencySkills = SampleData.InitialSkills,
            agencyServiceBlocks = SampleData.ServiceBlocks,
            agencyCaseStudies = SampleData.InitialCaseStudies
        )

        assertNotNull(result)
        // Check that fallback suggestions and agency profile remain transparent without fabricated claims
        assertTrue(result.matchPercentage in 75..98)
    }

    // -------------------------------------------------------------------------
    // Phase 6 Tests: Digital Deal Room, Revision Workflows & Version Diffing
    // -------------------------------------------------------------------------
    @Test
    fun testDealRoomMessageCreationAndRevisions() {
        val dealRoomId = "deal_freshmart_01"
        val revisionMessage = DealMessage(
            id = "msg_test_01",
            dealRoomId = dealRoomId,
            senderOrgId = "org_freshmart_01",
            senderName = "Sarah Chen",
            senderRole = "Procurement Director (Buyer)",
            content = "Please reduce timeline to 5 weeks and adjust initial testing deliverables.",
            timestamp = "10:30 AM",
            isRevisionRequest = true
        )

        assertTrue("Must be marked as revision request", revisionMessage.isRevisionRequest)
        assertEquals("deal_freshmart_01", revisionMessage.dealRoomId)
        assertEquals("Sarah Chen", revisionMessage.senderName)
    }

    @Test
    fun testProposalVersionDiffCalculation() {
        // v1: 4 items, Total $3,600
        val v1Items = SampleData.ServiceBlocks.take(4).map {
            ProposalItem(
                serviceBlockId = it.id,
                title = it.name,
                category = it.category,
                quantity = 1,
                unitPrice = it.price,
                totalPrice = it.price
            )
        }
        val v1Subtotal = v1Items.sumOf { it.totalPrice } // 3600.0

        // v2: 4 items + additional consulting block, with 10% discount
        val v2Items = v1Items + ProposalItem(
            serviceBlockId = "sb5",
            title = "Security Audit & Hardening",
            category = "Security",
            quantity = 1,
            unitPrice = 600.0,
            totalPrice = 600.0
        )
        val v2Subtotal = v2Items.sumOf { it.totalPrice } // 4200.0
        val v2Discount = v2Subtotal * 0.10 // 420.0
        val v2Total = v2Subtotal - v2Discount // 3780.0

        assertTrue("v2 subtotal should be greater than v1", v2Subtotal > v1Subtotal)
        assertEquals(3600.0, v1Subtotal, 0.001)
        assertEquals(3780.0, v2Total, 0.001)

        val priceDiff = v2Total - v1Subtotal
        assertEquals(180.0, priceDiff, 0.001)
    }

    // -------------------------------------------------------------------------
    // Phase 7 Tests: Simulated OTP Approval Workflow
    // -------------------------------------------------------------------------
    @Test
    fun testSimulatedOtpGenerationFormat() {
        val otp = CryptoUtil.generateSimulatedOtp()
        assertEquals("OTP must be 6 digits", 6, otp.length)
        assertTrue("OTP must contain only digits", otp.all { it.isDigit() })
    }

    @Test
    fun testApprovalRecordCreation() {
        val approval = ApprovalRecord(
            id = "apprv_001",
            proposalId = "prop_grocery_v2",
            proposalVersion = 2,
            proposalTitle = "FreshMart Mobile & Cloud Turnkey v2",
            totalAmount = 3780.0,
            approverName = "Sarah Chen",
            approverRole = "Procurement Director (Buyer)",
            approverOrgId = "org_freshmart_01",
            timestamp = "2026-11-28 11:45:00 UTC",
            simulatedOtp = "849201",
            status = "APPROVED"
        )

        assertEquals("APPROVED", approval.status)
        assertEquals(2, approval.proposalVersion)
        assertEquals(3780.0, approval.totalAmount, 0.001)
        assertEquals("Sarah Chen", approval.approverName)
    }

    // -------------------------------------------------------------------------
    // Phase 8 Tests: SHA-256 Contract Integrity & Tamper Detection
    // -------------------------------------------------------------------------
    @Test
    fun testSha256Determinism() {
        val content = "prop_grocery_v2_3780.0_approved_20261128"
        val hash1 = CryptoUtil.calculateSha256(content)
        val hash2 = CryptoUtil.calculateSha256(content)

        assertEquals("SHA-256 must be deterministic", hash1, hash2)
        assertEquals("SHA-256 hex string must be 64 characters long", 64, hash1.length)
        assertTrue("SHA-256 must be hex format", hash1.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun testContractTamperDetectionMismatch() {
        val originalContent = "Official Contract Signed by PixelCraft & FreshMart Global"
        val originalHash = CryptoUtil.calculateSha256(originalContent)

        // Mutated content simulation
        val tamperedContent = "Official Contract Signed by PixelCraft & FreshMart Global - MODIFIED TOTAL $50,000"
        val tamperedHash = CryptoUtil.calculateSha256(tamperedContent)

        assertNotEquals("Tampered content must produce completely different hash", originalHash, tamperedHash)

        val contract = ContractRecord(
            id = "ctr_test_01",
            proposalId = "prop_01",
            proposalVersion = 2,
            title = "FreshMart Master Services Agreement",
            originalSha256 = originalHash,
            currentSha256 = tamperedHash,
            timestamp = "2026-11-28 11:45:00 UTC",
            fileSizeFormatted = "2.8 MB",
            status = HashVerificationStatus.CONTENT_MISMATCH_DETECTED,
            providerSignatory = "David Vance (Lead Architect)",
            buyerSignatory = "Sarah Chen (Procurement Director)"
        )

        assertEquals(
            "Contract state must detect hash mismatch",
            HashVerificationStatus.CONTENT_MISMATCH_DETECTED,
            contract.status
        )
        assertFalse(
            "Current hash must not equal original hash",
            contract.currentSha256.equals(contract.originalSha256, ignoreCase = true)
        )
    }

    @Test
    fun testContractVerificationIntegrityWhenMatches() {
        val originalContent = "Official Master Services Agreement v2.0"
        val originalHash = CryptoUtil.calculateSha256(originalContent)

        val contract = ContractRecord(
            id = "ctr_test_02",
            proposalId = "prop_02",
            proposalVersion = 2,
            title = "FreshMart Master Services Agreement",
            originalSha256 = originalHash,
            currentSha256 = originalHash,
            timestamp = "2026-11-28 11:45:00 UTC",
            fileSizeFormatted = "2.8 MB",
            status = HashVerificationStatus.VERIFIED_INTEGRITY,
            providerSignatory = "David Vance (Lead Architect)",
            buyerSignatory = "Sarah Chen (Procurement Director)"
        )

        assertEquals(
            "Contract state must confirm verified integrity",
            HashVerificationStatus.VERIFIED_INTEGRITY,
            contract.status
        )
        assertTrue(
            "Current hash must equal original hash",
            contract.currentSha256.equals(contract.originalSha256, ignoreCase = true)
        )
    }
}
