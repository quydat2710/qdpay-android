package com.qdpay.app.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun PhoneEntryScreen(
    onOtpRequested: (phoneNumber: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: PhoneEntryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var agreedTerms by remember { mutableStateOf(true) }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.registeredPhoneNumber) {
        state.registeredPhoneNumber?.let {
            onOtpRequested(it)
            viewModel.consumeNavigation()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0288D1),
                        Color(0xFF01579B)
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 8.dp, end = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateToLogin) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Đăng ký tài khoản mới",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                )
            }

            // White Card Container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Quý khách vui lòng cung cấp thông tin để đăng ký tài khoản Ví QDPAY",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF455A64),
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    val inputTextStyle = TextStyle(
                        color = Color(0xFF101521),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Họ và tên
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; localError = null },
                        label = { Text("Họ và tên") },
                        textStyle = inputTextStyle,
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0288D1))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = registerTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Số điện thoại
                    OutlinedTextField(
                        value = state.phoneNumber,
                        onValueChange = {
                            viewModel.onPhoneNumberChanged(it)
                            localError = null
                        },
                        label = { Text("Số điện thoại") },
                        textStyle = inputTextStyle,
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF0288D1))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = registerTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; localError = null },
                        label = { Text("Email") },
                        textStyle = inputTextStyle,
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF0288D1))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = registerTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mật khẩu
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; localError = null },
                        label = { Text("Mật khẩu") },
                        textStyle = inputTextStyle,
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF0288D1))
                        },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color(0xFF546E7A)
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = registerTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Nhập lại mật khẩu
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; localError = null },
                        label = { Text("Nhập lại mật khẩu") },
                        textStyle = inputTextStyle,
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF0288D1))
                        },
                        trailingIcon = {
                            IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                                Icon(
                                    imageVector = if (isConfirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color(0xFF546E7A)
                                )
                            }
                        },
                        visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = registerTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Nhập mã giới thiệu
                    OutlinedTextField(
                        value = referralCode,
                        onValueChange = { referralCode = it },
                        label = { Text("Nhập mã giới thiệu (không bắt buộc)") },
                        textStyle = inputTextStyle,
                        leadingIcon = {
                            Icon(Icons.Default.Group, contentDescription = null, tint = Color(0xFF0288D1))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = registerTextFieldColors()
                    )

                    (localError ?: state.error)?.let { errorText ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Checkbox Điều khoản
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { agreedTerms = !agreedTerms }
                    ) {
                        Checkbox(
                            checked = agreedTerms,
                            onCheckedChange = { agreedTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = Color(0xFF0288D1))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tôi đã đọc hết và đồng ý với Điều khoản sử dụng Ví điện tử QDPAY",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF37474F),
                                fontSize = 13.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Nút Tiếp Tục
                    Button(
                        onClick = {
                            val phone = state.phoneNumber
                            if (fullName.isBlank()) {
                                localError = "Vui lòng nhập Họ và tên đầy đủ"
                                return@Button
                            }
                            if (!phone.matches(Regex("^0\\d{9}$"))) {
                                localError = "Vui lòng nhập số điện thoại hợp lệ (10 chữ số bắt đầu bằng 0)"
                                return@Button
                            }
                            if (password.length < 6) {
                                localError = "Mật khẩu phải chứa ít nhất 6 ký tự"
                                return@Button
                            }
                            if (password != confirmPassword) {
                                localError = "Mật khẩu xác nhận không trùng khớp"
                                return@Button
                            }
                            if (!agreedTerms) {
                                localError = "Vui lòng đồng ý với Điều khoản sử dụng Ví điện tử QDPAY"
                                return@Button
                            }
                            showConfirmDialog = true
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text("Tiếp tục", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Đã có tài khoản? Đăng nhập ngay",
                            color = Color(0xFF0288D1),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Confirmation Dialog Popup
        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = {
                    Text(
                        text = "Thông báo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF101521)
                        )
                    )
                },
                text = {
                    Text(
                        text = "Chúng tôi sẽ gửi một mã xác thực đến số điện thoại ${state.phoneNumber}. Quý khách có muốn tiếp tục?",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF455A64))
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirmDialog = false
                            viewModel.submit()
                        }
                    ) {
                        Text("Tiếp tục", color = Color(0xFF0288D1), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text("Đóng", color = Color.Gray)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun registerTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color(0xFF101521),
    unfocusedTextColor = Color(0xFF101521),
    focusedBorderColor = Color(0xFF0288D1),
    unfocusedBorderColor = Color(0xFFB0BEC5),
    focusedLabelColor = Color(0xFF0288D1),
    unfocusedLabelColor = Color(0xFF546E7A),
    cursorColor = Color(0xFF0288D1)
)
