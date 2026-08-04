package com.lazycoder.expensemonitor.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds Transaction.linkedDebtId (nullable, same shape as linkedLoanId/linkedChitFundId)
 * for the Debt-repayment-to-Transaction linking feature. This project's first real
 * migration — a destructive fallback would silently wipe existing users' local data,
 * unacceptable for a personal finance app. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE transactions ADD COLUMN linkedDebtId TEXT DEFAULT NULL")
    }
}

/** Adds Category.description (nullable, user-entered) — lets a custom category carry an
 * optional note on what it's meant for, shown/edited via CategoryPickerDialog. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE categories ADD COLUMN description TEXT DEFAULT NULL")
    }
}
