package com.verideal.app.data.sample

import com.verideal.app.data.model.*

object SampleData {

    val PixelCraftOrg = Organization(
        id = "org_pixelcraft_01",
        name = "PixelCraft Studios",
        tagline = "Enterprise Mobile & Cloud Engineering Agency",
        description = "Specialized software agency with 7+ years of experience delivering robust native and cross-platform mobile apps, cloud architectures, and real-time backend systems.",
        industry = "Software Development & IT Consulting",
        size = "25-50 Engineers",
        location = "San Francisco, CA (Remote-First)",
        establishedYear = "2019",
        website = "https://pixelcraft.dev",
        contactEmail = "enterprise@pixelcraft.dev",
        contactPhone = "+1 (415) 890-4321",
        type = WorkspaceType.PROVIDER,
        isVerified = true,
        activeDealsCount = 3,
        memberCount = 8,
        trustScore = 98
    )

    val FreshMartOrg = Organization(
        id = "org_freshmart_01",
        name = "FreshMart Global",
        tagline = "National Retail & Omnichannel Grocery Network",
        description = "Leading supermarket retail group operating 350+ stores nationwide with omnichannel online grocery fulfillment.",
        industry = "Retail & Supply Chain",
        size = "500+ Employees",
        location = "Chicago, IL",
        establishedYear = "2008",
        website = "https://freshmart.global",
        contactEmail = "procurement@freshmart.global",
        contactPhone = "+1 (312) 555-0199",
        type = WorkspaceType.BUYER,
        isVerified = true,
        activeDealsCount = 2,
        memberCount = 12,
        trustScore = 95
    )

    val InitialSkills = listOf(
        SkillItem(
            id = "s1",
            name = "Flutter & Native Android (Kotlin)",
            category = "Mobile Engineering",
            description = "Production-grade multiplatform mobile app development with high frame-rate rendering and offline cache.",
            proficiency = ProficiencyLevel.EXPERT,
            proficiencyPercent = 96,
            yearsExperience = 6,
            status = VerificationStatus.VERIFIED,
            evidenceDocumentCount = 4,
            evidenceReferences = listOf("Google Play Store links", "GitHub architecture repo", "Code review audit"),
            supportingCaseStudies = listOf("cs1", "cs2")
        ),
        SkillItem(
            id = "s2",
            name = "Cloud Firestore & Node Backend",
            category = "Cloud Computing",
            description = "Scalable NoSQL schema modeling, distributed transactions, Cloud Functions, and App Check security.",
            proficiency = ProficiencyLevel.EXPERT,
            proficiencyPercent = 92,
            yearsExperience = 5,
            status = VerificationStatus.VERIFIED,
            evidenceDocumentCount = 3,
            evidenceReferences = listOf("Architecture diagram v3.2", "Load test audit report"),
            supportingCaseStudies = listOf("cs1")
        ),
        SkillItem(
            id = "s3",
            name = "Payment Gateways (Stripe/Razorpay)",
            category = "Fintech Integration",
            description = "PCI-DSS compliant payment intent flows, webhooks, recurring subscriptions, and escrow reconciliation.",
            proficiency = ProficiencyLevel.ADVANCED,
            proficiencyPercent = 88,
            yearsExperience = 4,
            status = VerificationStatus.EVIDENCE_BACKED,
            evidenceDocumentCount = 2,
            evidenceReferences = listOf("Stripe partner certification", "Security penetration certificate"),
            supportingCaseStudies = listOf("cs1")
        ),
        SkillItem(
            id = "s4",
            name = "Enterprise Push Notifications (FCM)",
            category = "Cloud Computing",
            description = "Automated high-throughput notification pipelines with topic subscriptions and targeted user segments.",
            proficiency = ProficiencyLevel.EXPERT,
            proficiencyPercent = 90,
            yearsExperience = 5,
            status = VerificationStatus.VERIFIED,
            evidenceDocumentCount = 3,
            evidenceReferences = listOf("FCM delivery benchmark report", "Telemetry dashboard"),
            supportingCaseStudies = listOf("cs1", "cs3")
        ),
        SkillItem(
            id = "s5",
            name = "AI/LLM Agent Integrations (Gemini API)",
            category = "AI/ML",
            description = "Structured JSON prompt orchestrations, semantic vector matching, and multimodal contextual assistants.",
            proficiency = ProficiencyLevel.ADVANCED,
            proficiencyPercent = 85,
            yearsExperience = 2,
            status = VerificationStatus.EVIDENCE_BACKED,
            evidenceDocumentCount = 1,
            evidenceReferences = listOf("Gemini Hackathon demo repository"),
            supportingCaseStudies = listOf("cs2")
        ),
        SkillItem(
            id = "s6",
            name = "Cybersecurity & SHA-256 Sign-off",
            category = "Cybersecurity",
            description = "Cryptographic integrity verification, SHA-256 hashing protocols, and secure document storage pipelines.",
            proficiency = ProficiencyLevel.INTERMEDIATE,
            proficiencyPercent = 82,
            yearsExperience = 3,
            status = VerificationStatus.SELF_DECLARED,
            evidenceDocumentCount = 0,
            evidenceReferences = emptyList(),
            supportingCaseStudies = emptyList()
        )
    )

