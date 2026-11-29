package com.verideal.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verideal.app.data.model.Proposal
import com.verideal.app.data.repository.AppRepository
import com.verideal.app.navigation.NavRoute
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProviderDashboardScreen(
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { AppRepository.getInstance(context) }
    val org by repository.organization.collectAsState()
    val skills by repository.skills.collectAsState()
    val proposals by repository.proposals.collectAsState()
    val caseStudies by repository.caseStudies.collectAsState()
    val buyerProjects by repository.buyerProjects.collectAsState()

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val totalProposalValue = proposals.sumOf { it.totalAmount }

    var projectToApply by remember { mutableStateOf<com.verideal.app.data.model.BuyerProject?>(null) }
    var applicationDriveProofLink by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Agency Overview Banner
        item {
            VeriDealCard(
                backgroundColor = PrimaryNavy,
                borderColor = Color(0xFF1E293B)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = org.name,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SecondaryTeal)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "VERIFIED",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${org.industry} • ${org.location}",
                            color = TextSecondaryDark,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Trust Score: ${org.trustScore}/100",
                                color = StatusSuccessBorder,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "•",
                                color = TextSecondaryDark,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "${caseStudies.size} Evidenced Projects",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 1.5. Enterprise Buyer Inquiry Notification Card (When Buyer Selects Project)
        val buyerInquiries = proposals.filter { it.buyerInterested && !it.dealRoomPermitted }
        if (buyerInquiries.isNotEmpty()) {
            items(buyerInquiries.size) { idx ->
                val inquiryProposal = buyerInquiries[idx]
                VeriDealCard(
                    backgroundColor = Color(0xFFFEF3C7),
                    borderColor = Color(0xFFF59E0B)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD97706)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "🔔 Incoming Enterprise Buyer Inquiry!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF78350F)
                            )
                            Text(
                                text = "${inquiryProposal.buyerInterestOrgName.ifBlank { "FreshMart Global" }} selected '${inquiryProposal.title}'",
                                fontSize = 11.sp,
                                color = Color(0xFF92400E)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFDE68A))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${inquiryProposal.matchScore}% Match",
                                color = Color(0xFF78350F),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "The enterprise buyer reviewed your proposal, verified scope & pricing, and requested to initiate negotiations in the Digital Deal Room.",
                        fontSize = 11.sp,
                        color = Color(0xFF92400E)
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            repository.permitDealRoom(inquiryProposal.id)
                            onNavigate(NavRoute.PROVIDER_DEAL_ROOM)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Accept & Permit to Deal Room", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Enterprise KPI Metrics Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VeriDealStatCard(
                        title = "Proposed Pipeline",
                        value = currencyFormat.format(totalProposalValue),
                        icon = Icons.Default.MonetizationOn,
                        iconColor = PrimaryNavy,
                        iconBgColor = StatusInfoBg,
                        trendText = "${proposals.size} Total Deals",
                        trendColor = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    VeriDealStatCard(
                        title = "Active Proposals",
                        value = "${proposals.size}",
                        icon = Icons.Default.Description,
                        iconColor = SecondaryTeal,
                        iconBgColor = StatusTealBg,
                        trendText = "1 Revision v2",
                        trendColor = SecondaryTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VeriDealStatCard(
                        title = "Capabilities",
                        value = "${skills.size} Skills",
                        icon = Icons.Default.VerifiedUser,
                        iconColor = StatusSuccess,
                        iconBgColor = StatusSuccessBg,
                        trendText = "${caseStudies.size} Case Studies",
                        trendColor = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    VeriDealStatCard(
                        title = "Win Rate",
                        value = "87.5%",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        iconColor = PrimaryBlue,
                        iconBgColor = StatusInfoBg,
                        trendText = "+5.2% vs avg",
                        trendColor = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Quick Action Toolbar
        item {
            VeriDealCard(contentPadding = PaddingValues(12.dp)) {
                Text(
                    text = "QUICK ACTIONS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionButton(
                        icon = Icons.Default.AddCircleOutline,
                        label = "New Proposal",
                        onClick = { onNavigate(NavRoute.PROVIDER_PROPOSAL_BUILDER) }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Badge,
                        label = "Passport",
                        onClick = { onNavigate(NavRoute.PROVIDER_CAPABILITIES) }
                    )
                    QuickActionButton(
                        icon = Icons.Default.WorkOutline,
                        label = "Case Studies",
                        onClick = { onNavigate(NavRoute.PROVIDER_CASE_STUDIES) }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Layers,
                        label = "Service Blocks",
                        onClick = { onNavigate(NavRoute.PROVIDER_SERVICE_BLOCKS) }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Lock,
                        label = "Vault",
                        onClick = { onNavigate(NavRoute.PROVIDER_SETTINGS) }
                    )
                }
            }
        }

        // 3.5. Available Buyer Projects (Open RFPs)
        item {
            VeriDealSectionHeader(
                title = "🏢 Available Buyer Projects (Open RFPs)",
                subtitle = "Browse project requirements posted by enterprise buyers & express interest",
                actionText = "Live RFPs (${buyerProjects.size})",
                onActionClick = {}
            )
        }

        items(buyerProjects.size) { idx ->
            val project = buyerProjects[idx]
            VeriDealCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Posted by: ${project.buyerOrgName} • ${project.category}",
                            color = PrimaryBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StatusInfoBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$${NumberFormat.getNumberInstance(Locale.US).format(project.budget)}",
                            color = PrimaryNavy,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = project.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(10.dp))
                // Required Skills Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    project.requiredSkills.take(3).forEach { skill ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SurfaceVariantLight)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(skill, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Duration: ${project.timelineWeeks} Weeks",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    if (!project.isInterested) {
                        Button(
                            onClick = {
                                val defaultLink = repository.certifications.value.firstOrNull { it.proofDriveLink.isNotBlank() }?.proofDriveLink
                                    ?: repository.skills.value.firstOrNull { it.proofDriveLink.isNotBlank() }?.proofDriveLink
                                    ?: "https://drive.google.com/file/d/1VeriDeal_Agency_Certificate_Proof/view"
                                applicationDriveProofLink = defaultLink
                                projectToApply = project
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("⚡ I'm Interested (Apply)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (project.isInterested && !project.isAccepted) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Applied • Awaiting Buyer Acceptance", color = Color(0xFF92400E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Button(
                            onClick = { onNavigate(NavRoute.PROVIDER_DEAL_ROOM) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("💬 Enter Deal Room", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. Active Proposals & Negotiating Deals
        item {
            VeriDealSectionHeader(
                title = "Active Proposals & Deals",
                subtitle = "Track real-time revisions, reviews & approvals",
                actionText = "Manage All",
                onActionClick = { onNavigate(NavRoute.PROVIDER_PROPOSALS) }
            )
        }

        if (proposals.isEmpty()) {
            item {
                VeriDealCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(StatusInfoBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddBusiness,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No Projects Created Yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Launch the Intelligent Proposal Builder to assemble verified service blocks, calculate milestones, and publish proposals directly to enterprise buyers.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        VeriDealPrimaryButton(
                            onClick = { onNavigate(NavRoute.PROVIDER_PROPOSAL_BUILDER) },
                            modifier = Modifier.height(38.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Launch Proposal Builder", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(proposals.size) { index ->
                val proposal = proposals[index]
                ProposalItemCard(
                    proposal = proposal,
                    onOpenDealRoom = { onNavigate(NavRoute.PROVIDER_DEAL_ROOM) }
                )
            }
        }

        // 5. Capability Passport Snapshot
        item {
            VeriDealSectionHeader(
                title = "Capability Passport Snapshot",
                subtitle = "Evidence-backed vs self-declared skill matrix",
                actionText = "View Full Passport",
                onActionClick = { onNavigate(NavRoute.PROVIDER_CAPABILITIES) }
            )
        }

        item {
            VeriDealCard {
                skills.take(4).forEachIndexed { i, skill ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = skill.name,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${skill.category} • ${skill.yearsExperience} yrs exp",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        VerificationStatusBadge(status = skill.status)
                    }
                    if (i < 3) {
                        HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                    }
                }
            }
        }
    }

    if (projectToApply != null) {
        val proj = projectToApply!!
        AlertDialog(
            onDismissRequest = { projectToApply = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SecondaryTeal)
                    Spacer(Modifier.width(8.dp))
                    Text("Apply & Submit Certificate Proof", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Project: '${proj.title}'",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PrimaryNavy
                    )
                    Text(
                        text = "Posted by: ${proj.buyerOrgName} • Budget: $${NumberFormat.getNumberInstance(Locale.US).format(proj.budget)}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Google Drive Certificate / Skills Proof Link*:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = PrimaryNavy
                    )
                    OutlinedTextField(
                        value = applicationDriveProofLink,
                        onValueChange = { applicationDriveProofLink = it },
                        label = { Text("Certificate Drive Link") },
                        placeholder = { Text("https://drive.google.com/file/d/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "This link will reflect directly on FreshMart Global's Buyer Dashboard so the buyer can click and verify your certificate proof.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        repository.expressInterestInBuyerProject(proj.id, applicationDriveProofLink)
                        projectToApply = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(15.dp), tint = PrimaryNavyDark)
                    Spacer(Modifier.width(6.dp))
                    Text("Submit Application 🚀", color = PrimaryNavyDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToApply = null }) {
                    Text("Cancel", fontSize = 12.sp)
                }
            }
        )
    }
}

@Composable
private fun ProposalItemCard(
    proposal: Proposal,
    onOpenDealRoom: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    VeriDealCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = proposal.title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Client: ${proposal.buyerName} • Version v${proposal.currentVersion}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            ProposalStatusBadge(status = proposal.status)
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Total Contract Value",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Text(
                    text = currencyFormat.format(proposal.totalAmount),
                    color = PrimaryNavy,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            val buttonText = when {
                proposal.dealRoomPermitted -> "💬 Deal Room"
                proposal.buyerInterested -> "🔔 Accept Inquiry"
                else -> "Open Deal Room"
            }

            VeriDealOutlinedButton(
                onClick = onOpenDealRoom,
                modifier = Modifier.height(36.dp)
            ) {
                Text(buttonText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceVariantLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = PrimaryNavy,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
