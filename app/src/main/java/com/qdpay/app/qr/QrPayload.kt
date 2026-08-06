package com.qdpay.app.qr

import android.net.Uri

/**
 * QDPAY's own QR payload format - not a real VietQR/EMV-spec code, since the app has no real bank
 * interop (see the QR account-number design note: the payload must carry the wallet's dedicated
 * account number, never the user's phone number, since QR codes are often shown/screenshotted
 * publicly).
 */
data class QrTransferPayload(val accountNumber: String, val amount: String?)

private const val SCHEME = "qdpay"
private const val HOST = "transfer"

fun buildQrTransferPayload(accountNumber: String, amount: String?): String {
    val builder = Uri.Builder()
        .scheme(SCHEME)
        .authority(HOST)
        .appendQueryParameter("accountNumber", accountNumber)
    if (!amount.isNullOrBlank()) {
        builder.appendQueryParameter("amount", amount)
    }
    return builder.build().toString()
}

fun parseQrTransferPayload(raw: String): QrTransferPayload? {
    val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return null
    if (uri.scheme != SCHEME || uri.authority != HOST) return null
    val accountNumber = uri.getQueryParameter("accountNumber")?.takeIf { it.matches(Regex("^[1-9]\\d{9}$")) }
        ?: return null
    val amount = uri.getQueryParameter("amount")
    return QrTransferPayload(accountNumber, amount)
}
