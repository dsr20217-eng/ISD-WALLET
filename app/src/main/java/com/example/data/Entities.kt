package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.AccountingCategory
import com.example.domain.AccountingEntry
import com.example.domain.BankRailAccount
import com.example.domain.ChainSpec
import com.example.domain.ComplianceRecord
import com.example.domain.ContentFeedSource
import com.example.domain.MediaAssetItem
import com.example.domain.MediaAssetKind
import com.example.domain.PaymentLedgerEntry
import com.example.domain.PipelineEntry
import com.example.domain.RailOperationLog
import com.example.domain.UsdService
import com.example.domain.WalletAccount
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

@Entity(tableName = "wallet_accounts")
data class WalletAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val address: String,
    val networkName: String,
    val chainId: String,
    val rpcUrl: String,
    val nativeSymbol: String,
    val contractAddress: String = "",
    val tokenDecimals: Int = 18,
    val lastKnownBalance: String,
    val isLocalKeyProtected: Boolean,
    val createdAtMillis: Long
) {
    fun toDomain(): WalletAccount = WalletAccount(
        id = id,
        label = label,
        address = address,
        networkName = networkName,
        chainId = chainId,
        rpcUrl = rpcUrl,
        nativeSymbol = nativeSymbol,
        contractAddress = contractAddress,
        tokenDecimals = tokenDecimals,
        lastKnownBalance = lastKnownBalance,
        isLocalKeyProtected = isLocalKeyProtected,
        createdAtMillis = createdAtMillis
    )
}

@Entity(tableName = "bank_rails")
data class BankRailEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val institutionName: String,
    val railType: String,
    val accountLabel: String,
    val accountMask: String,
    val routingCode: String,
    val endpointUrl: String,
    val portalUrl: String,
    val currency: String,
    val lastStatus: String,
    val isPrimaryRail: Boolean = false,
    val verificationStatus: String = "UNVERIFIED",
    val microDepositNote: String = "",
    val updatedAtMillis: Long
) {
    fun toDomain(): BankRailAccount = BankRailAccount(
        id = id,
        institutionName = institutionName,
        railType = railType,
        accountLabel = accountLabel,
        accountMask = accountMask,
        routingCode = routingCode,
        endpointUrl = endpointUrl,
        portalUrl = portalUrl,
        currency = currency,
        lastStatus = lastStatus,
        isPrimaryRail = isPrimaryRail,
        verificationStatus = verificationStatus,
        microDepositNote = microDepositNote,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "rail_operation_logs")
data class RailOperationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val institutionName: String,
    val operationType: String,
    val amountUsd: String,
    val httpStatus: Int?,
    val responseSummary: String,
    val timestampMillis: Long
) {
    fun toDomain(): RailOperationLog = RailOperationLog(
        id = id,
        institutionName = institutionName,
        operationType = operationType,
        amountUsd = amountUsd,
        httpStatus = httpStatus,
        responseSummary = responseSummary,
        timestampMillis = timestampMillis
    )
}

@Entity(tableName = "payment_ledger")
data class PaymentLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val direction: String,
    val railOrNetwork: String,
    val counterparty: String,
    val amount: String,
    val currency: String,
    val skuCode: String,
    val serialNumber: String,
    val txHash: String,
    val receiptProofHash: String,
    val endpointUrl: String,
    val status: String,
    val responsePayload: String,
    val timestampMillis: Long
) {
    fun toDomain(): PaymentLedgerEntry = PaymentLedgerEntry(
        id = id,
        direction = direction,
        railOrNetwork = railOrNetwork,
        counterparty = counterparty,
        amount = amount,
        currency = currency,
        skuCode = skuCode,
        serialNumber = serialNumber,
        txHash = txHash,
        receiptProofHash = receiptProofHash,
        endpointUrl = endpointUrl,
        status = status,
        responsePayload = responsePayload,
        timestampMillis = timestampMillis
    )
}

