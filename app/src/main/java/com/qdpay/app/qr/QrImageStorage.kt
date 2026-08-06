package com.qdpay.app.qr

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore

/**
 * Saves a QR bitmap into the shared Pictures/QDPAY gallery folder via MediaStore (no
 * WRITE_EXTERNAL_STORAGE runtime request needed on API 29+ thanks to scoped storage). On the
 * shrinking pre-29 device population this can throw SecurityException without that legacy
 * permission granted - callers should catch and show a friendly message rather than crash,
 * since building a whole second permission-request flow isn't worth it for that device slice.
 */
fun saveQrBitmapToGallery(context: Context, bitmap: Bitmap, displayName: String): Uri? {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/QDPAY")
        }
    }
    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
    context.contentResolver.openOutputStream(uri)?.use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    return uri
}
