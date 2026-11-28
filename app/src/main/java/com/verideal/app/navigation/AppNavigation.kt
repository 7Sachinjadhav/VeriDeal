package com.verideal.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.verideal.app.data.model.WorkspaceType
import com.verideal.app.data.repository.AppRepository
import com.verideal.app.ui.components.VeriDealBottomNavBar
import com.verideal.app.ui.components.VeriDealTopAppBar
import com.verideal.app.ui.screens.buyer.BuyerDashboardScreen
import com.verideal.app.ui.screens.common.PlaceholderTabScreen
import com.verideal.app.ui.screens.provider.*
import com.verideal.app.ui.viewmodel.CapabilityViewModel
import com.verideal.app.ui.viewmodel.CaseStudiesViewModel
import com.verideal.app.ui.viewmodel.ProposalBuilderViewModel
import com.verideal.app.ui.viewmodel.ServiceBlocksViewModel

@Composable
fun AppNavigation(
    workspaceState: WorkspaceStateManager = remember { WorkspaceStateManager() }
) {
    val context = LocalContext.current
    val repository = remember { AppRepository.getInstance(context) }

    val capabilityViewModel = remember { CapabilityViewModel(repository) }
    val caseStudiesViewModel = remember { CaseStudiesViewModel(repository) }
    val serviceBlocksViewModel = remember { ServiceBlocksViewModel(repository) }
    val proposalBuilderViewModel = remember { ProposalBuilderViewModel(repository) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: if (workspaceState.currentWorkspace == WorkspaceType.PROVIDER) {
        NavRoute.PROVIDER_DASHBOARD
    } else {
        NavRoute.BUYER_DASHBOARD
    }

    // Determine if bottom bar should be visible (hidden inside Proposal Builder for focused creation flow)
    val showBottomBar = currentRoute != NavRoute.PROVIDER_PROPOSAL_BUILDER

    Scaffold(
        topBar = {
            if (currentRoute != NavRoute.PROVIDER_CAPABILITIES &&
                currentRoute != NavRoute.PROVIDER_CASE_STUDIES &&
                currentRoute != NavRoute.PROVIDER_SERVICE_BLOCKS &&
                currentRoute != NavRoute.PROVIDER_PROPOSALS &&
                currentRoute != NavRoute.PROVIDER_PROPOSAL_BUILDER) {
                VeriDealTopAppBar(
                    currentWorkspace = workspaceState.currentWorkspace,
                    orgName = workspaceState.currentOrg.name,
                    onToggleWorkspace = {
                        workspaceState.toggleWorkspace()
                        val targetRoute = if (workspaceState.currentWorkspace == WorkspaceType.PROVIDER) {
                            NavRoute.PROVIDER_DASHBOARD
                        } else {
                            NavRoute.BUYER_DASHBOARD
                        }
                        navController.navigate(targetRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                VeriDealBottomNavBar(
                    workspaceType = workspaceState.currentWorkspace,
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = NavRoute.PROVIDER_DASHBOARD
            ) {
                // =============================================================
                // PROVIDER WORKSPACE ROUTES
                // =============================================================
                composable(NavRoute.PROVIDER_DASHBOARD) {
                    ProviderDashboardScreen(
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }

                // Phase 2: Capability Passport & Profile
                composable(NavRoute.PROVIDER_CAPABILITIES) {
                    CapabilityPassportScreen(
                        viewModel = capabilityViewModel,
                        onBack = { navController.navigate(NavRoute.PROVIDER_DASHBOARD) },
                        onNavigateToCaseStudies = { navController.navigate(NavRoute.PROVIDER_CASE_STUDIES) }
                    )
                }

                // Phase 3: Case Studies Portfolio
                composable(NavRoute.PROVIDER_CASE_STUDIES) {
                    CaseStudiesScreen(
                        viewModel = caseStudiesViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                // Phase 3: Reusable Service Blocks Catalog
                composable(NavRoute.PROVIDER_SERVICE_BLOCKS) {
                    ServiceBlocksScreen(
                        viewModel = serviceBlocksViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                // Phase 4: Proposal Management Dashboard
                composable(NavRoute.PROVIDER_PROPOSALS) {
                    ProposalsListScreen(
                        viewModel = proposalBuilderViewModel,
                        onBack = { navController.navigate(NavRoute.PROVIDER_DASHBOARD) },
                        onCreateNewProposal = { navController.navigate(NavRoute.PROVIDER_PROPOSAL_BUILDER) },
                        onOpenDealRoom = { navController.navigate(NavRoute.PROVIDER_DEAL_ROOM) }
                    )
                }

                // Phase 4: Guided 6-Step Proposal Builder & PDF Generation
                composable(NavRoute.PROVIDER_PROPOSAL_BUILDER) {
                    ProposalBuilderScreen(
                        viewModel = proposalBuilderViewModel,
                        onBack = { navController.popBackStack() },
                        onProposalSubmitted = {
                            navController.navigate(NavRoute.PROVIDER_PROPOSALS) {
                                popUpTo(NavRoute.PROVIDER_PROPOSALS) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NavRoute.PROVIDER_DEAL_ROOM) {
                    PlaceholderTabScreen(
                        title = "Digital Deal Room",
                        subtitle = "Real-time buyer/provider collaborative negotiation room",
                        icon = Icons.Default.Forum,
                        details = listOf(
                            "Real-time synchronized message channel between PixelCraft and FreshMart",
                            "Live side-by-side proposal version comparison (v1 vs v2 revision highlighting)",
                            "Audit log of all negotiation comments, scope adjustments, and price changes",
                            "Direct trigger for buyer approval workflow and simulated OTP sign-off"
                        ),
                        onBackToDashboard = { navController.navigate(NavRoute.PROVIDER_DASHBOARD) }
                    )
                }

                composable(NavRoute.PROVIDER_SETTINGS) {
                    PlaceholderTabScreen(
                        title = "Contract Vault & Security",
                        subtitle = "SHA-256 cryptographic sign-offs & organization settings",
                        icon = Icons.Default.Security,
                        details = listOf(
                            "Immutable contract file storage with SHA-256 hash fingerprints",
                            "Audit trail of signatories, timestamps, and document verification history",
                            "Tamper detection engine: re-hashing files to flag modified agreements",
                            "Organization access control, member role permissions, and profile settings"
                        ),
                        onBackToDashboard = { navController.navigate(NavRoute.PROVIDER_DASHBOARD) }
                    )
                }

                // =============================================================
                // BUYER WORKSPACE ROUTES
                // =============================================================
                composable(NavRoute.BUYER_DASHBOARD) {
                    BuyerDashboardScreen(
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }
                composable(NavRoute.BUYER_DISCOVER) {
                    PlaceholderTabScreen(
                        title = "Agency Discovery & AI Matching",
                        subtitle = "Requirement matcher powered by deterministic matching & Gemini AI",
                        icon = Icons.Default.Search,
                        details = listOf(
                            "Natural language RFP requirement input (e.g. Flutter, Payments, Push, Cloud)",
                            "Deterministic capability matcher scoring agency technical skills and case studies",
                            "Gemini AI recommendation engine identifying capability gaps and proposing service blocks",
                            "Direct invite to shared Deal Room to request initial proposals"
                        ),
                        onBackToDashboard = { navController.navigate(NavRoute.BUYER_DASHBOARD) }
                    )
                }
                composable(NavRoute.BUYER_PROPOSALS) {
                    PlaceholderTabScreen(
                        title = "Received Proposals Inbox",
                        subtitle = "Review incoming agency bids, price structures & revision history",
                        icon = Icons.Default.Inbox,
                        details = listOf(
                            "Organized inbox of proposals from invited and matching agencies",
                            "Detailed pricing breakdowns, milestone schedules, and legal terms",
                            "One-click revision request workflow with specific feedback annotations",
                            "Preparation for executive sign-off and simulated OTP authentication"
                        ),
                        onBackToDashboard = { navController.navigate(NavRoute.BUYER_DASHBOARD) }
                    )
                }
                composable(NavRoute.BUYER_DEAL_ROOM) {
                    PlaceholderTabScreen(
                        title = "Buyer Digital Deal Room",
                        subtitle = "Collaborative review space with PixelCraft Studios",
                        icon = Icons.Default.Forum,
                        details = listOf(
                            "Direct communication channel with agency project architects",
                            "Side-by-side diff of proposed service block adjustments between v1 and v2",
                            "Shared document viewer for project specifications and architecture diagrams",
                            "Approval trigger with simulated short-lived OTP verification"
                        ),
                        onBackToDashboard = { navController.navigate(NavRoute.BUYER_DASHBOARD) }
                    )
                }
                composable(NavRoute.BUYER_VERIFICATION) {
                    PlaceholderTabScreen(
                        title = "Simulated OTP & Contract Integrity",
                        subtitle = "Two-factor approval sign-off and SHA-256 integrity verification",
                        icon = Icons.Default.Security,
                        details = listOf(
                            "Simulated OTP generator (clearly marked DEMO ONLY with 60s validity)",
                            "Server-side hash validation and attempt-limiting security rules",
                            "Automated SHA-256 contract fingerprinting upon successful approval",
                            "Cryptographic file verification: detects any unauthorized edits to PDF contract"
                        ),
                        onBackToDashboard = { navController.navigate(NavRoute.BUYER_DASHBOARD) }
                    )
                }
            }
        }
    }
}
