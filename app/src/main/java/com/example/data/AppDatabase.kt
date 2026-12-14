package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UsdServiceEntity::class, WalletConfigEntity::class, ChainSpecEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usdServiceDao(): UsdServiceDao
    abstract fun walletConfigDao(): WalletConfigDao
    abstract fun chainSpecDao(): ChainSpecDao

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

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "isd_extension.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
