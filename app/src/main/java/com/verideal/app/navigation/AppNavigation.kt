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
import com.verideal.app.ui.screens.buyer.*
import com.verideal.app.ui.screens.common.DigitalDealRoomScreen
import com.verideal.app.ui.screens.common.PlaceholderTabScreen
import com.verideal.app.ui.screens.provider.*
import com.verideal.app.ui.viewmodel.*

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
    val buyerDiscoveryViewModel = remember { BuyerDiscoveryViewModel(repository) }
    val dealRoomViewModel = remember { DealRoomViewModel(repository) }
    val contractVerificationViewModel = remember { ContractVerificationViewModel(repository) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: if (workspaceState.currentWorkspace == WorkspaceType.PROVIDER) {
        NavRoute.PROVIDER_DASHBOARD
    } else {
        NavRoute.BUYER_DASHBOARD
    }

    // Determine if bottom bar should be visible (hidden inside full creation/detail flows)
    val showBottomBar = currentRoute != NavRoute.PROVIDER_PROPOSAL_BUILDER

    Scaffold(
        topBar = {
            if (currentRoute != NavRoute.PROVIDER_CAPABILITIES &&
                currentRoute != NavRoute.PROVIDER_CASE_STUDIES &&
                currentRoute != NavRoute.PROVIDER_SERVICE_BLOCKS &&
                currentRoute != NavRoute.PROVIDER_PROPOSALS &&
                currentRoute != NavRoute.PROVIDER_PROPOSAL_BUILDER &&
                currentRoute != NavRoute.PROVIDER_DEAL_ROOM &&
                currentRoute != NavRoute.BUYER_DEAL_ROOM &&
                currentRoute != NavRoute.BUYER_DISCOVER &&
                currentRoute != NavRoute.BUYER_VERIFICATION) {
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

                // Phase 6: Digital Deal Room (Provider Mode)
                composable(NavRoute.PROVIDER_DEAL_ROOM) {
                    DigitalDealRoomScreen(
                        viewModel = dealRoomViewModel,
                        onBack = { navController.navigate(NavRoute.PROVIDER_DASHBOARD) },
                        currentWorkspace = WorkspaceType.PROVIDER,
                        onNavigateToOtpApproval = { navController.navigate(NavRoute.BUYER_VERIFICATION) }
                    )
                }

                // Phase 8: Contract Vault (Provider Mode)
                composable(NavRoute.PROVIDER_SETTINGS) {
                    ContractVerificationScreen(
                        viewModel = contractVerificationViewModel,
                        onBack = { navController.navigate(NavRoute.PROVIDER_DASHBOARD) }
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

                // Phase 5: Agency Discovery & Intelligent Requirement Matcher
                composable(NavRoute.BUYER_DISCOVER) {
                    BuyerDiscoveryScreen(
                        viewModel = buyerDiscoveryViewModel,
                        onBack = { navController.navigate(NavRoute.BUYER_DASHBOARD) },
                        onOpenDealRoom = { navController.navigate(NavRoute.BUYER_DEAL_ROOM) },
                        onInspectPassport = { navController.navigate(NavRoute.PROVIDER_CAPABILITIES) }
                    )
                }

                // Phase 5: Received Proposals Inbox
                composable(NavRoute.BUYER_PROPOSALS) {
                    ProposalsListScreen(
                        viewModel = proposalBuilderViewModel,
                        onBack = { navController.navigate(NavRoute.BUYER_DASHBOARD) },
                        onCreateNewProposal = { navController.navigate(NavRoute.PROVIDER_PROPOSAL_BUILDER) },
                        onOpenDealRoom = { navController.navigate(NavRoute.BUYER_DEAL_ROOM) }
                    )
                }

                // Phase 6: Digital Deal Room (Buyer Mode)
                composable(NavRoute.BUYER_DEAL_ROOM) {
                    DigitalDealRoomScreen(
                        viewModel = dealRoomViewModel,
                        onBack = { navController.navigate(NavRoute.BUYER_DASHBOARD) },
                        currentWorkspace = WorkspaceType.BUYER,
                        onNavigateToOtpApproval = { navController.navigate(NavRoute.BUYER_VERIFICATION) }
                    )
                }

                // Phase 7 & 8: Simulated OTP Approval & SHA-256 Contract Verification (Buyer Mode)
                composable(NavRoute.BUYER_VERIFICATION) {
                    ContractVerificationScreen(
                        viewModel = contractVerificationViewModel,
                        onBack = { navController.navigate(NavRoute.BUYER_DASHBOARD) }
                    )
                }
            }
        }
    }
}
