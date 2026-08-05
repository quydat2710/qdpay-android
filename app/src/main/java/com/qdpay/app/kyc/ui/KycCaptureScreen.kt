package com.qdpay.app.kyc.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun KycCaptureScreen(
    onCompleted: () -> Unit,
    viewModel: KycCaptureViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(state.result) {
        if (state.result != null) onCompleted()
    }

    if (!hasCameraPermission) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Color(0xFF0288D1),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Cần quyền truy cập Camera",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "QDPAY cần quyền camera để chụp ảnh xác thực Căn cước công dân của quý khách.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF94A3B8)),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    Text("Cấp quyền Camera", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    when (state.step) {
        KycCaptureStep.FRONT -> CameraCaptureView(
            title = "Bước 1/3: Mặt trước CCCD",
            instruction = "Đặt mặt trước Căn cước công dân của bạn vào trong khung hình. Đảm bảo ảnh rõ nét, không chói sáng.",
            isSelfie = false,
            lensFacing = CameraSelector.LENS_FACING_BACK,
            onNavigateBack = onCompleted,
            onCaptured = viewModel::onFrontCaptured
        )
        KycCaptureStep.BACK -> CameraCaptureView(
            title = "Bước 2/3: Mặt sau CCCD",
            instruction = "Lật mặt sau Căn cước công dân và căn chỉnh vào trong khung hình.",
            isSelfie = false,
            lensFacing = CameraSelector.LENS_FACING_BACK,
            onNavigateBack = onCompleted,
            onCaptured = viewModel::onBackCaptured
        )
        KycCaptureStep.SELFIE -> CameraCaptureView(
            title = "Bước 3/3: Ảnh chân dung",
            instruction = "Giữ khuôn mặt thẳng trong khung tròn, không đeo kính râm hay khẩu trang.",
            isSelfie = true,
            lensFacing = CameraSelector.LENS_FACING_FRONT,
            onNavigateBack = onCompleted,
            onCaptured = viewModel::onSelfieCaptured
        )
        KycCaptureStep.REVIEW -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7FA))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(
                    text = "Xác nhận hồ sơ eKYC",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Vui lòng kiểm tra lại 3 ảnh vừa chụp trước khi gửi xác thực",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF475569))
                )

                Spacer(Modifier.height(20.dp))

                // Card Review Front
                KycPhotoReviewCard(
                    title = "1. Mặt trước CCCD",
                    filePath = state.frontCardFile?.absolutePath
                )

                Spacer(Modifier.height(12.dp))

                // Card Review Back
                KycPhotoReviewCard(
                    title = "2. Mặt sau CCCD",
                    filePath = state.backCardFile?.absolutePath
                )

                Spacer(Modifier.height(12.dp))

                // Card Review Selfie
                KycPhotoReviewCard(
                    title = "3. Ảnh chân dung",
                    filePath = state.faceImgFile?.absolutePath
                )

                state.error?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = viewModel::submit,
                    enabled = !state.isUploading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    if (state.isUploading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text("Xác nhận & Gửi định danh eKYC", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun KycPhotoReviewCard(title: String, filePath: String?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE0F2FE)),
                contentAlignment = Alignment.Center
            ) {
                if (filePath != null) {
                    val bitmap = remember(filePath) { BitmapFactory.decodeFile(filePath) }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color(0xFF0288D1))
                    }
                } else {
                    Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color(0xFF0288D1))
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF43A047),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Đã chụp thành công",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF43A047), fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}
