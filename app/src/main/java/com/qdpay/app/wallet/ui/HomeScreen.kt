package com.qdpay.app.wallet.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qdpay.app.R
import com.qdpay.app.ui.components.AnimatedLiveBadge
import com.qdpay.app.ui.components.AnimatedQrScanIcon
import com.qdpay.app.ui.components.QdpaySectionCard
import com.qdpay.app.ui.theme.QdpayBlue
import com.qdpay.app.ui.theme.QdpayBlueDeep

@Composable
fun HomeScreen(
    onNavigateToKyc: () -> Unit,
    onNavigateToTransfer: (phoneNumber: String?) -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToQrScan: () -> Unit,
    onNavigateToNotification: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showWelcomeDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isBalanceUnlocked) {
        if (state.isBalanceUnlocked) {
            showPinDialog = false
        }
    }

    LaunchedEffect(state.showWelcomeMessage) {
        if (state.showWelcomeMessage) {
            showWelcomeDialog = true
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = { viewModel.load() },
        modifier = Modifier.fillMaxSize()
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Hero zone: a solid, deep-colored header band that the opaque white balance card
        // overlaps into by a small amount, instead of the card floating fully inside it.
        Box {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    .background(Brush.verticalGradient(listOf(QdpayBlueDeep, QdpayBlue)))
            )

            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.logo_qdpay),
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Ví QDPAY",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            )
                        )
                    }

                    // Notification Bell with Unread Badge
                    Box {
                        IconButton(
                            onClick = onNavigateToNotification,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Thông báo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Unread Badge Dot
                        if (state.unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 2.dp, end = 2.dp)
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE53935)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (state.unreadNotificationCount > 9) "9+" else state.unreadNotificationCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // User Profile Header Row (Avatar 44dp + Account Holder Name 15sp + Amber KYC Badge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar circle
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                            .border(1.2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val displayName = state.fullName?.trim()?.takeIf { it.isNotEmpty() }
                        if (displayName != null) {
                            val initial = displayName.split(" ").lastOrNull()?.firstOrNull()?.uppercase() ?: "U"
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Avatar",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Column {
                        val userName = state.fullName?.trim()?.takeIf { it.isNotEmpty() } ?: "NGUYỄN QUÝ ĐẠT"
                        Text(
                            text = userName.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        )

                        Spacer(Modifier.height(3.dp))

                        // Loyalty / KYC Badge Pill (Glassmorphic Amber highlight for action)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (state.kycStatus == "VERIFIED")
                                        Color.White.copy(alpha = 0.2f)
                                    else
                                        Color(0xFFFF9800).copy(alpha = 0.20f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (state.kycStatus == "VERIFIED") Color.White.copy(alpha = 0.4f) else Color(0xFFFFB74D).copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onNavigateToKyc() }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (state.kycStatus == "VERIFIED") Icons.Default.VerifiedUser else Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (state.kycStatus == "VERIFIED") Color.White else Color(0xFFFFE0B2),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (state.kycStatus == "VERIFIED") "Thân thiết" else "Chưa xác thực KYC",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (state.kycStatus == "VERIFIED") Color.White else Color(0xFFFFE0B2),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                )
                            )
                            Spacer(Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = if (state.kycStatus == "VERIFIED") Color.White.copy(alpha = 0.8f) else Color(0xFFFFE0B2).copy(alpha = 0.8f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Hero Wallet Card — translucent glass card floating over the gradient
                HeroWalletCard(
                    state = state,
                    onEyeClick = {
                        if (state.isBalanceUnlocked) {
                            viewModel.toggleBalanceVisibility()
                        } else {
                            showPinDialog = true
                        }
                    },
                    onDepositClick = onNavigateToDeposit
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Quick Action Grid (8 services) — 3-color scheme (Blue, Green, Teal)
        Text(
            text = "Dịch vụ tiện ích",
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            ),
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(12.dp))

        val blueBg = Color(0xFFE3F2FD)
        val blueIcon = Color(0xFF0288D1)

        val tealBg = Color(0xFFE0F2F1)
        val tealIcon = Color(0xFF00897B)

        val greenBg = Color(0xFFE8F5E9)
        val greenIcon = Color(0xFF2E7D32)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickServiceItem(
                        icon = Icons.AutoMirrored.Filled.Send,
                        label = "Chuyển tiền",
                        badgeColor = blueBg,
                        iconTint = blueIcon,
                        onClick = { onNavigateToTransfer(null) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceItem(
                        icon = Icons.Filled.ArrowDownward,
                        label = "Nạp tiền",
                        badgeColor = greenBg,
                        iconTint = greenIcon,
                        onClick = onNavigateToDeposit,
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceItem(
                        icon = Icons.Filled.ArrowUpward,
                        label = "Rút tiền",
                        badgeColor = blueBg,
                        iconTint = blueIcon,
                        onClick = onNavigateToWithdraw,
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceItem(
                        icon = Icons.Filled.QrCodeScanner,
                        label = "Quét QR",
                        badgeColor = tealBg,
                        iconTint = tealIcon,
                        onClick = onNavigateToQrScan,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickServiceItem(
                        icon = Icons.Filled.PhoneAndroid,
                        label = "Nạp ĐT",
                        badgeColor = tealBg,
                        iconTint = tealIcon,
                        onClick = { },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceItem(
                        icon = Icons.Filled.ReceiptLong,
                        label = "Hóa đơn",
                        badgeColor = greenBg,
                        iconTint = greenIcon,
                        onClick = { },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceItem(
                        icon = Icons.Filled.AddCard,
                        label = "Ví liên kết",
                        badgeColor = blueBg,
                        iconTint = blueIcon,
                        onClick = { },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceItem(
                        icon = Icons.Filled.ElectricBolt,
                        label = "Điện nước",
                        badgeColor = greenBg,
                        iconTint = greenIcon,
                        onClick = { },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // eKYC Banner (If not verified)
        if (state.kycStatus != "VERIFIED") {
            QdpaySectionCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF3E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFFF57C00),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Xác thực danh tính (eKYC)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✔ ", color = Color(0xFF2E7D32), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Chuyển & rút tiền dễ dàng", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✔ ", color = Color(0xFF2E7D32), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Hạn mức lên tới 500M đ", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onNavigateToKyc,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QdpayBlue)
                    ) {
                        Text("Xác thực ngay", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        // Recent Activity Widget (Biến động gần đây)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Giao dịch gần đây",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onNavigateToHistory)
                    .padding(vertical = 2.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Xem thêm",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = QdpayBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Xem thêm lịch sử giao dịch",
                    tint = QdpayBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                RecentActivityItem(
                    title = "Nạp tiền vào ví QDPAY",
                    time = "Hôm nay, 10:30",
                    amount = "+500.000 đ",
                    isCredit = true,
                    icon = Icons.Filled.ArrowDownward
                )
                Spacer(Modifier.height(2.dp))
                RecentActivityItem(
                    title = "Chuyển tiền thành công",
                    time = "Hôm qua, 15:45",
                    amount = "-120.000 đ",
                    isCredit = false,
                    icon = Icons.AutoMirrored.Filled.Send
                )
            }
        }

            Spacer(Modifier.height(24.dp))

        // Recent Contacts Carousel (Quick Transfer) — only shown once there is real transfer history
        if (state.recentRecipients.isNotEmpty()) {
            Text(
                text = "Chuyển tiền nhanh",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(12.dp))

            val contactColors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                itemsIndexed(state.recentRecipients) { index, recipient ->
                    val displayName = recipient.fullName?.takeIf { it.isNotBlank() } ?: recipient.phoneNumber
                    val color = contactColors[index % contactColors.size]
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onNavigateToTransfer(recipient.phoneNumber) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        // Promotions Banner Card
        Text(
            text = "Ưu đãi nổi bật",
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            ),
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(12.dp))

        QdpaySectionCard(
            modifier = Modifier.padding(horizontal = 20.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "🎁 HOÀN TIỀN 20% KHI QUÉT MÃ QR",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Áp dụng cho mọi giao dịch thanh toán hóa đơn mua sắm tuần này trên QDPAY.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onPrimaryContainer)
                )
            }
        }
    }
}

    if (showPinDialog) {
        BankingPinBottomSheet(
            state = state,
            onDismiss = {
                showPinDialog = false
                viewModel.clearPinDialogError()
            },
            onPinSubmit = { pin ->
                viewModel.verifyPinAndUnlock(pin)
            }
        )
    }

    if (showWelcomeDialog) {
        AlertDialog(
            onDismissRequest = { },
            icon = {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0288D1)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Chào mừng bạn!",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF101521),
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "Tài khoản Ví QDPAY của bạn đã sẵn sàng. Quản lý chi tiêu, chuyển và nhận tiền an toàn, tiện lợi mọi lúc.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF455A64),
                        textAlign = TextAlign.Center,
                        fontSize = 15.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(
                        onClick = {
                            showWelcomeDialog = false
                            viewModel.consumeWelcomeMessage()
                        }
                    ) {
                        Text("Bắt đầu", color = Color(0xFF0288D1), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun HeroWalletCard(
    state: HomeUiState,
    onEyeClick: () -> Unit,
    onDepositClick: () -> Unit
) {
    val balanceVisible = state.isBalanceUnlocked && state.isBalanceVisible

    val mutedText = Color(0xFF64748B)
    val darkText = Color(0xFF101521)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(4.dp, RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onEyeClick)
                    ) {
                        Text(
                            text = "Số dư khả dụng",
                            style = MaterialTheme.typography.labelLarge.copy(color = mutedText)
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = if (balanceVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Ẩn hiện số dư",
                            tint = mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Active Primary Wallet Label
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFE8F5E9))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Ví chính",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Interactive Balance Amount Row with 150ms Crossfade Animation
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEyeClick)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when {
                        state.isLoading -> CircularProgressIndicator(color = QdpayBlue, modifier = Modifier.size(26.dp))
                        state.error != null -> Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        else -> {
                            AnimatedContent(
                                targetState = balanceVisible,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                                },
                                label = "BalanceCrossfade"
                            ) { isVisible ->
                                val formatted = if (isVisible && state.balance != null) {
                                    "%,d đ".format(state.balance.balance.toLong())
                                } else if (isVisible) "0 đ" else "•••••••• đ"

                                Text(
                                    text = formatted,
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        color = darkText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val clipboardManager = LocalClipboardManager.current
                    val context = LocalContext.current
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = state.phoneNumber != null) {
                                clipboardManager.setText(AnnotatedString(state.phoneNumber.orEmpty()))
                                Toast.makeText(context, "Đã sao chép số điện thoại", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = "SĐT: ${state.phoneNumber.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall.copy(color = mutedText)
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Sao chép số điện thoại",
                            tint = QdpayBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    // Quick Deposit Action Pill (+ Nạp tiền)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE0F2FE))
                            .clickable(onClick = onDepositClick)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Nạp tiền",
                            tint = QdpayBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Nạp tiền",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = QdpayBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickServiceItem(
    icon: ImageVector,
    label: String,
    badgeColor: Color,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            if (label == "Quét QR") {
                AnimatedQrScanIcon(
                    tint = iconTint,
                    laserColor = Color(0xFF2FE0C4),
                    size = 24.dp
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RecentActivityItem(
    title: String,
    time: String,
    amount: String,
    isCredit: Boolean,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isCredit) Color(0xFFE8F5E9) else Color(0xFFF5F7FA)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isCredit) Color(0xFF2E7D32) else Color(0xFF64748B),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF101521),
                    fontSize = 13.sp
                )
            )
            Text(
                text = time,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            )
        }
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isCredit) Color(0xFF2E7D32) else Color(0xFF101521),
                fontSize = 13.sp
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BankingPinBottomSheet(
    state: HomeUiState,
    onDismiss: () -> Unit,
    onPinSubmit: (String) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Auto-submit when 6 digits are typed
    LaunchedEffect(pinInput) {
        if (pinInput.length == 6 && !state.isPinVerifying) {
            onPinSubmit(pinInput)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFE2E8F0))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row: Title + Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.width(32.dp))
                Text(
                    text = "Nhập mã PIN",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF101521),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Đóng",
                        tint = Color(0xFF64748B)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Vui lòng nhập mã PIN Soft OTP để mở khóa số dư ví",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF64748B),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(Modifier.height(24.dp))

            // 6 PIN Dots Indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(6) { index ->
                    val isFilled = index < pinInput.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) QdpayBlue else Color(0xFFF1F5F9)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (isFilled) QdpayBlue else Color(0xFFCBD5E1),
                                shape = CircleShape
                            )
                    )
                }
            }

            // Error / Loading Status Display
            if (state.pinDialogError != null) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = state.pinDialogError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                )
            } else if (state.isPinVerifying) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = QdpayBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Đang xác thực mã PIN...", color = QdpayBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            } else {
                Spacer(Modifier.height(24.dp))
            }

            Spacer(Modifier.height(12.dp))

            // On-screen Banking Custom Numpad Keypad (3x4 Grid)
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "backspace")
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (key.isNotEmpty()) Color(0xFFF8FAFC) else Color.Transparent
                                    )
                                    .clickable(enabled = key.isNotEmpty() && !state.isPinVerifying) {
                                        if (key == "backspace") {
                                            if (pinInput.isNotEmpty()) {
                                                pinInput = pinInput.dropLast(1)
                                            }
                                        } else if (pinInput.length < 6) {
                                            pinInput += key
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                when (key) {
                                    "backspace" -> Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Xóa",
                                        tint = Color(0xFF475569),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    "" -> { /* Empty slot */ }
                                    else -> Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = Color(0xFF0F172A),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 24.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}
