package com.qdpay.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

data class CameraPermissionState(
    val hasPermission: Boolean,
    val requestPermission: () -> Unit
)

/**
 * Shared camera-permission check + request flow, used by any screen that needs live CameraX
 * access (eKYC capture, QR scanning). Does not auto-launch the request - callers decide when
 * (e.g. via LaunchedEffect(Unit)) so the permission prompt timing matches each screen's own UX.
 */
@Composable
fun rememberCameraPermissionState(): CameraPermissionState {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }
    return CameraPermissionState(
        hasPermission = hasPermission,
        requestPermission = { launcher.launch(Manifest.permission.CAMERA) }
    )
}
