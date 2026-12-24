package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.NexusTheme

@Composable
fun nexusBannerBrush(): Brush {
    val secondary = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
    val primary = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    return Brush.linearGradient(colors = listOf(secondary, primary))
}

@Composable
fun RangoliDotLatticeDivider(modifier: Modifier = Modifier) {
    val outlineColor = MaterialTheme.colorScheme.outline
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val primaryColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)

        drawLine(
            color = outlineColor.copy(alpha = 0.75f),
            start = Offset(0f, cy),
            end = Offset(cx - 56.dp.toPx(), cy),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dashEffect
        )
        drawLine(
            color = outlineColor.copy(alpha = 0.75f),
            start = Offset(cx + 56.dp.toPx(), cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dashEffect
        )

        val dotRadius = 2.dp.toPx()
        val smallDot = 1.5.dp.toPx()
        drawCircle(color = secondaryColor, radius = dotRadius, center = Offset(cx - 32.dp.toPx(), cy))
        drawCircle(color = primaryColor, radius = smallDot, center = Offset(cx - 18.dp.toPx(), cy - 3.5.dp.toPx()))
        drawCircle(color = primaryColor, radius = smallDot, center = Offset(cx - 18.dp.toPx(), cy + 3.5.dp.toPx()))

        rotate(degrees = 45f, pivot = Offset(cx, cy)) {
            val rectSize = 6.dp.toPx()
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(cx - rectSize / 2f, cy - rectSize / 2f),
                size = Size(rectSize, rectSize),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        drawCircle(color = primaryColor, radius = smallDot, center = Offset(cx + 18.dp.toPx(), cy - 3.5.dp.toPx()))
        drawCircle(color = primaryColor, radius = smallDot, center = Offset(cx + 18.dp.toPx(), cy + 3.5.dp.toPx()))
        drawCircle(color = secondaryColor, radius = dotRadius, center = Offset(cx + 32.dp.toPx(), cy))
    }
}

@Composable
fun KolamSymmetryArtwork(
    modifier: Modifier = Modifier,
    starStyle: Boolean = false
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val successColor = NexusTheme.extendedColors.success

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.4f

        drawCircle(
            color = primaryColor.copy(alpha = 0.7f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
        )

        if (starStyle) {
            val outer = r * 0.85f
            val inner = r * 0.36f
            val path = Path().apply {
                moveTo(cx, cy - outer)
                lineTo(cx + inner, cy - inner)
                lineTo(cx + outer, cy)
                lineTo(cx + inner, cy + inner)
                lineTo(cx, cy + outer)
                lineTo(cx - inner, cy + inner)
                lineTo(cx - outer, cy)
                lineTo(cx - inner, cy - inner)
                close()
            }
            drawPath(path = path, color = secondaryColor, style = Stroke(width = 1.5.dp.toPx()))
        } else {
            val side = r * 1.05f
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = secondaryColor,
                    topLeft = Offset(cx - side / 2f, cy - side / 2f),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            val innerSide = r * 0.78f
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(cx - innerSide / 2f, cy - innerSide / 2f),
                size = Size(innerSide, innerSide),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 1.3.dp.toPx())
            )
        }

        drawCircle(color = successColor, radius = r * 0.16f, center = Offset(cx, cy))
    }
}

@Composable
fun RangoliHeaderCluster(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier = modifier.size(width = 44.dp, height = 16.dp)) {
        val cy = size.height / 2f
        drawCircle(color = secondary, radius = 2.2.dp.toPx(), center = Offset(6.dp.toPx(), cy))
        drawCircle(color = primary, radius = 1.6.dp.toPx(), center = Offset(14.dp.toPx(), cy - 4.dp.toPx()))
        drawCircle(color = primary, radius = 1.6.dp.toPx(), center = Offset(14.dp.toPx(), cy + 4.dp.toPx()))
        rotate(45f, pivot = Offset(22.dp.toPx(), cy)) {
            drawRoundRect(
                color = primary,
                topLeft = Offset(19.dp.toPx(), cy - 3.dp.toPx()),
                size = Size(6.dp.toPx(), 6.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        drawCircle(color = primary, radius = 1.6.dp.toPx(), center = Offset(30.dp.toPx(), cy - 4.dp.toPx()))
        drawCircle(color = primary, radius = 1.6.dp.toPx(), center = Offset(30.dp.toPx(), cy + 4.dp.toPx()))
        drawCircle(color = secondary, radius = 2.2.dp.toPx(), center = Offset(38.dp.toPx(), cy))
    }
}

@Composable
fun AvatarImage(
    avatarKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    ringColor: Color? = null
) {
    val drawableRes = remember(avatarKey) {
        when (avatarKey.lowercase()) {
            "priya" -> R.drawable.avatar_priya
            "rohan" -> R.drawable.avatar_rohan
            "ananya" -> R.drawable.avatar_ananya
            "vikram" -> R.drawable.avatar_vikram
            else -> R.drawable.avatar_aarav
        }
    }

    val ringModifier = if (ringColor != null) {
        Modifier.border(2.dp, ringColor, CircleShape).padding(2.dp)
    } else {
        Modifier
    }

    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .then(ringModifier)
            .clip(CircleShape)
    )
}

@Composable
fun ContributionHeatmapCard(
    streakDays: Long,
    contributions90d: Long,
    modifier: Modifier = Modifier
) {
    val ext = NexusTheme.extendedColors
    val levels = remember(ext) {
        listOf(ext.heatmap0, ext.heatmap1, ext.heatmap2, ext.heatmap3, ext.heatmap4)
    }
    val cellLevels = remember(streakDays) {
        val totalCells = 52 * 7
        val streakCount = streakDays.toInt().coerceIn(0, 30)
        List(totalCells) { i ->
            when {
                i >= totalCells - streakCount -> if (i % 3 == 0) 4 else 3
                i > totalCells - 95 -> {
                    val seed = (i * 17 + 11) % 13
                    when {
                        seed < 5 -> 0
                        seed < 8 -> 1
                        seed < 11 -> 2
                        seed == 11 -> 3
                        else -> 4
                    }
                }
                else -> {
                    val seed = (i * 29 + 7) % 19
                    when {
                        seed < 13 -> 0
                        seed < 16 -> 1
                        seed < 18 -> 2
                        else -> 3
                    }
                }
            }
        }
    }
    val scrollState = rememberScrollState(initial = Int.MAX_VALUE)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Contribution Activity",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.textPrimary
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "$streakDays-day streak",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    listOf("M", "", "W", "", "F", "", "S").forEach { day ->
                        Box(modifier = Modifier.height(10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textSecondary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (week in 0 until 52) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (day in 0 until 7) {
                                val level = cellLevels[week * 7 + day]
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(levels[level])
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$contributions90d contributions in 90 days • $streakDays-day streak",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    levels.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}
