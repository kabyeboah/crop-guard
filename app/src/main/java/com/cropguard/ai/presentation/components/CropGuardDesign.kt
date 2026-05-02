package com.cropguard.ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.CropGuardShapes

/** Card style from HTML: background Surface, 1px border Border, radius 14dp.
 * Content is laid out in a [Column] so multiple children never overlap (unlike a raw [Box]).
 */
@Composable
fun CropGuardCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CropGuardColors.Surface)
            .border(1.dp, CropGuardColors.Border, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

/** Uppercase section label, muted, small. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = CropGuardColors.Muted,
        modifier = modifier
    )
}

/** Status badge: Diseased (red), Healthy (green), At Risk (warning). */
@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bg, textColor) = when (status.lowercase()) {
        "diseased" -> CropGuardColors.BadgeDiseasedBg to CropGuardColors.Error
        "healthy" -> CropGuardColors.BadgeHealthyBg to CropGuardColors.GreenXL
        "at risk", "warning" -> CropGuardColors.BadgeWarningBg to CropGuardColors.Warning
        "unclear" -> CropGuardColors.SurfaceVariant to CropGuardColors.Muted
        else -> CropGuardColors.SurfaceVariant to CropGuardColors.Muted
    }
    val label = when (status.lowercase()) {
        "diseased" -> "Diseased"
        "healthy" -> "Healthy"
        "at risk", "warning" -> "At Risk"
        "unclear" -> "Unclear"
        else -> status
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    )
}

/** Lime button: lime gradient, dark text (Open Camera style). */
@Composable
fun LimeButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CropGuardColors.Accent, CropGuardColors.LimeDark)
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = CropGuardColors.Background
        )
    }
}

/** Ghost button: transparent, muted text (Skip style). */
@Composable
fun GhostButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = CropGuardColors.Muted,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

/** Input field style from HTML: card bg, border, 8dp radius. */
@Composable
fun CropGuardTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    visualTransformation: VisualTransformation = VisualTransformation.None,
    label: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        label?.let {
            SectionLabel(text = it, modifier = Modifier.padding(bottom = 4.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CropGuardColors.Surface)
                .border(1.dp, CropGuardColors.Border, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = CropGuardColors.Muted
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = CropGuardColors.OnBackground),
                cursorBrush = SolidColor(CropGuardColors.GreenXL),
                visualTransformation = visualTransformation,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