@Entity(tableName = "pipelines")
data class PipelineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val pipelineType: String,
    val targetUrl: String,
    val branchOrEnv: String,
    val lastStatus: String,
    val lastRunHash: String,
    val lastSummary: String,
    val updatedAtMillis: Long
) {
    fun toDomain(): PipelineEntry = PipelineEntry(
        id = id,
        name = name,
        pipelineType = pipelineType,
        targetUrl = targetUrl,
        branchOrEnv = branchOrEnv,
        lastStatus = lastStatus,
        lastRunHash = lastRunHash,
        lastSummary = lastSummary,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "media_assets")
data class MediaAssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val mediaKind: String,
    val uri: String,
    val mimeType: String,
    val sourceLabel: String,
    val sizeOrDurationText: String,
    val sha256Digest: String,
    val isLiveStream: Boolean,
    val addedAtMillis: Long
) {
    fun toDomain(): MediaAssetItem = MediaAssetItem(
        id = id,
        title = title,
        mediaKind = runCatching { MediaAssetKind.valueOf(mediaKind) }.getOrDefault(MediaAssetKind.DOCUMENT),
        uri = uri,
        mimeType = mimeType,
        sourceLabel = sourceLabel,
        sizeOrDurationText = sizeOrDurationText,
        sha256Digest = sha256Digest,
        isLiveStream = isLiveStream,
        addedAtMillis = addedAtMillis
    )
}

@Entity(tableName = "content_feed_sources")
data class ContentFeedSourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val feedUrl: String,
    val category: String,
    val lastFetchedMillis: Long,
    val lastStatus: String
) {
    fun toDomain(): ContentFeedSource = ContentFeedSource(
        id = id,
        name = name,
        feedUrl = feedUrl,
        category = category,
        lastFetchedMillis = lastFetchedMillis,
        lastStatus = lastStatus
    )
}

@Entity(tableName = "accounting_entries")
data class AccountingEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val title: String,
    val counterparty: String,
    val railOrNetwork: String,
    val referenceNumber: String,
    val grossAmountUsd: Double,
    val withholdingPct: Double,
    val withheldAmountUsd: Double,
    val netAmountUsd: Double,
    val balanceDeltaUsd: Double,
    val memo: String,
    val metadataTags: String,
    val status: String,
    val sha256ProofHash: String,
    val timestampMillis: Long
) {
    fun toDomain(): AccountingEntry = AccountingEntry(
        id = id,
        category = AccountingCategory.fromName(category),
        title = title,
        counterparty = counterparty,
        railOrNetwork = railOrNetwork,
        referenceNumber = referenceNumber,
        grossAmountUsd = grossAmountUsd,
        withholdingPct = withholdingPct,
        withheldAmountUsd = withheldAmountUsd,
        netAmountUsd = netAmountUsd,
        balanceDeltaUsd = balanceDeltaUsd,
        memo = memo,
        metadataTags = metadataTags,
        status = status,
        sha256ProofHash = sha256ProofHash,
        timestampMillis = timestampMillis
    )
}

@Entity(tableName = "compliance_records")
data class ComplianceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val institutionOrNetwork: String,
    val targetKind: String,
    val routingOrChainRef: String,
    val chexSystemsStatus: String,
    val chexScoreOrRef: String,
    val iraPlanType: String,
    val iraAuditStatus: String,
    val iraTaxYear: Int,
    val giinCode: String,
    val withholdingRatePct: Double,
    val backPayWithholdingPct: Double,
    val isCustom: Boolean,
    val notes: String,
    val updatedAtMillis: Long
) {
    fun toDomain(): ComplianceRecord = ComplianceRecord(
        id = id,
        institutionOrNetwork = institutionOrNetwork,
        targetKind = targetKind,
        routingOrChainRef = routingOrChainRef,
        chexSystemsStatus = chexSystemsStatus,
        chexScoreOrRef = chexScoreOrRef,
        iraPlanType = iraPlanType,
        iraAuditStatus = iraAuditStatus,
        iraTaxYear = iraTaxYear,
        giinCode = giinCode,
        withholdingRatePct = withholdingRatePct,
        backPayWithholdingPct = backPayWithholdingPct,
        isCustom = isCustom,
        notes = notes,
        updatedAtMillis = updatedAtMillis
    )
}

