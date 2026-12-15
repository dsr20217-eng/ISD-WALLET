package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ChainSpec
import com.example.domain.ProtocolCatalogSeed
import com.example.ui.ChainEditorState
import com.example.ui.ExtensionUiState
import com.example.ui.GovernanceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    uiState: ExtensionUiState,
    governanceState: GovernanceUiState,
    onSearchQueryChange: (String) -> Unit,
    onDnsDomainChange: (String) -> Unit,
    onLookupDomain: (String?) -> Unit,
    onOpenChainEditor: (ChainSpec?) -> Unit,
    onDismissChainEditor: () -> Unit,
    onUpdateChainEditor: ((ChainEditorState) -> ChainEditorState) -> Unit,
    onSaveChainSpec: () -> Unit,
    onDeleteChainSpec: (ChainSpec) -> Unit,
    onAddChainConnector: (ChainSpec) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val query = uiState.catalogSearchQuery.trim().lowercase()

    val filteredStandards = ProtocolCatalogSeed.tokenStandards.filter {
        query.isEmpty() || it.code.lowercase().contains(query) ||
            it.ecosystem.lowercase().contains(query) || it.category.lowercase().contains(query)
    }
    val filteredBipSlips = ProtocolCatalogSeed.bipSlipSpecs.filter {
        query.isEmpty() || it.code.lowercase().contains(query) ||
            it.title.lowercase().contains(query) || it.layer.lowercase().contains(query)
    }
    val filteredFaucets = ProtocolCatalogSeed.faucetsAndCarepackages.filter {
        query.isEmpty() || it.name.lowercase().contains(query) ||
            it.network.lowercase().contains(query) || it.category.lowercase().contains(query)
    }
    val filteredAzDirectory = ProtocolCatalogSeed.azMasterDirectory.filter {
        query.isEmpty() || it.name.lowercase().contains(query) ||
            it.category.lowercase().contains(query) || it.identifier.lowercase().contains(query) ||
            it.notes.lowercase().contains(query)
    }
    val filteredPapers = ProtocolCatalogSeed.whitepapers.filter {
        query.isEmpty() || it.title.lowercase().contains(query) ||
            it.topic.lowercase().contains(query) || it.authorOrOrg.lowercase().contains(query)
    }
    val filteredPortals = ProtocolCatalogSeed.externalPortals.filter {
        query.isEmpty() || it.name.lowercase().contains(query) ||
            it.category.lowercase().contains(query)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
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
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.catalog_title),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${uiState.chainSpecs.size} CHAINS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.catalog_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.catalogSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.catalog_search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search catalog") },
                    trailingIcon = {
                        if (uiState.catalogSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input")
                )
            }

            item {
                val tabs = listOf(
                    stringResource(R.string.catalog_tab_chains),
                    stringResource(R.string.catalog_tab_specs),
                    stringResource(R.string.catalog_tab_portals)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                            modifier = Modifier.testTag("catalog_subtab_$index")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        Button(
                            onClick = { onOpenChainEditor(null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("add_chain_spec_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.catalog_add_chain))
                        }
                    }

                    items(uiState.filteredChainSpecs, key = { it.id }) { spec ->
                        ChainSpecCard(
                            spec = spec,
                            onEdit = { onOpenChainEditor(spec) },
                            onDelete = { onDeleteChainSpec(spec) },
                            onAddConnector = { onAddChainConnector(spec) },
                            onOpenExplorer = { openUrlSafe(context, spec.explorerUrl, onShowMessage) }
                        )
                    }
                }

                1 -> {
                    item {
                        Text(
                            text = "Token & NFT Standards",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(filteredStandards, key = { it.code }) { spec ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Token, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text(spec.code, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(
                                            text = spec.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text("Ecosystem: ${spec.ecosystem}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(spec.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FilledTonalButton(
                                    onClick = { openUrlSafe(context, spec.specUrl, onShowMessage) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Read Standard Spec")
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "BIP-44 / BIP-66 / SLIP-44 Specifications",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(filteredBipSlips, key = { it.code }) { spec ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${spec.code} · ${spec.title}", style = MaterialTheme.typography.titleSmall)
                                Text("${spec.layer} · ${spec.derivationOrRule}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { openUrlSafe(context, spec.url, onShowMessage) }) {
                                    Text("Open BIP / SLIP Spec")
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Faucets & Ecosystem Carepackages",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(filteredFaucets, key = { it.name }) { faucet ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${faucet.name} (${faucet.network})", style = MaterialTheme.typography.titleSmall)
                                Text(faucet.claimNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FilledTonalButton(onClick = { openUrlSafe(context, faucet.url, onShowMessage) }) {
                                    Text("Open ${faucet.category}")
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Protocol Whitepapers",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(filteredPapers, key = { it.title }) { paper ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(paper.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${paper.authorOrOrg} · ${paper.year} · ${paper.topic}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(paper.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FilledTonalButton(
                                    onClick = { openUrlSafe(context, paper.url, onShowMessage) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Open Whitepaper")
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        LiveDnsRdapCard(
                            governanceState = governanceState,
                            onDomainChange = onDnsDomainChange,
                            onLookup = onLookupDomain,
                            onShowMessage = onShowMessage
                        )
                    }

                    item {
                        Text(
                            text = "A–Z Master Banking, Stocks, Web1/2/3 & DNS Directory (${filteredAzDirectory.size})",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(filteredAzDirectory, key = { "az-${it.name}" }) { entry ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(entry.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${entry.category} · ${entry.identifier}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                FilledTonalButton(
                                    onClick = { openUrlSafe(context, entry.url, onShowMessage) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Open")
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = stringResource(R.string.catalog_portals_notice),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    items(filteredPortals, key = { it.name }) { portal ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text(portal.name, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                        Text(
                                            text = portal.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(portal.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(portal.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Button(
                                    onClick = { openUrlSafe(context, portal.url, onShowMessage) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.catalog_open_portal))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.chainEditor.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onDismissChainEditor,
                sheetState = sheetState
            ) {
                ChainEditorSheetContent(
                    editor = uiState.chainEditor,
                    onUpdate = onUpdateChainEditor,
                    onCancel = onDismissChainEditor,
                    onSave = onSaveChainSpec
                )
            }
        }
    }
}

@Composable
private fun ChainSpecCard(
    spec: ChainSpec,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddConnector: () -> Unit,
    onOpenExplorer: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chain_card_${spec.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${spec.name} (${spec.symbol})", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${spec.family} · Chain ID: ${spec.chainId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_chain_${spec.id}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit chain spec")
                    }
                    if (spec.isCustom) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_chain_${spec.id}")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete chain spec")
                        }
                    }
                }
            }

            if (spec.notes.isNotBlank()) {
                Text(spec.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = spec.rpcUrl,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (spec.explorerUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = onOpenExplorer,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Explorer", maxLines = 1)
                    }
                }
                FilledTonalButton(
                    onClick = onAddConnector,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("add_chain_connector_${spec.id}")
                ) {
                    Icon(Icons.Filled.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.catalog_add_connector), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ChainEditorSheetContent(
    editor: ChainEditorState,
    onUpdate: ((ChainEditorState) -> ChainEditorState) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (editor.editingId == 0L) "Add Chain Spec" else "Edit Chain Spec",
            style = MaterialTheme.typography.titleLarge
        )
        if (editor.errorText != null) {
            Text(editor.errorText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(
            value = editor.name,
            onValueChange = { v -> onUpdate { it.copy(name = v) } },
            label = { Text("Network Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = editor.symbol,
                onValueChange = { v -> onUpdate { it.copy(symbol = v) } },
                label = { Text("Symbol") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = editor.chainId,
                onValueChange = { v -> onUpdate { it.copy(chainId = v) } },
                label = { Text("Chain ID") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = editor.family,
            onValueChange = { v -> onUpdate { it.copy(family = v) } },
            label = { Text("Architecture / Family (e.g. EVM L2, UTXO)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = editor.rpcUrl,
            onValueChange = { v -> onUpdate { it.copy(rpcUrl = v) } },
            label = { Text("RPC Endpoint URI") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = editor.explorerUrl,
            onValueChange = { v -> onUpdate { it.copy(explorerUrl = v) } },
            label = { Text("Explorer URL (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = editor.notes,
            onValueChange = { v -> onUpdate { it.copy(notes = v) } },
            label = { Text("Notes") },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text(stringResource(R.string.action_cancel))
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onSave, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Save Spec")
            }
        }
    }
}

private fun openUrlSafe(context: Context, url: String, onMessage: (String) -> Unit) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        onMessage("No browser found for $url")
    } catch (_: Exception) {
        onMessage("Unable to open $url")
    }
}
