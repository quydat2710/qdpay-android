package com.qdpay.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/** Amount input with a row of preset-value chips, replacing the near-identical block duplicated in Transfer/Deposit/Withdraw. */
@Composable
fun QdpayAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    presetAmounts: List<Long> = emptyList()
) {
    Column(modifier = modifier) {
        QdpayTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        if (presetAmounts.isNotEmpty()) {
            QdpayAmountPresetChips(
                presetAmounts = presetAmounts,
                onPresetSelected = onValueChange,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

/** Row of preset-amount chips, shared by [QdpayAmountField] and [QdpayHeroAmountField]. */
@Composable
fun QdpayAmountPresetChips(
    presetAmounts: List<Long>,
    onPresetSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 0.dp),
        modifier = modifier
    ) {
        items(presetAmounts) { preset ->
            SuggestionChip(
                onClick = { onPresetSelected(preset.toString()) },
                label = { Text("%,d đ".format(preset)) },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.height(32.dp)
            )
        }
    }
}
