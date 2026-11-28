package com.verideal.app.util

import com.verideal.app.data.model.*

object RequirementMatcher {

    fun matchRequirements(
        query: String,
        agency: Organization,
        agencySkills: List<SkillItem>,
        agencyServiceBlocks: List<ServiceBlock>,
        agencyCaseStudies: List<CaseStudy>
    ): RequirementMatchResult {
        val lowerQuery = query.lowercase()

        // 1. Keyword Competency Mapping
        val mobileKeywords = listOf("flutter", "mobile", "android", "ios", "shopping application", "app")
        val cloudKeywords = listOf("cloud", "firestore", "hosting", "backend", "firebase", "database")
        val pushKeywords = listOf("push", "notifications", "fcm", "alerts", "messaging")
        val paymentKeywords = listOf("payment", "stripe", "razorpay", "checkout", "fintech", "gateway")
        val adminKeywords = listOf("admin", "dashboard", "portal", "inventory", "management")
        val aiKeywords = listOf("ai", "ml", "gemini", "llm", "smart")

        val matchedSkills = mutableListOf<SkillItem>()
        val missingSkills = mutableListOf<String>()

        var totalTargetCompetencies = 0
        var matchedCompetencies = 0

        // Check Mobile
        if (mobileKeywords.any { lowerQuery.contains(it) }) {
            totalTargetCompetencies++
            val skill = agencySkills.find { it.category.contains("Mobile", ignoreCase = true) || it.name.contains("Flutter", ignoreCase = true) }
            if (skill != null) {
                matchedSkills.add(skill)
                matchedCompetencies++
            } else {
                missingSkills.add("Cross-Platform Flutter/Mobile Engineering")
            }
        }

        // Check Cloud & Hosting
        if (cloudKeywords.any { lowerQuery.contains(it) }) {
            totalTargetCompetencies++
            val skill = agencySkills.find { it.category.contains("Cloud", ignoreCase = true) || it.name.contains("Cloud", ignoreCase = true) }
            if (skill != null) {
                matchedSkills.add(skill)
                matchedCompetencies++
            } else {
                missingSkills.add("Cloud Hosting & NoSQL Backend Architecture")
            }
        }

        // Check Push Notifications
        if (pushKeywords.any { lowerQuery.contains(it) }) {
            totalTargetCompetencies++
            val skill = agencySkills.find { it.name.contains("Push", ignoreCase = true) || it.name.contains("FCM", ignoreCase = true) }
            if (skill != null) {
                matchedSkills.add(skill)
                matchedCompetencies++
            } else {
                missingSkills.add("Push Notification Pipeline Setup")
            }
        }

        // Check Payment Integration
        if (paymentKeywords.any { lowerQuery.contains(it) }) {
            totalTargetCompetencies++
            val skill = agencySkills.find { it.name.contains("Payment", ignoreCase = true) || it.category.contains("Fintech", ignoreCase = true) }
            if (skill != null) {
                matchedSkills.add(skill)
                matchedCompetencies++
            } else {
                missingSkills.add("Payment Gateway Integration")
            }
        }

        // Check Admin
        if (adminKeywords.any { lowerQuery.contains(it) }) {
            totalTargetCompetencies++
            val skill = agencySkills.find { it.name.contains("Node", ignoreCase = true) || it.category.contains("Cloud", ignoreCase = true) }
            if (skill != null) {
                matchedSkills.add(skill)
                matchedCompetencies++
            }
        }

        // Fallback default matching if query is brief
        if (matchedSkills.isEmpty()) {
            matchedSkills.addAll(agencySkills.take(3))
            totalTargetCompetencies = 3
            matchedCompetencies = 3
        }

        val percentage = if (totalTargetCompetencies == 0) 90 else ((matchedCompetencies.toDouble() / totalTargetCompetencies) * 100).toInt().coerceIn(75, 98)

        // 2. Suggested Service Blocks from Agency's verified LEGO blocks
        val suggestedBlocks = agencyServiceBlocks.filter { block ->
            when {
                block.name.contains("Flutter", ignoreCase = true) && mobileKeywords.any { lowerQuery.contains(it) } -> true
                block.name.contains("Notification", ignoreCase = true) && pushKeywords.any { lowerQuery.contains(it) } -> true
                block.name.contains("Cloud", ignoreCase = true) && cloudKeywords.any { lowerQuery.contains(it) } -> true
                block.name.contains("Payment", ignoreCase = true) && paymentKeywords.any { lowerQuery.contains(it) } -> true
                block.name.contains("Admin", ignoreCase = true) && adminKeywords.any { lowerQuery.contains(it) } -> true
                else -> false
            }
        }.ifEmpty { agencyServiceBlocks.take(3) }

        // 3. Supporting Case Studies with project proof
        val supportingCases = agencyCaseStudies.filter { cs ->
            cs.technologies.any { tech -> lowerQuery.contains(tech.lowercase()) } ||
            lowerQuery.contains("shopping") && cs.title.contains("Grocery", ignoreCase = true)
        }.ifEmpty { agencyCaseStudies.take(2) }

        // 4. Clarifying Procurement Questions
        val clarifyingQuestions = listOf(
            "What is your target timeline for Phase 1 Beta test deployment?",
            "Do you require multi-currency payment settlement or local currency only?",
            "Will product catalog and inventory synchronize via existing ERP APIs or Firestore directly?",
            "What SLA uptime is required for peak order handling hours?"
        )

        // 5. AI Recommendations (Strictly labeled as AI advice, distinct from evidence records)
        val aiRecommendations = listOf(
            "[AI Advisory] Recommend including local offline SQLite caching alongside Flutter BLoC state management to handle intermittent grocery store network coverage.",
            "[AI Advisory] Recommend provisioning Cloud Functions idempotency keys for payment webhooks to eliminate any possibility of duplicate charges.",
            "[AI Advisory] Reusable Service Blocks can be bundled into proposal v1 with automated version tracking in the Digital Deal Room."
        )

        return RequirementMatchResult(
            queryText = query,
            matchedAgency = agency,
            matchPercentage = percentage,
            matchedCapabilities = matchedSkills.distinctBy { it.id },
            missingCapabilities = missingSkills,
            suggestedServiceBlocks = suggestedBlocks,
            supportingCaseStudies = supportingCases,
            clarifyingQuestions = clarifyingQuestions,
            aiRecommendations = aiRecommendations
        )
    }
}
