package com.qdpay.app.kyc.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun KycStatusScreen(viewModel: KycStatusViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Identity verification status", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(24.dp))
        when {
            state.isLoading -> CircularProgressIndicator()
            state.error != null -> Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
            state.status != null -> {
                Text("Status: ${state.status!!.kycStatus}")
                state.status!!.verifiedAt?.let {
                    Spacer(Modifier.height(8.dp))
                    Text("Verified at: $it")
                }
            }
        }
    }
}
