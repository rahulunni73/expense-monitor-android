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

/** Adds ChitFund.commissionAmount (flat foreman/agent commission, fixed at chit
 * creation) and ChitFund.discountBidAmount (the winning auction bid recorded alongside a
 * payout) — together with chitValue they let the app compute the net payout amount
 * (chitValue - discountBidAmount - commissionAmount) instead of it being manually typed. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE chit_funds ADD COLUMN commissionAmount REAL DEFAULT NULL")
        db.execSQL("ALTER TABLE chit_funds ADD COLUMN discountBidAmount REAL DEFAULT NULL")
    }
}

/** Adds ChitFund.dueDateMode/dueDateWeekday/dueDateWeekOfMonth — lets a chit fund's
 * monthly due date be scheduled by weekday position (e.g. "2nd Sunday of every month")
 * instead of only a fixed day-of-month. Existing rows default to FIXED_DATE, which
 * reproduces their current "startDate + N months" behavior exactly, so no existing chit
 * fund's due dates change as a result of this migration. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE chit_funds ADD COLUMN dueDateMode TEXT NOT NULL DEFAULT 'FIXED_DATE'")
        db.execSQL("ALTER TABLE chit_funds ADD COLUMN dueDateWeekday INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE chit_funds ADD COLUMN dueDateWeekOfMonth TEXT DEFAULT NULL")
    }
}


/** Adds Loan.foreclosedDate/foreclosureOutstandingAmount/foreclosureFee — records a loan
 * closed early with a lump-sum payment. All nullable, so every existing loan stays an
 * ordinary, un-foreclosed one. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE loans ADD COLUMN foreclosedDate INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE loans ADD COLUMN foreclosureOutstandingAmount REAL DEFAULT NULL")
        db.execSQL("ALTER TABLE loans ADD COLUMN foreclosureFee REAL DEFAULT NULL")
    }
}

/** Two-level categories. Old categories are archived rather than renamed or deleted, and
 * no transaction is touched: an old entry is simply one whose categoryId is null. Income
 * categories stay in use, except the old debt-collection one. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE categories ADD COLUMN parentId TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE categories ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE transactions ADD COLUMN categoryId TEXT DEFAULT NULL")
        db.execSQL("UPDATE categories SET isArchived = 1 WHERE type = 'EXPENSE' OR id = 'cat-debt-collection'")
    }
}
