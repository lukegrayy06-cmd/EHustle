package com.grayy.ehustle.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.grayy.ehustle.models.Transaction
import com.grayy.ehustle.repository.FirestoreTransactionRepository
import kotlinx.coroutines.flow.*

class TransactionViewModel : ViewModel() {

    private val repository = FirestoreTransactionRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    val totalIncome: StateFlow<Double> = transactions
        .map { list ->
            list.filter { it.type == "income" }.sumOf { it.amount }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = transactions
        .map { list ->
            list.filter { it.type == "expense" }.sumOf { it.amount }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        // Listen to auth changes to reload transactions
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            if (uid != null) {
                loadTransactions(uid)
            } else {
                _transactions.value = emptyList()
            }
        }
    }

    private fun loadTransactions(uid: String) {
        repository.getTransactions(uid) {
            _transactions.value = it.sortedByDescending { t -> t.timestamp }
        }
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val transaction = Transaction(
            title = title,
            amount = amount,
            type = type,
            userId = uid
        )
        repository.addTransaction(transaction) {}
    }

    fun deleteTransaction(id: String) {
        repository.deleteTransaction(id)
    }
}
