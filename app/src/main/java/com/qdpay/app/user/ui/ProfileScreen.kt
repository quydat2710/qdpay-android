package com.qdpay.app.user.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

import android.widget.Toast
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.platform.LocalContext

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Tài khoản của tôi",
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color(0xFF1A1A2E),
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        )

        Spacer(Modifier.height(20.dp))

        // Profile Hero Header
        when {
            state.isLoading -> CircularProgressIndicator(color = Color(0xFF0288D1))
            state.error != null -> Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
            state.profile != null -> {
                val profile = state.profile!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(Color(0xFF0288D1), Color(0xFF0277BD)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                val avatarLabel = profile.fullName?.trim()?.takeIf { it.isNotEmpty() }
                                    ?.let { it.first().uppercaseChar().toString() }
                                    ?: profile.phoneNumber.takeLast(2)
                                Text(
                                    text = avatarLabel,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Spacer(Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.fullName?.takeIf { it.isNotBlank() } ?: profile.phoneNumber,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color(0xFF1A1A2E),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val isVerified = profile.kycStatus == "VERIFIED"
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isVerified) Color(0xFF43A047).copy(alpha = 0.12f) else Color(0xFFFB8C00).copy(alpha = 0.12f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isVerified) "Đã xác thực eKYC ✅" else "Chưa xác thực ⚠️",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isVerified) Color(0xFF43A047) else Color(0xFFFB8C00),
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        ProfileInfoRow(label = "Số điện thoại", value = profile.phoneNumber)
                        profile.email?.takeIf { it.isNotBlank() }?.let {
                            ProfileInfoRow(label = "Email", value = it)
                        }
                        profile.dateOfBirth?.takeIf { it.isNotBlank() }?.let {
                            ProfileInfoRow(label = "Ngày sinh", value = formatDateOfBirth(it))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Settings Section
        Text(
            text = "Cài đặt & Bảo mật",
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color(0xFF1A1A2E),
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ProfileMenuItem(
                    icon = Icons.Default.Lock,
                    title = "Đổi mã PIN Soft OTP / Mật khẩu",
                    onClick = { }
                )

                // Biometric Toggle Item
                ProfileMenuItem(
                    icon = Icons.Default.Fingerprint,
                    title = "Đăng nhập Vân tay / Face ID",
                    trailingContent = {
                        Switch(
                            checked = state.isBiometricEnabled,
                            onCheckedChange = { isChecked ->
                                viewModel.toggleBiometric(isChecked)
                                val msg = if (isChecked) "Đã BẬT xác thực Vân tay / Face ID!" else "Đã TẮT xác thực sinh trắc học"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF0288D1),
                                uncheckedTrackColor = Color(0xFFCFD8DC)
                            )
                        )
                    },
                    onClick = {
                        val newStatus = !state.isBiometricEnabled
                        viewModel.toggleBiometric(newStatus)
                        val msg = if (newStatus) "Đã BẬT xác thực Vân tay / Face ID!" else "Đã TẮT xác thực sinh trắc học"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )

                ProfileMenuItem(
                    icon = Icons.Default.AccountBalance,
                    title = "Quản lý Tài khoản Ngân hàng liên kết",
                    onClick = { }
                )

                ProfileMenuItem(
                    icon = Icons.Default.Shield,
                    title = "Hạn mức giao dịch ví (500.000.000 đ)",
                    onClick = { }
                )

                ProfileMenuItem(
                    icon = Icons.AutoMirrored.Filled.Help,
                    title = "Trung tâm Hỗ trợ & Trợ lý AI QDPAY",
                    onClick = { }
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        // Logout Button
        Button(
            onClick = viewModel::logout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFFE53935))
                Spacer(Modifier.width(8.dp))
                Text("Đăng xuất tài khoản", color = Color(0xFFE53935), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    trailingContent: @Composable (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0288D1).copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF0288D1), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1A1A2E), fontWeight = FontWeight.SemiBold))
        }

        if (trailingContent != null) {
            trailingContent()
        } else {
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFFB0BEC5))
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF90A4AE)))
        Text(value, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF1A1A2E), fontWeight = FontWeight.SemiBold))
    }
}

private fun formatDateOfBirth(isoDate: String): String =
    runCatching {
        java.time.LocalDate.parse(isoDate).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }.getOrDefault(isoDate)
