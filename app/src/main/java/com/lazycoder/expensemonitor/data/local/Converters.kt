package com.lazycoder.expensemonitor.data.local


import androidx.room.TypeConverter
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.InstallmentPenalty
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.domain.ChitDueDateMode
import com.lazycoder.expensemonitor.domain.ChitWeekOfMonth
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Date

class Converters {

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromIntListJson(value: String?): List<Int> =
        if (value.isNullOrBlank()) emptyList() else Json.decodeFromString(value)

    @TypeConverter
    fun intListToJson(list: List<Int>): String = Json.encodeToString(list)

    @TypeConverter
    fun fromPenaltyListJson(value: String?): List<InstallmentPenalty> =
        if (value.isNullOrBlank()) emptyList() else Json.decodeFromString(value)

    @TypeConverter
    fun penaltyListToJson(list: List<InstallmentPenalty>): String = Json.encodeToString(list)

    @TypeConverter
    fun fromCategoryType(value: String): CategoryType = CategoryType.valueOf(value)

    @TypeConverter
    fun categoryTypeToString(type: CategoryType): String = type.name

    @TypeConverter
    fun fromLoanType(value: String): LoanType = LoanType.valueOf(value)

    @TypeConverter
    fun loanTypeToString(type: LoanType): String = type.name

    @TypeConverter
    fun fromDebtDirection(value: String): DebtDirection = DebtDirection.valueOf(value)

    @TypeConverter
    fun debtDirectionToString(direction: DebtDirection): String = direction.name

    @TypeConverter
    fun fromChitDueDateMode(value: String): ChitDueDateMode = ChitDueDateMode.valueOf(value)

    @TypeConverter
    fun chitDueDateModeToString(mode: ChitDueDateMode): String = mode.name

    @TypeConverter
    fun fromChitWeekOfMonth(value: String?): ChitWeekOfMonth? = value?.let { ChitWeekOfMonth.valueOf(it) }

    @TypeConverter
    fun chitWeekOfMonthToString(weekOfMonth: ChitWeekOfMonth?): String? = weekOfMonth?.name
}