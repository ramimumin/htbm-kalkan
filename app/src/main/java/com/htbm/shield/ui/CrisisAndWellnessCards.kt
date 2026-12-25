package com.htbm.shield.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.htbm.shield.data.BedtimeLockEvaluator
import com.htbm.shield.data.BedtimeSchedule
import com.htbm.shield.data.HelpTopic
import com.htbm.shield.data.LocalAppStrings
import com.htbm.shield.data.UrgeTrigger
import com.htbm.shield.data.WellnessTracker
import kotlinx.coroutines.delay
import java.util.Calendar

private val PANIC_DURATIONS = listOf(5, 10, 15)

private val BEDTIME_PRESETS = listOf(
    (22 * 60 + 30) to (6 * 60),
    (23 * 60) to (6 * 60),
    (0) to (7 * 60)
)

/**
 * Calm daylight hero card displaying the user's clean-day streak, milestone, and saved time.
 */
@Composable
fun WellnessStreakCard(
    streakStartMillis: Long,
    nowMillis: Long,
    reelsBlockedCount: Int,
    adultBlockedCount: Int,
    triggerCounts: Map<UrgeTrigger, Int>,
    onLogTrigger: (UrgeTrigger, Boolean) -> Unit
) {
    var showTriggerDialog by remember { mutableStateOf(false) }
    val strings = LocalAppStrings.current

    val cleanDays = WellnessTracker.cleanDays(streakStartMillis, nowMillis)
    val milestone = strings.milestoneTitle(cleanDays)
    val savedMinutes = WellnessTracker.estimatedSavedMinutes(reelsBlockedCount, adultBlockedCount)
    val savedText = strings.formatSavedTime(savedMinutes)
    val topTriggers = triggerCounts.entries.filter { it.value > 0 }.sortedByDescending { it.value }

    if (showTriggerDialog) {
        UrgeTriggerDialog(
            onDismiss = { showTriggerDialog = false },
            onSubmit = { trigger, resetStreak ->
                onLogTrigger(trigger, resetStreak)
                showTriggerDialog = false
            }
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
        shape = RoundedCornerShape(22.dp)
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.cleanJourneyLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF047857),
                            fontWeight = FontWeight.SemiBold
                        )
                        InfoHelpBadge(topic = HelpTopic.CLEAN_STREAK)
                    }
                    Text(
                        text = strings.daySuffixFmt.format(cleanDays),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF064E3B)
                    )
                    Text(
                        text = milestone,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF065F46)
                    )
                }

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFD1FAE5))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = savedText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0284C7)
                        )
                        Text(
                            text = strings.savedTimeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.trapsStoppedFmt.format(reelsBlockedCount + adultBlockedCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF047857)
                )
                OutlinedButton(
                    onClick = { showTriggerDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF6EE7B7))
                ) {
                    Text(strings.btnTakeNote, color = Color(0xFF065F46))
                }
            }

            if (topTriggers.isNotEmpty()) {
                val summary = topTriggers.joinToString(" • ") {
                    "${strings.triggerLabel(it.key)}: ${it.value}"
                }
                Text(
                    text = strings.awarenessNotesFmt.format(summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF065F46)
                )
            }
        }
    }
}

/**
 * Empathetic crisis support card that pauses distracting apps and offers a guided breathing flow.
 */
@Composable
fun CrisisPanicCard(
    panicEndsAtMillis: Long,
    nowMillis: Long,
    onStartPanic: (Int) -> Unit
) {
    var selectedMinutes by remember { mutableIntStateOf(10) }
    var showBreathingDialog by remember { mutableStateOf(false) }
    val strings = LocalAppStrings.current

    val panicActive = WellnessTracker.isPanicActive(panicEndsAtMillis, nowMillis)
    val remainingMs = WellnessTracker.remainingPanicMillis(panicEndsAtMillis, nowMillis)

    if (showBreathingDialog) {
        BreathingExerciseDialog(
            panicActive = panicActive,
            remainingMs = remainingMs,
            onDismiss = { showBreathingDialog = false }
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
        border = BorderStroke(1.dp, Color(0xFFFECDD3)),
        shape = RoundedCornerShape(22.dp)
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
                    text = if (panicActive) {
                        strings.panicActiveTitleFmt.format(strings.formatDuration(remainingMs))
                    } else {
                        strings.panicIdleTitle
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF9F1239),
                    modifier = Modifier.weight(1f)
                )
                InfoHelpBadge(topic = HelpTopic.CALM_BREAK)
            }
            Text(
                text = if (panicActive) {
                    strings.panicActiveDesc
                } else {
                    strings.panicIdleDesc
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF881337)
            )

            if (!panicActive) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PANIC_DURATIONS.forEach { mins ->
                        FilterChip(
                            selected = selectedMinutes == mins,
                            onClick = { selectedMinutes = mins },
                            label = { Text("$mins ${strings.minuteShort}") }
                        )
                    }
                }
                Button(
                    onClick = {
                        onStartPanic(selectedMinutes)
                        showBreathingDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE11D48),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.startPanicFmt.format(selectedMinutes))
                }
            } else {
                Button(
                    onClick = { showBreathingDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0EA5E9),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.openBreathingBtn)
                }
            }
        }
    }
}

