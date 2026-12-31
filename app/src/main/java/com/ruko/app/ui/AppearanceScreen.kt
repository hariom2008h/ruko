package com.ruko.app.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Language
import com.ruko.app.core.Strings

/** Language lives here (it moved from the Settings page). Color scheme and Logo come later. */
@Composable
fun AppearanceScreen(
    strings: Strings,
    language: Language,
    onLanguage: (Language) -> Unit,
    onBack: () -> Unit
) {
    Screen {
        PageHeader(strings, strings.appearanceTitle, onBack)
        Card {
            Text(strings.language, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            LanguagePicker(language, onLanguage)
        }
    }
}
