package com.grayy.ehustle.models

data class Transaction(
    val id: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val type: String = "", // income or expense
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = ""
)

