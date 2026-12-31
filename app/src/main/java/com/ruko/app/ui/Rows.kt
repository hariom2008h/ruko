package com.ruko.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.app.core.Strings

/** The Back button and the page title, the same on every page of the Settings tree. Call it first inside [Screen]. */
@Composable
fun PageHeader(strings: Strings, title: String, onBack: () -> Unit, titleSize: TextUnit = 36.sp) {
    PillButton(
        text = "← ${strings.back}",
        onClick = onBack,
        background = Color.Transparent,
        color = Ink,
        height = 48.dp,
        fontSize = 17.sp
    )
    Text(title, fontSize = titleSize, lineHeight = titleSize * 1.25f, fontWeight = FontWeight.ExtraBold)
}

/** A row that opens another page: title (and a quieter line under it), an optional value, and a "›". */
@Composable
fun NavRow(title: String, onClick: () -> Unit, value: String? = null, subtitle: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, fontSize = 15.sp, color = Muted)
        }
        if (value != null) Text(value, fontSize = 16.sp, color = Muted)
        Text("›", fontSize = 24.sp, color = Muted)
    }
}

/** A label on the left and its value on the right (Version, Package). */
@Composable
fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 16.sp, color = Muted)
        Text(
            value,
            Modifier
                .weight(1f)
                .padding(start = 12.dp),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}