/**
 * Configures the nightly strict bedtime lock window.
 */
@Composable
fun BedtimeLockCard(
    schedule: BedtimeSchedule,
    strictLockActive: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectWindow: (Int, Int) -> Unit
) {
    val currentMinute = remember {
        val cal = Calendar.getInstance()
        cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }
    val insideNow = BedtimeLockEvaluator.isInsideWindow(schedule, currentMinute)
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
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.bedtimeTitleFmt.format(schedule.formatWindow()),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        InfoHelpBadge(topic = HelpTopic.BEDTIME_LOCK)
                    }
                    Text(
                        text = if (insideNow) {
                            strings.bedtimeInsideNow
                        } else {
                            strings.bedtimeIdleDesc
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (insideNow) Color(0xFFD97706) else Color(0xFF64748B)
                    )
                }
                Switch(
                    checked = schedule.enabled,
                    enabled = !strictLockActive,
                    onCheckedChange = onToggleEnabled
                )
            }

            if (schedule.enabled) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BEDTIME_PRESETS.forEach { (startMin, endMin) ->
                        val label = "${BedtimeSchedule.formatClock(startMin)}–${BedtimeSchedule.formatClock(endMin)}"
                        val selected = schedule.startMinuteOfDay == startMin && schedule.endMinuteOfDay == endMin
                        FilterChip(
                            selected = selected,
                            enabled = !strictLockActive,
                            onClick = { onSelectWindow(startMin, endMin) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UrgeTriggerDialog(
    onDismiss: () -> Unit,
    onSubmit: (UrgeTrigger, Boolean) -> Unit
) {
    var selected by remember { mutableStateOf(UrgeTrigger.BOREDOM) }
    var resetStreak by remember { mutableStateOf(false) }
    val strings = LocalAppStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.triggerDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.triggerDialogDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569)
                )
                UrgeTrigger.entries.forEach { trigger ->
                    FilterChip(
                        selected = selected == trigger,
                        onClick = { selected = trigger },
                        label = { Text(strings.triggerLabel(trigger)) }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = resetStreak, onCheckedChange = { resetStreak = it })
                    Text(
                        text = strings.triggerResetCheck,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(selected, resetStreak) }) {
                Text(strings.btnSave)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.btnCancel)
            }
        }
    )
}

@Composable
private fun BreathingExerciseDialog(
    panicActive: Boolean,
    remainingMs: Long,
    onDismiss: () -> Unit
) {
    var phaseIndex by remember { mutableIntStateOf(0) }
    val strings = LocalAppStrings.current

    val phases = remember(strings.langCode) {
        listOf(
            Triple(strings.breathInhale, 4_000L, 1.0f),
            Triple(strings.breathHold, 4_000L, 1.0f),
            Triple(strings.breathExhale, 6_000L, 0.58f)
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(phases[phaseIndex].second)
            phaseIndex = (phaseIndex + 1) % phases.size
        }
    }

    val currentPhase = phases[phaseIndex]
    val scale by animateFloatAsState(
        targetValue = currentPhase.third,
        animationSpec = tween(durationMillis = currentPhase.second.toInt()),
        label = "breathScale"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.breathingTitle) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (panicActive) {
                    Text(
                        text = strings.remainingBreakFmt.format(strings.formatDuration(remainingMs)),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE11D48)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(128.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(Color(0xFF0EA5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentPhase.first,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.breathingAdvice,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(strings.btnFeelingBetter)
            }
        }
    )
}
