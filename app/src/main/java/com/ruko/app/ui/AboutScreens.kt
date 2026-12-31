package com.ruko.app.ui

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.LicenseEntry
import com.ruko.app.core.Licenses
import com.ruko.app.core.Strings

/** About Ruko: name, version, package, and the two pages below it (licenses, privacy policy). */
@Composable
fun AboutScreen(
    strings: Strings,
    versionName: String,
    versionCode: Long,
    packageName: String,
    onLicenses: () -> Unit,
    onPrivacy: () -> Unit,
    onBack: () -> Unit
) {
    Screen {
        PageHeader(strings, strings.aboutTitle, onBack)
        Card {
            Text(strings.brand, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            InfoLine(strings.versionLabel, "$versionName ($versionCode)")
            HorizontalDivider(color = Line)
            InfoLine(strings.packageLabel, packageName)
        }
        Card {
            NavRow(strings.licensesTitle, onClick = onLicenses)
            HorizontalDivider(color = Line)
            NavRow(strings.privacyTitle, onClick = onPrivacy)
        }
    }
}

/** The four steps of [Strings.howSteps], one card each. */
@Composable
fun HowScreen(strings: Strings, onBack: () -> Unit) {
    Screen {
        PageHeader(strings, strings.howTitle, onBack, titleSize = 32.sp)
        strings.howSteps.forEachIndexed { index, (title, text) ->
            Card {
                Text("${index + 1}. $title", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(text, color = BodyText)
            }
        }
    }
}

/** Shows the text from [com.ruko.app.core.DebugInfo] and copies it. */
@Composable
fun DebugScreen(strings: Strings, text: String, onCopy: () -> Unit, onBack: () -> Unit) {
    var copied by remember { mutableStateOf(false) }
    Screen {
        PageHeader(strings, strings.debugTitle, onBack)
        Text(strings.debugIntro, fontSize = 17.sp, color = BodyText)
        Card {
            Text(text, fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp)
        }
        PillButton(
            text = if (copied) strings.debugCopied else strings.debugCopy,
            onClick = {
                onCopy()
                copied = true
            },
            modifier = Modifier.fillMaxWidth(),
            height = 52.dp
        )
    }
}

/** The list of what Ruko is built with. A row opens the full license text. */
@Composable
fun LicensesScreen(strings: Strings, onOpen: (Int) -> Unit, onBack: () -> Unit) {
    Screen {
        PageHeader(strings, strings.licensesTitle, onBack, titleSize = 32.sp)
        Card {
            Licenses.all.forEachIndexed { index, entry ->
                if (index > 0) HorizontalDivider(color = Line)
                NavRow(entry.name, onClick = { onOpen(index) }, subtitle = entry.license)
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
    Screen {
        PageHeader(strings, entry.name, onBack, titleSize = 28.sp)
        Text(entry.license, fontSize = 16.sp, color = Muted)
        Card {
            Text(text ?: strings.licenseTextMissing, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

/** The Privacy policy: [Strings.privacySections], one card each. */
@Composable
fun PrivacyScreen(strings: Strings, onBack: () -> Unit) {
    Screen {
        PageHeader(strings, strings.privacyTitle, onBack, titleSize = 32.sp)
        Text(strings.privacyUpdated, fontSize = 15.sp, color = Muted)
        strings.privacySections.forEach { (title, text) ->
            Card {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(text, color = BodyText)
            }
        }
    }
}
