package com.qdpay.app.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.qdpay.app.ui.components.QdpayHeroAmountField
import com.qdpay.app.ui.components.QdpayPrimaryButton
import com.qdpay.app.ui.components.QdpaySectionCard
import com.qdpay.app.ui.components.QdpayStepIndicator
import com.qdpay.app.ui.components.QdpayTextField
import com.qdpay.app.ui.components.QdpayTopBar

private val PRESET_AMOUNTS = listOf(50_000L, 100_000L, 500_000L, 1_000_000L, 2_000_000L)

@Composable
fun TransferDetailsScreen(
    viewModel: TransferViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        QdpayTopBar(title = "Chuyển tiền QDPAY 24/7", onBack = onBack)
        QdpayStepIndicator(step = 1, totalSteps = 3)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "Chuyển đến",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            QdpaySectionCard {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QdpayTextField(
                        value = state.receiverIdentifier,
                        onValueChange = viewModel::onReceiverIdentifierChanged,
                        label = "SĐT hoặc số tài khoản QDPAY người nhận",
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showPicker = true }) {
                        Icon(
                            Icons.Default.ImportContacts,
                            contentDescription = "Chọn từ danh bạ",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (state.hasValidReceiverFormat) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when {
                        state.isLookingUpReceiver -> {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Đang xác định người nhận...",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        state.resolvedReceiverName != null -> {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Người nhận: ${state.resolvedReceiverName}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        state.receiverNotFound -> {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Không tìm thấy người nhận",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error)
                            )
                        }
                    }
                }
            }

            if (state.resolvedReceiverName != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 0.dp)
                ) {
                    Checkbox(
                        checked = state.saveRecipientAfterTransfer,
                        onCheckedChange = viewModel::onSaveRecipientToggled
                    )
                    Text(
                        text = "Lưu người nhận để chuyển nhanh lần sau",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            QdpayHeroAmountField(
                value = state.amount,
                onValueChange = viewModel::onAmountChanged,
                presetAmounts = PRESET_AMOUNTS,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            QdpayTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChanged,
                label = "Lời nhắn (Không bắt buộc)"
            )

            state.error?.let { errorMsg ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(28.dp))

            QdpayPrimaryButton(
                text = "Tiếp tục",
                onClick = onContinue,
                enabled = state.canProceedFromRecipientStep && state.canProceedFromAmountStep
            )
        }
    }

    if (showPicker) {
        RecipientPickerSheet(
            savedRecipients = state.savedRecipients,
            recentRecipients = state.recentRecipients,
            onPick = viewModel::onReceiverIdentifierChanged,
            onDeleteSaved = viewModel::deleteSavedRecipient,
            onDismiss = { showPicker = false }
        )
    }
}