    val InitialCertifications = listOf(
        CertificationItem(
            id = "c1",
            title = "Google Cloud Certified Professional Architect",
            issuer = "Google Cloud",
            issueYear = "2024",
            expirationDate = "2027",
            credentialId = "GCP-ARCH-84920",
            credentialUrl = "https://cloud.google.com/certification",
            certificateDocUrl = "https://drive.google.com/file/d/1VeriDeal_Google_Cloud_Architect_Certificate/view",
            proofDriveLink = "https://drive.google.com/file/d/1VeriDeal_Google_Cloud_Architect_Certificate/view",
            status = VerificationStatus.VERIFIED
        ),
        CertificationItem(
            id = "c2",
            title = "Android Certified Enterprise Developer",
            issuer = "Google Developers",
            issueYear = "2023",
            expirationDate = "Lifetime",
            credentialId = "AND-DEV-41209",
            credentialUrl = "https://developers.google.com/certification",
            certificateDocUrl = "https://drive.google.com/file/d/1VeriDeal_Android_Enterprise_Developer_Cert/view",
            proofDriveLink = "https://drive.google.com/file/d/1VeriDeal_Android_Enterprise_Developer_Cert/view",
            status = VerificationStatus.VERIFIED
        ),
        CertificationItem(
            id = "c3",
            title = "ISO 27001 Security Practice Certified",
            issuer = "BSI Global",
            issueYear = "2025",
            expirationDate = "2028",
            credentialId = "ISO-SEC-99201",
            credentialUrl = "https://bsigroup.com/verify",
            certificateDocUrl = "https://drive.google.com/file/d/1VeriDeal_ISO_27001_Security_Audit_Proof/view",
            proofDriveLink = "https://drive.google.com/file/d/1VeriDeal_ISO_27001_Security_Audit_Proof/view",
            status = VerificationStatus.EVIDENCE_BACKED
        )
    )

    val PixelCraftPassport = CapabilityPassport(
        orgId = "org_pixelcraft_01",
        orgName = "PixelCraft Studios",
        overview = "Specialized software agency with 7+ years of experience delivering robust native and cross-platform mobile apps, cloud architectures, and real-time backend systems.",
        skills = InitialSkills,
        certifications = InitialCertifications,
        totalCaseStudies = 3,
        trustScore = 98
    )

