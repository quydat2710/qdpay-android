package com.qdpay.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Big centered "hero" amount input (MB Bank-style) with live thousands-separator display and preset chips. */
@Composable
fun QdpayHeroAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    presetAmounts: List<Long> = emptyList(),
    suffix: String = "đ"
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            BasicTextField(
                value = TextFieldValue(text = value, selection = TextRange(value.length)),
                onValueChange = { newValue ->
                    val digits = newValue.text.filter(Char::isDigit)
                    onValueChange(digits)
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.displaySmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = remember(suffix) { HeroAmountVisualTransformation(suffix) },
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = "0 $suffix",
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (presetAmounts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            QdpayAmountPresetChips(presetAmounts = presetAmounts, onPresetSelected = onValueChange)
        }
    }
}

/** Formats raw digits as "1.000.000 đ" for display; cursor always sits at the end (standard for amount entry). */
private class HeroAmountVisualTransformation(private val suffix: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        if (digits.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }
        val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
        val transformed = AnnotatedString("$grouped $suffix")

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = transformed.length
            override fun transformedToOriginal(offset: Int) = digits.length
        }
        return TransformedText(transformed, offsetMapping)
    }
}
