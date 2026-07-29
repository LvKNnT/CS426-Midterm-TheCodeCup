package com.LvKNnT.thecodecup.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.CupSize
import com.LvKNnT.thecodecup.data.model.IceLevel
import com.LvKNnT.thecodecup.data.model.PrepStyle
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyMuted
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText

/** Unselected icon-outline color — a visible mid-gray (Figma's own near-invisible tint reads as broken on-device). */
private val UnselectedGlyph = CoffeeNavy.copy(alpha = 0.35f)

/** Tile size shared by every boxed Style/Size option, so all tiles line up regardless of the glyph inside. */
private val TileSize = 40.dp

/**
 * Generic icon-toggle row used by Details' Style/Size/Ice selectors, matching Figma's icon-only
 * option glyphs (rather than text chips). Selected = filled navy glyph, unselected = mid-gray outline.
 * [selected] is nullable so a row can start with nothing chosen (e.g. Ice's "no preference" state).
 * When [enabled] is false the whole row is dimmed and non-interactive (e.g. Ice while Style = Hot).
 */
@Composable
fun <T> IconOptionRow(
    label: String,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable (option: T, isSelected: Boolean, tint: Color) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.4f),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CoffeeNavyText)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEach { option ->
                val isSelected = option == selected
                val tint = if (isSelected) CoffeeNavyText else UnselectedGlyph
                Box(
                    modifier = Modifier
                        .size(TileSize)
                        // Clip before clickable so the ripple is bounded by the same rounded
                        // shape as the tile background drawn inside — otherwise the ripple
                        // paints as a plain rectangle poking out past the tile's corners.
                        .clip(MaterialTheme.shapes.small)
                        .clickable(enabled = enabled) { onSelect(option) },
                    contentAlignment = Alignment.Center
                ) {
                    icon(option, isSelected, tint)
                }
            }
        }
    }
}

/** Rounded-tile background behind each Style/Size glyph — navy when selected, light gray otherwise —
 * so every option reads as a consistent, tappable swatch instead of a bare floating icon. */
@Composable
private fun IconTile(isSelected: Boolean, content: @Composable (iconTint: Color) -> Unit) {
    Box(
        modifier = Modifier
            .size(TileSize)
            .background(
                if (isSelected) CoffeeNavy else MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.shapes.small
            ),
        contentAlignment = Alignment.Center
    ) {
        content(if (isSelected) Color.White else CoffeeNavyMuted)
    }
}

/** Real Figma glyphs for the two prep styles — Hot (mug) and Iced (to-go cup), each in its own rounded
 * tile, scaled at one shared factor applied to each asset's own native Figma dimensions (28x26.6 /
 * 19.9x34) so Iced reads visibly taller than Hot exactly as in the source design. */
@Composable
fun StyleGlyph(style: PrepStyle, isSelected: Boolean, modifier: Modifier = Modifier) {
    val (res, dpSize) = when (style) {
        PrepStyle.HOT -> R.drawable.ic_style_hot to DpSize(20.dp, 19.dp)
        PrepStyle.ICED -> R.drawable.ic_style_iced to DpSize(14.2.dp, 24.2.dp)
    }
    IconTile(isSelected) { iconTint ->
        Icon(
            painter = painterResource(res),
            contentDescription = style.label,
            tint = iconTint,
            modifier = modifier.size(dpSize)
        )
    }
}

/** Real Figma cup-size glyphs, each in its own rounded tile, scaled to their true relative
 * proportions (small < medium < large) rather than a uniform box — the three source assets share
 * nearly the same aspect ratio, so forcing them into one bounding size made every size look identical. */
@Composable
fun SizeGlyph(cupSize: CupSize, isSelected: Boolean, modifier: Modifier = Modifier) {
    val (res, dpSize) = when (cupSize) {
        CupSize.SMALL -> R.drawable.ic_size_small to DpSize(9.7.dp, 12.5.dp)
        CupSize.MEDIUM -> R.drawable.ic_size_medium to DpSize(13.7.dp, 17.7.dp)
        CupSize.LARGE -> R.drawable.ic_size_large to DpSize(16.5.dp, 21.7.dp)
    }
    IconTile(isSelected) { iconTint ->
        Icon(
            painter = painterResource(res),
            contentDescription = cupSize.label,
            tint = iconTint,
            modifier = modifier.size(dpSize)
        )
    }
}

/**
 * Ice-cube cluster matching Figma exactly: LESS is a single cube, NORMAL is a diagonal pair, MORE is
 * a triangular pile of three (two on the bottom row, one centered on top) — not one toggling square.
 * Same rounded tile treatment as Style/Size so all three rows read as one consistent system.
 */
@Composable
fun IceGlyph(level: IceLevel, isSelected: Boolean, modifier: Modifier = Modifier) {
    val cube = 8f
    // Each cluster's container is sized to exactly match that cluster's own bounding box (no
    // leftover padding on one side), so IconTile's center-alignment lands on the visual center
    // of the cubes themselves rather than an asymmetrically-padded box around them.
    val (positions, containerSize) = when (level) {
        IceLevel.LESS -> listOf(Offset2(0f, 0f)) to DpSize(cube.dp, cube.dp)
        IceLevel.NORMAL -> listOf(Offset2(0f, 5f), Offset2(5f, 0f)) to DpSize(13.dp, 13.dp)
        IceLevel.MORE -> listOf(Offset2(0f, 10f), Offset2(12f, 10f), Offset2(6f, 0f)) to DpSize(20.dp, 18.dp)
    }
    IconTile(isSelected) { iconTint ->
        Box(modifier = modifier.size(containerSize)) {
            positions.forEach { (x, y) ->
                IceCube(
                    tint = iconTint,
                    filled = isSelected,
                    modifier = Modifier
                        .size(cube.dp)
                        .offset(x.dp, y.dp)
                )
            }
        }
    }
}

private data class Offset2(val x: Float, val y: Float)

@Composable
private fun IceCube(tint: Color, filled: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val corner = CornerRadius(1.5.dp.toPx())
        if (filled) {
            drawRoundRect(color = tint, cornerRadius = corner)
        } else {
            drawRoundRect(color = tint, style = Stroke(width = 1.4.dp.toPx()), cornerRadius = corner)
        }
    }
}
