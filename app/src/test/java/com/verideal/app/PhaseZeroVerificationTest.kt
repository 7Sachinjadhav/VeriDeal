package com.verideal.app

import com.verideal.app.data.model.*
import com.verideal.app.data.sample.SampleData
import com.verideal.app.navigation.NavRoute
import org.junit.Assert.*
import org.junit.Test

class PhaseZeroVerificationTest {

    @Test
    fun testOrganizationWorkspaces() {
        assertEquals("PixelCraft Studios", SampleData.PixelCraftOrg.name)
        assertEquals(WorkspaceType.PROVIDER, SampleData.PixelCraftOrg.type)
        assertTrue(SampleData.PixelCraftOrg.isVerified)

        assertEquals("FreshMart Global", SampleData.FreshMartOrg.name)
        assertEquals(WorkspaceType.BUYER, SampleData.FreshMartOrg.type)
        assertTrue(SampleData.FreshMartOrg.isVerified)
    }

    @Test
    fun testCapabilityEvidenceDistinction() {
        val passport = SampleData.PixelCraftPassport
        val verifiedSkills = passport.skills.filter { it.status == VerificationStatus.VERIFIED }
        val evidenceSkills = passport.skills.filter { it.status == VerificationStatus.EVIDENCE_BACKED }
        val selfDeclaredSkills = passport.skills.filter { it.status == VerificationStatus.SELF_DECLARED }

        assertTrue("Should have verified skills", verifiedSkills.isNotEmpty())
        assertTrue("Should have evidence-backed skills", evidenceSkills.isNotEmpty())
        assertTrue("Should have self-declared skills", selfDeclaredSkills.isNotEmpty())

        // Strict rule: self-declared skills must never claim evidence files
        selfDeclaredSkills.forEach { skill ->
            assertEquals("Self-declared skills must not have evidence documents attached", 0, skill.evidenceDocumentCount)
        }
    }

    @Test
    fun testProposalPricingIntegrity() {
        val proposal = SampleData.ActiveProposals.first { it.id == "prop_101" }
        assertEquals(2, proposal.currentVersion)
        assertEquals(ProposalStatus.REVISION_REQUESTED, proposal.status)

        val computedSubtotal = proposal.items.sumOf { it.totalPrice }
        assertEquals(3600.0, computedSubtotal, 0.001)
        assertEquals(proposal.subtotal, computedSubtotal, 0.001)

        val taxAmount = computedSubtotal * (proposal.taxPercent / 100.0)
        val expectedTotal = computedSubtotal + taxAmount
        assertEquals(3780.0, expectedTotal, 0.001)
        assertEquals(proposal.totalAmount, expectedTotal, 0.001)
    }

    @Test
    fun testContractSha256Format() {
        val contract = SampleData.SampleContracts.first()
        assertEquals(64, contract.originalSha256.length) // SHA-256 is 64 hex characters
        assertEquals(HashVerificationStatus.VERIFIED_INTEGRITY, contract.status)
    }

    @Test
    fun testNavigationRoutesIntegrity() {
        assertNotNull(NavRoute.PROVIDER_DASHBOARD)
        assertNotNull(NavRoute.PROVIDER_CAPABILITIES)
        assertNotNull(NavRoute.PROVIDER_PROPOSALS)
        assertNotNull(NavRoute.PROVIDER_DEAL_ROOM)
        assertNotNull(NavRoute.PROVIDER_SETTINGS)

        assertNotNull(NavRoute.BUYER_DASHBOARD)
        assertNotNull(NavRoute.BUYER_DISCOVER)
        assertNotNull(NavRoute.BUYER_PROPOSALS)
        assertNotNull(NavRoute.BUYER_DEAL_ROOM)
        assertNotNull(NavRoute.BUYER_VERIFICATION)
    }
}
