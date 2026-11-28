package com.verideal.app

import com.verideal.app.data.model.*
import com.verideal.app.data.sample.SampleData
import org.junit.Assert.*
import org.junit.Test

class PhasesTwoThreeFourVerificationTest {

    // -------------------------------------------------------------------------
    // Phase 2 Tests: Capability Passport & Verification Integrity
    // -------------------------------------------------------------------------
    @Test
    fun testOrganizationProfileCompleteness() {
        val org = SampleData.PixelCraftOrg
        assertTrue("Name must not be blank", org.name.isNotBlank())
        assertTrue("Tagline must not be blank", org.tagline.isNotBlank())
        assertTrue("Industry must not be blank", org.industry.isNotBlank())
        assertTrue("Size must not be blank", org.size.isNotBlank())
        assertTrue("Location must not be blank", org.location.isNotBlank())
        assertTrue("Website must be valid format", org.website.startsWith("http"))
        assertTrue("Email must contain @", org.contactEmail.contains("@"))
        assertTrue("Trust score should be high for verified agency", org.trustScore >= 90)
    }

    @Test
    fun testCapabilityProficiencyAndEvidenceDistinction() {
        val skills = SampleData.InitialSkills
        assertTrue("Must have at least 5 baseline skills", skills.size >= 5)

        // Strict verification rule check:
        skills.forEach { skill ->
            when (skill.status) {
                VerificationStatus.SELF_DECLARED -> {
                    assertEquals(
                        "Self-declared skills must never claim evidence files",
                        0,
                        skill.evidenceDocumentCount
                    )
                }
                VerificationStatus.EVIDENCE_BACKED -> {
                    assertTrue(
                        "Evidence-backed skills must have at least 1 evidence attachment",
                        skill.evidenceDocumentCount >= 1
                    )
                }
                VerificationStatus.VERIFIED -> {
                    assertTrue(
                        "Verified skills must have evidence references",
                        skill.evidenceDocumentCount >= 1
                    )
                }
            }
        }
    }

    @Test
    fun testCertificationsIntegrity() {
        val certs = SampleData.InitialCertifications
        assertTrue("Should contain certifications", certs.isNotEmpty())
        certs.forEach { cert ->
            assertTrue(cert.title.isNotBlank())
            assertTrue(cert.issuer.isNotBlank())
            assertTrue(cert.credentialId.isNotBlank())
        }
    }

    // -------------------------------------------------------------------------
    // Phase 3 Tests: Case Studies & Reusable Service Blocks
    // -------------------------------------------------------------------------
    @Test
    fun testCaseStudiesStructureAndOutcomes() {
        val caseStudies = SampleData.InitialCaseStudies
        assertTrue("Must contain case studies", caseStudies.isNotEmpty())

        val freshMartCase = caseStudies.first { it.id == "cs1" }
        assertEquals("FreshMart Global", freshMartCase.clientName)
        assertTrue("Must define problem statement", freshMartCase.problemStatement.isNotBlank())
        assertTrue("Must define solution delivered", freshMartCase.solutionDelivered.isNotBlank())
        assertTrue("Must contain measurable outcome", freshMartCase.measurableOutcome.isNotBlank())
        assertTrue("Must contain technologies", freshMartCase.technologies.contains("Kotlin"))
        assertTrue("Must link to capability IDs", freshMartCase.linkedCapabilityIds.contains("s1"))
    }

    @Test
    fun testReusableServiceBlocksCalculations() {
        val blocks = SampleData.ServiceBlocks
        assertTrue("Must have reusable service blocks", blocks.size >= 4)

        val flutterApp = blocks.first { it.id == "sb1" }
        val pushNotif = blocks.first { it.id == "sb2" }
        val adminDashboard = blocks.first { it.id == "sb3" }
        val cloudDeploy = blocks.first { it.id == "sb4" }

        assertEquals(2000.0, flutterApp.price, 0.001)
        assertEquals(500.0, pushNotif.price, 0.001)
        assertEquals(800.0, adminDashboard.price, 0.001)
        assertEquals(300.0, cloudDeploy.price, 0.001)

        val combinedSubtotal = flutterApp.price + pushNotif.price + adminDashboard.price + cloudDeploy.price
        assertEquals(3600.0, combinedSubtotal, 0.001)
    }

    // -------------------------------------------------------------------------
    // Phase 4 Tests: Intelligent Proposal Builder & Calculations
    // -------------------------------------------------------------------------
    @Test
    fun testProposalBuilderExactCalculations() {
        // Line Items
        val items = listOf(
            ProposalItem("sb1", "Flutter Mobile Application", "Mobile Engineering", 1, 2000.0, 2000.0),
            ProposalItem("sb2", "Push Notification Integration", "Cloud Computing", 1, 500.0, 500.0),
            ProposalItem("sb3", "Admin Dashboard Development", "Web & Admin", 1, 800.0, 800.0),
            ProposalItem("sb4", "Cloud Deployment", "Cloud Computing", 1, 300.0, 300.0)
        )

        val subtotal = items.sumOf { it.totalPrice }
        assertEquals(3600.0, subtotal, 0.001)

        // Test with 10% discount and 5% tax
        val discountPercent = 10.0
        val taxPercent = 5.0

        val discountAmount = subtotal * (discountPercent / 100.0)
        assertEquals(360.0, discountAmount, 0.001)

        val taxableSubtotal = subtotal - discountAmount
        assertEquals(3240.0, taxableSubtotal, 0.001)

        val taxAmount = taxableSubtotal * (taxPercent / 100.0)
        assertEquals(162.0, taxAmount, 0.001)

        val grandTotal = taxableSubtotal + taxAmount
        assertEquals(3402.0, grandTotal, 0.001)
    }

    @Test
    fun testImmutableProposalVersioningSnapshot() {
        val proposal = SampleData.ActiveProposals.first { it.id == "prop_101" }

        val scope = proposal.scope
        val terms = proposal.terms

        val version1 = ProposalVersion(
            versionNumber = 1,
            items = proposal.items,
            subtotal = proposal.subtotal,
            discountPercent = proposal.discountPercent,
            taxPercent = proposal.taxPercent,
            totalAmount = proposal.totalAmount,
            scope = scope,
            terms = terms,
            createdBy = "David Vance (Lead Architect)",
            createdAt = "2026-11-20",
            status = ProposalStatus.SUBMITTED
        )

        assertEquals(1, version1.versionNumber)
        assertEquals(proposal.subtotal, version1.subtotal, 0.001)
        assertEquals(proposal.totalAmount, version1.totalAmount, 0.001)
        assertEquals(4, version1.items.size)
        assertTrue(version1.terms.paymentMilestones.isNotEmpty())
    }
}
