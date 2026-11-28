package tribixbite.cleverkeys.kafe

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Kafe Keyboard: Kafe's own block at the top of Settings: the tutorials, then the key preview
 * ([KafeKeyPreview]: height and size). Hooked by the one Kafe line in SettingsScreen.
 */
@Composable
fun KafeSettingsSection() {
    KafeTutorialSettingsItem()
    KafePreviewSettingsItem()
}

@Composable
private fun KafePreviewSettingsItem() {
    val context = LocalContext.current
    val lang = remember { KafeLanguage.current(context) }
    fun t(fa: String, en: String, tr: String, ar: String, ckb: String) = when (lang) {
        KafeLanguage.PERSIAN -> fa
        KafeLanguage.TURKISH -> tr
        KafeLanguage.ARABIC -> ar
        KafeLanguage.KURDISH -> ckb
        else -> en
    }
    var lift by remember { mutableFloatStateOf(KafeKeyPreview.liftPercent(context).toFloat()) }
    var scale by remember { mutableFloatStateOf(KafeKeyPreview.scalePercent(context).toFloat()) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💬", fontSize = 24.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        t("پیش‌نمایش کلید", "Key preview", "Tuş önizlemesi", "معاينة المفتاح", "پێشبینینی کلیل"),
                        fontSize = 17.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        t("حبابی که با زدن هر کلید بالای انگشت دیده می‌شود.",
                            "The bubble shown above your finger on each key press.",
                            "Her tuşta parmağın üstünde görünen balon.",
                            "الفقاعة التي تظهر فوق إصبعك عند كل ضغطة.",
                            "ئەو بڵقەی بە هەر داگرتنێک لە سەرووی پەنجەتەوە دەردەکەوێت."),
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.padding(top = 8.dp))
            SliderRow(
                t("ارتفاع از کلید", "Height above the key", "Tuşun üstündeki yükseklik", "الارتفاع فوق المفتاح", "بەرزی لە سەرووی کلیل"),
                "${lift.toInt()}%",
                lift, 0f..KafeKeyPreview.MAX_LIFT.toFloat(), steps = KafeKeyPreview.MAX_LIFT / 10 - 1,
                onChange = { lift = it },
                onDone = { KafeKeyPreview.setLiftPercent(context, lift.toInt()) },
            )
            SliderRow(
                t("اندازه", "Size", "Boyut", "الحجم", "قەبارە"),
                "${scale.toInt()}%",
                scale, KafeKeyPreview.MIN_SCALE.toFloat()..KafeKeyPreview.MAX_SCALE.toFloat(),
                steps = (KafeKeyPreview.MAX_SCALE - KafeKeyPreview.MIN_SCALE) / 10 - 1,
                onChange = { scale = it },
                onDone = { KafeKeyPreview.setScalePercent(context, scale.toInt()) },
            )
            Text(
                t("ارتفاع به درصد ارتفاع یک کلید است (۵۰٪ یعنی نصف کلید بالاتر). حباب از لبهٔ بالای نوار ابزار بالاتر نمی‌رود. پیش‌نمایش فقط در تم‌های «ظاهر» کشیده می‌شود.",
                    "Height is in % of a key's height (50% = half a key higher). The bubble stops at the top of the toolbar. Previews are drawn on the “look” themes only.",
                    "Yükseklik, bir tuş yüksekliğinin yüzdesidir (%50 = yarım tuş yukarı). Balon araç çubuğunun üstünde durur. Önizleme yalnızca “görünüm” temalarında çizilir.",
                    "الارتفاع نسبةٌ من ارتفاع المفتاح (50٪ = نصف مفتاح أعلى). تتوقف الفقاعة عند أعلى شريط الأدوات. تُرسم المعاينة في سمات «المظهر» فقط.",
                    "بەرزی بە ڕێژەی بەرزیی کلیلێکە (50٪ = نیو کلیل بەرزتر). بڵقەکە لە سەرووی تووڵبار ڕادەوەستێت. پێشبینین تەنها لە ڕووکارەکانی «ڕووخسار»دا دەکێشرێت."),
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SliderRow(
    title: String, value: String, current: Float, range: ClosedFloatingPointRange<Float>, steps: Int,
    onChange: (Float) -> Unit, onDone: () -> Unit, enabled: Boolean = true,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
    // steps = stops between the two ends (Compose), so 0..150 in 10s needs 14.
    Slider(
        value = current, onValueChange = onChange, onValueChangeFinished = onDone,
        valueRange = range, steps = steps, enabled = enabled,
    )
}
