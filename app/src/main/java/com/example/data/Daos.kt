package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UsdServiceDao {
    @Query("SELECT * FROM usd_services ORDER BY (connectorKind != 'USD_SERVICE') DESC, lastUpdatedMillis DESC, id DESC")
    fun observeAll(): Flow<List<UsdServiceEntity>>

    @Query("SELECT COUNT(*) FROM usd_services")
    suspend fun count(): Int

    @Query("SELECT endpoint FROM usd_services")
    suspend fun getAllEndpoints(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: UsdServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<UsdServiceEntity>)

    @Query("UPDATE usd_services SET linkedProfileId = :profileId, lastUpdatedMillis = :updatedAt WHERE id = :serviceId")
    suspend fun updateLinkedProfile(serviceId: Long, profileId: String?, updatedAt: Long)

    @Query("UPDATE usd_services SET linkedProfileId = :profileId, lastUpdatedMillis = :updatedAt")
    suspend fun linkAllToProfile(profileId: String, updatedAt: Long)

    @Query("DELETE FROM usd_services WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WalletConfigDao {
    @Query("SELECT * FROM wallet_configs ORDER BY isClone ASC, createdAtMillis DESC")
    fun observeAll(): Flow<List<WalletConfigEntity>>

    @Query("SELECT COUNT(*) FROM wallet_configs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WalletConfigEntity)

    @Query("DELETE FROM wallet_configs WHERE id = :id AND isClone = 1")
    suspend fun deleteCloneById(id: String)
}

@Dao
interface ChainSpecDao {
    @Query("SELECT * FROM chain_specs ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<ChainSpecEntity>>

    @Query("SELECT COUNT(*) FROM chain_specs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ChainSpecEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ChainSpecEntity>)

    @Query("DELETE FROM chain_specs WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WalletAccountDao {
    @Query("SELECT * FROM wallet_accounts ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<WalletAccountEntity>>

    @Query("SELECT COUNT(*) FROM wallet_accounts")
    suspend fun count(): Int

    @Query("SELECT label FROM wallet_accounts")
    suspend fun getAllLabels(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WalletAccountEntity): Long

    @Query("UPDATE wallet_accounts SET lastKnownBalance = :balance WHERE id = :id")
    suspend fun updateBalance(id: Long, balance: String)

    @Query("DELETE FROM wallet_accounts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BankRailDao {
    @Query("SELECT * FROM bank_rails ORDER BY isPrimaryRail DESC, updatedAtMillis DESC")
    fun observeAll(): Flow<List<BankRailEntity>>

    @Query("SELECT COUNT(*) FROM bank_rails")
    suspend fun count(): Int

    @Query("SELECT routingCode FROM bank_rails")
    suspend fun getAllRoutingCodes(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BankRailEntity): Long

    @Query("UPDATE bank_rails SET lastStatus = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long)

    @Query("UPDATE bank_rails SET verificationStatus = :verificationStatus, microDepositNote = :note, lastStatus = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateVerification(
        id: Long,
        verificationStatus: String,
        note: String,
        status: String,
        updatedAt: Long
    )

    @Query("UPDATE bank_rails SET isPrimaryRail = CASE WHEN id = :id THEN 1 ELSE 0 END")
    suspend fun setPrimaryRail(id: Long)

    @Query("DELETE FROM bank_rails WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface RailOperationLogDao {
    @Query("SELECT * FROM rail_operation_logs ORDER BY timestampMillis DESC LIMIT 40")
    fun observeRecent(): Flow<List<RailOperationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RailOperationLogEntity): Long
}

@Dao
interface PaymentLedgerDao {
    @Query("SELECT * FROM payment_ledger ORDER BY timestampMillis DESC, id DESC")
    fun observeAll(): Flow<List<PaymentLedgerEntity>>

    @Query("SELECT COUNT(*) FROM payment_ledger")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PaymentLedgerEntity): Long

    @Query("DELETE FROM payment_ledger WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PipelineDao {
    @Query("SELECT * FROM pipelines ORDER BY updatedAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<PipelineEntity>>

    @Query("SELECT COUNT(*) FROM pipelines")
    suspend fun count(): Int

    @Query("SELECT targetUrl FROM pipelines")
    suspend fun getAllTargets(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PipelineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<PipelineEntity>)

    @Query("UPDATE pipelines SET lastStatus = :status, lastRunHash = :runHash, lastSummary = :summary, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateRun(id: Long, status: String, runHash: String, summary: String, updatedAt: Long)

    @Query("DELETE FROM pipelines WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MediaAssetDao {
    @Query("SELECT * FROM media_assets ORDER BY isLiveStream DESC, addedAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<MediaAssetEntity>>

    @Query("SELECT COUNT(*) FROM media_assets")
    suspend fun count(): Int

    @Query("SELECT uri FROM media_assets")
    suspend fun getAllUris(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MediaAssetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<MediaAssetEntity>)

    @Query("DELETE FROM media_assets WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ContentFeedSourceDao {
    @Query("SELECT * FROM content_feed_sources ORDER BY id ASC")
    fun observeAll(): Flow<List<ContentFeedSourceEntity>>

    @Query("SELECT COUNT(*) FROM content_feed_sources")
    suspend fun count(): Int

    @Query("SELECT feedUrl FROM content_feed_sources")
    suspend fun getAllUrls(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ContentFeedSourceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ContentFeedSourceEntity>)

    @Query("UPDATE content_feed_sources SET lastFetchedMillis = :fetchedAt, lastStatus = :status WHERE id = :id")
    suspend fun updateFetchStatus(id: Long, fetchedAt: Long, status: String)

    @Query("DELETE FROM content_feed_sources WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AccountingEntryDao {
    @Query("SELECT * FROM accounting_entries ORDER BY timestampMillis DESC, id DESC")
    fun observeAll(): Flow<List<AccountingEntryEntity>>

    @Query("SELECT COUNT(*) FROM accounting_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AccountingEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<AccountingEntryEntity>)

    @Query("DELETE FROM accounting_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ComplianceRecordDao {
    @Query("SELECT * FROM compliance_records ORDER BY isCustom DESC, targetKind ASC, updatedAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<ComplianceRecordEntity>>

    @Query("SELECT COUNT(*) FROM compliance_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ComplianceRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ComplianceRecordEntity>)

    @Query("DELETE FROM compliance_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}

