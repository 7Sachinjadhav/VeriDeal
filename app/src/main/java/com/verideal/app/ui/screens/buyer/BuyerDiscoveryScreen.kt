package com.verideal.app.ui.screens.buyer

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
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.BuyerDiscoveryViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerDiscoveryScreen(
    viewModel: BuyerDiscoveryViewModel,
    onBack: () -> Unit,
    onOpenDealRoom: () -> Unit,
    onInspectPassport: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val query by viewModel.requirementQuery.collectAsState()
    val matchResult by viewModel.matchResult.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: AI Requirement Matching, 1: Agency Directory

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
                                    text = "DISCOVER & MATCH AGENCIES",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Deterministic & AI Capability Matching Engine",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tab Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TabButton(
                            title = "Requirement Matcher",
                            isSelected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        TabButton(
                            title = "Browse Agencies",
                            isSelected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedTab == 0) {
                // 1. Natural Language RFP Requirement Prompt Card
                item {
                    VeriDealCard {
                        Text(
                            text = "PROJECT RFP REQUIREMENTS INPUT",
                            color = PrimaryNavy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { viewModel.onQueryChanged(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Enter your software requirements (e.g. Flutter mobile app, payment gateway, FCM push, cloud hosting)...", fontSize = 12.sp) },
                            maxLines = 4,
                            shape = RoundedCornerShape(10.dp),
                            textStyle = veriDealTextStyle,
                            colors = veriDealTextFieldColors()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Compares against verified skills, blocks & case proof",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                            VeriDealPrimaryButton(
                                onClick = { viewModel.runMatching() },
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analyze Match", fontSize = 11.sp)
                            }
                        }
                    }
                }

                // 2. Matching Score Banner
                if (matchResult != null) {
                    val result = matchResult!!
                    item {
                        VeriDealCard(
                            borderColor = StatusSuccessBorder,
                            backgroundColor = StatusSuccessBg
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(StatusSuccess),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${result.matchPercentage}%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "HIGH CONFIDENCE MATCH",
                                            color = StatusSuccess,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = result.matchedAgency.name,
                                            color = PrimaryNavy,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Trust Score: ${result.matchedAgency.trustScore}/100 • Verified Agency",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                VeriDealSecondaryButton(
                                    onClick = onOpenDealRoom,
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Open Deal Room", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // 3. Matched Verified Capabilities
                    item {
                        VeriDealSectionHeader(
                            title = "Matching Capabilities (${result.matchedCapabilities.size})",
                            subtitle = "Evidence-backed competencies satisfying RFP requirements"
                        )
                    }

                    items(result.matchedCapabilities) { skill ->
                        VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skill.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("${skill.category} • ${skill.yearsExperience} yrs exp", color = TextSecondary, fontSize = 11.sp)
                                }
                                VerificationStatusBadge(status = skill.status)
                            }
                        }
                    }

                    // 4. Suggested Reusable Service Blocks
                    item {
                        VeriDealSectionHeader(
                            title = "Suggested Service Blocks (${result.suggestedServiceBlocks.size})",
                            subtitle = "Ready LEGO blocks matching your required deliverables"
                        )
                    }

                    items(result.suggestedServiceBlocks) { block ->
                        VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(block.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Est. ~${block.durationDays} Days • ${block.deliverables.size} Deliverables", color = TextSecondary, fontSize = 11.sp)
                                }
                                Text(currencyFormat.format(block.price), color = PrimaryNavy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 5. Supporting Case Studies Proof
                    item {
                        VeriDealSectionHeader(
                            title = "Supporting Project Case Studies (${result.supportingCaseStudies.size})",
                            subtitle = "Proven client outcomes with similar architecture"
                        )
                    }

                    items(result.supportingCaseStudies) { cs ->
                        VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                            Text(cs.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Client: ${cs.clientName} (${cs.clientIndustry})", color = TextSecondary, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(cs.measurableOutcome, color = StatusSuccess, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // 6. Clarifying Questions Generated
                    item {
                        VeriDealCard {
                            Text("CLARIFYING PROCUREMENT QUESTIONS", color = PrimaryNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            result.clarifyingQuestions.forEach { q ->
                                Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                                    Text("• ", color = SecondaryTeal, fontWeight = FontWeight.Bold)
                                    Text(q, color = TextPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // 7. AI Advisory Notice (Strictly Labeled)
                    item {
                        VeriDealCard(
                            borderColor = PrimaryBlueLight,
                            backgroundColor = StatusInfoBg
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SmartToy, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI ARCHITECTURAL ADVISORY", color = PrimaryNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            result.aiRecommendations.forEach { rec ->
                                Text(rec, color = TextPrimary, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(vertical = 2.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Note: AI recommendations are advisory only and distinct from verified agency capability credentials.",
                                color = TextSecondary,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            } else {
                // Tab 1: Browse Agencies Directory
                items(viewModel.agencies) { agency ->
                    VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(agency.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (agency.isVerified) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(StatusSuccessBg)
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("VERIFIED", color = StatusSuccess, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(agency.tagline, color = TextSecondary, fontSize = 11.sp)
                                Text("${agency.industry} • ${agency.size}", color = PrimaryNavy, fontSize = 11.sp)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(StatusInfoBg)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text("Score: ${agency.trustScore}", color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onInspectPassport) {
                                Text("View Passport", fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            VeriDealPrimaryButton(
                                onClick = onOpenDealRoom,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Invite to Deal Room", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) SecondaryTeal else Color(0xFF1E293B))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