    val InitialCaseStudies = listOf(
        CaseStudy(
            id = "cs1",
            title = "FreshMart Omnichannel Grocery Mobile Suite",
            clientName = "FreshMart Global",
            clientIndustry = "Retail & E-Commerce",
            description = "End-to-end shopping app with real-time stock sync, payment gateway, and delivery tracking.",
            problemStatement = "FreshMart required an ultra-fast grocery ordering app capable of processing 10,000+ orders/day with real-time cart synchronization and push notifications.",
            solutionDelivered = "PixelCraft developed a native Kotlin/Compose & Flutter mobile application backed by Firestore serverless functions and instant FCM notification broadcasts.",
            technologies = listOf("Kotlin", "Jetpack Compose", "Flutter", "Cloud Firestore", "Stripe API", "Firebase Cloud Messaging"),
            duration = "8 Weeks",
            teamSize = "5 Engineers",
            measurableOutcome = "Processed $1.2M in transactions in Q1 with a 99.98% crash-free rate and 1.8s median checkout speed.",
            evidenceFilesCount = 3,
            completionDate = "2025-10",
            isPublic = true,
            linkedCapabilityIds = listOf("s1", "s2", "s3", "s4")
        ),
        CaseStudy(
            id = "cs2",
            title = "LogiFast Route Telematics & Driver App",
            clientName = "LogiFast Logistics",
            clientIndustry = "Logistics & Transport",
            description = "Fleet tracking companion app for 1,200 drivers across 8 distribution centers.",
            problemStatement = "LogiFast experienced dispatch delays and missed delivery SLAs due to lack of real-time route optimization and telematics data.",
            solutionDelivered = "Architected a mobile companion app with offline caching, geofencing triggers, and automated trip summary reporting.",
            technologies = listOf("Android SDK", "Kotlin Coroutines", "MapLibre", "Node.js", "Cloud Pub/Sub"),
            duration = "10 Weeks",
            teamSize = "4 Engineers",
            measurableOutcome = "Reduced average route delivery time by 18% and cut fuel consumption by 11%.",
            evidenceFilesCount = 2,
            completionDate = "2025-06",
            isPublic = true,
            linkedCapabilityIds = listOf("s1", "s2")
        ),
        CaseStudy(
            id = "cs3",
            title = "HealthTrack Patient Care Companion",
            clientName = "HealthTrack Clinic Network",
            clientIndustry = "Healthcare & MedTech",
            description = "HIPAA-compliant patient check-in and prescription reminder notification engine.",
            problemStatement = "High no-show rates for patient appointments and manual telephone reminder burdens on front-desk staff.",
            solutionDelivered = "Engineered automated notification scheduler with biometric authentication and encrypted patient record caching.",
            technologies = listOf("Jetpack Compose", "Biometrics API", "EncryptedSharedPreferences", "FCM"),
            duration = "6 Weeks",
            teamSize = "3 Engineers",
            measurableOutcome = "Reduced patient appointment no-shows by 42% in first 90 days across 14 clinics.",
            evidenceFilesCount = 2,
            completionDate = "2025-03",
            isPublic = true,
            linkedCapabilityIds = listOf("s1", "s4")
        )
    )

