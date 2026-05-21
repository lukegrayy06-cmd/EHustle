package com.grayy.ehustle.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.grayy.ehustle.models.Transaction
import com.grayy.ehustle.utils.toKES
import com.grayy.ehustle.screens.components.FinanceChart
import com.grayy.ehustle.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: TransactionViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToList: () -> Unit,
    onNavigateToMpesa: () -> Unit
) {

    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val income by viewModel.totalIncome.collectAsStateWithLifecycle()
    val expenses by viewModel.totalExpenses.collectAsStateWithLifecycle()

    val balance = income - expenses

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EHustle") },
                actions = {
                    IconButton(
                        onClick = onNavigateToProfile
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile"
                        )
                    }
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Transaction"
                )
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Text(
                    text = "Dashboard",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text("Total Balance")
                        Text(
                            text = balance.toKES(),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        "Income",
                        income,
                        Color(0xFF4CAF50),
                        Modifier.weight(1f)
                    )

                    SummaryCard(
                        "Expense",
                        expenses,
                        Color.Red,
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                Button(
                    onClick = onNavigateToMpesa,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Pay with M-Pesa",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Column {
                    Text(
                        text = "Analytics",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FinanceChart(
                        income = income,
                        expenses = expenses
                    )
                }
            }

            if (transactions.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Transactions",
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = onNavigateToList
                        ) {
                            Text("See All")
                        }
                    }
                }

                items(
                    items = transactions.take(5),
                    key = { it.id }
                ) { transaction ->
                    TransactionItem(transaction)
                }
            } else {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No recent transactions", color = Color.Gray)
                    }
                }
            }
        }
    }
}


@Composable
fun SummaryCard(
    title: String,
    amount: Double,
    color: Color,
    modifier: Modifier
) {

    Card(modifier = modifier) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(title)

            Text(
                text = amount.toKES(),
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {

                Text(
                    transaction.title,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    text = transaction.type.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                transaction.amount.toKES(),
                color =
                    if (
                        transaction.type ==
                        "income"
                    )
                        Color(0xFF4CAF50)
                    else
                        Color.Red,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
