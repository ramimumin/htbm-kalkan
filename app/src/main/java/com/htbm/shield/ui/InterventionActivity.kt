package com.htbm.shield.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.htbm.shield.data.LocalAppStrings
import com.htbm.shield.data.LockPolicyEngine
import com.htbm.shield.data.PenaltyPolicyEngine
import com.htbm.shield.data.ReminderCategory
import com.htbm.shield.data.ShieldPreferences
import com.htbm.shield.data.SpiritualReminders
import kotlinx.coroutines.delay

/**
 * Full-screen calm spiritual reminder & mandatory 5x motivation writing challenge shown
 * whenever +18 content, short-form feeds, or browser penalties are triggered.
 */
class InterventionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderFromIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        renderFromIntent(intent)
    }

    private fun renderFromIntent(intent: Intent) {
        val prefs = ShieldPreferences(this)
        val rawCategory = intent.getStringExtra(EXTRA_CATEGORY) ?: ReminderCategory.ADULT_AND_GAZE.name
        val category = runCatching { ReminderCategory.valueOf(rawCategory) }
            .getOrDefault(ReminderCategory.ADULT_AND_GAZE)
        val reasonLabel = intent.getStringExtra(EXTRA_REASON) ?: ""
        val initialIndex = prefs.nextReminderIndex(category)
        val strings = prefs.resolvedStrings()
        val isRtl = prefs.appLanguage.isRtl()

        setContent {
            CompositionLocalProvider(
                LocalAppStrings provides strings,
                LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                MaterialTheme(
                    colorScheme = lightColorScheme(
                        primary = Color(0xFF0284C7),
                        onPrimary = Color.White,
                        background = Color(0xFFF6F8FB),
                        surface = Color.White,
                        onBackground = Color(0xFF0F172A),
                        onSurface = Color(0xFF0F172A)
                    )
                ) {
                    InterventionScreen(
                        prefs = prefs,
                        category = category,
                        reasonLabel = reasonLabel,
                        initialReminderIndex = initialIndex,
                        onClose = { finish() }
                    )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_CATEGORY = "extra_category"
        private const val EXTRA_REASON = "extra_reason"

        fun createIntent(
            context: Context,
            category: ReminderCategory,
            reasonLabel: String
        ): Intent {
            return Intent(context, InterventionActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                putExtra(EXTRA_CATEGORY, category.name)
                putExtra(EXTRA_REASON, reasonLabel)
            }
        }
    }
}

private object NoOpTextToolbar : TextToolbar {
    override val status: TextToolbarStatus = TextToolbarStatus.Hidden
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) = Unit

    override fun hide() = Unit
}

@Composable
private fun InterventionScreen(
    prefs: ShieldPreferences,
    category: ReminderCategory,
    reasonLabel: String,
    initialReminderIndex: Int,
    onClose: () -> Unit
) {
    val strings = LocalAppStrings.current
    var reminderIndex by remember(initialReminderIndex) { mutableIntStateOf(initialReminderIndex) }
    val reminder = SpiritualReminders.getReminder(category, reminderIndex)
    val localized = reminder.localize(strings.langCode)
    val nurLocalized = SpiritualReminders.NUR_GAZE_VERSE.localize(strings.langCode)
    val totalInCategory = if (category == ReminderCategory.ADULT_AND_GAZE) {
        SpiritualReminders.ADULT_REMINDERS.size
    } else {
        SpiritualReminders.TIME_REMINDERS.size
    }
    var penaltyState by remember { mutableStateOf(prefs.currentPenaltyState()) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var typedText by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }

    val savedMotivation = remember { prefs.motivationStatement }
    val browserLocked = PenaltyPolicyEngine.isBrowserLocked(penaltyState, nowMillis)
    val remainingLockMs = PenaltyPolicyEngine.remainingBrowserLockMillis(penaltyState, nowMillis)

    LaunchedEffect(penaltyState.browserLockUntilMillis) {
        while (penaltyState.browserLockUntilMillis > nowMillis) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val headerBadgeBg = if (category == ReminderCategory.ADULT_AND_GAZE) {
        Color(0xFFE0F2FE)
    } else {
        Color(0xFFECFDF5)
    }
    val headerBadgeFg = if (category == ReminderCategory.ADULT_AND_GAZE) {
        Color(0xFF0369A1)
    } else {
        Color(0xFF047857)
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = headerBadgeBg,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (category == ReminderCategory.ADULT_AND_GAZE) {
                        strings.interventionAdultBadge
                    } else {
                        strings.interventionTimeBadge
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = headerBadgeFg,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            if (reasonLabel.isNotBlank()) {
                Text(
                    text = strings.stoppedLabelFmt.format(reasonLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }

            // Primary Quranic / Hadith card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = localized.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = localized.arabicText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 20.sp,
                            lineHeight = 32.sp
                        ),
                        textAlign = TextAlign.Right,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = localized.meaning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF334155)
                    )
                    Text(
                        text = strings.sourceLabelFmt.format(localized.source),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0284C7)
                    )
                    OutlinedButton(
                        onClick = { reminderIndex += 1 },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        val pos = ((reminderIndex % totalInCategory) + totalInCategory) % totalInCategory + 1
                        Text(strings.nextReminderBtnFmt.format(pos, totalInCategory))
                    }
                }
            }

            // For +18 blocks, also always show the user's requested Nur 30-31 anchor if another card rotated in
            if (category == ReminderCategory.ADULT_AND_GAZE &&
                reminder.source != SpiritualReminders.NUR_GAZE_VERSE.source
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = nurLocalized.arabicText,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                            textAlign = TextAlign.Right,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = nurLocalized.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF0284C7)
                        )
                    }
                }
            }

            // Repentance hope & Hereafter motivation card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.hopeAndHereafterTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46)
                    )
                    Text(
                        text = localized.hopeMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF064E3B)
                    )
                }
            }

            // Escalating browser penalty / mandatory 5x typing challenge
            if (penaltyState.mandatoryMotivationRequired) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
                    border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.mandatoryTaskTitleFmt.format(
                                penaltyState.motivationCompletions,
                                PenaltyPolicyEngine.REQUIRED_MOTIVATION_REPETITIONS
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9F1239)
                        )
                        Text(
                            text = strings.mandatoryTaskDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF881337)
                        )

                        LinearProgressIndicator(
                            progress = {
                                penaltyState.motivationCompletions.toFloat() /
                                    PenaltyPolicyEngine.REQUIRED_MOTIVATION_REPETITIONS.toFloat()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFDA4AF)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = savedMotivation,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        // Disable text selection toolbar & reject bulk paste additions
                        CompositionLocalProvider(LocalTextToolbar provides NoOpTextToolbar) {
                            OutlinedTextField(
                                value = typedText,
                                onValueChange = { next ->
                                    if (next.length - typedText.length > 2) {
                                        feedback = strings.pasteDisabledMsg
                                    } else {
                                        typedText = next
                                    }
                                },
                                label = { Text(strings.writeMotivationHint) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (feedback != null) {
                            Text(
                                text = feedback.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBE123C)
                            )
                        }

                        Button(
                            onClick = {
                                val (nextState, accepted) = prefs.submitMotivationRepetition(typedText)
                                penaltyState = nextState
                                if (accepted) {
                                    typedText = ""
                                    feedback = if (!nextState.mandatoryMotivationRequired) {
                                        when (strings.langCode) {
                                            "ar" -> "تمت المهمة! ثبّتك الله، فُتح قفل المتصفح."
                                            "en" -> "Task completed! May Allah grant you steadfastness. Browser lock lifted."
                                            else -> "Görev tamamlandı! Rabbim sebat versin. Tarayıcı kilidi açıldı."
                                        }
                                    } else {
                                        when (strings.langCode) {
                                            "ar" -> "تم القبول (${nextState.motivationCompletions}/${PenaltyPolicyEngine.REQUIRED_MOTIVATION_REPETITIONS}). واصل."
                                            "en" -> "Accepted (${nextState.motivationCompletions}/${PenaltyPolicyEngine.REQUIRED_MOTIVATION_REPETITIONS}). Keep going."
                                            else -> "Kabul edildi (${nextState.motivationCompletions}/${PenaltyPolicyEngine.REQUIRED_MOTIVATION_REPETITIONS}). Devam et."
                                        }
                                    }
                                } else {
                                    feedback = when (strings.langCode) {
                                        "ar" -> "النص غير مطابق تماماً. اكتب الجملة أعلاه حرفاً بحرف."
                                        "en" -> "Text does not match exactly. Type the sentence above letter by letter."
                                        else -> "Metin birebir eşleşmiyor. Yukarıdaki cümleyi harfi harfine yaz."
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE11D48),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.confirmRepetitionBtnFmt.format(penaltyState.motivationCompletions + 1))
                        }
                    }
                }
            } else if (browserLocked) {
                Surface(
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.browserLocked1hTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = strings.browserLocked1hDescFmt.format(strings.formatDuration(remainingLockMs)),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78350F)
                        )
                    }
                }
            } else if (category == ReminderCategory.ADULT_AND_GAZE && penaltyState.recentAttemptTimestamps.isNotEmpty()) {
                Text(
                    text = strings.recentAttemptsNoteFmt.format(
                        penaltyState.recentAttemptTimestamps.size,
                        PenaltyPolicyEngine.ATTEMPTS_FOR_ONE_HOUR_LOCK
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD97706)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.btnRepentedBack)
                }
            }
        }
    }
}
