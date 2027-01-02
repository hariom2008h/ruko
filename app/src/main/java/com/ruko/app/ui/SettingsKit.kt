package com.ruko.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.R
import com.ruko.app.core.Logo

// The pieces of the Settings pages. Every number here is copied from the design canvas (390 wide boards):
// page padding 24 / 20, 20 between the parts, cards with a 1 dp border and a 20 dp corner, rows 56 high, and so on.

// ---------------------------------------------------------------------------------------------
// Icons
// ---------------------------------------------------------------------------------------------

/** The line icons of the design (24 x 24 drawing, round ends). */
enum class RIcon { APPEARANCE, PERMISSIONS, DETECT, INFO, HOW, COPY, LICENSE, CHEVRON, BACK, CHECK, MINUS }

private sealed class Op {
    class Circle(val cx: Float, val cy: Float, val r: Float) : Op()
    class Box(val x: Float, val y: Float, val w: Float, val h: Float, val r: Float) : Op()
    class P(val d: String, val fill: Boolean = false) : Op()
}

private val iconShapes: Map<RIcon, List<Op>> = mapOf(
    RIcon.APPEARANCE to listOf(Op.Circle(12f, 12f, 9f), Op.P("M12 3a9 9 0 0 1 0 18z", fill = true)),
    RIcon.PERMISSIONS to listOf(Op.P("M12 3l7 3v5.5c0 4.4-3 8-7 9.5-4-1.5-7-5.1-7-9.5V6z")),
    RIcon.DETECT to listOf(Op.Circle(11f, 11f, 6.5f), Op.P("M16 16l4.5 4.5")),
    RIcon.INFO to listOf(Op.Circle(12f, 12f, 9f), Op.P("M12 11v5.5"), Op.P("M12 7.6v.1")),
    RIcon.HOW to listOf(
        Op.Circle(12f, 12f, 9f),
        Op.P("M9.5 9.6a2.6 2.6 0 1 1 3.7 2.3c-.8.4-1.2.9-1.2 1.8"),
        Op.P("M12 17v.1")
    ),
    RIcon.COPY to listOf(
        Op.Box(8f, 8f, 12f, 12f, 2f),
        Op.P("M16 8V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h2")
    ),
    RIcon.LICENSE to listOf(Op.P("M7 3h7l5 5v13H7z"), Op.P("M14 3v5h5")),
    RIcon.CHEVRON to listOf(Op.P("M9 5l7 7-7 7")),
    RIcon.BACK to listOf(Op.P("M15 5l-7 7 7 7")),
    RIcon.CHECK to listOf(Op.P("M5 12.5l4.5 4.5L19 7.5")),
    RIcon.MINUS to listOf(Op.P("M6 12h12"))
)

@Composable
fun RukoIcon(
    icon: RIcon,
    modifier: Modifier = Modifier,
    color: Color = Ink,
    iconSize: Dp = 24.dp,
    strokeWidth: Float = 1.8f
) {
    val ops = remember(icon) {
        iconShapes.getValue(icon).map { op ->
            op to if (op is Op.P) PathParser().parsePathString(op.d).toPath() else Path()
        }
    }
    Canvas(modifier.size(iconSize)) {
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(size.width / 24f, pivot = Offset.Zero) {
            ops.forEach { (op, path) ->
                when (op) {
                    is Op.Circle -> drawCircle(color, op.r, Offset(op.cx, op.cy), style = stroke)
                    is Op.Box -> drawRoundRect(
                        color, Offset(op.x, op.y), Size(op.w, op.h), CornerRadius(op.r, op.r), style = stroke
                    )
                    is Op.P -> drawPath(path, color, style = if (op.fill) Fill else stroke)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Header, labels, cards
// ---------------------------------------------------------------------------------------------

/** The round Back button and the title next to it. Call it first inside [Screen]. */
@Composable
fun BackHeader(title: String, backLabel: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(CardBg)
                .border(1.dp, Line, CircleShape)
                .clickable(role = Role.Button, onClick = onBack)
                .semantics { contentDescription = backLabel },
            contentAlignment = Alignment.Center
        ) {
            RukoIcon(RIcon.BACK, iconSize = 22.dp, strokeWidth = 2.4f)
        }
        Text(title, Modifier.weight(1f), fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text, Modifier.padding(start = 4.dp), fontSize = 15.sp, lineHeight = 20.sp, color = Muted)
}

/** A label and what goes under it (10 apart). */
@Composable
fun Section(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(label)
        content()
    }
}

/** The card of the design: white (dark: deep green), 1 dp border, 20 dp corner. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    gap: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardBg)
            .border(1.dp, Line, shape)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content
    )
}

/** Several rows in one card, with thin lines between them: put [RowDivider] between the rows. */
@Composable
fun RowGroup(content: @Composable ColumnScope.() -> Unit) {
    Panel(padding = PaddingValues(0.dp), gap = 0.dp, content = content)
}

@Composable
fun RowDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 56.dp, end = 16.dp)
            .height(1.dp)
            .background(Line)
    )
}

