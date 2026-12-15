package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PhonelinkSetup
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.EndpointProbeState
import com.example.domain.GenisisHubEndpoints
import com.example.domain.PipelineEntry
import com.example.domain.UsdService
import com.example.ui.AddServiceFormState
import com.example.ui.ExtensionUiState
import com.example.ui.PipelineFormState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    uiState: ExtensionUiState,
    isAdvancedMode: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onProtocolSelected: (String?) -> Unit,
    onLinkAllConnectors: () -> Unit,
    onToggleServiceLink: (UsdService) -> Unit,
    onNavigateToProfiles: () -> Unit,
    onBuildLinkedUri: (String) -> Uri,
    onOpenAddForm: () -> Unit,
    onDismissAddForm: () -> Unit,
    onFormNameChange: (String) -> Unit,
    onFormDescriptionChange: (String) -> Unit,
    onFormEndpointChange: (String) -> Unit,
    onFormProtocolsChange: (String) -> Unit,
    onSubmitAddForm: () -> Unit,
    onProbeEndpoint: (UsdService) -> Unit,
    onDeleteService: (Long) -> Unit,
    onOpenPipelineForm: () -> Unit,
    onDismissPipelineForm: () -> Unit,
    onUpdatePipelineForm: ((PipelineFormState) -> PipelineFormState) -> Unit,
    onSavePipeline: () -> Unit,
    onRunPipeline: (PipelineEntry) -> Unit,
    onDeletePipeline: (PipelineEntry) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    val activeProfile = uiState.activeProfile
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isAdvancedMode) {
                item {
                    val tabs = listOf(
                        stringResource(R.string.services_tab_connectors),
                        stringResource(R.string.services_tab_pipelines)
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        tabs.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedSubTab == idx,
                                onClick = { selectedSubTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                                modifier = Modifier.testTag("services_subtab_$idx")
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (selectedSubTab == 0 || !isAdvancedMode) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val step = 28.dp.toPx()
                            var x = step
                            while (x < size.width) {
                                drawLine(
                                    color = gridLineColor,
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1f
                                )
                                x += step
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Hub,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.hub_bridge_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${uiState.linkedServicesCount}/${uiState.services.size} LINKED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.hub_bridge_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isAdvancedMode && activeProfile != null) {
                            Surface(
                                onClick = onNavigateToProfiles,
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("active_profile_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Active Target: ${activeProfile.name}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Chain ${activeProfile.chainId} · ${activeProfile.id}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Switch",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    launchConnectorUri(
                                        context = context,
                                        primaryUri = onBuildLinkedUri(GenisisHubEndpoints.WEB_URL),
                                        fallbackUri = null,
                                        onMessage = onShowMessage
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_genisis_web_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.hub_open_web), maxLines = 1)
                            }

                            FilledTonalButton(
                                onClick = {
                                    launchConnectorUri(
                                        context = context,
                                        primaryUri = onBuildLinkedUri(GenisisHubEndpoints.APP_DEEP_LINK),
                                        fallbackUri = onBuildLinkedUri(GenisisHubEndpoints.APP_WEB_FALLBACK),
                                        onMessage = onShowMessage
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_genisis_app_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhonelinkSetup,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.hub_open_app), maxLines = 1)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    launchConnectorUri(
                                        context = context,
                                        primaryUri = onBuildLinkedUri(GenisisHubEndpoints.MORPHIUS_USD_URL),
                                        fallbackUri = null,
                                        onMessage = onShowMessage
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_morphius_usd_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("morphiususd", maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = {
                                    launchConnectorUri(
                                        context = context,
                                        primaryUri = onBuildLinkedUri(GenisisHubEndpoints.TECHBID_URL),
                                        fallbackUri = null,
                                        onMessage = onShowMessage
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_techbid_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("techbid", maxLines = 1)
                            }
                        }

                        Button(
                            onClick = onLinkAllConnectors,
                            enabled = !uiState.isLinkingAll && uiState.services.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("link_all_connectors_button")
                        ) {
                            if (uiState.isLinkingAll) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (uiState.isLinkingAll) {
                                    stringResource(R.string.hub_linking_all)
                                } else {
                                    stringResource(R.string.hub_link_all)
                                }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.services_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search"
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("services_search_input")
                )
            }

            if (uiState.availableProtocols.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedProtocol == null,
                            onClick = { onProtocolSelected(null) },
                            label = { Text("All") },
                            modifier = Modifier.testTag("protocol_filter_chip_all")
                        )
                        uiState.availableProtocols.forEach { protocol ->
                            FilterChip(
                                selected = uiState.selectedProtocol == protocol,
                                onClick = { onProtocolSelected(protocol) },
                                label = { Text(protocol) },
                                modifier = Modifier.testTag("protocol_filter_chip_${protocol.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (uiState.filteredServices.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("services_empty_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = stringResource(R.string.services_empty_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.services_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenAddForm,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("empty_add_service_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.services_add_button))
                            }
                        }
                    }
                }
            } else {
                items(uiState.filteredServices, key = { it.id }) { service ->
                    val isLinked = activeProfile != null && service.linkedProfileId == activeProfile.id
                    UsdServiceCard(
                        service = service,
                        isLinkedToActive = isLinked,
                        probeState = uiState.probeStates[service.id] ?: EndpointProbeState.Idle,
                        onProbe = { onProbeEndpoint(service) },
                        onToggleLink = { onToggleServiceLink(service) },
                        onConnect = {
                            launchConnectorUri(
                                context = context,
                                primaryUri = onBuildLinkedUri(service.endpoint),
                                fallbackUri = service.fallbackUrl?.let(onBuildLinkedUri),
                                onMessage = onShowMessage
                            )
                        },
                        onDelete = { onDeleteService(service.id) }
                    )
                }
            }

            } else {
                item {
                    PipelineHeaderCard(
                        pipelineCount = uiState.pipelines.size,
                        onOpenPipelineForm = onOpenPipelineForm
                    )
                }
                items(uiState.pipelines, key = { "pipe-${it.id}" }) { pipeline ->
                    PipelineEntryCard(
                        pipeline = pipeline,
                        isRunning = pipeline.id in uiState.runningPipelineIds,
                        onRun = { onRunPipeline(pipeline) },
                        onDelete = { onDeletePipeline(pipeline) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }

        if (uiState.addForm.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onDismissAddForm,
                sheetState = sheetState
            ) {
                AddServiceSheetContent(
                    form = uiState.addForm,
                    onNameChange = onFormNameChange,
                    onDescriptionChange = onFormDescriptionChange,
                    onEndpointChange = onFormEndpointChange,
                    onProtocolsChange = onFormProtocolsChange,
                    onCancel = onDismissAddForm,
                    onSave = onSubmitAddForm
                )
            }
        }

        if (uiState.pipelineForm.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onDismissPipelineForm,
                sheetState = sheetState
            ) {
                AddPipelineSheetContent(
                    form = uiState.pipelineForm,
                    onUpdateForm = onUpdatePipelineForm,
                    onCancel = onDismissPipelineForm,
                    onSave = onSavePipeline
                )
            }
        }
    }
}

private fun launchConnectorUri(
    context: Context,
    primaryUri: Uri,
    fallbackUri: Uri?,
    onMessage: (String) -> Unit
) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, primaryUri))
    } catch (_: ActivityNotFoundException) {
        if (fallbackUri != null) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
                onMessage("Opened web fallback: ${fallbackUri.host}")
            } catch (_: Exception) {
                onMessage("No handler found for $fallbackUri")
            }
        } else {
            onMessage("No handler found for $primaryUri")
        }
    } catch (_: Exception) {
        onMessage("Unable to open $primaryUri")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UsdServiceCard(
    service: UsdService,
    isLinkedToActive: Boolean,
    probeState: EndpointProbeState,
    onProbe: () -> Unit,
    onToggleLink: () -> Unit,
    onConnect: () -> Unit,
    onDelete: () -> Unit
) {
    val formattedDate = remember(service.lastUpdatedMillis) {
        SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
            .format(Date(service.lastUpdatedMillis))
    }

    val connectorLabel = when (service.connectorKind) {
        UsdService.CONNECTOR_GENISIS_WEB -> "GENISIS WEB"
        UsdService.CONNECTOR_GENISIS_APP -> "GENISIS APP"
        else -> "USD SERVICE"
    }

    val borderColor = if (service.connectorKind != UsdService.CONNECTOR_USD_SERVICE) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
    } else if (isLinkedToActive) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (service.connectorKind != UsdService.CONNECTOR_USD_SERVICE) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Text(
                                text = connectorLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (service.connectorKind != UsdService.CONNECTOR_USD_SERVICE) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (isLinkedToActive) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "LINKED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${stringResource(R.string.service_updated_prefix)} $formattedDate",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_service_button_${service.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.service_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = service.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = service.endpoint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!service.fallbackUrl.isNullOrBlank()) {
                        Text(
                            text = "Web fallback: ${service.fallbackUrl}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                service.protocols.forEach { protocol ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = protocol,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = probeState !is EndpointProbeState.Idle,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ProbeStatusBanner(probeState = probeState)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onProbe,
                    enabled = probeState !is EndpointProbeState.Probing,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("probe_service_button_${service.id}")
                ) {
                    if (probeState is EndpointProbeState.Probing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.NetworkCheck,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.service_probe), maxLines = 1)
                }

                OutlinedButton(
                    onClick = onToggleLink,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_link_button_${service.id}")
                ) {
                    Icon(
                        imageVector = if (isLinkedToActive) Icons.Filled.LinkOff else Icons.Filled.Link,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isLinkedToActive) {
                            stringResource(R.string.service_linked)
                        } else {
                            stringResource(R.string.service_link)
                        },
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onConnect,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("connect_service_button_${service.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (service.connectorKind == UsdService.CONNECTOR_GENISIS_APP) {
                            stringResource(R.string.service_launch_app)
                        } else {
                            stringResource(R.string.service_connect)
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ProbeStatusBanner(probeState: EndpointProbeState) {
    val (bg, fg, icon, message) = when (probeState) {
        EndpointProbeState.Idle -> return
        EndpointProbeState.Probing -> Quad(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurface,
            Icons.Filled.NetworkCheck,
            "Probing connector reachability…"
        )
        is EndpointProbeState.Reachable -> Quad(
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f),
            MaterialTheme.colorScheme.tertiary,
            Icons.Filled.CheckCircle,
            "Reachable · HTTP ${probeState.statusCode} · ${probeState.latencyMs}ms"
        )
        is EndpointProbeState.LinkedReady -> Quad(
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f),
            MaterialTheme.colorScheme.tertiary,
            Icons.Filled.CheckCircle,
            probeState.detail
        )
        is EndpointProbeState.Unreachable -> Quad(
            MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
            MaterialTheme.colorScheme.error,
            Icons.Filled.ErrorOutline,
            "Unreachable · ${probeState.reason}"
        )
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelSmall,
                color = fg
            )
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@Composable
private fun AddServiceSheetContent(
    form: AddServiceFormState,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onEndpointChange: (String) -> Unit,
    onProtocolsChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.add_service_title),
            style = MaterialTheme.typography.titleLarge
        )

        if (form.summaryError != null) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_service_validation_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = form.summaryError,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        OutlinedTextField(
            value = form.name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.field_service_name)) },
            isError = form.nameError != null,
            supportingText = form.nameError?.let { msg -> { Text(msg) } },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_service_name")
        )

        OutlinedTextField(
            value = form.description,
            onValueChange = onDescriptionChange,
            label = { Text(stringResource(R.string.field_service_description)) },
            isError = form.descriptionError != null,
            supportingText = form.descriptionError?.let { msg -> { Text(msg) } },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_service_description")
        )

        OutlinedTextField(
            value = form.endpoint,
            onValueChange = onEndpointChange,
            label = { Text(stringResource(R.string.field_service_endpoint)) },
            isError = form.endpointError != null,
            supportingText = form.endpointError?.let { msg -> { Text(msg) } },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_service_endpoint")
        )

        OutlinedTextField(
            value = form.protocols,
            onValueChange = onProtocolsChange,
            label = { Text(stringResource(R.string.field_service_protocols)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_service_protocols")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("cancel_service_button")
            ) {
                Text(stringResource(R.string.action_cancel))
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onSave,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("save_service_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}
