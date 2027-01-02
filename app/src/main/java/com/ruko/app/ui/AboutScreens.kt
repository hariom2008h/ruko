package com.ruko.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.LicenseEntry
import com.ruko.app.core.Licenses
import com.ruko.app.core.Logo
import com.ruko.app.core.Strings

/** About Ruko: the logo, the name and version, the package, and the two pages below it (licenses, privacy policy). */
@Composable
fun AboutScreen(
    strings: Strings,
    logo: Logo,
    versionName: String,
    versionCode: Long,
    packageName: String,
    onLicenses: () -> Unit,
    onPrivacy: () -> Unit,
    onBack: () -> Unit
) {
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.aboutTitle, strings.back, onBack)

        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // The logo the user chose, in the tile of the current look (orange in light, ink in dark).
            LogoTile(logo, dark = LocalRuko.current.dark, modifier = Modifier.size(96.dp))
            Text(
                strings.brand,
                Modifier.padding(top = 8.dp),
                fontSize = 30.sp,
                lineHeight = 39.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text("${strings.versionLabel} $versionName ($versionCode)", fontSize = 15.sp, color = Muted)
        }

        RowGroup {
            ValueRow(strings.packageLabel, packageName)
            RowDivider()
            LinkRow(RIcon.LICENSE, strings.licensesTitle, onClick = onLicenses)
            RowDivider()
            LinkRow(RIcon.INFO, strings.privacyTitle, onClick = onPrivacy)
        }
    }
}

/** The four steps of [Strings.howSteps] in one card, each with its number. */
@Composable
fun HowScreen(strings: Strings, onBack: () -> Unit) {
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.howTitle, strings.back, onBack)
        Panel(padding = PaddingValues(horizontal = 16.dp, vertical = 20.dp), gap = 18.dp) {
            strings.howSteps.forEachIndexed { index, text ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(LocalRuko.current.num),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${index + 1}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(text, Modifier.padding(top = 2.dp), fontSize = 16.sp, lineHeight = 25.sp)
                }
            }
        }
    }
}

/** A box for text that must stay as it is (the debug text, a license): monospace, a soft background. */
@Composable
private fun CodeBox(text: String, fontSize: TextUnit, lineHeight: TextUnit) {
    val shape = RoundedCornerShape(20.dp)
    Text(
        text,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(LocalRuko.current.code)
            .border(1.dp, Line, shape)
            .padding(16.dp),
        fontFamily = FontFamily.Monospace,
        fontSize = fontSize,
        lineHeight = lineHeight
    )
}

/** Shows the text from [com.ruko.app.core.DebugInfo] and copies it. */
@Composable
fun DebugScreen(strings: Strings, text: String, onCopy: () -> Unit, onBack: () -> Unit) {
    var copied by remember { mutableStateOf(false) }
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.debugTitle, strings.back, onBack)
        IntroText(strings.debugIntro)
        CodeBox(text, fontSize = 14.sp, lineHeight = 24.sp)
        Text(strings.debugNote, fontSize = 15.sp, lineHeight = 22.sp, color = Muted)
        PillButton(
            text = if (copied) strings.debugCopied else strings.debugCopy,
            onClick = {
                onCopy()
                copied = true
            },
            modifier = Modifier.fillMaxWidth(),
            background = Orange,
            color = OnOrange,
            height = 52.dp,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

/** The list of what Ruko is built with. A row opens the full license text. */
@Composable
fun LicensesScreen(strings: Strings, onOpen: (Int) -> Unit, onBack: () -> Unit) {
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.licensesTitle, strings.back, onBack)
        IntroText(strings.licensesIntro)
        RowGroup {
            Licenses.all.forEachIndexed { index, entry ->
                if (index > 0) RowDivider()
                TwoLineRow(entry.name, entry.license, onClick = { onOpen(index) })
            }
        }
    }
}

/** One license, read from the app's assets. */
@Composable
fun LicenseTextScreen(strings: Strings, entry: LicenseEntry, onBack: () -> Unit) {
    val context = LocalContext.current
    val text = remember(entry.asset) {
        runCatching {
            context.assets.open("licenses/${entry.asset}").bufferedReader().use { it.readText() }.removePrefix("\uFEFF")
        }.getOrNull()
    }
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(entry.name, strings.back, onBack)
        Text(entry.license, fontSize = 15.sp, color = Muted)
        CodeBox(text ?: strings.licenseTextMissing, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

/** The Privacy policy: [Strings.privacySections], one card each. */
@Composable
fun PrivacyScreen(strings: Strings, onBack: () -> Unit) {
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.privacyTitle, strings.back, onBack)
        Text(strings.privacyUpdated, fontSize = 15.sp, lineHeight = 22.sp, color = Muted)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            strings.privacySections.forEach { (title, text) ->
                Panel(gap = 8.dp) {
                    Text(title, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text, fontSize = 15.sp, lineHeight = 23.sp, color = Muted)
                }
            }
        }
    }
}
