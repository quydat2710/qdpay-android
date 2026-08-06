package com.qdpay.app.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qdpay.app.ui.components.QdpayPinInput
import com.qdpay.app.ui.components.QdpayStepIndicator
import com.qdpay.app.ui.components.QdpayTopBar

@Composable
fun TransferPinScreen(
    viewModel: TransferViewModel,
    onBack: () -> Unit,
    onSubmitted: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val amount = state.amount.toDoubleOrNull() ?: 0.0

    LaunchedEffect(state.pin, state.isSubmitting, state.result) {
        if (state.pin.length == 6 && !state.isSubmitting && state.result == null) {
            viewModel.submit()
        }
    }

    LaunchedEffect(state.result) {
        if (state.result != null) onSubmitted()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        QdpayTopBar(title = "Xác thực giao dịch", onBack = onBack)
        QdpayStepIndicator(step = 3, totalSteps = 3)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Xác nhận chuyển ${formatVndAmountPlain(amount)} đến ${state.resolvedReceiverName ?: state.receiverIdentifier}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Nhập mã PIN giao dịch (6 số)",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            QdpayPinInput(
                value = state.pin,
                onValueChange = viewModel::onPinChanged,
                isError = state.error != null
            )

            if (state.isSubmitting) {
                Spacer(modifier = Modifier.height(20.dp))
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }

            state.error?.let { errorMsg ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
