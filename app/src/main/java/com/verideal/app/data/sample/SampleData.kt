package com.verideal.app.data.sample

import com.verideal.app.data.model.*

object SampleData {

    val PixelCraftOrg = Organization(
        id = "org_pixelcraft_01",
        name = "PixelCraft Studios",
        tagline = "Enterprise Mobile & Cloud Engineering Agency",
        industry = "Software Development & IT Consulting",
        size = "25-50 Engineers",
        type = WorkspaceType.PROVIDER,
        isVerified = true,
        activeDealsCount = 3,
        memberCount = 8
    )

    val FreshMartOrg = Organization(
        id = "org_freshmart_01",
        name = "FreshMart Global",
        tagline = "National Retail & Omnichannel Grocery Network",
        industry = "Retail & Supply Chain",
        size = "500+ Employees",
        type = WorkspaceType.BUYER,
        isVerified = true,
        activeDealsCount = 2,
        memberCount = 12
    )

    val PixelCraftPassport = CapabilityPassport(
        orgId = "org_pixelcraft_01",
        orgName = "PixelCraft Studios",
        overview = "Specialized software agency with 7+ years of experience delivering robust native and cross-platform mobile apps, cloud architectures, and real-time backend systems.",
        skills = listOf(
            SkillItem("s1", "Flutter & Native Android (Kotlin)", "Mobile Engineering", 96, 6, VerificationStatus.VERIFIED, 4),
            SkillItem("s2", "Cloud Firestore & Node Backend", "Cloud Infrastructure", 92, 5, VerificationStatus.VERIFIED, 3),
            SkillItem("s3", "Payment Gateways (Stripe/Razorpay)", "Fintech Integration", 88, 4, VerificationStatus.EVIDENCE_BACKED, 2),
            SkillItem("s4", "Enterprise Push Notifications (FCM)", "Messaging & Cloud", 90, 5, VerificationStatus.VERIFIED, 3),
            SkillItem("s5", "AI/LLM Agent Integrations (Gemini API)", "Applied AI", 85, 2, VerificationStatus.EVIDENCE_BACKED, 1),
            SkillItem("s6", "Cybersecurity & SHA-256 Sign-off", "Security Compliance", 82, 3, VerificationStatus.SELF_DECLARED, 0)
        ),
        certifications = listOf(
            CertificationItem("c1", "Google Cloud Certified Professional Architect", "Google Cloud", "2024", "GCP-ARCH-84920", VerificationStatus.VERIFIED),
            CertificationItem("c2", "Android Certified Enterprise Developer", "Google Developers", "2023", "AND-DEV-41209", VerificationStatus.VERIFIED),
            CertificationItem("c3", "ISO 27001 Security Practice Certified", "BSI Global", "2025", "ISO-SEC-99201", VerificationStatus.EVIDENCE_BACKED)
        ),
        totalCaseStudies = 6,
        trustScore = 98
    )

    val ServiceBlocks = listOf(
        ServiceBlock(
            id = "sb1",
            name = "E-Commerce Mobile Application (Flutter/Native)",
            category = "Mobile App",
            description = "High-performance consumer mobile shopping app with real-time catalog, cart, and push notifications.",
            price = 2000.0,
            estimatedWeeks = 4,
            deliverables = listOf("Android & iOS Builds", "Source Code Repository", "Offline Data Caching", "Unit & UI Tests")
        ),
        ServiceBlock(
            id = "sb2",
            name = "Real-time Push Notifications & FCM Engine",
            category = "Messaging",
            description = "Automated omnichannel notification pipeline supporting order alerts, promotional triggers, and live tracking.",
            price = 500.0,
            estimatedWeeks = 1,
            deliverables = listOf("FCM Setup", "Topic & Segment Broadcasting", "Delivery Analytics Dashboard")
        ),
        ServiceBlock(
            id = "sb3",
            name = "Enterprise Admin Dashboard & Inventory Portal",
            category = "Web & Admin",
            description = "Responsive role-based web dashboard for store managers and inventory tracking.",
            price = 800.0,
            estimatedWeeks = 2,
            deliverables = listOf("Admin Portal", "Role-Based Access Control", "Exportable CSV/PDF Reporting")
        ),
        ServiceBlock(
            id = "sb4",
            name = "Secure Cloud Infrastructure & Firestore Setup",
            category = "Cloud & DevOps",
            description = "Hardened backend rules, Firestore database indexes, serverless functions, and CI/CD pipelines.",
            price = 300.0,
            estimatedWeeks = 1,
            deliverables = listOf("Firestore Security Rules", "Cloud Functions API", "Automated Backups")
        ),
        ServiceBlock(
            id = "sb5",
            name = "Integrated Payment Gateway & Reconciliation",
            category = "Fintech",
            description = "Seamless checkout integration supporting cards, UPI, wallets, and automated ledger webhooks.",
            price = 450.0,
            estimatedWeeks = 1,
            deliverables = listOf("Payment Gateway SDK", "Webhook Handlers", "Failed Transaction Recovery")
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
            currentVersion = 2,
            status = ProposalStatus.REVISION_REQUESTED,
            subtotal = 3600.0,
            discountPercent = 0.0,
            taxPercent = 5.0,
            totalAmount = 3780.0,
            items = listOf(
                ProposalItem("sb1", "E-Commerce Mobile Application (Flutter/Native)", 1, 2000.0, 2000.0),
                ProposalItem("sb2", "Real-time Push Notifications & FCM Engine", 1, 500.0, 500.0),
                ProposalItem("sb3", "Enterprise Admin Dashboard & Inventory Portal", 1, 800.0, 800.0),
                ProposalItem("sb4", "Secure Cloud Infrastructure & Firestore Setup", 1, 300.0, 300.0)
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
            currentVersion = 1,
            status = ProposalStatus.APPROVED,
            subtotal = 5400.0,
            discountPercent = 5.0,
            taxPercent = 5.0,
            totalAmount = 5386.5,
            items = listOf(
                ProposalItem("sb1", "Fleet Mobile Telematics App", 1, 3500.0, 3500.0),
                ProposalItem("sb4", "GPS Geo-fencing & Real-time Backend", 1, 1900.0, 1900.0)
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