    val ServiceBlocks = listOf(
        ServiceBlock(
            id = "sb1",
            name = "Flutter Mobile Application",
            category = "Mobile Engineering",
            description = "High-performance cross-platform shopping/business mobile application with modern UX, state management, and offline caching.",
            price = 2000.0,
            currency = "USD",
            pricingUnit = "Fixed Milestone",
            estimatedWeeks = 4,
            durationDays = 15,
            deliverables = listOf("Android & iOS Production Builds", "Clean Architecture Source Code", "Offline Caching Engine", "Comprehensive Test Suite"),
            technologies = listOf("Flutter", "Dart", "BLoC/Riverpod", "REST/GraphQL"),
            linkedCapabilityIds = listOf("s1"),
            linkedCaseStudyIds = listOf("cs1")
        ),
        ServiceBlock(
            id = "sb2",
            name = "Push Notification Integration",
            category = "Cloud Computing",
            description = "Enterprise notification pipeline supporting transactional alerts, status updates, topic subscriptions, and deep linking.",
            price = 500.0,
            currency = "USD",
            pricingUnit = "Add-On Module",
            estimatedWeeks = 1,
            durationDays = 3,
            deliverables = listOf("FCM Project Integration", "Token Management Engine", "Custom Notification Channels", "Deep Linking Router"),
            technologies = listOf("Firebase Cloud Messaging", "Cloud Functions", "REST API"),
            linkedCapabilityIds = listOf("s4"),
            linkedCaseStudyIds = listOf("cs1", "cs3")
        ),
        ServiceBlock(
            id = "sb3",
            name = "Admin Dashboard Development",
            category = "Web & Admin",
            description = "Responsive role-based web console for administrators to manage inventory, catalog items, and order fulfillment status.",
            price = 800.0,
            currency = "USD",
            pricingUnit = "Fixed Module",
            estimatedWeeks = 2,
            durationDays = 7,
            deliverables = listOf("Role-Based Access Control", "Data Table & Filter Controls", "Analytics Charts", "CSV/PDF Export"),
            technologies = listOf("React", "TypeScript", "Tailwind CSS", "Firebase"),
            linkedCapabilityIds = listOf("s2"),
            linkedCaseStudyIds = listOf("cs1")
        ),
        ServiceBlock(
            id = "sb4",
            name = "Cloud Deployment",
            category = "Cloud Computing",
            description = "Hardened serverless backend, Firestore database security rules, indexes, and continuous deployment pipeline.",
            price = 300.0,
            currency = "USD",
            pricingUnit = "Setup & Config",
            estimatedWeeks = 1,
            durationDays = 2,
            deliverables = listOf("Firestore Database & Indexes", "Security Rules Configuration", "Staging & Prod Environments", "Automated Daily Backups"),
            technologies = listOf("Google Cloud Platform", "Cloud Firestore", "GitHub Actions"),
            linkedCapabilityIds = listOf("s2"),
            linkedCaseStudyIds = listOf("cs1")
        ),
        ServiceBlock(
            id = "sb5",
            name = "Payment Gateway Integration",
            category = "Fintech Integration",
            description = "Secure checkout flow supporting credit cards, digital wallets, UPI, webhooks, and automated refund triggers.",
            price = 450.0,
            currency = "USD",
            pricingUnit = "Integration Block",
            estimatedWeeks = 1,
            durationDays = 4,
            deliverables = listOf("Payment SDK Integration", "Server Webhook Reconciliation", "Idempotent Transaction Handling", "Refund Workflow"),
            technologies = listOf("Stripe", "Razorpay", "Webhook Signatures"),
            linkedCapabilityIds = listOf("s3"),
            linkedCaseStudyIds = listOf("cs1")
        )
    )

