package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GradeColor

@Composable
fun ColorSwatch(
    color: GradeColor,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    if (color == GradeColor.CLEAR) {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(Color.White)
                .border(1.dp, Color.Black.copy(alpha = 0.45f), shape),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawLine(
                    color = Color(0xFFEF4444),
                    start = Offset(0f, this.size.height),
                    end = Offset(this.size.width, 0f),
                    strokeWidth = 2.5f,
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(color.composeColor)
                .border(1.dp, Color.Black.copy(alpha = 0.45f), shape),
        )
    }
}

@Composable
fun ColorPaletteBar(
    activeBrush: GradeColor?,
    onSelectBrush: (GradeColor?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.palette_instruction),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (activeBrush != null) {
                    "${stringResource(R.string.mode_brush_prefix)} ${activeBrush.shortTitle} (${activeBrush.shortSub})"
                } else {
                    stringResource(R.string.mode_popup)
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Popup mode chip
            BrushChip(
                selected = activeBrush == null,
                title = stringResource(R.string.brush_popup),
                subtitle = stringResource(R.string.brush_popup_sub),
                swatch = null,
                onClick = { onSelectBrush(null) },
                testTag = "brush_popup",
            )

            // Color chips
            GradeColor.entries.forEach { grade ->
                BrushChip(
                    selected = activeBrush == grade,
                    title = grade.shortTitle,
                    subtitle = grade.shortSub,
                    swatch = grade,
                    onClick = { onSelectBrush(grade) },
                    testTag = "brush_${grade.key}",
                )
            }
        }
    }
}

@Composable
private fun BrushChip(
    selected: Boolean,
    title: String,
    subtitle: String,
    swatch: GradeColor?,
    onClick: () -> Unit,
    testTag: String,
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .height(48.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (swatch != null) {
                ColorSwatch(color = swatch, size = 18.dp)
            } else {
                Icon(
                    imageVector = Icons.Outlined.TouchApp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
