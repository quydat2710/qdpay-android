package com.qdpay.app.qr.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.qdpay.app.qr.QrBarcodeAnalyzer
import com.qdpay.app.qr.buildQrTransferPayload
import com.qdpay.app.qr.decodeQrFromImageUri
import com.qdpay.app.qr.generateQrCodeBitmap
import com.qdpay.app.qr.parseQrTransferPayload
import com.qdpay.app.qr.saveQrBitmapToGallery
import com.qdpay.app.ui.components.AnimatedScannerBox
import com.qdpay.app.ui.components.rememberCameraPermissionState

enum class QrTab {
    SCAN, MY_QR
}

@Composable
fun QrScanScreen(
    onNavigateBack: () -> Unit,
    onQrScanned: (accountNumber: String, amount: String?) -> Unit,
    viewModel: QrViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(QrTab.SCAN) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 8.dp, end = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = Color(0xFF0F172A)
                    )
                }
                Text(
                    text = if (selectedTab == QrTab.SCAN) "Quét mã QR" else "Mã QR của tôi",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color(0xFFE2E8F0))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(21.dp))
                        .background(if (selectedTab == QrTab.SCAN) Color(0xFF0288D1) else Color.Transparent)
                        .clickable { selectedTab = QrTab.SCAN }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Quét mã QR",
                        color = if (selectedTab == QrTab.SCAN) Color.White else Color(0xFF475569),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(21.dp))
                        .background(if (selectedTab == QrTab.MY_QR) Color(0xFF0288D1) else Color.Transparent)
                        .clickable { selectedTab = QrTab.MY_QR }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            tint = if (selectedTab == QrTab.MY_QR) Color.White else Color(0xFF475569),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mã QR của tôi",
                            color = if (selectedTab == QrTab.MY_QR) Color.White else Color(0xFF475569),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                QrTab.SCAN -> QrScanView(onQrScanned = onQrScanned)
                QrTab.MY_QR -> MyQrView(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun QrScanView(onQrScanned: (accountNumber: String, amount: String?) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermission = rememberCameraPermissionState()
    var isFlashOn by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var hasHandledResult by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!cameraPermission.hasPermission) cameraPermission.requestPermission()
    }

    fun handleDecoded(raw: String) {
        if (hasHandledResult) return
        val payload = parseQrTransferPayload(raw)
        if (payload == null) {
            Toast.makeText(context, "Mã QR không hợp lệ hoặc không phải mã QDPAY", Toast.LENGTH_SHORT).show()
            return
        }
        hasHandledResult = true
        onQrScanned(payload.accountNumber, payload.amount)
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            decodeQrFromImageUri(context, uri) { raw ->
                if (raw != null) {
                    handleDecoded(raw)
                } else {
                    Toast.makeText(context, "Không tìm thấy mã QR trong ảnh này", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (!cameraPermission.hasPermission) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF0288D1), modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Cần quyền truy cập Camera để quét mã QR",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF475569), textAlign = TextAlign.Center)
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { cameraPermission.requestPermission() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    Text("Cấp quyền Camera", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        AnimatedScannerBox(
            boxSize = 275.dp,
            accentColor = Color(0xFF0288D1),
            laserColor = Color(0xFF2FE0C4)
        ) {
            Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp))) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val executor = ContextCompat.getMainExecutor(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { it.setAnalyzer(executor, QrBarcodeAnalyzer { raw -> handleDecoded(raw) }) }
                            val selector = CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build()
                            cameraProvider.unbindAll()
                            camera = cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                        }, executor)
                        previewView
                    }
                )
            }
        }

        Text(
            text = "Hướng camera vào mã QR QDPAY để chuyển tiền tự động",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                fontSize = 14.sp
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    isFlashOn = !isFlashOn
                    camera?.cameraControl?.enableTorch(isFlashOn)
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(if (isFlashOn) Color(0xFF0288D1) else Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Flash",
                        tint = if (isFlashOn) Color.White else Color(0xFF0F172A)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isFlashOn) "Tắt Flash" else "Bật Flash",
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Thư viện",
                        tint = Color(0xFF0F172A)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Chọn ảnh",
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MyQrView(viewModel: QrViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var customAmount by remember { mutableStateOf("") }
    var isEditingAmount by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state.isLoading) {
            Spacer(Modifier.height(80.dp))
            CircularProgressIndicator(color = Color(0xFF0288D1))
            return@Column
        }
        if (state.error != null || state.accountNumber == null) {
            Spacer(Modifier.height(80.dp))
            Text(state.error ?: "Không tải được mã QR", color = MaterialTheme.colorScheme.error)
            return@Column
        }

        val accountNumber = state.accountNumber!!
        val payload = remember(accountNumber, customAmount) { buildQrTransferPayload(accountNumber, customAmount.ifBlank { null }) }
        val qrBitmap = remember(payload) { generateQrCodeBitmap(payload) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QDPAY",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color(0xFF0288D1),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF0277BD), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE0F2FE))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "QDPAY QR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF0277BD),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Mã QR nhận tiền",
                        modifier = Modifier.size(200.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = state.fullName.orEmpty(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Số tài khoản QDPAY: $accountNumber",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.SemiBold
                    )
                )

                if (customAmount.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE0F2FE))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Số tiền yêu cầu: ${try { "%,.0f đ".format(customAmount.toDouble()) } catch (e: NumberFormatException) { customAmount }}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color(0xFF0288D1),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isEditingAmount = !isEditingAmount },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF0288D1))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (customAmount.isEmpty()) "Nhập số tiền cần nhận" else "Đổi số tiền cần nhận",
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = if (isEditingAmount) "Ẩn" else "Nhập",
                        color = Color(0xFF0288D1),
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isEditingAmount) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { if (it.all { char -> char.isDigit() }) customAmount = it },
                        label = { Text("Số tiền (VNĐ)") },
                        textStyle = TextStyle(color = Color(0xFF0F172A), fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedBorderColor = Color(0xFF0288D1),
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedLabelColor = Color(0xFF0288D1),
                            unfocusedLabelColor = Color(0xFF64748B)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    val uri = try {
                        saveQrBitmapToGallery(context, qrBitmap, "QDPAY_QR_$accountNumber")
                    } catch (e: SecurityException) {
                        null
                    }
                    val message = if (uri != null) "Đã lưu mã QR vào thư viện ảnh!" else "Không thể lưu ảnh trên thiết bị này"
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF0F172A))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tải mã QR", color = Color(0xFF0F172A), fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = {
                    val uri = try {
                        saveQrBitmapToGallery(context, qrBitmap, "QDPAY_QR_${accountNumber}_share")
                    } catch (e: SecurityException) {
                        null
                    }
                    if (uri == null) {
                        Toast.makeText(context, "Không thể chia sẻ ảnh trên thiết bị này", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ mã QR"))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chia sẻ", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
