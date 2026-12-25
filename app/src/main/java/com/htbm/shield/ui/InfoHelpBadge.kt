package com.htbm.shield.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.htbm.shield.data.HelpTopic
import com.htbm.shield.data.LocalAppStrings

/**
 * Clickable `(!)` explanation pill shown beside feature headings.
 * Opens a dialog explaining what the feature does in the active app language (TR/EN/AR).
 */
@Composable
fun InfoHelpBadge(
    topic: HelpTopic,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showDialog by remember { mutableStateOf(false) }

    Surface(
        onClick = { showDialog = true },
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = "(!)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFB45309),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }

    if (showDialog) {
        val localized = topic.resolve(strings.langCode)
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    text = "(!) ${localized.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = localized.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF334155)
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showDialog = false }) {
                    Text(strings.btnClose)
                }
            }
        )
    }
}
