package com.verideal.app.navigation

object NavRoute {
    // Auth & Onboarding Routes
    const val AUTH_LOGIN = "auth_login"
    const val AUTH_VERIFY_EMAIL = "auth_verify_email"
    const val AUTH_ORG_ONBOARDING = "auth_org_onboarding"
    const val AUTH_ORG_CREATE = "auth_org_create"

    // Provider Routes
    const val PROVIDER_DASHBOARD = "provider_dashboard"
    const val PROVIDER_CAPABILITIES = "provider_capabilities"
    const val PROVIDER_CASE_STUDIES = "provider_case_studies"
    const val PROVIDER_SERVICE_BLOCKS = "provider_service_blocks"
    const val PROVIDER_PROPOSALS = "provider_proposals"
    const val PROVIDER_PROPOSAL_BUILDER = "provider_proposal_builder"
    const val PROVIDER_DEAL_ROOM = "provider_deal_room"
    const val PROVIDER_SETTINGS = "provider_settings"

    // Buyer Routes
    const val BUYER_DASHBOARD = "buyer_dashboard"
    const val BUYER_DISCOVER = "buyer_discover"
    const val BUYER_PROPOSALS = "buyer_proposals"
    const val BUYER_DEAL_ROOM = "buyer_deal_room"
    const val BUYER_VERIFICATION = "buyer_verification"
}
