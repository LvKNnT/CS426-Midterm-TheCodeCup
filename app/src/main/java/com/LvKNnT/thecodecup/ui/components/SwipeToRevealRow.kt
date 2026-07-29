package com.LvKNnT.thecodecup.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Swipe the row left to reveal a single action button underneath; the row itself is never dismissed
 * by the gesture — the action only fires when the revealed button is tapped. Snaps open/closed on
 * drag release. Reused by the cart (delete) and ongoing orders (confirm received).
 */
@Composable
fun SwipeToRevealRow(
    onAction: () -> Unit,
    background: Color,
    modifier: Modifier = Modifier,
    revealWidth: Dp = 72.dp,
    icon: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val revealPx = with(LocalDensity.current) { revealWidth.toPx() }
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                // Clip before background/clickable so both the fill and the ripple/hover are
                // bounded by these exact rounded corners — otherwise the ripple paints as a
                // plain rectangle poking out past the card's rounded edge.
                .clip(MaterialTheme.shapes.medium)
                .background(background)
                // The whole revealed strip is the tap target, not just the small icon inside it —
                // easier to hit than aiming for the icon after swiping.
                .clickable {
                    scope.launch { offsetX.animateTo(0f) }
                    onAction()
                }
                .padding(end = 16.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            icon()
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, delta ->
                            scope.launch { offsetX.snapTo((offsetX.value + delta).coerceIn(-revealPx, 0f)) }
                        },
                        onDragEnd = {
                            val target = if (offsetX.value < -revealPx / 2) -revealPx else 0f
                            scope.launch { offsetX.animateTo(target) }
                        }
                    )
                }
        ) {
            content()
        }
    }
}
