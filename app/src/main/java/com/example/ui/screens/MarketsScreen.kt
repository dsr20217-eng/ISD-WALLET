package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AccountingCalculator
import com.example.domain.ChainSpec
import com.example.domain.MarketAssetTicker
import com.example.ui.ExtensionUiState
import com.example.ui.GovernanceUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MarketsScreen(
    uiState: ExtensionUiState,
    governanceState: GovernanceUiState,
    syncedCryptoTotalUsd: Double = 0.0,
    maxCeilingDisplay: String = "$25,000.00",
    onSearchQueryChange: (String) -> Unit,
    onRefreshMarkets: () -> Unit,
    onRefreshMempool: () -> Unit,
    onRefreshTreasury: () -> Unit,
    onToggleLiveStream: () -> Unit,
    onQueryChainTelemetry: (ChainSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.ShowChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(stringResource(R.string.markets_title), style = MaterialTheme.typography.headlineMedium)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = onToggleLiveStream,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_live_stream_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isLiveStreamEnabled) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (uiState.isLiveStreamEnabled) "Pause live stream" else "Resume live stream",
                                    tint = if (uiState.isLiveStreamEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = onRefreshMarkets,
                                enabled = !uiState.isMarketsLoading,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("refresh_markets_button")
                            ) {
                                if (uiState.isMarketsLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh markets")
                                }
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.markets_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val tickText = if (uiState.lastLiveTickMillis > 0L) {
                        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(uiState.lastLiveTickMillis))
                    } else {
                        "Connecting…"
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (uiState.isLiveStreamEnabled) {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Text(
                            text = if (uiState.isLiveStreamEnabled) {
                                "LIVE FEED · 15s AUTO-SYNC · Last update $tickText"
                            } else {
                                "LIVE FEED PAUSED · Last update $tickText"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.isLiveStreamEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Synced Wallets Valuation: ${AccountingCalculator.formatUsd(syncedCryptoTotalUsd)}  ·  Tx Max Ceiling: $maxCeilingDisplay",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            val tabs = listOf(
                stringResource(R.string.markets_tab_tickers),
                stringResource(R.string.markets_tab_mempool)
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedSubTab == idx,
                        onClick = { selectedSubTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                        modifier = Modifier.testTag("markets_subtab_$idx")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }

        if (selectedSubTab == 1) {
            item {
                BitcoinMempoolCard(
                    snapshot = uiState.bitcoinMempool,
                    isLoading = uiState.isMempoolLoading,
                    onRefresh = onRefreshMempool
                )
            }
            item {
                TreasuryRatesCard(
                    governanceState = governanceState,
                    onRefresh = onRefreshTreasury
                )
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Live JSON-RPC Block, Pending Mempool & Gas Telemetry", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.chainSpecs.filter { it.family.contains("EVM", ignoreCase = true) || it.family.contains("Rollup", ignoreCase = true) || it.family.contains("ISD", ignoreCase = true) }
                            .forEach { spec ->
                                AssistChip(
                                    onClick = { onQueryChainTelemetry(spec) },
                                    label = { Text("${spec.name} (${spec.chainId})") }
                                )
                            }
                    }
                    if (uiState.isTelemetryLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("Querying eth_blockNumber, eth_gasPrice & pending block…", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else if (uiState.rpcTelemetry != null) {
                        val t = uiState.rpcTelemetry
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${t.chainName} (Chain ${t.chainId})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                if (t.error != null) {
                                    Text("Error: ${t.error}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                } else {
                                    Text(
                                        "Block: #${t.blockNumber} · Pending Txs: ${t.pendingTxCount ?: "N/A"} · Gas: ${t.gasPriceGwei ?: "N/A"} Gwei · ${t.latencyMs}ms",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedSubTab == 0) {
            item {
                OutlinedTextField(
                    value = uiState.marketsSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.markets_search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Filter markets") },
                    trailingIcon = {
                        if (uiState.marketsSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear filter")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("markets_search_input")
                )
            }

            if (uiState.marketsError != null && uiState.marketTickers.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(uiState.marketsError, color = MaterialTheme.colorScheme.error)
                            Button(onClick = onRefreshMarkets, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Live Feed")
                            }
                        }
                    }
                }
            } else {
                items(uiState.filteredMarkets, key = { it.id }) { ticker ->
                    MarketTickerCard(ticker = ticker)
                }
            }
        }
    }
}

@Composable
private fun MarketTickerCard(ticker: MarketAssetTicker) {
    val currencyFmt = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = if (ticker.priceUsd < 1.0) 4 else 2
    }
    val compactFmt = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    val isPositive = ticker.change24hPct >= 0.0

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("#${ticker.rank} ${ticker.name} (${ticker.symbol})", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "MCap ${compactFmt.format(ticker.marketCapUsd)} · 24h Vol ${compactFmt.format(ticker.volume24hUsd)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(currencyFmt.format(ticker.priceUsd), style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (isPositive) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                    }
                ) {
                    Text(
                        text = String.format(Locale.US, "%+.2f%%", ticker.change24hPct),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPositive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TreasuryRatesCard(
    governanceState: GovernanceUiState,
    onRefresh: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live U.S. Treasury Interest Rates", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "api.fiscaldata.treasury.gov · Federal Securities",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh, modifier = Modifier.minimumInteractiveComponentSize()) {
                    if (governanceState.isTreasuryLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh U.S. Treasury rates")
                    }
                }
            }

            if (governanceState.treasuryError != null && governanceState.treasuryRates.isEmpty()) {
                Text(governanceState.treasuryError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            } else {
                governanceState.treasuryRates.take(6).forEach { rate ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rate.securityDesc, style = MaterialTheme.typography.labelMedium)
                                Text(rate.recordDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${rate.avgInterestRatePct}%", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }
    }
}
