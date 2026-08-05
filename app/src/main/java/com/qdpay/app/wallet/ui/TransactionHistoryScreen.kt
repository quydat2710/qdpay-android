package com.qdpay.app.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qdpay.app.wallet.data.WalletTransactionResponse

@Composable
fun TransactionHistoryScreen(viewModel: TransactionHistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filters = listOf(
        Pair("ALL", "Tất cả"),
        Pair("TRANSFER", "Chuyển tiền"),
        Pair("DEPOSIT", "Nạp tiền"),
        Pair("WITHDRAW", "Rút tiền")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .padding(20.dp)
    ) {
        Text(
            text = "Lịch sử giao dịch",
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color(0xFF1A1A2E),
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        )

        Spacer(Modifier.height(16.dp))

        // Analytics Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Tổng thu tháng này", style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF546E7A)))
                    Spacer(Modifier.height(4.dp))
                    Text("+12.500.000 đ", style = MaterialTheme.typography.titleLarge.copy(color = Color(0xFF43A047), fontWeight = FontWeight.Bold))
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp)
                        .background(Color(0xFFE0E0E0))
                )

                Column {
                    Text("Tổng chi tháng này", style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF546E7A)))
                    Spacer(Modifier.height(4.dp))
                    Text("-4.200.000 đ", style = MaterialTheme.typography.titleLarge.copy(color = Color(0xFFE53935), fontWeight = FontWeight.Bold))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { (key, label) ->
                val isSelected = selectedFilter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF0288D1) else Color.White)
                        .clickable { selectedFilter = key }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSelected) Color.White else Color(0xFF546E7A),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Transaction List
        when {
            state.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFF0288D1)) }
            state.error != null -> Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
            state.transactions.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Chưa có giao dịch nào.", color = Color(0xFF546E7A), fontSize = 16.sp)
                }
            }
            else -> {
                val filteredList = state.transactions.filter { tx ->
                    when (selectedFilter) {
                        "ALL" -> true
                        else -> tx.type == selectedFilter
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.id }) { tx ->
                        TransactionCardRow(tx)
                    }
                    if (state.page + 1 < state.totalPages) {
                        item {
                            TextButton(onClick = viewModel::loadMore, modifier = Modifier.fillMaxWidth()) {
                                if (state.isLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.height(20.dp), color = Color(0xFF0288D1))
                                } else {
                                    Text("Tải thêm giao dịch", color = Color(0xFF0288D1))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionCardRow(tx: WalletTransactionResponse) {
    val isReceived = tx.direction == "RECEIVED" || tx.type == "DEPOSIT"
    val icon = when (tx.type) {
        "DEPOSIT" -> Icons.Default.ArrowDownward
        "WITHDRAW" -> Icons.Default.ArrowUpward
        else -> Icons.Default.SwapHoriz
    }
    val badgeColor = if (isReceived) Color(0xFF43A047) else Color(0xFFE53935)
    val sign = if (isReceived) "+" else "-"
    val amountColor = if (isReceived) Color(0xFF43A047) else Color(0xFFE53935)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(20.dp))
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = describeTransactionVn(tx),
                        style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFF1A1A2E), fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = tx.createdAt.take(16).replace("T", " "),
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF90A4AE))
                    )
                }
            }

            Text(
                text = "$sign${tx.amount} ${tx.currency}",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = amountColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

private fun describeTransactionVn(tx: WalletTransactionResponse): String = when (tx.type) {
    "TRANSFER" -> if (tx.direction == "SENT") "Chuyển tiền đi" else "Nhận tiền chuyển"
    "DEPOSIT" -> "Nạp tiền vào ví"
    "WITHDRAW" -> "Rút tiền về ngân hàng"
    else -> tx.type
}
