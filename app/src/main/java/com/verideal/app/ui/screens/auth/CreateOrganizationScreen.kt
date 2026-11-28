package com.verideal.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verideal.app.data.model.WorkspaceType
import com.verideal.app.ui.components.veriDealTextFieldColors
import com.verideal.app.ui.components.veriDealTextStyle
import com.verideal.app.ui.theme.PrimaryBlue
import com.verideal.app.ui.theme.PrimaryNavy
import com.verideal.app.ui.theme.SecondaryTeal
import com.verideal.app.ui.viewmodel.AuthUiState
import com.verideal.app.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrganizationScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit
) {
    val isLoading by viewModel.isAuthLoading.collectAsState()
    val isProvider = viewModel.selectedOrgType == WorkspaceType.PROVIDER

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isProvider) "Setup Provider Organization" else "Setup Buyer Organization",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = PrimaryNavy
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF5F7FB)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Organization Type Indicator Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isProvider) Color(0xFFEFF6FF) else Color(0xFFF0FDF4)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isProvider) PrimaryNavy else SecondaryTeal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isProvider) Icons.Default.Business else Icons.Default.Domain,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isProvider) "Service Provider Organization" else "Business Buyer Organization",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryNavy
                        )
                        Text(
                            text = if (isProvider) "You will become the organization OWNER with full administrative rights." else "Enterprise procurement workspace with contract sign-off authority.",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }

            // Input Fields Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = viewModel.orgName,
                        onValueChange = { viewModel.orgName = it },
                        label = { Text("Organization Legal Name *") },
                        placeholder = { Text(if (isProvider) "e.g. PixelCraft Studios" else "e.g. FreshMart Global") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = PrimaryBlue) },
                        singleLine = true,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = viewModel.industry,
                        onValueChange = { viewModel.industry = it },
                        label = { Text("Primary Industry *") },
                        placeholder = { Text("e.g. Mobile Engineering, Fintech, Cloud") },
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = PrimaryBlue) },
                        singleLine = true,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = viewModel.companySize,
                        onValueChange = { viewModel.companySize = it },
                        label = { Text("Company Size *") },
                        placeholder = { Text("e.g. 11-50 employees") },
                        leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, tint = PrimaryBlue) },
                        singleLine = true,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = viewModel.location,
                        onValueChange = { viewModel.location = it },
                        label = { Text("Headquarters Location") },
                        placeholder = { Text("e.g. San Francisco, CA") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue) },
                        singleLine = true,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = viewModel.website,
                        onValueChange = { viewModel.website = it },
                        label = { Text("Official Website URL") },
                        placeholder = { Text("https://example.com") },
                        leadingIcon = { Icon(Icons.Default.Language, contentDescription = null, tint = PrimaryBlue) },
                        singleLine = true,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = viewModel.contactEmail,
                        onValueChange = { viewModel.contactEmail = it },
                        label = { Text("Corporate Contact Email *") },
                        placeholder = { Text("contact@company.com") },
                        leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = PrimaryBlue) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = viewModel.description,
                        onValueChange = { viewModel.description = it },
                        label = { Text("Organization Overview & Bio") },
                        placeholder = { Text("Brief description of services, capabilities or procurement needs...") },
                        maxLines = 4,
                        textStyle = veriDealTextStyle,
                        colors = veriDealTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Launch Button
            Button(
                onClick = { viewModel.createOrganization() },
                enabled = !isLoading && viewModel.orgName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isProvider) PrimaryNavy else SecondaryTeal
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isProvider) "Create Organization & Launch Agency Workspace" else "Create Organization & Launch Buyer Workspace",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