    val ActiveProposals = listOf(
        Proposal(
            id = "prop_101",
            title = "FreshMart Omnichannel Shopping Suite",
            providerOrgId = "org_pixelcraft_01",
            providerName = "PixelCraft Studios",
            buyerOrgId = "org_freshmart_01",
            buyerName = "FreshMart Global",
            projectCategory = "Mobile & Cloud Engineering",
            startEstimate = "Immediate (Within 5 days)",
            expectedCompletion = "6 Weeks",
            currentVersion = 2,
            status = ProposalStatus.REVISION_REQUESTED,
            currency = "USD",
            subtotal = 3600.0,
            discountPercent = 0.0,
            taxPercent = 5.0,
            totalAmount = 3780.0,
            items = listOf(
                ProposalItem("sb1", "Flutter Mobile Application", "Mobile Engineering", 1, 2000.0, 2000.0),
                ProposalItem("sb2", "Push Notification Integration", "Cloud Computing", 1, 500.0, 500.0),
                ProposalItem("sb3", "Admin Dashboard Development", "Web & Admin", 1, 800.0, 800.0),
                ProposalItem("sb4", "Cloud Deployment", "Cloud Computing", 1, 300.0, 300.0)
            ),
            scope = ProposalScope(
                overview = "Complete omnichannel mobile shopping solution with real-time inventory synchronization.",
                objectives = listOf("Deliver production-ready mobile shopping app", "Setup automated push notifications for order tracking", "Deploy scalable cloud backend"),
                scopeOfWork = "End-to-end architecture, UI design implementation, Firestore database schema, backend security rules, and staging deployment.",
                deliverables = listOf("Mobile application binaries", "Admin dashboard source code", "Cloud infrastructure deployment", "Technical documentation"),
                technologies = listOf("Flutter", "Kotlin", "Firestore", "FCM", "GCP"),
                timelineWeeks = 6
            ),
            terms = ProposalTerms(
                paymentMilestones = listOf("40% Upon Project Kickoff ($1,512.00)", "40% Upon Beta Release ($1,512.00)", "20% Upon Final UAT Sign-off ($756.00)"),
                paymentTermsDays = 15,
                validityDays = 30,
                revisionPolicy = "Up to 2 revision rounds within Deal Room",
                warrantyMonths = 3
            ),
            scopeSummary = "Complete end-to-end grocery mobile shopping platform, inventory admin console, automated FCM push alerts, and hardened Cloud backend.",
            lastUpdated = "2 hours ago"
        ),
        Proposal(
            id = "prop_102",
            title = "LogiFast Fleet Dispatch Tracker",
            providerOrgId = "org_pixelcraft_01",
            providerName = "PixelCraft Studios",
            buyerOrgId = "org_logifast_02",
            buyerName = "LogiFast Logistics",
            projectCategory = "Telematics & IoT",
            startEstimate = "Next Monday",
            expectedCompletion = "4 Weeks",
            currentVersion = 1,
            status = ProposalStatus.APPROVED,
            currency = "USD",
            subtotal = 5400.0,
            discountPercent = 5.0,
            taxPercent = 5.0,
            totalAmount = 5386.5,
            items = listOf(
                ProposalItem("sb1", "Fleet Mobile Telematics App", "Mobile Engineering", 1, 3500.0, 3500.0),
                ProposalItem("sb4", "GPS Geo-fencing & Real-time Backend", "Cloud Computing", 1, 1900.0, 1900.0)
            ),
            scopeSummary = "Driver mobile companion app with route telematics and real-time fleet synchronization.",
            lastUpdated = "Yesterday"
        )
    )

    val DealRooms = listOf(
        DealRoomSummary(
            id = "deal_freshmart_01",
            title = "FreshMart E-Commerce Solution Deal Room",
            buyerName = "FreshMart Global",
            providerName = "PixelCraft Studios",
            proposalVersion = "v2 (Revision Under Review)",
            proposalValue = 3780.0,
            status = DealRoomStatus.ACTIVE,
            unreadCount = 2,
            lastActivityTime = "14 mins ago"
        ),
        DealRoomSummary(
            id = "deal_logifast_02",
            title = "LogiFast Telematics Suite",
            buyerName = "LogiFast Logistics",
            providerName = "PixelCraft Studios",
            proposalVersion = "v1 (Contract Finalized)",
            proposalValue = 5386.5,
            status = DealRoomStatus.COMPLETED,
            unreadCount = 0,
            lastActivityTime = "3 days ago"
        )
    )

    val SampleContracts = listOf(
        ContractRecord(
            id = "ctr_99201",
            proposalId = "prop_101",
            title = "FreshMart Mobile & Cloud Master Services Agreement (v2.0)",
            originalSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            timestamp = "2026-11-28 09:30:00 UTC",
            fileSizeFormatted = "2.4 MB (PDF/A Secure)",
            status = HashVerificationStatus.VERIFIED_INTEGRITY,
            providerSignatory = "David Vance (CEO, PixelCraft Studios)",
            buyerSignatory = "Sarah Chen (Head of Procurement, FreshMart)"
        )
    )
}
