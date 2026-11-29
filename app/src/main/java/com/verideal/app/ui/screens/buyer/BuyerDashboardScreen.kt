package com.verideal.app.ui.screens.buyer

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verideal.app.data.model.ProposalStatus
import com.verideal.app.data.repository.AppRepository
import com.verideal.app.data.sample.SampleData
import com.verideal.app.navigation.NavRoute
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BuyerDashboardScreen(
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { AppRepository.getInstance(context) }
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    val proposals by repository.proposals.collectAsState()
    val contracts by repository.contracts.collectAsState()
    val buyerProjects by repository.buyerProjects.collectAsState()
    val appliedProjects = buyerProjects.filter { it.isInterested && !it.isAccepted }

    val proposal = proposals.firstOrNull { it.id == "prop_101" } ?: proposals.firstOrNull() ?: SampleData.ActiveProposals.first()
    val contract = contracts.firstOrNull() ?: SampleData.SampleContracts.first()

    val pendingApprovalCount = proposals.count { it.status == ProposalStatus.SUBMITTED || it.status == ProposalStatus.REVISION_REQUESTED }

    var showPostProjectDialog by remember { mutableStateOf(false) }
    var newProjectTitle by remember { mutableStateOf("") }
    var newProjectBudget by remember { mutableStateOf("4500") }
    var newProjectCategory by remember { mutableStateOf("Mobile & Cloud Engineering") }
    var newProjectTimeline by remember { mutableStateOf("6") }
    var newProjectDesc by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Buyer Procurement Header Card
        item {
            VeriDealCard(
                backgroundColor = PrimaryNavyDark,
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
                                text = "FreshMart Global",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PrimaryBlue)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "BUYER",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Buyer Workspace • Enterprise Procurement Portal",
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Active RFP: Omnichannel Grocery Shopping App",
                            color = SecondaryTealLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showPostProjectDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = PrimaryNavyDark)
                                Spacer(Modifier.width(4.dp))
                                Text("+ Post Project (RFP)", color = PrimaryNavyDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            VeriDealOutlinedButton(
                                onClick = { onNavigate(NavRoute.PROVIDER_PROPOSAL_BUILDER) },
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp), tint = SecondaryTealLight)
                                Spacer(Modifier.width(4.dp))
                                Text("Proposal Builder", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // 1.5. New Agency Application Alert (When Provider Clicks Interested)
        if (appliedProjects.isNotEmpty()) {
            items(appliedProjects.size) { idx ->
                val app = appliedProjects[idx]
                VeriDealCard(
                    backgroundColor = Color(0xFFF0FDF4),
                    borderColor = Color(0xFF22C55E)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF16A34A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "🔔 New Agency Application Received!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF14532D)
                            )
                            Text(
                                text = "${app.interestedAgencyName} applied for '${app.title}'",
                                fontSize = 11.sp,
                                color = Color(0xFF166534),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Score: ${app.interestedAgencyTrustScore}/100",
                                color = Color(0xFF15803D),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Applicant: ${app.interestedAgencyName} (Verified Agency)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PrimaryNavy
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Verified Expertise: ${app.interestedAgencySkills.ifBlank { "Flutter & Native Mobile, Cloud Backend, Payment Gateways" }}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                        Spacer(Modifier.height(8.dp))

                        // Verified Google Drive Proof Section
                        Text(
                            text = "📄 Verified Certificate & Skill Proof (Google Drive):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = PrimaryNavy
                        )
                        Spacer(Modifier.height(4.dp))

                        val driveLink = app.interestedAgencyProofDriveLink.ifBlank {
                            repository.certifications.value.firstOrNull { it.proofDriveLink.isNotBlank() }?.proofDriveLink
                                ?: "https://drive.google.com/file/d/1VeriDeal_Certified_Credentials_Proof/view"
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    try {
                                        val url = if (driveLink.startsWith("http")) driveLink else "https://$driveLink"
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Cannot open drive link: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, PrimaryBlueLight)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudDone,
                                        contentDescription = null,
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Google Drive Certificate / Skill Proof",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = PrimaryNavy
                                        )
                                        Text(
                                            text = driveLink,
                                            fontSize = 10.sp,
                                            color = PrimaryBlue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(PrimaryBlue)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Verify Link", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(3.dp))
                                        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Click the link above to inspect the agency's verified certificate on Google Drive before approving.",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            repository.acceptBuyerProjectApplication(app.id)
                            onNavigate(NavRoute.BUYER_DEAL_ROOM)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("✅ Accept & Communicate in Deal Room", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Buyer Procurement KPI Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VeriDealStatCard(
                        title = "Received Proposals",
                        value = "${proposals.size} Offers",
                        icon = Icons.Default.Inbox,
                        iconColor = PrimaryBlue,
                        iconBgColor = StatusInfoBg,
                        trendText = "v${proposal.currentVersion} in review",
                        trendColor = StatusWarning,
                        modifier = Modifier.weight(1f)
                    )
                    VeriDealStatCard(
                        title = "Active Deal Rooms",
                        value = "1 Room",
                        icon = Icons.Default.Forum,
                        iconColor = SecondaryTeal,
                        iconBgColor = StatusTealBg,
                        trendText = "PixelCraft Active",
                        trendColor = SecondaryTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VeriDealStatCard(
                        title = "Pending Approvals",
                        value = "$pendingApprovalCount Ready",
                        icon = Icons.Default.LockClock,
                        iconColor = StatusWarning,
                        iconBgColor = StatusWarningBg,
                        trendText = "Requires OTP Sign",
                        trendColor = StatusWarning,
                        modifier = Modifier.weight(1f)
                    )
                    VeriDealStatCard(
                        title = "Verified Contracts",
                        value = "${contracts.size} Secured",
                        icon = Icons.Default.Security,
                        iconColor = StatusSuccess,
                        iconBgColor = StatusSuccessBg,
                        trendText = "SHA-256 Validated",
                        trendColor = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Intelligent Requirement Matcher Banner (Hackfest Key Feature)
        item {
            VeriDealCard(
                borderColor = PrimaryBlueLight,
                backgroundColor = StatusInfoBg
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Intelligent Requirement Matching",
                            color = PrimaryNavy,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target: Flutter mobile app, FCM push notifications, Cloud backend",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Top Match: PixelCraft Studios (96% Match)",
                        color = StatusSuccess,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    VeriDealPrimaryButton(
                        onClick = { onNavigate(NavRoute.BUYER_DISCOVER) },
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Compare Agencies", fontSize = 11.sp)
                    }
                }
            }
        }

        // 4. In-Review Proposal with Revision Details
        item {
            VeriDealSectionHeader(
                title = "Proposals & Offers from Verified Agencies",
                subtitle = "Review capability breakdown, match scores & request deal room",
                actionText = "Compare All",
                onActionClick = { onNavigate(NavRoute.BUYER_DISCOVER) }
            )
        }

        val displayProposals = if (proposals.isNotEmpty()) proposals else listOf(SampleData.ActiveProposals.first())
        items(displayProposals.size) { idx ->
            val prop = displayProposals[idx]
            VeriDealCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prop.title,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "From: ${prop.providerName}",
                                color = PrimaryBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(StatusSuccessBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${prop.matchScore}% Match",
                                    color = StatusSuccess,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    ProposalStatusBadge(status = prop.status)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Breakdown list of items
                if (prop.items.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceVariantLight)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        prop.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "• ${item.title}",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = currencyFormat.format(item.totalPrice),
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                val certProofLink = repository.certifications.value.firstOrNull { it.proofDriveLink.isNotBlank() }?.proofDriveLink
                    ?: "https://drive.google.com/file/d/1VeriDeal_Agency_Certificate_Proof/view"
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEFF6FF))
                        .clickable {
                            try {
                                val url = if (certProofLink.startsWith("http")) certProofLink else "https://$certProofLink"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Cannot open drive link: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Agency Certificate Proof (Google Drive)", color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.OpenInNew, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(10.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Investment (v${prop.currentVersion})",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = currencyFormat.format(prop.totalAmount),
                            color = PrimaryNavy,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!prop.buyerInterested && !prop.dealRoomPermitted) {
                        Button(
                            onClick = {
                                repository.expressBuyerInterest(prop.id, "FreshMart Global")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Select Project & Request Deal Room", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (prop.buyerInterested && !prop.dealRoomPermitted) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "⏳ Inquiry Sent • Awaiting Provider Approval",
                                color = Color(0xFF92400E),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VeriDealOutlinedButton(
                                onClick = { onNavigate(NavRoute.BUYER_DEAL_ROOM) },
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("💬 Deal Room", fontSize = 11.sp)
                            }
                            VeriDealSecondaryButton(
                                onClick = { onNavigate(NavRoute.BUYER_VERIFICATION) },
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Approve (OTP)", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // 5. Contract Integrity & SHA-256 Fingerprint Widget
        item {
            VeriDealSectionHeader(
                title = "Contract Vault & SHA-256 Sign-off",
                subtitle = "Cryptographic integrity check for signed agreements",
                actionText = "Verify Files",
                onActionClick = { onNavigate(NavRoute.BUYER_VERIFICATION) }
            )
        }

        item {
            VeriDealCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contract.title,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${contract.fileSizeFormatted} • ${contract.timestamp}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    ContractHashBadge(status = contract.status)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Cryptographic hash preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF0F172A))
                        .padding(8.dp)
                ) {
                    Column {
                        Text(
                            text = "SHA-256 FINGERPRINT",
                            color = SecondaryTealLight,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = contract.originalSha256,
                            color = Color(0xFFCBD5E1),
                            fontSize = 10.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }

    if (showPostProjectDialog) {
        AlertDialog(
            onDismissRequest = { showPostProjectDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PostAdd, contentDescription = null, tint = PrimaryNavy)
                    Spacer(Modifier.width(8.dp))
                    Text("Post Project Requirement", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Posted by FreshMart Global • Will appear immediately on Provider Dashboards with 'I'm Interested' button.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = newProjectTitle,
                        onValueChange = { newProjectTitle = it },
                        label = { Text("Project Title") },
                        placeholder = { Text("e.g. EV Charging Assistance App") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newProjectBudget,
                            onValueChange = { newProjectBudget = it },
                            label = { Text("Budget ($)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newProjectTimeline,
                            onValueChange = { newProjectTimeline = it },
                            label = { Text("Duration (Wks)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = newProjectCategory,
                        onValueChange = { newProjectCategory = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newProjectDesc,
                        onValueChange = { newProjectDesc = it },
                        label = { Text("Project Description & Scope") },
                        placeholder = { Text("Key requirements and expected deliverables...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val budgetVal = newProjectBudget.toDoubleOrNull() ?: 4500.0
                        val weeksVal = newProjectTimeline.toIntOrNull() ?: 6
                        val titleVal = newProjectTitle.ifBlank { "Enterprise Solution Requirement" }
                        repository.postBuyerProject(
                            title = titleVal,
                            category = newProjectCategory.ifBlank { "Mobile & Cloud Engineering" },
                            budget = budgetVal,
                            timelineWeeks = weeksVal,
                            description = newProjectDesc.ifBlank { "Client project requirement posted by FreshMart Global." }
                        )
                        showPostProjectDialog = false
                        newProjectTitle = ""
                        newProjectDesc = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                ) {
                    Text("Post to Providers 🚀", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostProjectDialog = false }) {
                    Text("Cancel", fontSize = 12.sp)
                }
            }
        )
    }
}