/** A row that opens another page: icon, label, an optional quiet value, and a chevron. */
@Composable
fun LinkRow(icon: RIcon, label: String, onClick: () -> Unit, value: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RukoIcon(icon)
        Text(label, Modifier.weight(1f), fontSize = 16.sp, lineHeight = 22.sp)
        if (value != null) Text(value, fontSize = 15.sp, color = Muted)
        RukoIcon(RIcon.CHEVRON, color = Muted, iconSize = 18.dp, strokeWidth = 2f)
    }
}

/** A [LinkRow] alone in its own card (Appearance, Permissions, Detection tools). */
@Composable
fun LinkCard(icon: RIcon, label: String, onClick: () -> Unit, value: String? = null) {
    Panel(padding = PaddingValues(0.dp), gap = 0.dp) { LinkRow(icon, label, onClick, value) }
}

/** A row with a name and a value at the right, no chevron (Package). */
@Composable
fun ValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(label, fontSize = 16.sp, lineHeight = 22.sp)
        Text(value, Modifier.weight(1f), fontSize = 15.sp, color = Muted, textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

/** A row of the licenses list: a name, the license under it, and a chevron. */
@Composable
fun TwoLineRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 14.sp, lineHeight = 20.sp, color = Muted)
        }
        RukoIcon(RIcon.CHEVRON, color = Muted, iconSize = 18.dp, strokeWidth = 2f)
    }
}

/** Intro text under a title: 16 sp, quiet. */
@Composable
fun IntroText(text: String) {
    Text(text, fontSize = 16.sp, lineHeight = 24.sp, color = Muted)
}

/** A quiet note in a card, with an info icon (the bottom of Permissions). */
@Composable
fun NoteCard(text: String) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardBg)
            .border(1.dp, Line, shape)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        RukoIcon(RIcon.INFO, color = Muted)
        Text(text, Modifier.weight(1f), fontSize = 15.sp, lineHeight = 22.sp, color = Muted)
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons, switch, pill
// ---------------------------------------------------------------------------------------------

/** The two buttons inside a card: orange [primary] for the step that is still to do, outlined otherwise. */
@Composable
fun ActionButton(text: String, onClick: () -> Unit, primary: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    var look = modifier.clip(shape)
    look = if (primary) look.background(Orange) else look.border(1.5.dp, Muted, shape)
    Box(
        modifier = look
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 16.sp,
            color = if (primary) OnOrange else Ink,
            fontWeight = if (primary) FontWeight.ExtraBold else FontWeight.SemiBold
        )
    }
}

