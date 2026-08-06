package com.qdpay.app.wallet.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qdpay.app.ui.components.QdpayPrimaryButton
import com.qdpay.app.ui.components.QdpaySectionCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransferResultScreen(
    viewModel: TransferViewModel,
    onExit: () -> Unit,
    onRetry: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val result = state.result

    BackHandler { onExit() }

    LaunchedEffect(result) {
        if (result == null) onExit()
    }

    when (result) {
        is TransferOutcome.Success -> TransferSuccessContent(result, onDone = onExit)
        is TransferOutcome.Failure -> TransferFailureContent(
            result,
            recipientName = state.resolvedReceiverName ?: state.receiverIdentifier,
            amount = state.amount.toDoubleOrNull() ?: 0.0,
            onRetry = {
                viewModel.retryAfterFailure()
                onRetry()
            },
            onExit = onExit
        )
        null -> Unit
    }
}

@Composable
private fun TransferSuccessContent(success: TransferOutcome.Success, onDone: () -> Unit) {
    val tx = success.transaction
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Chuyển tiền thành công",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = formatVndAmountPlain(tx.amount),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        QdpaySectionCard {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultRow("Thời gian", formatTxDateTime(tx.createdAt))
                ResultDivider()
                ResultRow("Mã giao dịch", formatTxRefId(tx.id))
                ResultDivider()
                ResultRow("Nội dung", tx.description?.ifBlank { "Không có" } ?: "Không có")
                ResultDivider()
                ResultRow("Trạng thái", "Thành công")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        QdpayPrimaryButton(text = "Về trang chủ", onClick = onDone)
    }
}

@Composable
private fun TransferFailureContent(
    failure: TransferOutcome.Failure,
    recipientName: String,
    amount: Double,
    onRetry: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.error),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onError,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Chuyển tiền thất bại",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = failure.message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(28.dp))

        QdpaySectionCard {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultRow("Người nhận", recipientName)
                ResultDivider()
                ResultRow("Số tiền", formatVndAmountPlain(amount))
                ResultDivider()
                ResultRow("Thời điểm thử", formatAttemptTime(failure.attemptedAtEpochMillis))
                ResultDivider()
                ResultRow("Trạng thái", "Thất bại")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
            Text("Thử lại")
        }

        Spacer(modifier = Modifier.height(12.dp))

        QdpayPrimaryButton(text = "Về trang chủ", onClick = onExit)
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun ResultDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 10.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    )
}

private fun formatAttemptTime(epochMillis: Long): String {
    val formatter = SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale("vi", "VN"))
    return formatter.format(Date(epochMillis))
}
