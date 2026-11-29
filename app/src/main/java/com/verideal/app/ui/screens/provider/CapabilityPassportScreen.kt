package com.verideal.app.ui.screens.provider

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.verideal.app.data.model.*
import com.verideal.app.ui.components.*
import com.verideal.app.ui.theme.*
import com.verideal.app.ui.viewmodel.CapabilityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapabilityPassportScreen(
    viewModel: CapabilityViewModel,
    onBack: () -> Unit,
    onNavigateToCaseStudies: () -> Unit = {}
) {
    val context = LocalContext.current
    val org by viewModel.organization.collectAsState()
    val certs by viewModel.certifications.collectAsState()
    val filteredSkills by viewModel.filteredSkills.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    val showEditProfile by viewModel.showEditProfileDialog.collectAsState()
    val showAddSkill by viewModel.showAddSkillDialog.collectAsState()
    val showAddCert by viewModel.showAddCertDialog.collectAsState()
    val isBuyerPreview by viewModel.showBuyerPreview.collectAsState()
    val skillToEdit by viewModel.skillToEdit.collectAsState()
    val certToEdit by viewModel.certToEdit.collectAsState()

    var showDeleteConfirmSkillId by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirmCertId by remember { mutableStateOf<String?>(null) }

    val categories = listOf("All", "Mobile Engineering", "Cloud Computing", "Fintech Integration", "AI/ML", "Cybersecurity")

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
                                    text = if (isBuyerPreview) "PASSPORT PREVIEW" else "CAPABILITY PASSPORT",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = if (isBuyerPreview) "Public Buyer-Facing Profile" else "Agency Digital Identity & Verification",
                                    color = SecondaryTealLight,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Buyer Preview Toggle
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isBuyerPreview) SecondaryTeal else Color(0xFF1E293B))
                                .clickable { viewModel.showBuyerPreview.value = !isBuyerPreview }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isBuyerPreview) Icons.Default.Visibility else Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBuyerPreview) "Buyer View" else "Agency Mode",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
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
            // 1. Company Profile Card
            item {
                VeriDealCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PrimaryNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = org.name.take(2).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = org.name,
                                        color = TextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(StatusSuccessBg)
                                            .border(1.dp, StatusSuccessBorder, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "VERIFIED",
                                            color = StatusSuccess,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = org.tagline,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${org.industry} • ${org.size}",
                                    color = PrimaryBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        if (!isBuyerPreview) {
                            IconButton(onClick = { viewModel.showEditProfileDialog.value = true }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = PrimaryNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = org.description,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = CardBorderLight, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Contact & Meta Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("LOCATION", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(org.location, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        Column {
                            Text("ESTABLISHED", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(org.establishedYear, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        Column {
                            Text("TRUST SCORE", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("${org.trustScore}/100", color = StatusSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "🌐 ${org.website}",
                            color = PrimaryBlue,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "✉️ ${org.contactEmail}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 2. Technical Capabilities Header & Add Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Technical Capabilities (${filteredSkills.size})",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Evidence-backed vs. Self-declared skill matrix",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    if (!isBuyerPreview) {
                        VeriDealPrimaryButton(
                            onClick = {
                                viewModel.skillToEdit.value = null
                                viewModel.showAddSkillDialog.value = true
                            },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Skill", fontSize = 11.sp)
                        }
                    }
                }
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

            // Technical Capability Cards
            items(filteredSkills) { skill ->
                VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = skill.name,
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(StatusInfoBg)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = skill.proficiency.displayName.uppercase(),
                                        color = PrimaryBlue,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${skill.category} • ${skill.yearsExperience} Years Experience",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        VerificationStatusBadge(status = skill.status)
                    }

                    if (skill.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = skill.description,
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                    }

                    if (skill.proofDriveLink.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEFF6FF))
                                .clickable {
                                    try {
                                        val url = if (skill.proofDriveLink.startsWith("http")) skill.proofDriveLink else "https://" + skill.proofDriveLink
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Cannot open drive link: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CloudQueue, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Drive Proof Link Attached",
                                color = PrimaryBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(11.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Evidence Attachment Details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = if (skill.evidenceDocumentCount > 0) SecondaryTeal else TextTertiary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (skill.status == VerificationStatus.SELF_DECLARED) {
                                    "No verification evidence attached"
                                } else {
                                    "${skill.evidenceDocumentCount} Evidence File(s) Verified"
                                },
                                color = if (skill.evidenceDocumentCount > 0) SecondaryTeal else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (skill.evidenceDocumentCount > 0) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }

                        if (!isBuyerPreview) {
                            Row {
                                IconButton(
                                    onClick = {
                                        viewModel.skillToEdit.value = skill
                                        viewModel.showAddSkillDialog.value = true
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryBlue, modifier = Modifier.size(15.dp))
                                }
                                IconButton(
                                    onClick = { showDeleteConfirmSkillId = skill.id },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusError, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Certifications Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Professional Certifications (${certs.size})",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Verified credentials & security compliance",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    if (!isBuyerPreview) {
                        VeriDealOutlinedButton(
                            onClick = {
                                viewModel.certToEdit.value = null
                                viewModel.showAddCertDialog.value = true
                            },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Cert", fontSize = 11.sp)
                        }
                    }
                }
            }

            items(certs) { cert ->
                VeriDealCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cert.title,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Issuer: ${cert.issuer} • Issued: ${cert.issueYear} (Expires: ${cert.expirationDate})",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Credential ID: ${cert.credentialId}",
                                color = PrimaryNavy,
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )

                            val proofLink = cert.proofDriveLink.ifBlank { cert.certificateDocUrl }
                            if (proofLink.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFEFF6FF))
                                        .clickable {
                                            try {
                                                val url = if (proofLink.startsWith("http")) proofLink else "https://" + proofLink
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Cannot open drive link: ${e.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CloudQueue, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Certificate Drive Link Attached",
                                        color = PrimaryBlue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.OpenInNew, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(11.dp))
                                }
                            }
                        }
                        VerificationStatusBadge(status = cert.status)
                    }

                    if (!isBuyerPreview) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.certToEdit.value = cert
                                    viewModel.showAddCertDialog.value = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Edit", fontSize = 11.sp)
                            }
                            TextButton(
                                onClick = { showDeleteConfirmCertId = cert.id },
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

    // --- Dialogs ---

    // Edit Company Profile Dialog
    if (showEditProfile) {
        var name by remember { mutableStateOf(org.name) }
        var tagline by remember { mutableStateOf(org.tagline) }
        var description by remember { mutableStateOf(org.description) }
        var industry by remember { mutableStateOf(org.industry) }
        var size by remember { mutableStateOf(org.size) }
        var location by remember { mutableStateOf(org.location) }
        var website by remember { mutableStateOf(org.website) }
        var email by remember { mutableStateOf(org.contactEmail) }
        var phone by remember { mutableStateOf(org.contactPhone) }

        AlertDialog(
            onDismissRequest = { viewModel.showEditProfileDialog.value = false },
            title = { Text("Edit Agency Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VeriDealTextField(value = name, onValueChange = { name = it }, label = { Text("Agency Name*") }, singleLine = true)
                    VeriDealTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true)
                    VeriDealTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 3)
                    VeriDealTextField(value = industry, onValueChange = { industry = it }, label = { Text("Industry") }, singleLine = true)
                    VeriDealTextField(value = size, onValueChange = { size = it }, label = { Text("Company Size (e.g. 25-50 Engineers)") }, singleLine = true)
                    VeriDealTextField(value = location, onValueChange = { location = it }, label = { Text("Headquarters Location") }, singleLine = true)
                    VeriDealTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, singleLine = true)
                    VeriDealTextField(value = email, onValueChange = { email = it }, label = { Text("Contact Email") }, singleLine = true)
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.saveProfile(
                                name = name,
                                tagline = tagline,
                                description = description,
                                industry = industry,
                                size = size,
                                location = location,
                                establishedYear = org.establishedYear,
                                website = website,
                                contactEmail = email,
                                contactPhone = phone
                            )
                        }
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showEditProfileDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add / Edit Technical Capability Dialog
    if (showAddSkill) {
        val editing = skillToEdit
        var name by remember { mutableStateOf(editing?.name ?: "") }
        var category by remember { mutableStateOf(editing?.category ?: "Mobile Engineering") }
        var description by remember { mutableStateOf(editing?.description ?: "") }
        var proficiency by remember { mutableStateOf(editing?.proficiency ?: ProficiencyLevel.EXPERT) }
        var yearsExp by remember { mutableStateOf(editing?.yearsExperience?.toString() ?: "4") }
        var status by remember { mutableStateOf(editing?.status ?: VerificationStatus.EVIDENCE_BACKED) }
        var evidenceCount by remember { mutableStateOf(editing?.evidenceDocumentCount?.toString() ?: "2") }
        var proofDriveLink by remember { mutableStateOf(editing?.proofDriveLink ?: "") }

        AlertDialog(
            onDismissRequest = { viewModel.showAddSkillDialog.value = false },
            title = {
                Text(
                    text = if (editing != null) "Edit Capability" else "Add Technical Capability",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VeriDealTextField(value = name, onValueChange = { name = it }, label = { Text("Skill / Capability Name*") }, singleLine = true)
                    VeriDealTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    VeriDealTextField(value = description, onValueChange = { description = it }, label = { Text("Technical Description") }, maxLines = 2)
                    VeriDealTextField(value = yearsExp, onValueChange = { yearsExp = it }, label = { Text("Years of Experience") }, singleLine = true)

                    Text("Proficiency Level:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ProficiencyLevel.values().forEach { level ->
                            FilterChip(
                                selected = proficiency == level,
                                onClick = { proficiency = level },
                                label = { Text(level.displayName, fontSize = 10.sp) }
                            )
                        }
                    }

                    Text("Verification & Evidence Status:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = status == VerificationStatus.SELF_DECLARED,
                                onClick = { status = VerificationStatus.SELF_DECLARED }
                            )
                            Text("Self-Declared (No evidence)", fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = status == VerificationStatus.EVIDENCE_BACKED,
                                onClick = { status = VerificationStatus.EVIDENCE_BACKED }
                            )
                            Text("Evidence Attached (Project audits)", fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = status == VerificationStatus.VERIFIED,
                                onClick = { status = VerificationStatus.VERIFIED }
                            )
                            Text("Independently Verified", fontSize = 11.sp)
                        }
                    }

                    if (status != VerificationStatus.SELF_DECLARED) {
                        VeriDealTextField(
                            value = evidenceCount,
                            onValueChange = { evidenceCount = it },
                            label = { Text("Evidence Documents Attached") },
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Certificate / Skills Proof (Google Drive Link):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                    VeriDealTextField(
                        value = proofDriveLink,
                        onValueChange = { proofDriveLink = it },
                        label = { Text("Google Drive / Proof Document URL") },
                        placeholder = { Text("https://drive.google.com/file/d/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Paste a shareable Google Drive link of your certificate, audit report, or skill credential as proof.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.addOrUpdateSkill(
                                id = editing?.id,
                                name = name,
                                category = category,
                                description = description,
                                proficiency = proficiency,
                                yearsExperience = yearsExp.toIntOrNull() ?: 3,
                                status = if (proofDriveLink.isNotBlank() && status == VerificationStatus.SELF_DECLARED) VerificationStatus.EVIDENCE_BACKED else status,
                                evidenceCount = if (status == VerificationStatus.SELF_DECLARED && proofDriveLink.isBlank()) 0 else (evidenceCount.toIntOrNull() ?: 1),
                                proofDriveLink = proofDriveLink
                            )
                        }
                    }
                ) {
                    Text(if (editing != null) "Update" else "Add Capability")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showAddSkillDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add / Edit Certification Dialog
    if (showAddCert) {
        val editingCert = certToEdit
        var title by remember { mutableStateOf(editingCert?.title ?: "") }
        var issuer by remember { mutableStateOf(editingCert?.issuer ?: "") }
        var year by remember { mutableStateOf(editingCert?.issueYear ?: "2024") }
        var expiry by remember { mutableStateOf(editingCert?.expirationDate ?: "2027") }
        var credId by remember { mutableStateOf(editingCert?.credentialId ?: "") }
        var credUrl by remember { mutableStateOf(editingCert?.credentialUrl ?: "") }
        var proofDriveLink by remember { mutableStateOf(editingCert?.proofDriveLink ?: editingCert?.certificateDocUrl ?: "") }
        var status by remember { mutableStateOf(editingCert?.status ?: VerificationStatus.VERIFIED) }

        AlertDialog(
            onDismissRequest = { viewModel.showAddCertDialog.value = false },
            title = {
                Text(
                    text = if (editingCert != null) "Edit Certification" else "Add Certification",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VeriDealTextField(value = title, onValueChange = { title = it }, label = { Text("Certification Title*") }, singleLine = true)
                    VeriDealTextField(value = issuer, onValueChange = { issuer = it }, label = { Text("Issuing Organization*") }, singleLine = true)
                    VeriDealTextField(value = year, onValueChange = { year = it }, label = { Text("Issue Year") }, singleLine = true)
                    VeriDealTextField(value = expiry, onValueChange = { expiry = it }, label = { Text("Expiration Date (or 'Never')") }, singleLine = true)
                    VeriDealTextField(value = credId, onValueChange = { credId = it }, label = { Text("Credential ID") }, singleLine = true)
                    VeriDealTextField(value = credUrl, onValueChange = { credUrl = it }, label = { Text("Verification URL") }, singleLine = true)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Certificate Proof (Google Drive Link):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNavy)
                    VeriDealTextField(
                        value = proofDriveLink,
                        onValueChange = { proofDriveLink = it },
                        label = { Text("Google Drive Certificate Link / Proof Doc URL") },
                        placeholder = { Text("https://drive.google.com/file/d/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Upload Google Drive link of your certificate or license document for instant verification.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                VeriDealPrimaryButton(
                    onClick = {
                        if (title.isNotBlank() && issuer.isNotBlank()) {
                            viewModel.addOrUpdateCertification(
                                id = editingCert?.id,
                                title = title,
                                issuer = issuer,
                                issueYear = year,
                                expirationDate = expiry,
                                credentialId = credId.ifBlank { "VERI-CERT-" + System.currentTimeMillis() },
                                credentialUrl = credUrl,
                                status = if (proofDriveLink.isNotBlank() && status == VerificationStatus.SELF_DECLARED) VerificationStatus.EVIDENCE_BACKED else status,
                                proofDriveLink = proofDriveLink
                            )
                        }
                    }
                ) {
                    Text(if (editingCert != null) "Update" else "Add Certification")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showAddCertDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Confirmation Dialogs
    if (showDeleteConfirmSkillId != null) {
        val skillId = showDeleteConfirmSkillId!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirmSkillId = null },
            title = { Text("Confirm Deletion", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove this capability from the agency passport?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSkill(skillId)
                        showDeleteConfirmSkillId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmSkillId = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteConfirmCertId != null) {
        val certId = showDeleteConfirmCertId!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirmCertId = null },
            title = { Text("Confirm Deletion", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove this certification record?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCertification(certId)
                        showDeleteConfirmCertId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmCertId = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
