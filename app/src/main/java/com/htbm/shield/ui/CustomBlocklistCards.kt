package com.htbm.shield.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.htbm.shield.accessibility.BlockedAppRule
import com.htbm.shield.data.HelpTopic
import com.htbm.shield.data.LocalAppStrings

@Composable
fun BlockedAppsCard(
    apps: List<BlockedAppRule>,
    lockActive: Boolean,
    onOpenPicker: () -> Unit,
    onAddAppName: (String) -> Unit,
    onRemoveApp: (String) -> Unit
) {
    var appNameInput by remember { mutableStateOf("") }
    val strings = LocalAppStrings.current

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.bannedAppsTitleFmt.format(apps.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    InfoHelpBadge(topic = HelpTopic.BANNED_LISTS)
                }
                OutlinedButton(onClick = onOpenPicker, shape = RoundedCornerShape(10.dp)) {
                    Text(strings.btnPickInstalled)
                }
            }
            Text(
                text = strings.bannedAppsDesc,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = appNameInput,
                    onValueChange = { appNameInput = it },
                    label = { Text(strings.bannedAppsHint) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddAppName(appNameInput)
                        appNameInput = ""
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.btnAdd)
                }
            }

            if (apps.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    apps.forEach { rule ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                if (!lockActive) {
                                    onRemoveApp(rule.id)
                                }
                            },
                            label = {
                                Text(if (lockActive) rule.label else "${rule.label}  ×")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BlockedDomainsCard(
    domains: List<String>,
    lockActive: Boolean,
    onAddDomain: (String) -> Unit,
    onRemoveDomain: (String) -> Unit
) {
    var domainInput by remember { mutableStateOf("") }
    val strings = LocalAppStrings.current

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.bannedDomainsTitleFmt.format(domains.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                InfoHelpBadge(topic = HelpTopic.BANNED_LISTS)
            }
            Text(
                text = strings.bannedDomainsDesc,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = domainInput,
                    onValueChange = { domainInput = it },
                    label = { Text(strings.bannedDomainsHint) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddDomain(domainInput)
                        domainInput = ""
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.btnAdd)
                }
            }

            if (domains.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    domains.forEach { domain ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                if (!lockActive) {
                                    onRemoveDomain(domain)
                                }
                            },
                            label = {
                                Text(if (lockActive) domain else "$domain  ×")
                            }
                        )
                    }
                }
            }
        }
    }
}
