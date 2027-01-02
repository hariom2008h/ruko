package com.ruko.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.ColorChoice
import com.ruko.app.core.Language

/**
 * Every color of the app, in a light and a dark set (the dark values are the ones of the design canvas).
 * The names below (Ink, Paper, Muted, ...) read the set in use, so they can only be used inside a composable.
 */
@Immutable
class RukoColors(
    val dark: Boolean,
    /** The page background. */
    val paper: Color,
    /** The background of a card. */
    val card: Color,
    /** Borders and dividers. */
    val line: Color,
    /** The strong color: text, outlines, filled buttons. */
    val ink: Color,
    /** Text on a filled [ink] button. */
    val onInk: Color,
    val body: Color,
    val muted: Color,
    val emptySlot: Color,
    /** The dark panel (Home "you stopped" card, the "service is off" banner). */
    val hero: Color,
    val greenText: Color,
    val dangerText: Color,
    val segment: Color,
    val segmentOn: Color,
    val segmentOnLine: Color,
    val switchOff: Color,
    val num: Color,
    val code: Color,
    val tileLine: Color,
    val okBg: Color,
    val okFg: Color,
    val offBg: Color,
    val offFg: Color
)

private val LightColors = RukoColors(
    dark = false,
    paper = Color(0xFFF2F4F1), card = Color(0xFFFFFFFF), line = Color(0xFFE3E8E4),
    ink = Color(0xFF15211C), onInk = Color(0xFFFFFFFF),
    body = Color(0xFF3E4B44), muted = Color(0xFF55635B), emptySlot = Color(0xFFD5DCD6),
    hero = Color(0xFF15211C), greenText = Color(0xFF1F6B45), dangerText = Color(0xFFB3261E),
    segment = Color(0xFFEAEEEA), segmentOn = Color(0xFFFFFFFF), segmentOnLine = Color(0xFFD5DCD6),
    switchOff = Color(0xFFC3CCC6), num = Color(0xFFEAEEEA), code = Color(0xFFF7F9F7), tileLine = Color(0xFFD5DCD6),
    okBg = Color(0xFFE1F0E7), okFg = Color(0xFF1F6B45), offBg = Color(0xFFFDE6DC), offFg = Color(0xFFA63A0C)
)

private val DarkColors = RukoColors(
    dark = true,
    paper = Color(0xFF0E1512), card = Color(0xFF17231E), line = Color(0xFF2A3832),
    ink = Color(0xFFF2F4F1), onInk = Color(0xFF0E1512),
    body = Color(0xFFD3DBD6), muted = Color(0xFFB9C4BE), emptySlot = Color(0xFF3A4C43),
    hero = Color(0xFF22322B), greenText = Color(0xFF8FD5AE), dangerText = Color(0xFFFF8A80),
    segment = Color(0xFF0E1512), segmentOn = Color(0xFF22322B), segmentOnLine = Color(0xFF3A4C43),
    switchOff = Color(0xFF3A4C43), num = Color(0xFF22322B), code = Color(0xFF101A16), tileLine = Color(0xFF3A4C43),
    okBg = Color(0xFF1E3A2C), okFg = Color(0xFF8FD5AE), offBg = Color(0xFF3B2218), offFg = Color(0xFFFFB596)
)

val LocalRuko = staticCompositionLocalOf { LightColors }

// Same in both looks.
val Orange = Color(0xFFFF5A1F)
val OrangeLight = Color(0xFFFF7A45)
val MutedOnInk = Color(0xFFB9C4BE)
val Green = Color(0xFF1F6B45)
/** The dark ink that stays dark in both looks: text on orange, the dark logo tile. */
val InkFixed = Color(0xFF15211C)
/** Text on an orange button: always the dark ink, in both looks. */
val OnOrange = InkFixed
/** Text on the [Hero] panel. */
val HeroText = Color(0xFFF2F4F1)

val Ink: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.ink
val OnInk: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.onInk
val Paper: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.paper
val CardBg: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.card
val Line: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.line
val BodyText: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.body
val Muted: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.muted
val EmptySlot: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.emptySlot
val Hero: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.hero
val GreenText: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.greenText
val DangerText: Color @Composable @ReadOnlyComposable get() = LocalRuko.current.dangerText

@Composable
fun RukoTheme(choice: ColorChoice = ColorChoice.SYSTEM, content: @Composable () -> Unit) {
    val dark = choice.isDark(isSystemInDarkTheme())
    val colors = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.ink,
            onPrimary = colors.onInk,
            background = colors.paper,
            onBackground = colors.ink,
            surface = colors.card,
            onSurface = colors.ink,
            onSurfaceVariant = colors.muted
        )
    } else {
        lightColorScheme(
            primary = colors.ink,
            onPrimary = colors.onInk,
            background = colors.paper,
            onBackground = colors.ink,
            surface = colors.card,
            onSurface = colors.ink
        )
    }
    CompositionLocalProvider(LocalRuko provides colors) {
        MaterialTheme(typography = RukoTypography, colorScheme = scheme) {
            Surface(color = colors.paper, contentColor = colors.ink, content = content)
        }
    }
}

/** Shows [content] with the light colors, even when the app is dark (for the orange stop screen). */
@Composable
fun LightLook(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRuko provides LightColors) {
        Surface(color = LightColors.paper, contentColor = LightColors.ink, content = content)
    }
}

/** A scrolling screen with one group at the top and one pinned to the bottom. */
@Composable
fun Screen(
    modifier: Modifier = Modifier,
    background: Color = Paper,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    // The Settings pages of the design have 20 dp at the sides and 20 dp between the parts.
    sidePadding: Dp = 24.dp,
    gap: Dp = 16.dp,
    bottom: @Composable ColumnScope.() -> Unit = {},
    top: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .then(modifier)
            .background(background)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = sidePadding, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap),
                horizontalAlignment = horizontalAlignment,
                content = top
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = bottom
            )
        }
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = Ink,
    color: Color = OnInk,
    border: BorderStroke? = null,
    height: Dp = 52.dp,
    fontSize: TextUnit = 18.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    textDecoration: TextDecoration? = null,
    enabled: Boolean = true,
    disabledAlpha: Float = 0.45f
) {
    // The round end is half the button's usual height, not "half of whatever height it ends up with":
    // a label that wraps to a second line makes the button a rounded rectangle, not a bulging circle over the words.
    val shape = RoundedCornerShape(height / 2)
    var look = modifier
        .alpha(if (enabled) 1f else disabledAlpha)
        .clip(shape)
        .background(background)
    if (border != null) look = look.border(border, shape)
    Box(
        modifier = look
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = height)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textDecoration = textDecoration,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBg)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
fun LanguagePicker(selected: Language, onSelect: (Language) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Language.entries.forEach { language ->
            val on = language == selected
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (on) Ink else Color.Transparent)
                    .border(2.dp, Ink, shape)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(language) }
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(language.label, color = if (on) OnInk else Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}
