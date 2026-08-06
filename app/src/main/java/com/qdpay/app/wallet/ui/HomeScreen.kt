package com.qdpay.app.wallet.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
                    .height(150.dp)
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.verticalGradient(listOf(QdpayBlueDeep, QdpayBlue)))
            )

            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.logo_qdpay),
                            contentDescription = null,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Ví QDPAY",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    // Notification Bell with Unread Badge
                    Box {
                        IconButton(
                            onClick = onNavigateToNotification,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Thông báo",
                                tint = Color.White
                            )
                        }

                        // Unread Badge Dot
                        if (state.unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE53935)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (state.unreadNotificationCount > 9) "9+" else state.unreadNotificationCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Hero Wallet Card — translucent glass card floating over the gradient
                HeroWalletCard(
                    state = state,
                    onEyeClick = {
                        if (state.isBalanceUnlocked) {
                            viewModel.toggleBalanceVisibility()
                        } else {
                            showPinDialog = true
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Quick Action Grid (8 services)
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

        val badgeColors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            QuickServiceItem(
                icon = Icons.AutoMirrored.Filled.Send,
                label = "Chuyển tiền",
                badgeColor = badgeColors[0],
                onClick = { onNavigateToTransfer(null) },
                modifier = Modifier.weight(1f)
            )
            QuickServiceItem(
                icon = Icons.Filled.ArrowDownward,
                label = "Nạp tiền",
                badgeColor = badgeColors[1],
                onClick = onNavigateToDeposit,
                modifier = Modifier.weight(1f)
            )
            QuickServiceItem(
                icon = Icons.Filled.ArrowUpward,
                label = "Rút tiền",
                badgeColor = badgeColors[0],
                onClick = onNavigateToWithdraw,
                modifier = Modifier.weight(1f)
            )
            QuickServiceItem(
                icon = Icons.Filled.QrCodeScanner,
                label = "Quét QR",
                badgeColor = badgeColors[1],
                onClick = onNavigateToQrScan,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            QuickServiceItem(
                icon = Icons.Filled.PhoneAndroid,
                label = "Nạp ĐT",
                badgeColor = badgeColors[0],
                onClick = { },
                modifier = Modifier.weight(1f)
            )
            QuickServiceItem(
                icon = Icons.Filled.ReceiptLong,
                label = "Hóa đơn",
                badgeColor = badgeColors[1],
                onClick = { },
                modifier = Modifier.weight(1f)
            )
            QuickServiceItem(
                icon = Icons.Filled.AddCard,
                label = "Ví liên kết",
                badgeColor = badgeColors[0],
                onClick = { },
                modifier = Modifier.weight(1f)
            )
            QuickServiceItem(
                icon = Icons.Filled.ElectricBolt,
                label = "Điện nước",
                badgeColor = badgeColors[1],
                onClick = { },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))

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
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Xác thực danh tính (eKYC)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Mở khóa chuyển rút tiền và tăng hạn mức lên 500M đ.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onNavigateToKyc,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Xác thực", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }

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
        var pinInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = {
                showPinDialog = false
                viewModel.clearPinDialogError()
            },
            icon = {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(QdpayBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Nhập mã PIN",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF101521),
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nhập mã PIN Soft OTP để xem số dư",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                pinInput = it
                                viewModel.clearPinDialogError()
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(0.6f)
                    )
                    state.pinDialogError?.let { errorMsg ->
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(
                        onClick = { viewModel.verifyPinAndUnlock(pinInput) },
                        enabled = pinInput.length == 6 && !state.isPinVerifying
                    ) {
                        if (state.isPinVerifying) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = QdpayBlue)
                        } else {
                            Text("Xác nhận", color = QdpayBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            dismissButton = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(onClick = {
                        showPinDialog = false
                        viewModel.clearPinDialogError()
                    }) {
                        Text("Hủy", color = Color.Gray)
                    }
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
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
private fun HeroWalletCard(state: HomeUiState, onEyeClick: () -> Unit) {
    val balanceVisible = state.isBalanceVisible

    val mutedText = Color(0xFF64748B)
    val darkText = Color(0xFF101521)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(8.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Số dư khả dụng",
                            style = MaterialTheme.typography.labelLarge.copy(color = mutedText)
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = onEyeClick,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (balanceVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Ẩn hiện số dư",
                                tint = mutedText
                            )
                        }
                    }

                    Text(
                        text = "QDPAY WALLET",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = QdpayBlue,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))

                when {
                    state.isLoading -> CircularProgressIndicator(color = QdpayBlue, modifier = Modifier.size(28.dp))
                    state.error != null -> Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    state.balance != null -> {
                        val formatted = if (balanceVisible) {
                            val amt = state.balance!!.balance
                            "%,d đ".format(amt.toLong())
                        } else "•••••••• đ"
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = darkText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp
                            )
                        )
                    }
                    else -> Text(if (balanceVisible) "0 đ" else "•••••••• đ", style = MaterialTheme.typography.headlineLarge.copy(color = darkText))
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val clipboardManager = LocalClipboardManager.current
                    val context = LocalContext.current
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(enabled = state.phoneNumber != null) {
                            clipboardManager.setText(AnnotatedString(state.phoneNumber.orEmpty()))
                            Toast.makeText(context, "Đã sao chép số điện thoại", Toast.LENGTH_SHORT).show()
                        }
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

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedLiveBadge(color = Color(0xFF2E7D32), size = 8.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "STATUS: ONLINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(badgeColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            if (label == "Quét QR") {
                AnimatedQrScanIcon(
                    tint = badgeColor,
                    laserColor = Color(0xFF2FE0C4),
                    size = 26.dp
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = badgeColor,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        )
    }
}
