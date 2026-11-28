package com.verideal.app.ui.screens.buyer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.verideal.app.data.model.HashVerificationStatus
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.ContractVerificationViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractVerificationScreen(
    viewModel: ContractVerificationViewModel,
    onBack: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val contracts by viewModel.contracts.collectAsState()
    val showOtpDialog by viewModel.showOtpDialog.collectAsState()
    val simulatedOtp by viewModel.simulatedGeneratedOtp.collectAsState()
    val enteredOtp by viewModel.enteredOtp.collectAsState()
    val otpError by viewModel.otpError.collectAsState()
    val approvalSuccess by viewModel.approvalSuccess.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()

    val targetContract = contracts.firstOrNull()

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
                                    text = "CONTRACT INTEGRITY VAULT",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Simulated OTP Approval & SHA-256 Sign-off",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // OTP Approval Trigger
                        VeriDealSecondaryButton(
                            onClick = { viewModel.startOtpApproval("prop_101") },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.LockClock, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sign via OTP", fontSize = 11.sp)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Status Message Alert (if verified or tampered)
            if (statusMsg != null && targetContract != null) {
                item {
                    val isTamper = targetContract.status == HashVerificationStatus.CONTENT_MISMATCH_DETECTED
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isTamper) StatusErrorBg else StatusSuccessBg)
                            .border(1.dp, if (isTamper) StatusErrorBorder else StatusSuccessBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isTamper) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isTamper) StatusError else StatusSuccess,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = statusMsg!!,
                                color = if (isTamper) StatusError else StatusSuccess,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 2. Active Executed Contract Card
            items(contracts) { contract ->
                VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contract.title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Version v${contract.proposalVersion}.0 • ${contract.fileSizeFormatted}", color = TextSecondary, fontSize = 11.sp)
                        }
                        ContractHashBadge(status = contract.status)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Signatories Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceVariantLight)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("SIGNATORIES & TIMESTAMPS:", color = PrimaryNavy, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("• Agency: ${contract.providerSignatory}", color = TextPrimary, fontSize = 11.sp)
                        Text("• Buyer: ${contract.buyerSignatory}", color = TextPrimary, fontSize = 11.sp)
                        Text("• Executed: ${contract.timestamp}", color = TextSecondary, fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Cryptographic SHA-256 Fingerprint Display
                    Text("RECORDED SHA-256 FINGERPRINT (IMMUTABLE):", color = PrimaryNavy, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F172A))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = contract.originalSha256,
                            color = Color(0xFFCBD5E1),
                            fontSize = 10.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }

                    if (contract.status == HashVerificationStatus.CONTENT_MISMATCH_DETECTED) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("CURRENT COMPUTED FILE HASH:", color = StatusError, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(StatusErrorBg)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = contract.currentSha256,
                                color = StatusError,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Verification & Tamper Simulation Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VeriDealPrimaryButton(
                            onClick = { viewModel.verifyContract(contract.id) },
                            modifier = Modifier.weight(1f).height(36.dp)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Re-Verify Hash", fontSize = 11.sp)
                        }

                        if (contract.status == HashVerificationStatus.CONTENT_MISMATCH_DETECTED) {
                            VeriDealSecondaryButton(
                                onClick = { viewModel.restoreOriginal(contract.id) },
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) {
                                Text("Restore File", fontSize = 11.sp)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.simulateTamper(contract.id) },
                                modifier = Modifier.weight(1f).height(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Simulate Tamper", fontSize = 10.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Simulated OTP Approval Dialog (Section 15)
    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showOtpDialog.value = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = SecondaryTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simulated OTP Approval", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Demo indicator banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(StatusWarningBg)
                            .border(1.dp, StatusWarningBorder, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text("DEMO SIMULATION ONLY", color = StatusWarning, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("Simulated 6-digit OTP code: $simulatedOtp", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Valid for 60 seconds • Max 3 attempts", color = TextSecondary, fontSize = 10.sp)
                        }
                    }

                    if (approvalSuccess != null) {
                        val record = approvalSuccess!!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(StatusSuccessBg)
                                .padding(8.dp)
                        ) {
                            Column {
                                Text("APPROVAL RECORDED SUCCESSFULLY", color = StatusSuccess, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("Approver: ${record.approverName} (${record.approverRole})", color = TextPrimary, fontSize = 11.sp)
                                Text("Linked to: Proposal v${record.proposalVersion} (${currencyFormat.format(record.totalAmount)})", color = TextPrimary, fontSize = 11.sp)
                            }
                        }
                    } else {
                        Text("Enter the 6-digit simulated OTP to authorize proposal sign-off:", fontSize = 12.sp)
                        OutlinedTextField(
                            value = enteredOtp,
                            onValueChange = { viewModel.enteredOtp.value = it },
                            placeholder = { Text("Enter 6 digits (e.g. $simulatedOtp)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = veriDealTextStyle,
                            colors = veriDealTextFieldColors()
                        )

                        if (otpError != null) {
                            Text(otpError!!, color = StatusError, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                if (approvalSuccess == null) {
                    VeriDealSecondaryButton(
                        onClick = { viewModel.submitOtp("prop_101") }
                    ) {
                        Text("Verify & Approve")
                    }
                } else {
                    VeriDealPrimaryButton(
                        onClick = { viewModel.showOtpDialog.value = false }
                    ) {
                        Text("Done")
                    }
                }
            },
            dismissButton = {
                if (approvalSuccess == null) {
                    TextButton(onClick = { viewModel.showOtpDialog.value = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
}
