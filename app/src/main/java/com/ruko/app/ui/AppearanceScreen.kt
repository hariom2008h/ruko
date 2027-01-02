package com.ruko.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.ruko.app.core.ColorChoice
import com.ruko.app.core.Language
import com.ruko.app.core.Logo
import com.ruko.app.core.Strings

/** Color scheme, Language and Logo, as in the design. Each choice is saved at once. */
@Composable
fun AppearanceScreen(
    strings: Strings,
    colorChoice: ColorChoice,
    onColorChoice: (ColorChoice) -> Unit,
    language: Language,
    onLanguage: (Language) -> Unit,
    logo: Logo,
    onLogo: (Logo) -> Unit,
    onBack: () -> Unit
) {
    Screen(sidePadding = 20.dp, gap = 20.dp) {
        BackHeader(strings.appearanceTitle, strings.back, onBack)

        Section(strings.colorSchemeLabel) {
            Segmented(
                options = listOf(strings.colorSystem, strings.colorLight, strings.colorDark),
                selected = colorChoice.ordinal,
                onSelect = { onColorChoice(ColorChoice.entries[it]) }
            )
        }

        Section(strings.language) {
            Segmented(
                options = Language.entries.map { it.label },
                selected = language.ordinal,
                onSelect = { onLanguage(Language.entries[it]) }
            )
        }

        Section(strings.logoLabel) {
            LogoGrid(strings.logoNames, logo, onLogo)
        }
    }
}
