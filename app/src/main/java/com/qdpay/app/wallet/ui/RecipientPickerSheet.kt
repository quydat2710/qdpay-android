package com.qdpay.app.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qdpay.app.wallet.data.RecentRecipientResponse
import com.qdpay.app.wallet.data.SavedRecipientResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipientPickerSheet(
    savedRecipients: List<SavedRecipientResponse>,
    recentRecipients: List<RecentRecipientResponse>,
    onPick: (identifier: String) -> Unit,
    onDeleteSaved: (publicId: String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            if (savedRecipients.isEmpty() && recentRecipients.isEmpty()) {
                Text(
                    text = "Chưa có người nhận nào",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    modifier = Modifier.padding(vertical = 24.dp)
                )
                return@ModalBottomSheet
            }

            if (savedRecipients.isNotEmpty()) {
                PickerSectionTitle("Đã lưu")
                savedRecipients.forEach { saved ->
                    RecipientPickerRow(
                        title = saved.nickname,
                        subtitle = saved.fullName ?: saved.phoneNumberMasked,
                        onClick = {
                            onPick(saved.accountNumber)
                            onDismiss()
                        },
                        trailing = {
                            IconButton(onClick = { onDeleteSaved(saved.id) }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Xóa",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (recentRecipients.isNotEmpty()) {
                PickerSectionTitle("Gần đây")
                recentRecipients.forEach { recent ->
                    RecipientPickerRow(
                        title = recent.fullName ?: recent.phoneNumber,
                        subtitle = recent.phoneNumber,
                        onClick = {
                            onPick(recent.phoneNumber)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun RecipientPickerRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(title.take(1), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
        trailing?.invoke()
    }
}
