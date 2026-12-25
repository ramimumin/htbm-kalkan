package com.htbm.shield.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.htbm.shield.data.LocalAppStrings
import com.htbm.shield.data.ShieldPreferences

/**
 * Allows the user to ban a channel, Play Store game/app, or website directly from Android's
 * Share sheet ("Paylaş > HTBM ile Yasakla"), even when the launcher icon is hidden or strict lock is active.
 */
class ShareBanActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = ShieldPreferences(this)
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val sharedSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty()
        val parsed = parseSharedTarget(sharedText, sharedSubject)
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
                    var valueInput by remember { mutableStateOf(parsed.suggestedValue) }

                    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = strings.shareBanTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.shareBanDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF64748B)
                                    )
                                    OutlinedTextField(
                                        value = valueInput,
                                        onValueChange = { valueInput = it },
                                        label = { Text(strings.shareBanHint) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Button(
                                        onClick = {
                                            val ok = if (parsed.playStorePackage != null) {
                                                prefs.addBlockedApp(valueInput, parsed.playStorePackage)
                                            } else {
                                                prefs.addBlockedApp(valueInput, null)
                                            }
                                            val msg = when (strings.langCode) {
                                                "ar" -> "تم حظر التطبيق / اللعبة: $valueInput"
                                                "en" -> "App / game banned: $valueInput"
                                                else -> "Uygulama / Oyun yasaklandı: $valueInput"
                                            }
                                            showResultAndFinish(ok, msg, strings.langCode)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(strings.btnBanAsApp)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val ok = prefs.addBlockedChannel(valueInput)
                                            val msg = when (strings.langCode) {
                                                "ar" -> "تم حظر القناة: $valueInput"
                                                "en" -> "Channel banned: $valueInput"
                                                else -> "Kanal yasaklandı: $valueInput"
                                            }
                                            showResultAndFinish(ok, msg, strings.langCode)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(strings.btnBanAsChannel)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val ok = prefs.addBlockedDomain(valueInput)
                                            val msg = when (strings.langCode) {
                                                "ar" -> "تم حظر الموقع: $valueInput"
                                                "en" -> "Website banned: $valueInput"
                                                else -> "Site yasaklandı: $valueInput"
                                            }
                                            showResultAndFinish(ok, msg, strings.langCode)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(strings.btnBanAsDomain)
                                    }

                                    TextButton(
                                        onClick = { finish() },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(strings.btnCancel)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showResultAndFinish(ok: Boolean, successMessage: String, langCode: String) {
        val msg = if (ok) {
            successMessage
        } else {
            when (langCode) {
                "ar" -> "محظور بالفعل أو قيمة غير صالحة."
                "en" -> "Already banned or invalid value."
                else -> "Zaten yasaklı veya geçersiz değer."
            }
        }
        Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
        finish()
    }

    private data class ParsedShare(
        val suggestedValue: String,
        val playStorePackage: String?
    )

    private fun parseSharedTarget(text: String, subject: String): ParsedShare {
        val raw = text.trim()
        val urlMatch = Regex("https?://\\S+").find(raw)?.value
        if (urlMatch != null) {
            val uri = runCatching { Uri.parse(urlMatch) }.getOrNull()
            val pkgId = uri?.getQueryParameter("id")?.trim()?.takeIf { it.isNotEmpty() }
            if (uri?.host?.contains("play.google.com") == true && pkgId != null) {
                val cleanTitle = subject.trim().takeIf { it.length >= 3 } ?: pkgId
                return ParsedShare(suggestedValue = cleanTitle, playStorePackage = pkgId)
            }
            return ParsedShare(suggestedValue = urlMatch, playStorePackage = null)
        }
        val fallback = raw.ifEmpty { subject.trim() }
        return ParsedShare(suggestedValue = fallback, playStorePackage = null)
    }
}
