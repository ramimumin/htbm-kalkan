package com.htbm.shield.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.htbm.shield.data.AppLanguage
import com.htbm.shield.data.LocalAppStrings

/**
 * Mandatory first-run informed consent & legal disclaimer dialog requiring the user
 * to acknowledge device restrictions, lockout risks, and developer non-liability.
 */
@Composable
fun InformedConsentDialog(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val strings = LocalAppStrings.current
    var checked by remember { mutableStateOf(false) }

    fun trEnAr(tr: String, en: String, ar: String): String = when (strings.langCode) {
        "ar" -> ar
        "en" -> en
        else -> tr
    }

    AlertDialog(
        onDismissRequest = { /* Mandatory consent before proceeding */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = {
                                Text(
                                    lang.pillLabelFor(strings.langCode),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
                Text(
                    text = trEnAr(
                        "Ön Bilgilendirme, Rıza & Sorumluluk Reddi",
                        "Informed Consent & Legal Disclaimer",
                        "الموافقة المسبقة وإخلاء المسؤولية"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = trEnAr(
                        "Devam etmeden önce telefonda uygulanacak kısıtlamaları dikkatlice okuyup onaylayın.",
                        "Please carefully read and confirm what this app restricts on your phone before continuing.",
                        "يرجى قراءة القيود التي سيطبقها التطبيق على هاتفك والموافقة عليها قبل المتابعة."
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
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = trEnAr(
                                "1. Telefonda Neler Olacak?\n" +
                                    "• Erişilebilirlik, Yerel VPN ve Cihaz Yöneticisi izinleriyle Reels/Shorts, +18 içerik/arama, yasaklı kanal/oyun/site ve uygulama kaldırma/durdurma ekranları engellenir.\n" +
                                    "• Kalıcı Kilit aktifleştirildiğinde uygulama içinden kalkanlar bir daha kapatılamaz, zamanlayıcı ve PIN yoktur; uygulama silme ekranları engellenir.\n\n" +
                                    "2. Kilitlenme ve Sıfırlama Riski:\n" +
                                    "• Kalıcı Kilidi veya isteğe bağlı Device Owner yetkisini açtığınızda cihazdan uygulamayı kaldırmak için fabrika ayarlarına sıfırlama gerekebilir.\n" +
                                    "• Günde 2 kez tarayıcı cezası tetiklenirse 5× motivasyon yazma görevi tamamlanana kadar tarayıcılar kapalı kalır.\n\n" +
                                    "3. Yasal Şartlar & Sorumluluk Reddi:\n" +
                                    "• Yazılım ücretsiz ve 'olduğu gibi' sunulur; %100 engelleme garantisi verilmez. Kilitlenme, veri kaybı veya kullanımdan doğan hiçbir maddi, teknik veya hukuki sorumluluk geliştiriciye ait değildir.\n" +
                                    "• Yalnızca kendi cihazınızda rızanızla (veya velisi olduğunuz çocuğun cihazında açık bilgilendirmeyle) kullanın. Başkasının cihazına izinsiz kurmak yasaktır.",
                                "1. What Happens on Your Phone:\n" +
                                    "• Using Accessibility, Local VPN, and Device Admin, HTBM blocks Reels/Shorts, +18 domains/searches, banned apps/channels/sites, and attempts to stop or uninstall HTBM while locked.\n" +
                                    "• Once Permanent Lock is enabled, there is no PIN or timer unlock inside the app—shields and uninstall stay locked.\n\n" +
                                    "2. Lockout & Reset Risk:\n" +
                                    "• Once you activate Permanent Lock or optional Device Owner mode, a factory reset may be required to remove the lock.\n" +
                                    "• Triggering 2 browser penalties in a day locks browsers until you type your 5× pledge.\n\n" +
                                    "3. No Warranty & Liability Disclaimer:\n" +
                                    "• Provided free 'AS IS' under the MIT License with no guarantee of 100% blocking. The developer bears zero legal, financial, or technical liability for lockouts, data loss, missed/unintended blocks, or misuse.\n" +
                                    "• Install only on your own device with your own consent (or lawfully on your minor child's device). Unauthorized installation on another person's phone is prohibited.",
                                "1. ماذا سيحدث في هاتفك؟\n" +
                                    "• باستخدام إمكانية الوصول وVPN المحلي ومشرف الجهاز، يحجب HTBM الريلز والشورتس ومواقع +18 والقنوات والألعاب المحظورة، ويمنع إيقاف أو حذف التطبيق أثناء القفل.\n" +
                                    "• بعد تفعيل القفل الدائم لا يوجد رمز أو مؤقت للفتح داخل التطبيق، وتبقى الدروع ومنع الحذف مقفلة.\n\n" +
                                    "2. مخاطر القفل وإعادة الضبط:\n" +
                                    "• عند تفعيل القفل الدائم أو صلاحية مالك الجهاز (Device Owner)، قد يلزم إعادة ضبط المصنع لإزالة التطبيق.\n" +
                                    "• تكرار قفل المتصفح مرتين في يوم واحد يفرض كتابة عبارة التحفيز 5 مرات.\n\n" +
                                    "3. الشروط القانونية وإخلاء المسؤولية:\n" +
                                    "• يُقدّم البرنامج مجاناً 'كما هو' بموجب رخصة MIT دون ضمان حجب 100%، ولا يتحمل المطوّر أي مسؤولية قانونية أو تقنية عن الأقفال أو فقدان البيانات أو سوء الاستخدام.\n" +
                                    "• يُثبت على جهازك الشخصي برضاك فقط؛ ويُمنع تثبيته على جهاز الغير دون إذن."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78350F)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checked = !checked }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { checked = it }
                    )
                    Text(
                        text = trEnAr(
                            "Telefonda olacakları (kalıcı kilit, kaldırma engeli, izin kısıtlamaları, sıfırlama riski) ve sorumluluk reddini önceden okudum, anladım ve kendi rızamla razıyım.",
                            "I have read what will happen on my phone (permanent lock, anti-uninstall guard, factory reset risk) and the no-liability disclaimer, and I voluntarily consent.",
                            "لقد قرأت مسبقاً ما سيحدث في الهاتف (القفل الدائم، منع الحذف، ومخاطر إعادة الضبط) وإخلاء المسؤولية، وأنا راضٍ وموافق بكامل إرادتي."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0F172A)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                enabled = checked,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
            ) {
                Text(
                    trEnAr(
                        "Okudum ve Razıyım",
                        "I Read & Consent",
                        "قرأت وأوافق برضاي"
                    )
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDecline) {
                Text(trEnAr("Kabul Etmiyorum (Çık)", "Decline & Exit", "لا أوافق (خروج)"))
            }
        }
    )
}
