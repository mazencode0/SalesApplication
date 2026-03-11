package com.ghostev.salesapp.Utils

data class Transaction(
    var id: Int?,
    var date: String,
    var kind: String,
    var name: String,
    var client: String,
    var count: Int,
    var remainingCount: Int,
    var unitPrice: Float,
    var profit: Float,
    var totalMoney: Float,
    var remainingMoney: Float
)
