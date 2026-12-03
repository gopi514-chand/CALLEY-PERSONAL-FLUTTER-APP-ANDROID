package com.example.flutterapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flutterapp.data.models.UserDto

@Composable
fun SideDrawerContent(
    user: UserDto?,
    onNavigateToSettings: () -> Unit,
    onLogoutClick: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color(0xFFF8FAFC),
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Dark Blue Header Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF1E65FF)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (user?.username?.firstOrNull() ?: 'U').uppercase().toString(),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = user?.username ?: "Navin - Technical",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = user?.email ?: "navin@calley.in",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Drawer Items
            DrawerMenuItem(icon = Icons.Default.PlayCircle, title = "Getting Started") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.Sync, title = "Sync Data") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.Notifications, title = "Notifications") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.Send, title = "Send Logs") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.Settings, title = "Settings") {
                onCloseDrawer()
                onNavigateToSettings()
            }
            DrawerMenuItem(icon = Icons.Default.HelpOutline, title = "Help?") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.Cancel, title = "Cancel Subscription") { onCloseDrawer() }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "App Info",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            DrawerMenuItem(icon = Icons.Default.Info, title = "About Us") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.PrivacyTip, title = "Privacy Policy") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.Description, title = "Terms of Use") { onCloseDrawer() }
            DrawerMenuItem(icon = Icons.Default.Share, title = "Share App") { onCloseDrawer() }
            DrawerMenuItem(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                title = "Logout",
                titleColor = Color.Red,
                onClick = onLogoutClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DrawerMenuItem(
    icon: ImageVector,
    title: String,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = titleColor, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = titleColor
            )
        }
    }
}
