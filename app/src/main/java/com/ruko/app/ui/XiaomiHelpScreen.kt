package com.ruko.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Strings

/**
 * Four things that keep Ruko alive on Xiaomi, Redmi and POCO phones. It is reached only from Setup and from the
 * "Accessibility is off" banner, and only on those phones. A step's button shows only if that screen exists here.
 */
@Composable
fun XiaomiHelpScreen(
    strings: Strings,
    autostartOpens: Boolean,
    batterySaverOpens: Boolean,
    onOpenAutostart: () -> Unit,
    onOpenBatterySaver: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onBack: () -> Unit
) {
    Screen(
        bottom = {
            PillButton(
                text = strings.xiaomiDone,
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                background = Orange,
                color = OnOrange,
                height = 56.dp,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    ) {
        PillButton(
            text = "← ${strings.back}",
            onClick = onBack,
            background = Color.Transparent,
            color = Ink,
            height = 48.dp,
            fontSize = 17.sp
        )
        Text(strings.xiaomiTitle, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.xiaomiIntro, fontSize = 16.sp, lineHeight = 23.sp, color = BodyText)
        HelpStep(1, strings.xiaomiStep1Title, strings.xiaomiStep1Text, strings.autostartButton.takeIf { autostartOpens }, onOpenAutostart)
        HelpStep(2, strings.xiaomiStep2Title, strings.xiaomiStep2Text, strings.batterySaverButton.takeIf { batterySaverOpens }, onOpenBatterySaver)
        HelpStep(3, strings.xiaomiStep3Title, strings.xiaomiStep3Text, null) {}
        HelpStep(4, strings.xiaomiStep4Title, strings.xiaomiStep4Text, strings.openAppInfo, onOpenAppInfo)
    }
}

@Composable
private fun HelpStep(number: Int, title: String, text: String, button: String?, onClick: () -> Unit) {
    Card {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Ink),
                contentAlignment = Alignment.Center
            ) {
                Text("$number", color = OnInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(title, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(text, fontSize = 16.sp, lineHeight = 23.sp, color = BodyText)
        if (button != null) {
            PillButton(
                text = button,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp,
                fontSize = 17.sp
            )
        }
    }
}
