package com.htbm.shield.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.htbm.shield.data.LocalAppStrings

/**
 * Interactive step-by-step setup guide shown on first launch and accessible anytime
 * so new users can configure HTBM without needing a PC.
 */
@Composable
fun SetupGuideDialog(
    isAccessibilityEnabled: Boolean,
    isVpnRunning: Boolean,
    isNotificationsGranted: Boolean,
    isBatteryExempt: Boolean,
    isDeviceAdmin: Boolean,
    onRequestNotifications: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onStartVpn: () -> Unit,
    onRequestBattery: () -> Unit,
    onActivateAdmin: () -> Unit,
    onGoToLockTab: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppStrings.current.langCode
    fun trEnAr(tr: String, en: String, ar: String): String = when (lang) {
        "ar" -> ar
        "en" -> en
        else -> tr
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = trEnAr("HTBM Kurulum Rehberi", "HTBM Setup Guide", "دليل إعداد HTBM"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = trEnAr(
                        "Bilgisayar gerekmez • 4 kolay adımda korumanı aç",
                        "No PC required • Enable protection in 4 easy steps",
                        "لا حاجة للكمبيوتر • فعّل الحماية في 4 خطوات سهلة"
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
                GuideStepCard(
                    stepNumber = "1",
                    title = trEnAr(
                        "Bildirim & Arka Plan Pil Muafiyeti",
                        "Notifications & Battery Exemption",
                        "الإشعارات واستثناء البطارية في الخلفية"
                    ),
                    description = trEnAr(
                        "Sistemin kalkanı uyutmaması ve gizli ikon modunda uygulamaya ulaşabilmen için gereklidir. Xiaomi/Redmi kullanıyorsan Uygulama Bilgisi içinden 'Otomatik başlatma'yı da aç.",
                        "Prevents the system from sleeping the shield and lets you reopen HTBM in hidden icon mode. On Xiaomi/Redmi also enable Autostart inside App Info.",
                        "يمنع النظام من إيقاف الدرع ويسمح بفتح التطبيق عند إخفاء الأيقونة. في أجهزة شاومي/ريدمي فعّل التشغيل التلقائي أيضاً."
                    ),
                    done = isNotificationsGranted && isBatteryExempt
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isNotificationsGranted) {
                            OutlinedButton(
                                onClick = onRequestNotifications,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(trEnAr("Bildirim İzni", "Notifications", "إذن الإشعارات"))
                            }
                        }
                        if (!isBatteryExempt) {
                            OutlinedButton(
                                onClick = onRequestBattery,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(trEnAr("Pil Muafiyeti", "Battery", "استثناء البطارية"))
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenAppInfo,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(trEnAr("Uygulama Bilgisi (Otomatik Başlatma)", "App Info (Autostart)", "معلومات التطبيق (التشغيل التلقائي)"))
                    }
                }

                GuideStepCard(
                    stepNumber = "2",
                    title = trEnAr(
                        "Erişilebilirlik (Reels, Shorts & Koruma)",
                        "Accessibility (Reels, Shorts & Protection)",
                        "إمكانية الوصول (الريلز والشورتس والحماية)"
                    ),
                    description = trEnAr(
                        "Android 13+ telefonlarda 'Kısıtlı ayar' uyarısı çıkarsa: Uygulama Bilgisi'ni aç → sağ üst 3 nokta → 'Kısıtlı ayarlara izin ver' deyip tekrar Erişilebilirlik'ten 'HTBM'yi aç.",
                        "On Android 13+, if you see 'Restricted setting': open App Info → top-right 3 dots → 'Allow restricted settings', then enable 'HTBM' in Accessibility.",
                        "في أندرويد 13+ إذا ظهرت رسالة 'إعداد محظور': افتح معلومات التطبيق ← النقاط الثلاث ← السماح بالإعدادات المحظورة ثم فعّل HTBM من إمكانية الوصول."
                    ),
                    done = isAccessibilityEnabled
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenAppInfo,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(trEnAr("Kısıtlı Ayar Aç", "Restricted Setting", "فتح الإعداد المحظور"))
                        }
                        Button(
                            onClick = onOpenAccessibility,
                            enabled = !isAccessibilityEnabled,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                if (isAccessibilityEnabled) {
                                    trEnAr("Aktif", "Active", "مفعّل")
                                } else {
                                    trEnAr("Erişilebilirlik", "Accessibility", "إمكانية الوصول")
                                }
                            )
                        }
                    }
                }

                GuideStepCard(
                    stepNumber = "3",
                    title = trEnAr("+18 Yerel VPN & Özel DNS", "+18 Local VPN & Private DNS", "VPN محلي +18 و DNS الخاص"),
                    description = trEnAr(
                        "VPN iznini onayla. Telefonunda Ayarlar > Özel DNS açıksa 'Kapalı' (veya 'family.cloudflare-dns.com') yap; yoksa +18 filtresi atlanabilir veya internet kesilebilir.",
                        "Allow the local VPN. If Private DNS is set in Android Settings, turn it Off (or set 'family.cloudflare-dns.com'), otherwise filtering may be bypassed.",
                        "اسمح لـ VPN المحلي. إذا كان DNS الخاص مفعلاً في إعدادات الهاتف أوقفه أو استخدم family.cloudflare-dns.com حتى لا تنقطع الشبكة."
                    ),
                    done = isVpnRunning
                ) {
                    Button(
                        onClick = onStartVpn,
                        enabled = !isVpnRunning,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isVpnRunning) {
                                trEnAr("VPN Kalkanı Aktif", "VPN Shield Active", "درع VPN نشط")
                            } else {
                                trEnAr("Yerel +18 VPN'i Başlat", "Start Local +18 VPN", "تشغيل VPN المحلي +18")
                            }
                        )
                    }
                }

                GuideStepCard(
                    stepNumber = "4",
                    title = trEnAr(
                        "Motivasyon Sözü & Silinemezlik Kilidi",
                        "Motivation Oath & Anti-Uninstall Lock",
                        "عبارة التحفيز وقفل منع الحذف"
                    ),
                    description = trEnAr(
                        "Kilit & Kurulum sekmesinden kendine özel motivasyon sözünü yaz, Cihaz Yöneticisini aç ve Kilidi başlat. (İsteğe bağlı: Bilgisayar/QR ile Device Owner eklenebilir.)",
                        "Open the Lock & Setup tab, write your personal motivation oath, enable Device Admin, and activate Strict Lock. (Optional: PC script adds Device Owner.)",
                        "من تبويب القفل والإعداد اكتب عبارتك التحفيزية، فعّل مسؤول الجهاز وشغّل القفل الصارم."
                    ),
                    done = isDeviceAdmin
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isDeviceAdmin) {
                            OutlinedButton(
                                onClick = onActivateAdmin,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(trEnAr("Yöneticiyi Aç", "Enable Admin", "تفعيل المسؤول"))
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onGoToLockTab()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(trEnAr("Kilit Sekmesine Git", "Go to Lock Tab", "الذهاب إلى القفل"))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                Text(trEnAr("Anladım, Devam Et", "Got It, Continue", "فهمت، متابعة"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(trEnAr("Kapat", "Close", "إغلاق"))
            }
        }
    )
}

@Composable
private fun GuideStepCard(
    stepNumber: String,
    title: String,
    description: String,
    done: Boolean,
    actions: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (done) Color(0xFFECFDF5) else Color(0xFFF8FAFC)
        ),
        border = BorderStroke(1.dp, if (done) Color(0xFFA7F3D0) else Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (done) Color(0xFF10B981) else Color(0xFF0284C7),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (done) "✓" else stepNumber,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A)
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569)
            )
            actions()
        }
    }
}
