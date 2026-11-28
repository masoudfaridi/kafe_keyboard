package tribixbite.cleverkeys.kafe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Kafe Keyboard: extra quick-insert characters under CleverKeys' "Quick suggestions" in the
 * custom-text editor of a key's short swipe (CommandPaletteDialog's CustomTextInputSection).
 *
 * Two groups, Persian and English. A tap APPENDS the character to the text (CleverKeys' own
 * chips replace it), so several can be combined, e.g. «». Combining marks (harakat) are shown
 * on a tatweel so they are visible, but insert the bare mark; the half-space shows its name.
 *
 * Hooked by one line after the upstream chip row.
 */
private class QuickChar(val insert: String, val label: String = insert)

private const val TATWEEL = "ـ"

private val PERSIAN = listOf(
    QuickChar("؟"),
    QuickChar("ً", TATWEEL + "ً"), // tanvin fath
    QuickChar("ٌ", TATWEEL + "ٌ"), // tanvin damm
    QuickChar("ٍ", TATWEEL + "ٍ"), // tanvin kasr
    QuickChar("َ", TATWEEL + "َ"), // fatha
    QuickChar("ُ", TATWEEL + "ُ"), // damma
    QuickChar("ِ", TATWEEL + "ِ"), // kasra
    QuickChar("ّ", TATWEEL + "ّ"), // tashdid
    QuickChar("ْ", TATWEEL + "ْ"), // sukun
    QuickChar("ٔ", TATWEEL + "ٔ"), // hamza above
    QuickChar("ٰ", TATWEEL + "ٰ"), // superscript alef
    QuickChar("«"), QuickChar("»"),
    QuickChar("ة"), QuickChar("آ"), QuickChar("أ"), QuickChar("إ"),
    QuickChar("ي"), QuickChar("ئ"), QuickChar("ؤ"), QuickChar("ء"),
    QuickChar("ژ"), QuickChar("ك"),
    QuickChar("‌", "نیم‌فاصله"),
    QuickChar("،"), QuickChar("؛"), QuickChar("٪"), QuickChar("﷼"), QuickChar("ـ"),
)

private val ENGLISH = listOf(
    "?", "!", "@", "#", "$", "%", "^", "&", "*", "(", ")", "_", "+",
    "{", "}", "|", "\"", ":", "<", ">", ".", "`", "~", "\\", "/",
).map { QuickChar(it) }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KafeQuickTexts(text: String, maxLength: Int, onTextChange: (String) -> Unit) {
    val context = LocalContext.current
    val lang = remember { KafeLanguage.current(context) }
    val persianTitle = when (lang) {
        KafeLanguage.PERSIAN -> "فارسی"
        KafeLanguage.ARABIC -> "الفارسية"
        KafeLanguage.KURDISH -> "فارسی"
        KafeLanguage.TURKISH -> "Farsça"
        else -> "Persian"
    }
    val englishTitle = when (lang) {
        KafeLanguage.PERSIAN -> "انگلیسی"
        KafeLanguage.ARABIC -> "الإنجليزية"
        KafeLanguage.KURDISH -> "ئینگلیزی"
        KafeLanguage.TURKISH -> "İngilizce"
        else -> "English"
    }
    // The dialog does not shrink for the keyboard, so most characters sit under it while it is
    // open: the first pick closes it, and every character is then in view.
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    // Read the text at tap time: a plain function reference compares equal across
    // recompositions, so Compose skipped the groups and they kept appending to the first text.
    val currentText by rememberUpdatedState(text)
    val currentOnChange by rememberUpdatedState(onTextChange)
    val append: (String) -> Unit = remember {
        { c ->
            keyboard?.hide()
            focus.clearFocus()
            val next = currentText + c
            if (next.length <= maxLength) currentOnChange(next)
        }
    }
    Group(persianTitle, PERSIAN, append)
    Group(englishTitle, ENGLISH, append)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Group(title: String, chars: List<QuickChar>, onPick: (String) -> Unit) {
    Text(
        title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp)
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (c in chars) {
            SuggestionChip(
                onClick = { onPick(c.insert) },
                label = { Text(c.label, fontSize = if (c.label.length > 3) 12.sp else 16.sp) },
            )
        }
    }
}
