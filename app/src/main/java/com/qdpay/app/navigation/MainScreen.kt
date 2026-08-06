package com.qdpay.app.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qdpay.app.notification.ui.NotificationScreen
import com.qdpay.app.ui.components.AnimatedPulseRing
import com.qdpay.app.ui.components.AnimatedQrScanIcon
import com.qdpay.app.user.ui.ProfileScreen
import com.qdpay.app.wallet.ui.HomeScreen
import com.qdpay.app.wallet.ui.TransactionHistoryScreen

private val PageBackground = Color(0xFFF5F7FA)

private enum class MainTab(val label: String) {
    Home("Trang chủ"),
    Notifications("Thông báo"),
    History("Lịch sử"),
    Profile("Tài khoản")
}

@Composable
fun MainScreen(
    onNavigateToKyc: () -> Unit,
    onNavigateToTransfer: (phoneNumber: String?) -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToQrScan: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Home) }

    Scaffold(
        containerColor = PageBackground,
        bottomBar = {
            LightBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onQrClick = onNavigateToQrScan
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "TabSwitchTransition"
            ) { tab ->
                when (tab) {
                    MainTab.Home -> HomeScreen(
                        onNavigateToKyc = onNavigateToKyc,
                        onNavigateToTransfer = onNavigateToTransfer,
                        onNavigateToDeposit = onNavigateToDeposit,
                        onNavigateToWithdraw = onNavigateToWithdraw,
                        onNavigateToQrScan = onNavigateToQrScan,
                        onNavigateToNotification = { selectedTab = MainTab.Notifications },
                        onNavigateToHistory = { selectedTab = MainTab.History }
                    )
                    MainTab.Notifications -> NotificationScreen(
                        onNavigateBack = { selectedTab = MainTab.Home }
                    )
                    MainTab.History -> TransactionHistoryScreen()
                    MainTab.Profile -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
private fun LightBottomNavigation(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onQrClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(4.dp, RoundedCornerShape(34.dp))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(34.dp)
                ),
            shape = RoundedCornerShape(34.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomTabItem(
                    icon = Icons.Default.Home,
                    label = MainTab.Home.label,
                    isSelected = selectedTab == MainTab.Home,
                    onClick = { onTabSelected(MainTab.Home) },
                    modifier = Modifier.weight(1f)
                )
                BottomTabItem(
                    icon = Icons.Default.Notifications,
                    label = MainTab.Notifications.label,
                    isSelected = selectedTab == MainTab.Notifications,
                    onClick = { onTabSelected(MainTab.Notifications) },
                    modifier = Modifier.weight(1f)
                )

                // Reserved center gap for floating QR button
                Spacer(modifier = Modifier.width(44.dp))

                BottomTabItem(
                    icon = Icons.Default.History,
                    label = MainTab.History.label,
                    isSelected = selectedTab == MainTab.History,
                    onClick = { onTabSelected(MainTab.History) },
                    modifier = Modifier.weight(1f)
                )
                BottomTabItem(
                    icon = Icons.Default.Person,
                    label = MainTab.Profile.label,
                    isSelected = selectedTab == MainTab.Profile,
                    onClick = { onTabSelected(MainTab.Profile) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Floating QR button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-12).dp)
                .size(70.dp)
                .clip(CircleShape)
                .background(PageBackground),
            contentAlignment = Alignment.Center
        ) {
            AnimatedPulseRing(
                pulseColor = Color(0xFF0288D1)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF0288D1), Color(0xFF0277BD)))
                        )
                        .clickable(onClick = onQrClick),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedQrScanIcon(
                        tint = Color.White,
                        laserColor = Color(0xFF2FE0C4),
                        size = 28.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color(0xFFE0F2FE) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color(0xFF0288D1) else Color(0xFF94A3B8),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) Color(0xFF0288D1) else Color(0xFF94A3B8),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.5.sp
            ),
            softWrap = false,
            maxLines = 1
        )
    }
}
