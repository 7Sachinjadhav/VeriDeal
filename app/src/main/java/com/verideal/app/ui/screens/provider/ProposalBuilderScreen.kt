package com.verideal.app.ui.screens.provider

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.verideal.app.data.model.ProposalStatus
import com.verideal.app.data.sample.SampleData
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.ProposalBuilderViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalBuilderScreen(
    viewModel: ProposalBuilderViewModel,
    onBack: () -> Unit,
    onProposalSubmitted: () -> Unit,
    isBuyerMode: Boolean = false
) {
    val context = LocalContext.current
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    val currentStep by viewModel.currentStep.collectAsState()
    val title by viewModel.proposalTitle.collectAsState()
    val buyer by viewModel.selectedBuyer.collectAsState()
    val category by viewModel.projectCategory.collectAsState()
    val description by viewModel.projectDescription.collectAsState()
    val timelineWeeks by viewModel.timelineWeeks.collectAsState()

    val availableBlocks by viewModel.availableServiceBlocks.collectAsState()
    val selectedItems by viewModel.selectedLineItems.collectAsState()

    val discountPercent by viewModel.discountPercent.collectAsState()
    val taxPercent by viewModel.taxPercent.collectAsState()

    val generatedPdf by viewModel.generatedPdfFile.collectAsState()
    val submittedProposal by viewModel.submissionSuccessProposal.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    var showCustomItemDialog by remember { mutableStateOf(false) }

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
                                    text = "INTELLIGENT PROPOSAL BUILDER",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Step $currentStep of 6 • ${getStepTitle(currentStep)}",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Reset or Draft Button
                        TextButton(
                            onClick = {
                                val draft = viewModel.saveDraft()
                                Toast.makeText(context, "Draft saved: ${draft.title}", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Save Draft", color = Color.White, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Step Indicator Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (step in 1..6) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (step <= currentStep) SecondaryTealLight else Color(0xFF334155))
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceLight,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1 && submittedProposal == null) {
                        VeriDealOutlinedButton(
                            onClick = { viewModel.previousStep() },
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("Previous")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (submittedProposal == null) {
                        if (currentStep < 6) {
                            VeriDealPrimaryButton(
                                onClick = { viewModel.nextStep() },
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text("Next Step")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            VeriDealSecondaryButton(
                                onClick = {
                                    viewModel.submitProposal(isBuyerMode = isBuyerMode)
                                },
                                modifier = Modifier.height(40.dp),
                                enabled = !isSubmitting
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSubmitting) "Publishing..." else if (isBuyerMode) "Publish to Providers" else "Submit to Buyer")
                            }
                        }
                    } else {
                        VeriDealPrimaryButton(
                            onClick = {
                                viewModel.resetBuilder()
                                onProposalSubmitted()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isBuyerMode) "Return to Buyer Dashboard" else "View All Proposals")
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
            // STEP 1: BASIC INFORMATION
            if (currentStep == 1) {
                item {
                    VeriDealCard {
                        Text("STEP 1: PROJECT & BUYER IDENTIFICATION", color = PrimaryNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        VeriDealTextField(
                            value = title,
                            onValueChange = { viewModel.proposalTitle.value = it },
                            label = { Text("Proposal Title*") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Select Target Buyer Organization:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = buyer.id == SampleData.FreshMartOrg.id,
                                onClick = { viewModel.selectedBuyer.value = SampleData.FreshMartOrg },
                                label = { Text("FreshMart Global (Retail)") }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        VeriDealTextField(
                            value = category,
                            onValueChange = { viewModel.projectCategory.value = it },
                            label = { Text("Project Category") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        VeriDealTextField(
                            value = description,
                            onValueChange = { viewModel.projectDescription.value = it },
                            label = { Text("Executive Project Overview*") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        VeriDealTextField(
                            value = timelineWeeks.toString(),
                            onValueChange = { viewModel.timelineWeeks.value = it.toIntOrNull() ?: 6 },
                            label = { Text("Estimated Delivery Duration (Weeks)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            // STEP 2: SELECT REUSABLE SERVICE BLOCKS
            if (currentStep == 2) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Select Service Blocks (${selectedItems.size} Selected)", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showCustomItemDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Custom Item", fontSize = 11.sp)
                        }
                    }
                }

                items(availableBlocks) { block ->
                    val isSelected = selectedItems.any { it.serviceBlockId == block.id }
                    val currentQty = selectedItems.find { it.serviceBlockId == block.id }?.quantity ?: 1

                    VeriDealCard(
                        borderColor = if (isSelected) PrimaryBlue else CardBorderLight,
                        backgroundColor = if (isSelected) StatusInfoBg else SurfaceLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { viewModel.toggleServiceBlockSelection(block) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(block.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(block.category, color = TextSecondary, fontSize = 11.sp)
                                    Text(block.description, color = TextPrimary, fontSize = 11.sp, maxLines = 2)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(currencyFormat.format(block.price), color = PrimaryNavy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("⏱ ~${block.durationDays}d", color = SecondaryTeal, fontSize = 10.sp)
                            }
                        }

                        if (isSelected) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Quantity: ", fontSize = 11.sp, color = TextSecondary)
                                IconButton(
                                    onClick = { viewModel.updateItemQuantity(block.id, -1) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease", tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                                }
                                Text("$currentQty", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 6.dp))
                                IconButton(
                                    onClick = { viewModel.updateItemQuantity(block.id, 1) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Increase", tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // STEP 3: PRICING BREAKDOWN
            if (currentStep == 3) {
                item {
                    VeriDealCard {
                        Text("STEP 3: FINANCIAL CALCULATION BREAKDOWN", color = PrimaryNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))

                        selectedItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${item.quantity} x ${currencyFormat.format(item.unitPrice)}", color = TextSecondary, fontSize = 10.sp)
                                }
                                Text(currencyFormat.format(item.totalPrice), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = CardBorderLight, thickness = 0.5.dp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Discount & Tax configuration
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VeriDealTextField(
                                value = discountPercent.toString(),
                                onValueChange = { viewModel.discountPercent.value = it.toDoubleOrNull() ?: 0.0 },
                                label = { Text("Discount (%)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            VeriDealTextField(
                                value = taxPercent.toString(),
                                onValueChange = { viewModel.taxPercent.value = it.toDoubleOrNull() ?: 5.0 },
                                label = { Text("Applicable Tax (%)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", color = TextSecondary, fontSize = 12.sp)
                            Text(currencyFormat.format(viewModel.subtotal), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (discountPercent > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount ($discountPercent%)", color = StatusSuccess, fontSize = 12.sp)
                                Text("- " + currencyFormat.format(viewModel.discountAmount), color = StatusSuccess, fontSize = 12.sp)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Applicable Tax ($taxPercent%)", color = TextSecondary, fontSize = 12.sp)
                            Text("+ " + currencyFormat.format(viewModel.taxAmount), color = TextSecondary, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryNavy)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("GRAND TOTAL (USD)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(currencyFormat.format(viewModel.grandTotal), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }

            // STEP 4: PROJECT SCOPE & OBJECTIVES
            if (currentStep == 4) {
                item {
                    VeriDealCard {
                        Text("STEP 4: DETAILED PROJECT SCOPE & MILESTONES", color = PrimaryNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        VeriDealTextField(
                            value = viewModel.scopeOverview.collectAsState().value,
                            onValueChange = { viewModel.scopeOverview.value = it },
                            label = { Text("Scope Overview & Architecture Architecture*") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Expected Turnkey Deliverables:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        viewModel.scopeDeliverables.collectAsState().value.forEach { del ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(del, color = TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // STEP 5: TERMS & CONDITIONS
            if (currentStep == 5) {
                item {
                    VeriDealCard {
                        Text("STEP 5: COMMERCIAL TERMS & PAYMENT SCHEDULE", color = PrimaryNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Configured Milestone Invoicing:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        viewModel.paymentTerms.collectAsState().value.forEach { term ->
                            Text("• $term", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        VeriDealTextField(
                            value = viewModel.validityDays.collectAsState().value.toString(),
                            onValueChange = { viewModel.validityDays.value = it.toIntOrNull() ?: 30 },
                            label = { Text("Proposal Validity Period (Days)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        VeriDealTextField(
                            value = viewModel.revisionPolicy.collectAsState().value,
                            onValueChange = { viewModel.revisionPolicy.value = it },
                            label = { Text("Revision & Negotiation Terms") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            // STEP 6: PREVIEW & SUBMISSION
            if (currentStep == 6) {
                if (submittedProposal != null) {
                    val submitted = submittedProposal!!
                    item {
                        VeriDealCard(
                            borderColor = StatusSuccessBorder,
                            backgroundColor = StatusSuccessBg
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(if (isBuyerMode) "PROJECT RFP PUBLISHED SUCCESSFULLY" else "PROPOSAL SUBMITTED SUCCESSFULLY", color = StatusSuccess, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(if (isBuyerMode) "Now visible on Provider Dashboard with 'I'm Interested' button" else "Version 1.0 snapshot stored immutably in Firestore", color = TextPrimary, fontSize = 11.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Project: ${submitted.title}", color = PrimaryNavy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (isBuyerMode) "Posted by: FreshMart Global" else "Target Client: ${submitted.buyerName}", color = TextPrimary, fontSize = 12.sp)
                            Text("Estimated Value: ${currencyFormat.format(submitted.totalAmount)}", color = PrimaryNavy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                item {
                    VeriDealCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("PROPOSAL DOCUMENT PREVIEW", color = PrimaryNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(StatusInfoBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("VERSION 1.0", color = PrimaryBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Prepared by: PixelCraft Studios for ${buyer.name}", color = TextSecondary, fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Selected Items Table Preview
                        selectedItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("• ${item.title} (x${item.quantity})", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text(currencyFormat.format(item.totalPrice), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Contract Value:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryNavy)
                            Text(currencyFormat.format(viewModel.grandTotal), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryNavy)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // PDF Action Button
                        VeriDealOutlinedButton(
                            onClick = {
                                viewModel.generatePdf(context)
                                Toast.makeText(context, "Official PDF Document Generated!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = StatusError, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Official PDF Document")
                        }

                        if (generatedPdf != null) {
                            val pdf = generatedPdf!!
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(StatusInfoBg)
                                    .border(1.dp, StatusInfoBorder, RoundedCornerShape(6.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PDF Ready on Disk:", color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(pdf.name, color = TextPrimary, fontSize = 10.sp)
                                }
                                TextButton(
                                    onClick = {
                                        try {
                                            val uri = FileProvider.getUriForFile(context, "com.verideal.app.fileprovider", pdf)
                                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(uri, "application/pdf")
                                                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                                            }
                                            context.startActivity(viewIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Saved to cache: ${pdf.name}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                ) {
                                    Text("Open File", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Custom Line Item Dialog
    if (showCustomItemDialog) {
        var customTitle by remember { mutableStateOf("") }
        var customCategory by remember { mutableStateOf("Custom Engineering") }
        var customPrice by remember { mutableStateOf("500") }
        var customQty by remember { mutableStateOf("1") }

        AlertDialog(
            onDismissRequest = { showCustomItemDialog = false },
            title = { Text("Add Custom Line Item", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VeriDealTextField(value = customTitle, onValueChange = { customTitle = it }, label = { Text("Service Title*") }, singleLine = true)
                    VeriDealTextField(value = customCategory, onValueChange = { customCategory = it }, label = { Text("Category") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VeriDealTextField(value = customPrice, onValueChange = { customPrice = it }, label = { Text("Unit Price ($)") }, modifier = Modifier.weight(1f), singleLine = true)
                        VeriDealTextField(value = customQty, onValueChange = { customQty = it }, label = { Text("Qty") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(
                    onClick = {
                        val p = customPrice.toDoubleOrNull() ?: 200.0
                        val q = customQty.toIntOrNull() ?: 1
                        if (customTitle.isNotBlank()) {
                            viewModel.addCustomLineItem(customTitle, customCategory, p, q)
                            showCustomItemDialog = false
                        }
                    }
                ) {
                    Text("Add Line Item")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomItemDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun getStepTitle(step: Int): String {
    return when (step) {
        1 -> "Basic Information"
        2 -> "Select Service Blocks"
        3 -> "Pricing Breakdown"
        4 -> "Project Scope"
        5 -> "Terms & Conditions"
        6 -> "Proposal Preview & Submission"
        else -> ""
    }
}