/** The "on / off" pill of a permission. */
@Composable
fun StatusPill(on: Boolean, onLabel: String, offLabel: String) {
    val c = LocalRuko.current
    val bg = if (on) c.okBg else c.offBg
    val fg = if (on) c.okFg else c.offFg
    Row(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(start = 10.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        RukoIcon(if (on) RIcon.CHECK else RIcon.MINUS, color = fg, iconSize = 14.dp, strokeWidth = 2.6f)
        Text(if (on) onLabel else offLabel, fontSize = 14.sp, color = fg, fontWeight = FontWeight.SemiBold)
    }
}

/** The switch of the design: 52 x 32, orange track when on, a white round thumb. */
@Composable
fun RukoSwitch(checked: Boolean) {
    Box(
        Modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (checked) Orange else LocalRuko.current.switchOff)
    ) {
        Box(
            Modifier
                .padding(start = if (checked) 23.dp else 3.dp, top = 3.dp)
                .size(26.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/**
 * A card with a title, a switch and a description (Notification). [extra] is shown under the description,
 * for example the "permission denied" note.
 */
@Composable
fun SwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    Panel(gap = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
                .heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, Modifier.weight(1f), fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
            RukoSwitch(checked)
        }
        Text(description, fontSize = 15.sp, lineHeight = 22.sp, color = Muted)
        extra()
    }
}

/**
 * One permission: name, (optionally) an on / off pill, what it is for, and the buttons.
 * [status] null means no pill (the Xiaomi extras have none).
 */
@Composable
fun PermissionCard(
    title: String,
    status: Boolean?,
    onLabel: String,
    offLabel: String,
    text: String,
    buttons: @Composable ColumnScope.() -> Unit
) {
    Panel(gap = 10.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, Modifier.weight(1f), fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
            if (status != null) StatusPill(status, onLabel, offLabel)
        }
        Text(text, fontSize = 15.sp, lineHeight = 22.sp, color = Muted)
        buttons()
    }
}

// ---------------------------------------------------------------------------------------------
// Appearance: segmented control and logo cards
// ---------------------------------------------------------------------------------------------

/** Three (or so) choices in one row, the chosen one raised (Color scheme, Language). */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = LocalRuko.current
    Panel(padding = PaddingValues(6.dp), gap = 0.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(c.segment)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val on = index == selected
                val shape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(shape)
                        .background(if (on) c.segmentOn else Color.Transparent)
                        .border(1.dp, if (on) c.segmentOnLine else Color.Transparent, shape)
                        .selectable(selected = on, role = Role.RadioButton) { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        fontSize = 15.sp,
                        color = if (on) Ink else Muted,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun logoRes(logo: Logo, dark: Boolean): Int = when (logo) {
    Logo.A -> if (dark) R.drawable.ic_logo_a_dark else R.drawable.ic_logo_a_light
    Logo.B -> if (dark) R.drawable.ic_logo_b_dark else R.drawable.ic_logo_b_light
    Logo.C -> if (dark) R.drawable.ic_logo_c_dark else R.drawable.ic_logo_c_light
    Logo.D -> if (dark) R.drawable.ic_logo_d_dark else R.drawable.ic_logo_d_light
    Logo.E -> if (dark) R.drawable.ic_logo_e_dark else R.drawable.ic_logo_e_light
}

/**
 * A logo as it looks on the launcher: the light variant is on an orange tile, the dark variant on an ink tile.
 * The drawing is 108 wide and the launcher shows only the middle 72, so it is enlarged by 1.5 and cut by the tile.
 */
@Composable
fun LogoTile(logo: Logo, dark: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(percent = 26)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (dark) InkFixed else Orange)
            .border(1.dp, LocalRuko.current.tileLine, shape)
    ) {
        Image(
            painter = painterResource(logoRes(logo, dark)),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .scale(1.5f)
        )
    }
}

/** One logo with its light and dark variants, its name, and a tick when it is the chosen one. */
@Composable
fun LogoCard(logo: Logo, name: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(CardBg)
            .border(2.dp, if (selected) Orange else Line, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LogoTile(logo, dark = false, modifier = Modifier.weight(1f, fill = false).widthIn(max = 64.dp).aspectRatio(1f))
            LogoTile(logo, dark = true, modifier = Modifier.weight(1f, fill = false).widthIn(max = 64.dp).aspectRatio(1f))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(name, Modifier.weight(1f), fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            if (selected) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Orange),
                    contentAlignment = Alignment.Center
                ) {
                    RukoIcon(RIcon.CHECK, color = InkFixed, iconSize = 14.dp, strokeWidth = 3f)
                }
            }
        }
    }
}

/** The logos in two columns. */
@Composable
fun LogoGrid(names: List<String>, selected: Logo, onSelect: (Logo) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Logo.entries.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { logo ->
                    LogoCard(
                        logo = logo,
                        name = names.getOrElse(logo.ordinal) { logo.name },
                        selected = logo == selected,
                        onClick = { onSelect(logo) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
