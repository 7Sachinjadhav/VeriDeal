package com.verideal.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verideal.app.data.model.WorkspaceType
import com.verideal.app.navigation.NavRoute
import com.verideal.app.ui.theme.*

@Composable
fun VeriDealBottomNavBar(
    workspaceType: WorkspaceType,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = SurfaceLight,
        tonalElevation = 6.dp
    ) {
        if (workspaceType == WorkspaceType.PROVIDER) {
            // Provider Navigation Items
            NavigationBarItem(
                selected = currentRoute == NavRoute.PROVIDER_DASHBOARD,
                onClick = { onNavigate(NavRoute.PROVIDER_DASHBOARD) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Dashboard,
                        contentDescription = "Dashboard",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Dashboard", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.PROVIDER_CAPABILITIES,
                onClick = { onNavigate(NavRoute.PROVIDER_CAPABILITIES) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Capabilities",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Passport", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.PROVIDER_PROPOSALS,
                onClick = { onNavigate(NavRoute.PROVIDER_PROPOSALS) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Proposals",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Proposals", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.PROVIDER_DEAL_ROOM,
                onClick = { onNavigate(NavRoute.PROVIDER_DEAL_ROOM) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = "Deal Room",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Deal Room", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.PROVIDER_SETTINGS,
                onClick = { onNavigate(NavRoute.PROVIDER_SETTINGS) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Vault", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
        } else {
            // Buyer Navigation Items
            NavigationBarItem(
                selected = currentRoute == NavRoute.BUYER_DASHBOARD,
                onClick = { onNavigate(NavRoute.BUYER_DASHBOARD) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Dashboard,
                        contentDescription = "Dashboard",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Dashboard", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.BUYER_DISCOVER,
                onClick = { onNavigate(NavRoute.BUYER_DISCOVER) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Discover",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Discover", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.BUYER_PROPOSALS,
                onClick = { onNavigate(NavRoute.BUYER_PROPOSALS) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = "Inbox",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Inbox", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.BUYER_DEAL_ROOM,
                onClick = { onNavigate(NavRoute.BUYER_DEAL_ROOM) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = "Deal Room",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Deal Room", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
            NavigationBarItem(
                selected = currentRoute == NavRoute.BUYER_VERIFICATION,
                onClick = { onNavigate(NavRoute.BUYER_VERIFICATION) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Verification",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = { Text("Contracts", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                colors = navigationColors()
            )
        }
    }
}

@Composable
private fun navigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = PrimaryNavy,
    selectedTextColor = PrimaryNavy,
    indicatorColor = StatusInfoBg,
    unselectedIconColor = TextSecondary,
    unselectedTextColor = TextSecondary
)
