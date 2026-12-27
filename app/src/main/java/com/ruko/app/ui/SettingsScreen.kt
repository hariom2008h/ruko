package com.ruko.app.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Language
import com.ruko.app.core.Strings

/** The settings of the app itself (language, notification). The rules of the pauses are on [RulesScreen]. */
@Composable
fun SettingsScreen(
    strings: Strings,
    language: Language,
    onLanguage: (Language) -> Unit,
    notificationsOn: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    resumes: Int,
    onBack: () -> Unit
) {
    Screen {
        PillButton(
            text = "← ${strings.back}",
            onClick = onBack,
            background = Color.Transparent,
            color = Ink,
            height = 48.dp,
            fontSize = 17.sp
        )
        Text(strings.settings, fontSize = 36.sp, lineHeight = 45.sp, fontWeight = FontWeight.ExtraBold)

        Card {
            Text(strings.language, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            LanguagePicker(language, onLanguage)
        }

        Card {
            NotificationToggle(strings, notificationsOn, onNotificationsChange, resumes)
        }
    }
}
