package com.verideal.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verideal.app.data.model.Proposal
import com.verideal.app.data.model.VerificationStatus
import com.verideal.app.data.sample.SampleData
import com.verideal.app.navigation.NavRoute
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProviderDashboardScreen(
    onNavigate: (String) -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val passport = SampleData.PixelCraftPassport
    val proposals = SampleData.ActiveProposals
    val totalProposalValue = proposals.sumOf { it.totalAmount }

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
                                text = "PixelCraft Studios",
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
                            text = "Provider Workspace • Enterprise IT Agency",
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Trust Score: 98/100",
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
                                text = "6 Evidenced Projects",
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
                        trendText = "+24% this quarter",
                        trendColor = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    VeriDealStatCard(
                        title = "Active Deal Rooms",
                        value = "${SampleData.DealRooms.size}",
                        icon = Icons.Default.Forum,
                        iconColor = SecondaryTeal,
                        iconBgColor = StatusTealBg,
                        trendText = "2 In Negotiation",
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
                        value = "${passport.skills.size} Skills",
                        icon = Icons.Default.VerifiedUser,
                        iconColor = StatusSuccess,
                        iconBgColor = StatusSuccessBg,
                        trendText = "3 Certifications",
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
                        onClick = { onNavigate(NavRoute.PROVIDER_PROPOSALS) }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Badge,
                        label = "Passport",
                        onClick = { onNavigate(NavRoute.PROVIDER_CAPABILITIES) }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Layers,
                        label = "Service Blocks",
                        onClick = { onNavigate(NavRoute.PROVIDER_PROPOSALS) }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Lock,
                        label = "Contract Vault",
                        onClick = { onNavigate(NavRoute.PROVIDER_SETTINGS) }
                    )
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

        items(proposals.size) { index ->
            val proposal = proposals[index]
            ProposalItemCard(
                proposal = proposal,
                onOpenDealRoom = { onNavigate(NavRoute.PROVIDER_DEAL_ROOM) }
            )
        }

        // 5. Capability Passport Snapshot (Evidence vs Self-Declared distinction)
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
                passport.skills.take(4).forEachIndexed { i, skill ->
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

            VeriDealOutlinedButton(
                onClick = onOpenDealRoom,
                modifier = Modifier.height(36.dp)
            ) {
                Text("Open Deal Room", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceVariantLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = PrimaryNavy,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
