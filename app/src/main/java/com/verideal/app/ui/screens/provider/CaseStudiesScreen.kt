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
import com.verideal.app.data.model.CaseStudy
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.CaseStudiesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseStudiesScreen(
    viewModel: CaseStudiesViewModel,
    onBack: () -> Unit
) {
    val caseStudies by viewModel.filteredCaseStudies.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val showAddDialog by viewModel.showAddCaseDialog.collectAsState()
    val selectedDetail by viewModel.selectedCaseForDetail.collectAsState()
    val caseToEdit by viewModel.caseStudyToEdit.collectAsState()
    var deleteConfirmCaseId by remember { mutableStateOf<String?>(null) }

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
                                    text = "CASE STUDY PORTFOLIO",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Verified Client Project Proof & Measurable Outcomes",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        VeriDealPrimaryButton(
                            onClick = {
                                viewModel.caseStudyToEdit.value = null
                                viewModel.showAddCaseDialog.value = true
                            },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Case", fontSize = 11.sp)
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
                    placeholder = { Text("Search case studies by title, solution or tech...", fontSize = 12.sp) },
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

            // Case Study Cards
            items(caseStudies) { caseStudy ->
                VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = caseStudy.title,
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (caseStudy.isPublic) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(StatusSuccessBg)
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text("PUBLIC", color = StatusSuccess, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Client: ${if (caseStudy.clientName.isNotBlank()) caseStudy.clientName else "Enterprise Client"} • ${caseStudy.clientIndustry}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Row {
                            IconButton(
                                onClick = {
                                    viewModel.caseStudyToEdit.value = caseStudy
                                    viewModel.showAddCaseDialog.value = true
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryBlue, modifier = Modifier.size(15.dp))
                            }
                            IconButton(
                                onClick = { deleteConfirmCaseId = caseStudy.id },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusError, modifier = Modifier.size(15.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Problem & Solution Brief
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceVariantLight)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "PROBLEM:",
                            color = PrimaryNavy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = caseStudy.problemStatement,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "SOLUTION:",
                            color = SecondaryTeal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = caseStudy.solutionDelivered,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Measurable Outcome
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(StatusSuccessBg)
                            .border(1.dp, StatusSuccessBorder, RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = StatusSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = caseStudy.measurableOutcome,
                            color = StatusSuccess,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Technology Badges
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(caseStudy.technologies) { tech ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(StatusInfoBg)
                                    .border(1.dp, StatusInfoBorder, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(tech, color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⏱ Duration: ${caseStudy.duration} • 📁 ${caseStudy.evidenceFilesCount} Supporting Docs",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )

                        TextButton(
                            onClick = { viewModel.selectedCaseForDetail.value = caseStudy },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Full Details", fontSize = 11.sp)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }

    // Detail Modal Dialog
    if (selectedDetail != null) {
        val detail = selectedDetail!!
        AlertDialog(
            onDismissRequest = { viewModel.selectedCaseForDetail.value = null },
            title = {
                Text(detail.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Client: ${detail.clientName} (${detail.clientIndustry})", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("Project Duration: ${detail.duration} | Team: ${detail.teamSize}", color = TextSecondary, fontSize = 11.sp)
                    HorizontalDivider(color = CardBorderLight)
                    Text("Problem Statement:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(detail.problemStatement, fontSize = 12.sp)
                    Text("Solution Delivered:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(detail.solutionDelivered, fontSize = 12.sp)
                    Text("Measurable Outcome:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(detail.measurableOutcome, color = StatusSuccess, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("Technologies Used:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(detail.technologies.joinToString(", "), fontSize = 11.sp)
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(onClick = { viewModel.selectedCaseForDetail.value = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Add / Edit Case Study Dialog
    if (showAddDialog) {
        val editing = caseToEdit
        var title by remember { mutableStateOf(editing?.title ?: "") }
        var client by remember { mutableStateOf(editing?.clientName ?: "") }
        var industry by remember { mutableStateOf(editing?.clientIndustry ?: "Retail & E-Commerce") }
        var problem by remember { mutableStateOf(editing?.problemStatement ?: "") }
        var solution by remember { mutableStateOf(editing?.solutionDelivered ?: "") }
        var outcome by remember { mutableStateOf(editing?.measurableOutcome ?: "") }
        var techString by remember { mutableStateOf(editing?.technologies?.joinToString(", ") ?: "Kotlin, Firebase, Compose") }
        var duration by remember { mutableStateOf(editing?.duration ?: "6 Weeks") }

        AlertDialog(
            onDismissRequest = { viewModel.showAddCaseDialog.value = false },
            title = {
                Text(
                    text = if (editing != null) "Edit Case Study" else "Create Case Study",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title*") }, singleLine = true)
                    OutlinedTextField(value = client, onValueChange = { client = it }, label = { Text("Client Name") }, singleLine = true)
                    OutlinedTextField(value = industry, onValueChange = { industry = it }, label = { Text("Client Industry") }, singleLine = true)
                    OutlinedTextField(value = problem, onValueChange = { problem = it }, label = { Text("Problem Statement*") }, maxLines = 2)
                    OutlinedTextField(value = solution, onValueChange = { solution = it }, label = { Text("Solution Delivered*") }, maxLines = 2)
                    OutlinedTextField(value = outcome, onValueChange = { outcome = it }, label = { Text("Measurable Outcome*") }, singleLine = true)
                    OutlinedTextField(value = techString, onValueChange = { techString = it }, label = { Text("Technologies (comma separated)") }, singleLine = true)
                    OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Project Duration (e.g. 8 Weeks)") }, singleLine = true)
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(
                    onClick = {
                        if (title.isNotBlank() && problem.isNotBlank() && solution.isNotBlank()) {
                            val techList = techString.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            viewModel.addOrUpdateCaseStudy(
                                id = editing?.id,
                                title = title,
                                clientName = client,
                                clientIndustry = industry,
                                description = title,
                                problemStatement = problem,
                                solutionDelivered = solution,
                                technologies = techList,
                                duration = duration,
                                measurableOutcome = outcome.ifBlank { "Completed on schedule with 100% acceptance." },
                                isPublic = true
                            )
                        }
                    }
                ) {
                    Text(if (editing != null) "Update" else "Save Case Study")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showAddCaseDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Confirmation
    if (deleteConfirmCaseId != null) {
        val cId = deleteConfirmCaseId!!
        AlertDialog(
            onDismissRequest = { deleteConfirmCaseId = null },
            title = { Text("Confirm Deletion", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove this case study from the portfolio?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCaseStudy(cId)
                        deleteConfirmCaseId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmCaseId = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
