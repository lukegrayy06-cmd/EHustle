package com.grayy.ehustle.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grayy.ehustle.viewmodel.MpesaState
import com.grayy.ehustle.viewmodel.MpesaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpesaScreen(
    onNavigateBack: () -> Unit
) {
    val viewModel: MpesaViewModel = viewModel()
    val state by viewModel.stkPushState.collectAsState()

    var phoneNumber by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("M-Pesa Payment") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Lipa na M-Pesa 💸",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number (e.g., 254712345678)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount (KES)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            when (state) {
                is MpesaState.Loading -> CircularProgressIndicator()
                is MpesaState.Success -> {
                    Text(
                        text = (state as MpesaState.Success).message,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            viewModel.resetState()
                            onNavigateBack()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Return to Dashboard")
                    }
                }
                is MpesaState.Error -> {
                    Text((state as MpesaState.Error).message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.resetState() }) { Text("Try Again") }
                }
                is MpesaState.Idle -> {
                    Button(
                        onClick = { 
                            if (phoneNumber.isNotBlank() && amount.isNotBlank()) {
                                viewModel.initiateStkPush(phoneNumber, amount)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = phoneNumber.length >= 10 && amount.isNotEmpty()
                    ) {
                        Text("Send STK Push", fontSize = 16.sp, modifier = Modifier.padding(8.dp))
                    }
                }
            }
        }
    }
}
