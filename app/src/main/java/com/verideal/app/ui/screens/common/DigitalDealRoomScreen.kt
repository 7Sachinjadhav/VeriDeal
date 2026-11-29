package com.verideal.app.ui.screens.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.verideal.app.data.model.WorkspaceType
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.DealRoomViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalDealRoomScreen(
    viewModel: DealRoomViewModel,
    onBack: () -> Unit,
    currentWorkspace: WorkspaceType,
    onNavigateToOtpApproval: () -> Unit = {}
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val messages by viewModel.messages.collectAsState()
    val currentProposal = viewModel.currentProposal
    val messageInput by viewModel.messageInput.collectAsState()
    val showRevisionDialog by viewModel.showRevisionDialog.collectAsState()
    val showVersionDiff by viewModel.showVersionDiffModal.collectAsState()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    val senderName = if (currentWorkspace == WorkspaceType.PROVIDER) "${viewModel.currentOrg.value.name} Lead" else "Sarah Chen"
    val senderRole = if (currentWorkspace == WorkspaceType.PROVIDER) "Authorized Provider Lead" else "Procurement Director (Buyer)"
    val senderOrgId = if (currentWorkspace == WorkspaceType.PROVIDER) viewModel.currentOrg.value.id else "org_freshmart_01"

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
                                    text = "DIGITAL DEAL ROOM",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                val agencyDisplayName = currentProposal?.providerName ?: viewModel.currentOrg.value.name
                                val buyerDisplayName = currentProposal?.buyerName ?: "FreshMart Global"
                                Text(
                                    text = "$agencyDisplayName ⇄ $buyerDisplayName",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Version Compare Button
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1E293B))
                                .clickable { viewModel.showVersionDiffModal.value = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Difference, contentDescription = null, tint = SecondaryTealLight, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Diff v1/v2", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Live Message Input & Revision Actions
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding(),
                color = SurfaceLight,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { viewModel.messageInput.value = it },
                            placeholder = { Text("Write message or negotiation comment...", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused && messages.isNotEmpty()) {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(messages.size)
                                        }
                                    }
                                },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            textStyle = veriDealTextStyle,
                            colors = veriDealTextFieldColors()
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                viewModel.sendMessage(senderName, senderRole, senderOrgId)
                                coroutineScope.launch {
                                    if (messages.isNotEmpty()) {
                                        listState.animateScrollToItem(messages.size)
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(PrimaryNavy)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Context Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.showRevisionDialog.value = true },
                            modifier = Modifier.weight(1f).height(32.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Request Revision", fontSize = 11.sp)
                        }

                        Button(
                            onClick = onNavigateToOtpApproval,
                            modifier = Modifier.weight(1f).height(32.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Approve (OTP)", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Shared Proposal Context Header Card
            item {
                if (currentProposal != null) {
                    VeriDealCard(backgroundColor = PrimaryNavyDark, borderColor = Color(0xFF1E293B)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(currentProposal.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(SecondaryTeal)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("v${currentProposal.currentVersion}.0", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Buyer: ${currentProposal.buyerName} • Agency: ${currentProposal.providerName}", color = TextSecondaryDark, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("AGREED VALUE", color = TextSecondaryDark, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(currencyFormat.format(currentProposal.totalAmount), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 2. Timeline & Chat Messages
            items(messages) { msg ->
                val isMe = msg.senderOrgId == senderOrgId
                val isSystem = msg.senderOrgId == "system"

                if (isSystem) {
                    // System Security Audit Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(StatusInfoBg)
                            .border(1.dp, StatusInfoBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(msg.content, color = PrimaryNavy, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else if (msg.isRevisionRequest) {
                    // Revision Request Alert Bubble
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(StatusWarningBg)
                            .border(1.dp, StatusWarningBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(msg.senderName, color = StatusWarning, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(msg.timestamp, color = TextSecondary, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(msg.content, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                } else {
                    // Standard Collaborative Chat Bubble
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isMe) 12.dp else 2.dp,
                                        bottomEnd = if (isMe) 2.dp else 12.dp
                                    )
                                )
                                .background(if (isMe) PrimaryNavy else SurfaceLight)
                                .border(1.dp, if (isMe) PrimaryNavy else CardBorderLight, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = msg.senderName,
                                        color = if (isMe) SecondaryTealLight else PrimaryBlue,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = msg.timestamp,
                                        color = if (isMe) TextSecondaryDark else TextSecondary,
                                        fontSize = 9.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.content,
                                    color = if (isMe) Color.White else TextPrimary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Side-by-Side Proposal Version Diff (v1 vs v2)
    if (showVersionDiff) {
        AlertDialog(
            onDismissRequest = { viewModel.showVersionDiffModal.value = false },
            title = { Text("Proposal Version History & Diff", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Highlighting revisions between Version 1 and Version 2:", fontSize = 12.sp, color = TextSecondary)

                    // Version 1 Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceVariantLight)
                            .padding(8.dp)
                    ) {
                        Column {
                            Text("Version 1.0 (Initial Bid) • $3,600.00", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                            Text("• 4 Service Blocks: Flutter App, FCM, Admin Portal, Cloud Deploy", fontSize = 11.sp, color = TextSecondary)
                            Text("• Milestones: 50% Kickoff, 50% Completion", fontSize = 11.sp, color = TextSecondary)
                        }
                    }

                    // Version 2 Box (Changed terms & pricing)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(StatusSuccessBg)
                            .border(1.dp, StatusSuccessBorder, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Version 2.0 (Active Revision) • $3,780.00", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StatusSuccess)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("[+$180.00]", fontSize = 10.sp, color = StatusSuccess, fontWeight = FontWeight.Bold)
                            }
                            Text("• Added: Payment Gateway Integration ($450 with 10% bundle discount)", fontSize = 11.sp, color = TextPrimary)
                            Text("• Revised Milestones: 40% Kickoff, 40% Beta, 20% Sign-off", fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(onClick = { viewModel.showVersionDiffModal.value = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Modal: Request Revision Dialog
    if (showRevisionDialog) {
        var revisionNotes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { viewModel.showRevisionDialog.value = false },
            title = { Text("Request Proposal Revision", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter required changes to deliverables, pricing, or milestone terms:", fontSize = 12.sp, color = TextSecondary)
                    OutlinedTextField(
                        value = revisionNotes,
                        onValueChange = { revisionNotes = it },
                        placeholder = { Text("e.g. Please add automated payment reconciliation...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors()
                    )
                }
            },
            confirmButton = {
                VeriDealSecondaryButton(
                    onClick = {
                        if (revisionNotes.isNotBlank()) {
                            viewModel.requestRevision(revisionNotes)
                        }
                    }
                ) {
                    Text("Send Revision Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showRevisionDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
