package com.grayy.ehustle.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.grayy.ehustle.models.Transaction

class FirestoreTransactionRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("transactions")

    fun addTransaction(
        transaction: Transaction,
        onResult: (Boolean) -> Unit
    ) {

        val document = collection.document()

        val newTransaction = transaction.copy(
            id = document.id
        )

        document.set(newTransaction)
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    fun getTransactions(
        userId: String,
        onData: (List<Transaction>) -> Unit
    ) {

        collection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, _ ->

                val transactions =
                    snapshot?.documents?.mapNotNull {
                        it.toObject(Transaction::class.java)
                    } ?: emptyList()

                onData(transactions)
            }
    }

    fun deleteTransaction(transactionId: String) {
        collection.document(transactionId).delete()
    }
}