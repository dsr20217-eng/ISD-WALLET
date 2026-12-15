package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.RdapDomainRecord
import com.example.ui.GovernanceUiState

@Composable
fun LiveDnsRdapCard(
    governanceState: GovernanceUiState,
    onDomainChange: (String) -> Unit,
    onLookup: (String?) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val presets = listOf("genisis-hub.com", "algoflows.app", "base44.app", "uniswap.org", "cloudflare.com", "github.com")

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Dns, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Live ICANN RDAP & DNS-over-HTTPS", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = "Live queries against rdap.org & dns.google across GoDaddy, Namecheap, Cloudflare & Web1/2/3 domains.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { domain ->
                    AssistChip(
                        onClick = { onLookup(domain) },
                        label = { Text(domain) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = governanceState.dnsLookupDomain,
                    onValueChange = onDomainChange,
                    label = { Text("Domain (auto-saved)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("dns_domain_input")
                )
                Button(
                    onClick = { onLookup(null) },
                    enabled = !governanceState.isRdapLoading,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("dns_lookup_button")
                ) {
                    if (governanceState.isRdapLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text("Resolve")
                }
            }

            governanceState.rdapRecord?.let { rec ->
                RdapResultBox(
                    record = rec,
                    onOpenRdapJson = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rec.rdapUrl)))
                        }.onFailure { onShowMessage("No browser available") }
                    }
                )
            }
        }
    }
}

@Composable
private fun RdapResultBox(
    record: RdapDomainRecord,
    onOpenRdapJson: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(record.domain, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                if (record.rdapUrl.isNotBlank()) {
                    AssistChip(
                        onClick = onOpenRdapJson,
                        label = { Text("RDAP JSON") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
            }
            if (record.error != null) {
                Text(record.error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            if (record.registrarName.isNotBlank()) {
                Text("Registrar: ${record.registrarName}", style = MaterialTheme.typography.labelMedium)
            }
            if (record.dnsARecords.isNotEmpty()) {
                Text("DNS A: ${record.dnsARecords.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
            if (record.nameservers.isNotEmpty()) {
                Text(
                    "Nameservers: ${record.nameservers.take(4).joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (record.statuses.isNotEmpty()) {
                Text(
                    "ICANN Status: ${record.statuses.take(3).joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
