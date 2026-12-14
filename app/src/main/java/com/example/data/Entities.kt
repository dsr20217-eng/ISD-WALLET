package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.ChainSpec
import com.example.domain.UsdService
import com.example.domain.WalletConfigProfile

@Entity(tableName = "usd_services")
data class UsdServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String,
    val endpoint: String,
    val fallbackUrl: String? = null,
    val protocolsSerialized: String,
    val connectorKind: String = UsdService.CONNECTOR_USD_SERVICE,
    val linkedProfileId: String? = null,
    val lastUpdatedMillis: Long
) {
    fun toDomain(): UsdService = UsdService(
        id = id,
        name = name,
        description = description,
        endpoint = endpoint,
        fallbackUrl = fallbackUrl,
        protocols = protocolsSerialized
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        connectorKind = connectorKind,
        linkedProfileId = linkedProfileId,
        lastUpdatedMillis = lastUpdatedMillis
    )
}

@Entity(tableName = "wallet_configs")
data class WalletConfigEntity(
    @PrimaryKey val id: String,
    val name: String,
    val chainId: Int,
    val rpcSerialized: String,
    val network: String,
    val addressLabel: String,
    val cloneFeatureEnabled: Boolean,
    val multiSigEnabled: Boolean,
    val backupEnabled: Boolean,
    val isClone: Boolean,
    val clonedFromId: String?,
    val createdAtMillis: Long
) {
    fun toDomain(): WalletConfigProfile = WalletConfigProfile(
        id = id,
        name = name,
        chainId = chainId,
        rpcEndpoints = rpcSerialized
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        network = network,
        addressLabel = addressLabel,
        cloneFeatureEnabled = cloneFeatureEnabled,
        multiSigEnabled = multiSigEnabled,
        backupEnabled = backupEnabled,
        isClone = isClone,
        clonedFromId = clonedFromId,
        createdAtMillis = createdAtMillis
    )
}

@Entity(tableName = "chain_specs")
data class ChainSpecEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val symbol: String,
    val chainId: String,
    val family: String,
    val rpcUrl: String,
    val explorerUrl: String,
    val notes: String,
    val isCustom: Boolean
) {
    fun toDomain(): ChainSpec = ChainSpec(
        id = id,
        name = name,
        symbol = symbol,
        chainId = chainId,
        family = family,
        rpcUrl = rpcUrl,
        explorerUrl = explorerUrl,
        notes = notes,
        isCustom = isCustom
    )
}
