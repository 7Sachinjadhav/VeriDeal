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
import com.verideal.app.data.model.ServiceBlock
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.ServiceBlocksViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceBlocksScreen(
    viewModel: ServiceBlocksViewModel,
    onBack: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val serviceBlocks by viewModel.filteredBlocks.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val showAddDialog by viewModel.showAddBlockDialog.collectAsState()
    val blockToEdit by viewModel.blockToEdit.collectAsState()
    var deleteConfirmBlockId by remember { mutableStateOf<String?>(null) }

    val categories = listOf("All", "Mobile Engineering", "Cloud Computing", "Web & Admin", "Fintech Integration")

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
                                    text = "REUSABLE SERVICE BLOCKS",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "LEGO-Style Modular Deliverables & Pricing Catalog",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        VeriDealPrimaryButton(
                            onClick = {
                                viewModel.blockToEdit.value = null
                                viewModel.showAddBlockDialog.value = true
                            },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Block", fontSize = 11.sp)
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
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search service blocks by name or deliverables...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) PrimaryNavy else SurfaceLight)
                                .border(1.dp, if (isSelected) PrimaryNavy else CardBorderLight, RoundedCornerShape(16.dp))
                                .clickable { viewModel.onCategorySelected(category) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = category,
                                color = if (isSelected) Color.White else TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Service Block Cards
            items(serviceBlocks) { block ->
                VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = block.name,
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (block.isActive) StatusSuccessBg else SurfaceVariantLight)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (block.isActive) "ACTIVE" else "INACTIVE",
                                        color = if (block.isActive) StatusSuccess else TextSecondary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${block.category} • Unit: ${block.pricingUnit}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        // Price Tag Banner
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currencyFormat.format(block.price),
                                color = PrimaryNavy,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "⏱ ~${block.durationDays} Days",
                                color = SecondaryTeal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = block.description,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    // Deliverables list
                    if (block.deliverables.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(SurfaceVariantLight)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("DELIVERABLES:", color = PrimaryNavy, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            block.deliverables.forEach { del ->
                                Text("• $del", color = TextPrimary, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = block.isActive,
                                onCheckedChange = { viewModel.toggleBlockActive(block.id) },
                                modifier = Modifier.scale(0.8f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (block.isActive) "Available in Builder" else "Deactivated",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Row {
                            TextButton(
                                onClick = {
                                    viewModel.blockToEdit.value = block
                                    viewModel.showAddBlockDialog.value = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Edit", fontSize = 11.sp)
                            }
                            TextButton(
                                onClick = { deleteConfirmBlockId = block.id },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Delete", color = StatusError, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Service Block Dialog
    if (showAddDialog) {
        val editing = blockToEdit
        var name by remember { mutableStateOf(editing?.name ?: "") }
        var category by remember { mutableStateOf(editing?.category ?: "Mobile Engineering") }
        var description by remember { mutableStateOf(editing?.description ?: "") }
        var price by remember { mutableStateOf(editing?.price?.toString() ?: "1000") }
        var durationDays by remember { mutableStateOf(editing?.durationDays?.toString() ?: "14") }
        var unit by remember { mutableStateOf(editing?.pricingUnit ?: "Fixed Project") }
        var deliverablesString by remember {
            mutableStateOf(editing?.deliverables?.joinToString(", ") ?: "Production Deliverable, Source Code, Test Suite")
        }

        AlertDialog(
            onDismissRequest = { viewModel.showAddBlockDialog.value = false },
            title = {
                Text(
                    text = if (editing != null) "Edit Service Block" else "Add Reusable Service Block",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name*") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Service Description*") }, maxLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("Price (USD)*") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = durationDays,
                            onValueChange = { durationDays = it },
                            label = { Text("Duration (Days)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Pricing Unit (e.g. Fixed Project, Per Sprint)") }, singleLine = true)
                    OutlinedTextField(value = deliverablesString, onValueChange = { deliverablesString = it }, label = { Text("Deliverables (comma separated)") }, maxLines = 2)
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(
                    onClick = {
                        val priceNum = price.toDoubleOrNull() ?: 500.0
                        val durNum = durationDays.toIntOrNull() ?: 14
                        val dels = deliverablesString.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        if (name.isNotBlank() && description.isNotBlank()) {
                            viewModel.addOrUpdateServiceBlock(
                                id = editing?.id,
                                name = name,
                                category = category,
                                description = description,
                                price = priceNum,
                                currency = "USD",
                                pricingUnit = unit,
                                durationDays = durNum,
                                deliverables = dels
                            )
                        }
                    }
                ) {
                    Text(if (editing != null) "Update" else "Add Service Block")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showAddBlockDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Confirmation
    if (deleteConfirmBlockId != null) {
        val bId = deleteConfirmBlockId!!
        AlertDialog(
            onDismissRequest = { deleteConfirmBlockId = null },
            title = { Text("Confirm Deletion", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to permanently delete this service block?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteBlock(bId)
                        deleteConfirmBlockId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmBlockId = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun Modifier.scale(scale: Float): Modifier = this
