package com.qdpay.app.qr

import android.content.Context
import android.net.Uri
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

private fun qrOnlyScanner() = BarcodeScanning.getClient(
    BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
)

/** CameraX frame analyzer that reports the first decoded QR string on each successfully-read frame. */
class QrBarcodeAnalyzer(private val onQrCodeDetected: (String) -> Unit) : ImageAnalysis.Analyzer {
    private val scanner = qrOnlyScanner()

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        scanner.process(image)
            .addOnSuccessListener { barcodes -> barcodes.firstNotNullOfOrNull { it.rawValue }?.let(onQrCodeDetected) }
            .addOnCompleteListener { imageProxy.close() }
    }
}

/** Decodes a QR code from a still image (gallery picker), off the live camera feed. */
fun decodeQrFromImageUri(context: Context, uri: Uri, onResult: (String?) -> Unit) {
    val image = try {
        InputImage.fromFilePath(context, uri)
    } catch (e: Exception) {
        onResult(null)
        return
    }
    qrOnlyScanner().process(image)
        .addOnSuccessListener { barcodes -> onResult(barcodes.firstNotNullOfOrNull { it.rawValue }) }
        .addOnFailureListener { onResult(null) }
}
