package com.verideal.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verideal.app.data.model.ProposalStatus
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.ProposalBuilderViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalsListScreen(
    viewModel: ProposalBuilderViewModel,
    onBack: () -> Unit,
    onCreateNewProposal: () -> Unit,
    onOpenDealRoom: () -> Unit = {}
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val proposals by viewModel.proposals.collectAsState()

    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Submitted", "Under Review", "Revision Requested", "Approved", "Draft")

    val filteredProposals = proposals.filter { p ->
        when (selectedFilter) {
            "All" -> true
            "Submitted" -> p.status == ProposalStatus.SUBMITTED
            "Under Review" -> p.status == ProposalStatus.IN_REVIEW
            "Revision Requested" -> p.status == ProposalStatus.REVISION_REQUESTED
            "Approved" -> p.status == ProposalStatus.APPROVED
            "Draft" -> p.status == ProposalStatus.DRAFT
            else -> true
        }
    }

    val totalCount = proposals.size
    val draftCount = proposals.count { it.status == ProposalStatus.DRAFT }
    val submittedCount = proposals.count { it.status == ProposalStatus.SUBMITTED }
    val inNegotiationCount = proposals.count { it.status == ProposalStatus.REVISION_REQUESTED || it.status == ProposalStatus.IN_REVIEW }
    val approvedCount = proposals.count { it.status == ProposalStatus.APPROVED }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PrimaryNavy,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = "PROPOSAL MANAGEMENT",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Modular B2B Quotations & Live Version Tracking",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        VeriDealSecondaryButton(
                            onClick = {
                                viewModel.resetBuilder()
                                onCreateNewProposal()
                            },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Proposal", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Metrics KPI Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricChip(label = "Total", count = totalCount, color = PrimaryNavy, modifier = Modifier.weight(1f))
                    MetricChip(label = "Draft", count = draftCount, color = TextSecondary, modifier = Modifier.weight(1f))
                    MetricChip(label = "Review", count = inNegotiationCount, color = StatusWarning, modifier = Modifier.weight(1f))
                    MetricChip(label = "Won", count = approvedCount, color = StatusSuccess, modifier = Modifier.weight(1f))
                }
            }

            // Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filters) { filter ->
                        val isSelected = selectedFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) PrimaryNavy else SurfaceLight)
                                .border(1.dp, if (isSelected) PrimaryNavy else CardBorderLight, RoundedCornerShape(16.dp))
                                .clickable { selectedFilter = filter }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = filter,
                                color = if (isSelected) Color.White else TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Proposals List
            items(filteredProposals) { proposal ->
                VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = proposal.title,
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(StatusInfoBg)
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "v${proposal.currentVersion}.0",
                                        color = PrimaryBlue,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Client: ${proposal.buyerName} • Updated ${proposal.lastUpdated}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        ProposalStatusBadge(status = proposal.status)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Deliverable Items summary
                    Text(
                        text = "${proposal.items.size} Service Blocks: " + proposal.items.joinToString(", ") { it.title },
                        color = TextPrimary,
                        fontSize = 11.sp,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("CONTRACT VALUE", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(currencyFormat.format(proposal.totalAmount), color = PrimaryNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VeriDealOutlinedButton(
                                onClick = onOpenDealRoom,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Deal Room", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceLight)
            .border(1.dp, CardBorderLight, RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text("$count", color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
