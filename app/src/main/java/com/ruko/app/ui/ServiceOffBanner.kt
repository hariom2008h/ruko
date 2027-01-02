package com.ruko.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Strings

/**
 * Shown at the top of Home when Ruko's Accessibility service is off after Setup was done.
 * Below it: on Xiaomi phones a link to the Xiaomi help; on other phones the "Restricted" hint with App info.
 */
@Composable
fun ServiceOffBanner(
    strings: Strings,
    showXiaomiHelp: Boolean,
    onOpenAccessibility: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onXiaomiHelp: () -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Hero)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(strings.offState, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MutedOnInk)
            Text(strings.offHeadline, fontSize = 40.sp, lineHeight = 48.sp, fontWeight = FontWeight.ExtraBold, color = HeroText)
            Text(strings.offBody, fontSize = 17.sp, lineHeight = 25.sp, color = MutedOnInk)
            PillButton(
                text = strings.offButton,
                onClick = onOpenAccessibility,
                modifier = Modifier.fillMaxWidth(),
                background = Orange,
                color = OnOrange,
                height = 56.dp,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        if (showXiaomiHelp) {
            OutlinedPill(strings.offXiaomiLink, onXiaomiHelp, height = 52.dp)
        } else {
            Text(strings.restrictedHint, fontSize = 14.sp, color = Muted)
            OutlinedPill(strings.openAppInfo, onOpenAppInfo)
        }
    }
}
