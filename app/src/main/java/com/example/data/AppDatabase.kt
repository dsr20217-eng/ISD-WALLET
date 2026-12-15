package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UsdServiceEntity::class,
        WalletConfigEntity::class,
        ChainSpecEntity::class,
        WalletAccountEntity::class,
        BankRailEntity::class,
        RailOperationLogEntity::class,
        PaymentLedgerEntity::class,
        PipelineEntity::class,
        MediaAssetEntity::class,
        ContentFeedSourceEntity::class,
        AccountingEntryEntity::class,
        ComplianceRecordEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usdServiceDao(): UsdServiceDao
    abstract fun walletConfigDao(): WalletConfigDao
    abstract fun chainSpecDao(): ChainSpecDao
    abstract fun walletAccountDao(): WalletAccountDao
    abstract fun bankRailDao(): BankRailDao
    abstract fun railOperationLogDao(): RailOperationLogDao
    abstract fun paymentLedgerDao(): PaymentLedgerDao
    abstract fun pipelineDao(): PipelineDao
    abstract fun mediaAssetDao(): MediaAssetDao
    abstract fun contentFeedSourceDao(): ContentFeedSourceDao
    abstract fun accountingEntryDao(): AccountingEntryDao
    abstract fun complianceRecordDao(): ComplianceRecordDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE usd_services ADD COLUMN fallbackUrl TEXT")
                db.execSQL("ALTER TABLE usd_services ADD COLUMN connectorKind TEXT NOT NULL DEFAULT 'USD_SERVICE'")
                db.execSQL("ALTER TABLE usd_services ADD COLUMN linkedProfileId TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chain_specs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        symbol TEXT NOT NULL,
                        chainId TEXT NOT NULL,
                        family TEXT NOT NULL,
                        rpcUrl TEXT NOT NULL,
                        explorerUrl TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        isCustom INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wallet_accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        label TEXT NOT NULL,
                        address TEXT NOT NULL,
                        networkName TEXT NOT NULL,
                        chainId TEXT NOT NULL,
                        rpcUrl TEXT NOT NULL,
                        nativeSymbol TEXT NOT NULL,
                        lastKnownBalance TEXT NOT NULL,
                        isLocalKeyProtected INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bank_rails (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        institutionName TEXT NOT NULL,
                        railType TEXT NOT NULL,
                        accountLabel TEXT NOT NULL,
                        accountMask TEXT NOT NULL,
                        routingCode TEXT NOT NULL,
                        endpointUrl TEXT NOT NULL,
                        portalUrl TEXT NOT NULL,
                        currency TEXT NOT NULL,
                        lastStatus TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS rail_operation_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        institutionName TEXT NOT NULL,
                        operationType TEXT NOT NULL,
                        amountUsd TEXT NOT NULL,
                        httpStatus INTEGER,
                        responseSummary TEXT NOT NULL,
                        timestampMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS payment_ledger (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        direction TEXT NOT NULL,
                        railOrNetwork TEXT NOT NULL,
                        counterparty TEXT NOT NULL,
                        amount TEXT NOT NULL,
                        currency TEXT NOT NULL,
                        skuCode TEXT NOT NULL,
                        serialNumber TEXT NOT NULL,
                        txHash TEXT NOT NULL,
                        receiptProofHash TEXT NOT NULL,
                        endpointUrl TEXT NOT NULL,
                        status TEXT NOT NULL,
                        responsePayload TEXT NOT NULL,
                        timestampMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pipelines (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        pipelineType TEXT NOT NULL,
                        targetUrl TEXT NOT NULL,
                        branchOrEnv TEXT NOT NULL,
                        lastStatus TEXT NOT NULL,
                        lastRunHash TEXT NOT NULL,
                        lastSummary TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE wallet_accounts ADD COLUMN contractAddress TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE wallet_accounts ADD COLUMN tokenDecimals INTEGER NOT NULL DEFAULT 18")
                db.execSQL("ALTER TABLE bank_rails ADD COLUMN isPrimaryRail INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS media_assets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        mediaKind TEXT NOT NULL,
                        uri TEXT NOT NULL,
                        mimeType TEXT NOT NULL,
                        sourceLabel TEXT NOT NULL,
                        sizeOrDurationText TEXT NOT NULL,
                        sha256Digest TEXT NOT NULL,
                        isLiveStream INTEGER NOT NULL,
                        addedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS content_feed_sources (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        feedUrl TEXT NOT NULL,
                        category TEXT NOT NULL,
                        lastFetchedMillis INTEGER NOT NULL,
                        lastStatus TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bank_rails ADD COLUMN verificationStatus TEXT NOT NULL DEFAULT 'UNVERIFIED'")
                db.execSQL("ALTER TABLE bank_rails ADD COLUMN microDepositNote TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS accounting_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        counterparty TEXT NOT NULL,
                        railOrNetwork TEXT NOT NULL,
                        referenceNumber TEXT NOT NULL,
                        grossAmountUsd REAL NOT NULL,
                        withholdingPct REAL NOT NULL,
                        withheldAmountUsd REAL NOT NULL,
                        netAmountUsd REAL NOT NULL,
                        balanceDeltaUsd REAL NOT NULL,
                        memo TEXT NOT NULL,
                        metadataTags TEXT NOT NULL,
                        status TEXT NOT NULL,
                        sha256ProofHash TEXT NOT NULL,
                        timestampMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS compliance_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        institutionOrNetwork TEXT NOT NULL,
                        targetKind TEXT NOT NULL,
                        routingOrChainRef TEXT NOT NULL,
                        chexSystemsStatus TEXT NOT NULL,
                        chexScoreOrRef TEXT NOT NULL,
                        iraPlanType TEXT NOT NULL,
                        iraAuditStatus TEXT NOT NULL,
                        iraTaxYear INTEGER NOT NULL,
                        giinCode TEXT NOT NULL,
                        withholdingRatePct REAL NOT NULL,
                        backPayWithholdingPct REAL NOT NULL,
                        isCustom INTEGER NOT NULL,
                        notes TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "isd_extension.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
