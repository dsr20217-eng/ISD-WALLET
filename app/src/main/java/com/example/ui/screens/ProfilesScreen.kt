package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.domain.FraudProtectionConfig
import com.example.domain.IdentityKycProfile
import com.example.domain.UsdService
import com.example.domain.WalletConfigProfile
import com.example.ui.GovernanceUiState

@Composable
fun ProfilesScreen(
    profiles: List<WalletConfigProfile>,
    activeProfileId: String,
    services: List<UsdService>,
    governanceState: GovernanceUiState,
    onUpdateKyc: ((IdentityKycProfile) -> IdentityKycProfile) -> Unit,
    onSubmitKyc: () -> Unit,
    onUpdateFraud: ((FraudProtectionConfig) -> FraudProtectionConfig) -> Unit,
    onSaveFraud: () -> Unit,
    onGenerateTotpSecret: () -> Unit,
    onUpdateTotpInput: (String) -> Unit,
    onVerifyTotp: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onSelectLoginMethod: (String) -> Unit,
    onBiometricVerified: () -> Unit,
    onSetActiveProfile: (WalletConfigProfile) -> Unit,
    onCloneProfile: (WalletConfigProfile) -> Unit,
    onDeleteClone: (String) -> Unit,
    onLinkAllToProfile: (WalletConfigProfile) -> Unit,
    onViewConnectors: () -> Unit,
    onVerifyHubConnectors: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            listOf("Security, KYC & 2FA", "Config Profiles").forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                    modifier = Modifier.testTag("profiles_security_tab_$idx")
                ) {
                    Text(label, maxLines = 1)
                }
            }
        }

        if (selectedSection == 0) {
            SecurityScreen(
                governanceState = governanceState,
                onUpdateKyc = onUpdateKyc,
                onSubmitKyc = onSubmitKyc,
                onUpdateFraud = onUpdateFraud,
                onSaveFraud = onSaveFraud,
                onGenerateTotpSecret = onGenerateTotpSecret,
                onUpdateTotpInput = onUpdateTotpInput,
                onVerifyTotp = onVerifyTotp,
                onToggleBiometric = onToggleBiometric,
                onSelectLoginMethod = onSelectLoginMethod,
                onBiometricVerified = onBiometricVerified,
                onVerifyHubConnectors = onVerifyHubConnectors,
                onShowMessage = onShowMessage,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountTree,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.profiles_title),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Text(
                            text = stringResource(R.string.profiles_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.profiles_sandbox_notice),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            items(profiles, key = { it.id }) { profile ->
                val linkedServices = services.filter { it.linkedProfileId == profile.id }
                ConfigProfileCard(
                    profile = profile,
                    isActive = profile.id == activeProfileId,
                    linkedServices = linkedServices,
                    onSetActive = { onSetActiveProfile(profile) },
                    onClone = { onCloneProfile(profile) },
                    onDeleteClone = { onDeleteClone(profile.id) },
                    onLinkAll = { onLinkAllToProfile(profile) },
                    onViewConnectors = onViewConnectors
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfigProfileCard(
    profile: WalletConfigProfile,
    isActive: Boolean,
    linkedServices: List<UsdService>,
    onSetActive: () -> Unit,
    onClone: () -> Unit,
    onDeleteClone: () -> Unit,
    onLinkAll: () -> Unit,
    onViewConnectors: () -> Unit
) {
    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else if (profile.isClone) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = profile.id,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isActive) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = stringResource(R.string.profiles_active_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (profile.isClone) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Text(
                            text = if (profile.isClone) "CLONE" else "PRIMARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (profile.isClone) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileKeyValueRow(
                        label = stringResource(R.string.profiles_chain_id),
                        value = "${profile.chainId} (${profile.network})"
                    )
                    ProfileKeyValueRow(
                        label = "Address Ref",
                        value = profile.addressLabel
                    )
                    ProfileKeyValueRow(
                        label = stringResource(R.string.profiles_rpc_endpoint),
                        value = profile.rpcEndpoints.joinToString(", ")
                    )
                    ProfileKeyValueRow(
                        label = "Linked Connectors",
                        value = "${linkedServices.size} bound"
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CapabilityPill(
                    icon = Icons.Filled.Lock,
                    label = "${stringResource(R.string.profiles_multisig)}: ${if (profile.multiSigEnabled) "ON" else "OFF"}"
                )
                CapabilityPill(
                    icon = Icons.Filled.Backup,
                    label = "${stringResource(R.string.profiles_backup)}: ${if (profile.backupEnabled) "ON" else "OFF"}"
                )
                CapabilityPill(
                    icon = Icons.Filled.ContentCopy,
                    label = "${stringResource(R.string.profiles_clone_feature)}: ${if (profile.cloneFeatureEnabled) "ON" else "OFF"}"
                )
                linkedServices.forEach { svc ->
                    CapabilityPill(
                        icon = Icons.Filled.Hub,
                        label = svc.name
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isActive) {
                    OutlinedButton(
                        onClick = onSetActive,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("set_active_profile_button_${profile.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.profiles_set_active), maxLines = 1)
                    }
                } else {
                    FilledTonalButton(
                        onClick = onLinkAll,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("profile_link_all_button_${profile.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.profiles_link_all), maxLines = 1)
                    }
                }

                if (profile.cloneFeatureEnabled) {
                    Button(
                        onClick = onClone,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("clone_profile_button_${profile.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.profiles_clone_action), maxLines = 1)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewConnectors,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("profile_view_connectors_button_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Hub,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.profiles_view_connectors))
                }

                if (profile.isClone) {
                    FilledTonalButton(
                        onClick = onDeleteClone,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_clone_button_${profile.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.profiles_delete_clone),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.profiles_delete_clone))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun CapabilityPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
