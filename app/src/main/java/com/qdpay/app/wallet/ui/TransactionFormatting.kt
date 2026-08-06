package com.qdpay.app.wallet.ui

import com.qdpay.app.wallet.data.WalletTransactionResponse

fun describeTransactionVn(tx: WalletTransactionResponse): String = when (tx.type) {
    "TRANSFER" -> if (tx.direction == "SENT") "Chuyển tiền đi" else "Nhận tiền chuyển"
    "DEPOSIT" -> "Nạp tiền vào ví QDPAY"
    "WITHDRAW" -> "Rút tiền về ngân hàng"
    else -> tx.type
}

fun formatVndCurrency(amount: Double, isReceived: Boolean): String {
    val absAmount = Math.abs(amount).toLong()
    val formattedStr = "%,d đ".format(absAmount)
    return if (isReceived) "+$formattedStr" else "-$formattedStr"
}

fun formatTxDateTime(rawIso: String): String {
    return try {
        val parts = rawIso.split("T")
        if (parts.size == 2) {
            val dateParts = parts[0].split("-")
            val timeParts = parts[1].split(":")
            if (dateParts.size == 3 && timeParts.size >= 2) {
                "${timeParts[0]}:${timeParts[1]} - ${dateParts[2]}/${dateParts[1]}/${dateParts[0]}"
            } else rawIso
        } else rawIso
    } catch (e: Exception) {
        rawIso
    }
}

fun formatTxRefId(rawId: String): String {
    val clean = rawId.replace("-", "").uppercase()
    return "QDP" + clean.take(12)
}

/** Plain "1.000.000 đ" formatting, no +/- sign — for amount review/receipt displays. */
fun formatVndAmountPlain(amount: Double): String = "%,d đ".format(amount.toLong())
