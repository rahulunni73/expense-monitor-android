package com.lazycoder.expensemonitor.data.local.entity

import kotlinx.serialization.Serializable

@Serializable
data class InstallmentPenalty(
    val installmentNumber: Int,
    val amount: Double
)