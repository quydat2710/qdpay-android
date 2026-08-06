package com.qdpay.app.wallet.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qdpay.app.ui.theme.QdpayBlue
import com.qdpay.app.ui.theme.QdpayBlueDeep
import com.qdpay.app.wallet.data.WalletTransactionResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    viewModel: TransactionHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedDateFilter by remember { mutableStateOf("ALL_TIME") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTransaction by remember { mutableStateOf<WalletTransactionResponse?>(null) }

    val categoryFilters = listOf(
        Pair("ALL", "Tất cả loại"),
        Pair("TRANSFER", "Chuyển tiền"),
        Pair("DEPOSIT", "Nạp tiền"),
        Pair("WITHDRAW", "Rút tiền"),
        Pair("INCOME", "Tiền vào (+)"),
        Pair("EXPENSE", "Tiền ra (-)")
    )

    val dateFilters = listOf(
        Pair("ALL_TIME", "Tất cả thời gian"),
        Pair("TODAY", "Hôm nay"),
        Pair("7_DAYS", "7 ngày qua"),
        Pair("THIS_MONTH", "Tháng này")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
    ) {
        // Gradient Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(Brush.verticalGradient(listOf(QdpayBlueDeep, QdpayBlue)))
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column {
                Text(
                    text = "Lịch sử giao dịch",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Quản lý và tra cứu biến động tài khoản",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                )

                Spacer(Modifier.height(14.dp))

                // Search Bar Input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Tìm mã GĐ, nội dung, số tiền...",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 13.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.18f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.15f),
                        focusedBorderColor = Color.White.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Analytics Summary Card (With Fixed Weight Layout to Prevent Overlap)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(2.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Income Column
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Tổng thu tháng này",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.5.sp),
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "+12.500.000 đ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .width(1.dp)
                        .background(Color(0xFFE2E8F0))
                )

                // Expense Column
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFEBEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Tổng chi tháng này",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.5.sp),
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "-4.200.000 đ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color(0xFFE53935),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Date Range Filter Chips Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Lọc ngày",
                        tint = QdpayBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Thời gian:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    )
                    Spacer(Modifier.width(4.dp))
                }
            }
            items(dateFilters) { (key, label) ->
                val isSelected = selectedDateFilter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) QdpayBlue else Color.White
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) QdpayBlue else Color(0xFFCBD5E1),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedDateFilter = key }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSelected) Color.White else Color(0xFF475569),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Category Filter Chips Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Lọc loại",
                        tint = QdpayBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Loại GD:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    )
                    Spacer(Modifier.width(4.dp))
                }
            }
            items(categoryFilters) { (key, label) ->
                val isSelected = selectedFilter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) QdpayBlue else Color.White
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) QdpayBlue else Color(0xFFCBD5E1),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedFilter = key }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSelected) Color.White else Color(0xFF475569),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Transaction List Section
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QdpayBlue)
                }
            }
            state.error != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
            }
            else -> {
                val filteredList = state.transactions.filter { tx ->
                    val matchesCategory = when (selectedFilter) {
                        "ALL" -> true
                        "INCOME" -> tx.direction == "RECEIVED" || tx.type == "DEPOSIT"
                        "EXPENSE" -> tx.direction == "SENT" || tx.type == "WITHDRAW"
                        else -> tx.type == selectedFilter
                    }
                    val matchesDate = matchesDateFilter(tx.createdAt, selectedDateFilter)

                    val query = searchQuery.trim().lowercase()
                    val matchesQuery = if (query.isEmpty()) true else {
                        tx.id.lowercase().contains(query) ||
                                tx.description.orEmpty().lowercase().contains(query) ||
                                tx.amount.toString().contains(query) ||
                                describeTransactionVn(tx).lowercase().contains(query)
                    }
                    matchesCategory && matchesDate && matchesQuery
                }

                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Không tìm thấy giao dịch phù hợp",
                                color = Color(0xFF64748B),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredList, key = { it.id }) { tx ->
                            TransactionCardRow(tx = tx, onClick = { selectedTransaction = tx })
                        }
                        if (state.page + 1 < state.totalPages) {
                            item {
                                TextButton(
                                    onClick = viewModel::loadMore,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (state.isLoadingMore) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = QdpayBlue
                                        )
                                    } else {
                                        Text("Tải thêm giao dịch", color = QdpayBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Electronic Receipt Detail Modal Bottom Sheet
    selectedTransaction?.let { tx ->
        TransactionReceiptBottomSheet(
            tx = tx,
            onDismiss = { selectedTransaction = null }
        )
    }
}

@Composable
private fun TransactionCardRow(
    tx: WalletTransactionResponse,
    onClick: () -> Unit
) {
    val isReceived = tx.direction == "RECEIVED" || tx.type == "DEPOSIT"
    val icon = when (tx.type) {
        "DEPOSIT" -> Icons.Default.ArrowDownward
        "WITHDRAW" -> Icons.Default.ArrowUpward
        else -> Icons.AutoMirrored.Filled.Send
    }
    val badgeBg = if (isReceived) Color(0xFFE8F5E9) else Color(0xFFF5F7FA)
    val iconTint = if (isReceived) Color(0xFF2E7D32) else Color(0xFF64748B)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = describeTransactionVn(tx),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color(0xFF101521),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(2.dp))

                    val descText = tx.description?.takeIf { it.isNotBlank() } ?: formatTxRefId(tx.id)
                    Text(
                        text = descText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF64748B),
                            fontSize = 12.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = formatTxDateTime(tx.createdAt),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatVndCurrency(tx.amount, isReceived),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (isReceived) Color(0xFF2E7D32) else Color(0xFF101521),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                )

                Spacer(Modifier.height(4.dp))

                // Robust Status Badge Mapping (Supports SUCCESS, COMPLETED, SUCCESSFUL, PENDING, FAILED)
                val normalizedStatus = tx.status.uppercase()
                val (statusBg, statusColor, statusLabel) = when {
                    normalizedStatus in listOf("SUCCESS", "COMPLETED", "SUCCESSFUL") -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Thành công")
                    normalizedStatus in listOf("PENDING", "PROCESSING") -> Triple(Color(0xFFFFF3E0), Color(0xFFF57C00), "Đang xử lý")
                    else -> Triple(Color(0xFFFFEBEE), Color(0xFFE53935), "Thất bại")
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusBg)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionReceiptBottomSheet(
    tx: WalletTransactionResponse,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val isReceived = tx.direction == "RECEIVED" || tx.type == "DEPOSIT"
    val refId = formatTxRefId(tx.id)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Receipt Header Icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isReceived) Color(0xFFE8F5E9) else Color(0xFFE0F2FE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isReceived) Color(0xFF2E7D32) else QdpayBlue,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Giao dịch thành công",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            )

            Spacer(Modifier.height(6.dp))

            // Amount Display
            Text(
                text = formatVndCurrency(tx.amount, isReceived),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = if (isReceived) Color(0xFF2E7D32) else Color(0xFF101521),
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
            )

            Spacer(Modifier.height(20.dp))

            // Electronic Receipt Details Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReceiptDetailRow(
                        label = "Mã giao dịch",
                        value = refId,
                        isCopyable = true,
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(refId))
                            Toast.makeText(context, "Đã sao chép mã giao dịch", Toast.LENGTH_SHORT).show()
                        }
                    )

                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))

                    ReceiptDetailRow(
                        label = "Thời gian",
                        value = formatTxDateTime(tx.createdAt)
                    )

                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))

                    ReceiptDetailRow(
                        label = "Loại giao dịch",
                        value = describeTransactionVn(tx)
                    )

                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))

                    ReceiptDetailRow(
                        label = "Nội dung",
                        value = tx.description?.takeIf { it.isNotBlank() } ?: describeTransactionVn(tx)
                    )

                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))

                    ReceiptDetailRow(
                        label = "Số dư sau GĐ",
                        value = "%,d đ".format(tx.balanceAfter.toLong())
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Actions
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(refId))
                    Toast.makeText(context, "Đã sao chép mã giao dịch", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = QdpayBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Sao chép mã giao dịch", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(6.dp))

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Đóng", color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReceiptDetailRow(
    label: String,
    value: String,
    isCopyable: Boolean = false,
    onCopy: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF64748B),
                fontSize = 13.sp
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = if (isCopyable) Modifier.clickable(onClick = onCopy) else Modifier
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                textAlign = TextAlign.End
            )
            if (isCopyable) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    tint = QdpayBlue,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

private fun matchesDateFilter(rawIso: String, dateFilterKey: String): Boolean {
    if (dateFilterKey == "ALL_TIME") return true
    return try {
        val datePart = rawIso.split("T").firstOrNull() ?: return true
        val txDate = java.time.LocalDate.parse(datePart)
        val today = java.time.LocalDate.now()

        when (dateFilterKey) {
            "TODAY" -> txDate.isEqual(today)
            "7_DAYS" -> !txDate.isBefore(today.minusDays(7))
            "THIS_MONTH" -> txDate.year == today.year && txDate.month == today.month
            else -> true
        }
    } catch (e: Exception) {
        true
    }
}
