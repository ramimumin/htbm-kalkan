package com.htbm.shield.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.htbm.shield.data.LocalAppStrings

private data class FeedbackCategoryOption(
    val tr: String,
    val en: String,
    val ar: String
) {
    fun label(lang: String): String = when (lang) {
        "ar" -> ar
        "en" -> en
        else -> tr
    }
}

private val FEEDBACK_CATEGORIES = listOf(
    FeedbackCategoryOption("Hata Bildirimi", "Bug Report", "الإبلاغ عن خطأ"),
    FeedbackCategoryOption("Site / Uygulama Önerisi", "Site / App Suggestion", "اقتراح موقع / تطبيق"),
    FeedbackCategoryOption("Özellik İsteği", "Feature Request", "طلب ميزة"),
    FeedbackCategoryOption("Genel Görüş", "General Feedback", "رأي عام")
)

/**
 * In-app feedback composer & transparency/privacy proof sheet.
 * Works completely offline/serverless via Android's Share Sheet or Clipboard copy.
 */
@Composable
fun FeedbackAndTrustDialog(
    activeLayersCount: Int,
    isVpnRunning: Boolean,
    isAccessibilityEnabled: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppStrings.current.langCode
    fun trEnAr(tr: String, en: String, ar: String): String = when (lang) {
        "ar" -> ar
        "en" -> en
        else -> tr
    }

    var selectedCategory by remember { mutableStateOf(FEEDBACK_CATEGORIES.first()) }
    var messageText by remember { mutableStateOf("") }
    var includeTechSummary by remember { mutableStateOf(true) }

    fun buildFormattedReport(): String {
        val versionName = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")

        return buildString {
            appendLine("[HTBM Feedback]")
            appendLine("${trEnAr("Kategori", "Category", "الفئة")}: ${selectedCategory.label(lang)}")
            appendLine()
            appendLine(messageText.trim().ifEmpty { trEnAr("(Mesaj yazılmadı)", "(No message)", "(لم يُكتب نص)") })
            if (includeTechSummary) {
                appendLine()
                appendLine("--- Tech Summary (No Personal Data) ---")
                appendLine("Version: v$versionName")
                appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                appendLine("Layers: $activeLayersCount/3 (Accessibility=$isAccessibilityEnabled, VPN=$isVpnRunning)")
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = trEnAr("Geri Bildirim & Güvenlik", "Feedback & Security", "الملاحظات والأمان"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = trEnAr(
                        "Kişisel veri toplamaz • Tamamen şeffaf ve cihaz içi",
                        "Zero personal data collected • 100% transparent & on-device",
                        "لا يجمع بيانات شخصية • شفاف بالكامل وعلى الجهاز فقط"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                    border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = trEnAr(
                                "Gizlilik ve Güvenilirlik Kanıtları",
                                "Privacy & Trust Proofs",
                                "براهين الخصوصية والموثوقية"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF065F46)
                        )
                        Text(
                            text = trEnAr(
                                "• 0 Reklam, 0 İzleme (Analytics/AdMob SDK yok).\n" +
                                    "• Yerel VPN dış sunucuya trafik taşımaz; yalnızca engellenmeyen DNS sorgularını Cloudflare Family (1.1.1.3) ile çözer.\n" +
                                    "• Erişilebilirlik sadece Reels/Shorts, yasaklı kanal/oyun ve Ayarlar kilidi için çalışır; mesaj, şifre veya banka verisi okumaz/kaydetmez.\n" +
                                    "• Tüm veriler yalnızca telefonunda saklanır.",
                                "• 0 Ads, 0 Trackers (no Analytics or AdMob SDK).\n" +
                                    "• The local VPN stays on your phone and only forwards unblocked DNS queries to Cloudflare Family (1.1.1.3).\n" +
                                    "• Accessibility only watches Reels/Shorts, banned channels/apps, and Settings lock; it never reads passwords, messages, or banking data.\n" +
                                    "• All settings remain strictly on your device.",
                                "• 0 إعلانات، 0 تتبع (لا توجد أي أدوات تحليل أو إعلانات).\n" +
                                    "• يعمل VPN محلياً على هاتفك فقط ويوجه استعلامات DNS غير المحظورة إلى Cloudflare Family (1.1.1.3).\n" +
                                    "• إمكانية الوصول تعمل فقط لصد الريلز والشورتس والقنوات/الألعاب المحظورة وقفل الإعدادات، ولا تقرأ الرسائل أو كلمات المرور.\n" +
                                    "• جميع بياناتك محفوظة على جهازك فقط."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF064E3B)
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = trEnAr(
                                "Sorumluluk Reddi ve Yasal Şartlar",
                                "Legal Disclaimer & No-Liability Notice",
                                "إخلاء المسؤولية والشروط القانونية"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = trEnAr(
                                "• Yazılım MIT Lisansı ile 'olduğu gibi' ve ücretsiz sunulur; %100 engelleme garantisi verilmez.\n" +
                                    "• Yalnızca kendi cihazınızda gönüllü öz-kontrol için kullanın; başkasının cihazına izinsiz kurmak yasaktır.\n" +
                                    "• Şahit PIN unutulması, bekleme kilidi, Device Owner sıfırlama gereksinimi veya yanlış engellemelerden doğan hiçbir teknik/hukuki sorumluluk geliştiriciye ait değildir.",
                                "• Provided 'AS IS' free of charge under the MIT License with no warranty of 100% blocking.\n" +
                                    "• Install only on your own device with consent; unauthorized installation on others' devices is strictly prohibited.\n" +
                                    "• Developer bears zero liability for forgotten Witness PINs, lockouts, Device Owner resets, or any missed/unintended blocks.",
                                "• يُقدَّم التطبيق مجاناً 'كما هو' بموجب رخصة MIT دون ضمان الحجب بنسبة 100%.\n" +
                                    "• يُستخدم على جهازك الشخصي برضاك فقط؛ ويُمنع تثبيته على أجهزة الآخرين دون إذن.\n" +
                                    "• لا يتحمل المطوّر أي مسؤولية قانونية أو تقنية عن نسيان الرمز أو الأقفال أو فقدان البيانات."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78350F)
                        )
                    }
                }

                Text(
                    text = trEnAr("Geri Bildirim Türü:", "Feedback Category:", "نوع الملاحظة:"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FEEDBACK_CATEGORIES.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label(lang)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    label = {
                        Text(
                            trEnAr(
                                "Mesajın (hata, önerilen site/özellik vb.)",
                                "Your message (bug, suggested site/feature, etc.)",
                                "رسالتك (خطأ، موقع مقترح، ميزة جديدة...)"
                            )
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = includeTechSummary,
                        onCheckedChange = { includeTechSummary = it }
                    )
                    Text(
                        text = trEnAr(
                            "Cihaz modeli ve Android sürümünü ekle (hata çözümünü hızlandırır)",
                            "Include device model & Android version (helps fix bugs faster)",
                            "إرفاق طراز الجهاز وإصدار أندرويد (يسرّع حل المشكلات)"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val report = buildFormattedReport()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("HTBM Feedback", report))
                            Toast.makeText(
                                context,
                                trEnAr("Rapor panoya kopyalandı.", "Report copied to clipboard.", "تم نسخ التقرير إلى الحافظة."),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(trEnAr("Kopyala", "Copy", "نسخ"))
                    }
                    Button(
                        onClick = {
                            if (messageText.isBlank()) {
                                Toast.makeText(
                                    context,
                                    trEnAr("Lütfen kısa bir mesaj yazın.", "Please enter a short message.", "يرجى كتابة رسالة قصيرة."),
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }
                            val report = buildFormattedReport()
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "HTBM - ${selectedCategory.label(lang)}")
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    shareIntent,
                                    trEnAr("Geri Bildirimi Gönder", "Send Feedback", "إرسال الملاحظات")
                                )
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(trEnAr("Gönder / Paylaş", "Send / Share", "إرسال / مشاركة"))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(trEnAr("Kapat", "Close", "إغلاق"))
            }
        }
    )
}
