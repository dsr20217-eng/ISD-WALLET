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
