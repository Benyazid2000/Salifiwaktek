package com.example.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.localization.AppLanguage
import com.example.data.model.LocalizedSubscriptionPrice
import com.example.data.model.SubscriptionPricing
import com.example.ui.theme.EmeraldPrimary

@Composable
fun PrivacyPolicyDialog(
    currentLanguage: AppLanguage,
    localizedPrice: LocalizedSubscriptionPrice = SubscriptionPricing.forLocale(),
    onDismiss: () -> Unit
) {
    val isArabic = currentLanguage == AppLanguage.ARABIC
    val context = LocalContext.current
    var showHtmlDocument by remember { mutableStateOf(false) }
    var copiedMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isArabic) "سياسة الخصوصية وحماية البيانات" else "Privacy Policy & Data Safety",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Prayontime (صلي في وقتك)",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_privacy_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق" else "Close"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Working In-App Actions (Copy Policy & Toggle Formatted Offline HTML Document)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showHtmlDocument = !showHtmlDocument },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_privacy_html_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Article,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showHtmlDocument) {
                                if (isArabic) "عرض الملخص" else "Summary View"
                            } else {
                                if (isArabic) "الوثيقة الكاملة" else "Full Document"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val summaryText = "Prayontime Privacy Policy\nPublisher: Abdessamie My El Hassane (ABDESSAMIE.MYELHASSANE@gmail.com)\n" +
                                "Location: Processed 100% locally for prayer times and Qibla only.\n" +
                                "Pricing: Free to use with all core features unlocked. No in-app payments or card details are collected. Any future optional Plus plan via Google Play Billing is referenced at ${localizedPrice.formattedMonthly(false)}."
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Prayontime Privacy Policy", summaryText))
                            copiedMessage = if (isArabic) "✓ تم نسخ نص سياسة الخصوصية" else "✓ Privacy Policy summary copied"
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_privacy_policy_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "نسخ السياسة" else "Copy Policy",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                copiedMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (showHtmlDocument) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_html_webview")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Privacy Policy — Prayontime (صلي في وقتك)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "Publisher: Abdessamie My El Hassane • Contact: ABDESSAMIE.MYELHASSANE@gmail.com\nPackage ID: com.abdessamie.myelhassane.salifwaqtak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "1. Location Data & Local Processing",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "Location access (ACCESS_FINE_LOCATION and ACCESS_COARSE_LOCATION) is used solely to calculate astronomical prayer times and Qibla direction toward the Holy Kaaba. All calculations run 100% locally on your device. Location coordinates are never uploaded, tracked, or shared with third parties.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "2. Notifications & Exact Alarms",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "Alarms and Adhan prayer alerts run locally on your device to notify you at Fajr, Dhuhr, Asr, Maghrib, and Isha without telemetry or advertising SDKs.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "3. Pricing & Audio Streaming",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "All core features in Prayontime are currently 100% free to use with no in-app payments, bank cards, or external billing accounts collected. Any future optional Plus plan offered through Google Play Billing is referenced at ${localizedPrice.formattedMonthly(false)}. Adhan voices are bundled offline, and Quran recitations stream directly without tracking.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "4. Children's Privacy (COPPA)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "Prayontime is family-safe for all ages and does not collect personal information from children under 13.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "الوثيقة العربية الرسمية",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "تتم كافة حسابات مواقيت الصلاة والقبلة وتنبيهات الأذان محلياً بنسبة 100% على جهازك دون إرسال بيانات الموقع أو مشاركتها مع أي طرف ثالث. للاستفسار: ABDESSAMIE.MYELHASSANE@gmail.com",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    // Developer Ownership Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "المطور والمالك الرسمي للتطبيق:" else "Official Developer & Publisher:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Abdessamie My El Hassane (عبد السميع مولاي الحسن)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ABDESSAMIE.MYELHASSANE@gmail.com",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Section 1: Location & Local Processing
                    Text(
                        text = if (isArabic) "١. بيانات الموقع الجغرافي (Location Data):" else "1. Location Data & Local Processing:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic)
                            "تُستخدم بيانات الموقع بدقة فقط لحساب مواقيت الصلاة الفلكية بدقة متناهية وتحديد زاوية القبلة الشريفة نحو الكعبة المشرفة في مكة المكرمة. تتم كافة الحسابات محلياً على جهازك بنسبة 100%، ولا يتم إرسال موقعك أو تخزينه في خوادم خارجية أو مشاركته مع أي طرف ثالث أو شبكة إعلانية نهائياً."
                        else
                            "Location access (ACCESS_FINE_LOCATION & ACCESS_COARSE_LOCATION) is solely used to calculate accurate astronomical prayer times and determine the precise Qibla direction towards the Holy Kaaba. All calculations occur 100% locally on your device; your location is never sent to external servers, tracked, or sold to third parties.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Section 2: Notifications & Alarms
                    Text(
                        text = if (isArabic) "٢. الإشعارات والمنبهات (Notifications & Alarms):" else "2. Notifications & Exact Alarms:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic)
                            "يستخدم التطبيق التنبيهات لرفع الأذان وتنبيهات أوقات الصلاة وصلاة الفجر والسحور. تعمل المنبهات محلياً دون جمع بيانات، ويمكن للمستخدم إيقافها أو تخصيصها في أي وقت."
                        else
                            "The app delivers Adhan and prayer/Suhoor alerts locally on the device without telemetry or tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Section 3: Pricing & Availability
                    Text(
                        text = if (isArabic) "٣. مجانية التطبيق والأسعار:" else "3. App Availability & Pricing:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic)
                            "• جميع المزايا الأساسية في تطبيق صلي في وقتك متاحة حالياً مجاناً بالكامل دون الحاجة لأي دفع.\n• لا يطلب التطبيق أو يخزن أي بيانات بطاقات بنكية أو حسابات دفع خارجية.\n• السعر المرجعي لأي خطة بلس اختيارية مستقبلية عبر فوترة Google Play هو ${localizedPrice.formattedMonthly(true)}."
                        else
                            "• All core features in Prayontime are currently available 100% free of charge with no payment required.\n• The app does not request, process, or store bank cards or external payment accounts.\n• Any future optional Plus plan offered via Google Play Billing is referenced at ${localizedPrice.formattedMonthly(false)}.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Section 4: Audio & Streaming
                    Text(
                        text = if (isArabic) "٤. المحتوى الصوتي وتلاوات القرآن الكريم:" else "4. Audio Streaming & Quran Recitations:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic)
                            "تلاوات القرآن الكريم وأصوات الأذان يتم تدفقها من مصادر وخوادم إسلامية موثوقة وعامة لغرض الاستماع والعبادة فقط، دون جمع أي بيانات شخصية أو تتبع لسجل الاستماع."
                        else
                            "Holy Quran recitations and Adhan audio files are streamed directly from trusted, public Islamic servers solely for personal spiritual worship, without user tracking or profiling.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Section 5: Children Privacy
                    Text(
                        text = if (isArabic) "٥. خصوصية الأطفال وحماية العائلة (COPPA):" else "5. Children's Privacy (COPPA):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic)
                            "التطبيق آمن لجميع أفراد الأسرة المسلمة من جميع الأعمار، ولا يقوم بجمع أي معلومات شخصية من الأطفال دون سن 13 عاماً."
                        else
                            "Prayontime is family-safe for Muslims of all ages. We do not knowingly collect personally identifiable information from children under the age of 13.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Copyright & Ownership Footer
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "© 2026 Abdessamie My El Hassane • جميع الحقوق محفوظة",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Prayontime (صلي في وقتك) • Package: com.abdessamie.myelhassane.salifwaqtak",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
