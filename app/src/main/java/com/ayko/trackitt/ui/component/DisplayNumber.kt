package com.ayko.trackitt.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayko.trackitt.ui.theme.FrauncesFamily
import com.ayko.trackitt.ui.theme.TrackittBodyFamily

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@Composable
fun DisplayNumber(
    value: Double,
    sizeSp: Float = 72f,
    showSign: Boolean = false,
    // Off where the number follows typing: rolling every keystroke would feel slow.
    roll: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val animate = roll && !reduceMotion
    // Which way the digits roll: up when the number grows, down when it shrinks.
    val last = remember { doubleArrayOf(value) }
    val rising = remember(value) { (value >= last[0]).also { last[0] = value } }

    val negative = value < 0
    val absValue = abs(value)
    val parts = String.format(Locale.US, "%.2f", absValue).split(".")
    val wholeFmt = NumberFormat.getNumberInstance(Locale.US).format(parts[0].toLong())
    val frac = parts[1]

    val prefixText = buildString {
        if (showSign) append(if (negative) "−" else "+")
        append("GH₵")
    }

    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier,
    ) {
        Text(
            text = prefixText,
            style = TextStyle(
                fontFamily = TrackittBodyFamily,
                fontWeight = FontWeight.Medium,
                fontSize = (sizeSp * 0.3f).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier
                .alignByBaseline()
                .padding(top = (sizeSp * 0.18f).dp),
        )
        RollingText(
            text = wholeFmt,
            animate = animate,
            rising = rising,
            style = TextStyle(
                fontFamily = FrauncesFamily,
                fontWeight = FontWeight.Normal,
                fontSize = sizeSp.sp,
                letterSpacing = (sizeSp * -0.03f).sp,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            modifier = Modifier
                .alignByBaseline()
                .padding(start = 4.dp),
        )
        RollingText(
            text = ".$frac",
            animate = animate,
            rising = rising,
            style = TextStyle(
                fontFamily = FrauncesFamily,
                fontWeight = FontWeight.Normal,
                fontSize = (sizeSp * 0.42f).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier
                .alignByBaseline()
                .padding(start = 2.dp),
        )
    }
}

/**
 * Each character rolls on its own when it changes, like a mechanical counter. Characters are
 * matched from the right, so units stay units when the number gains a digit.
 */
@Composable
private fun RollingText(
    text: String,
    animate: Boolean,
    rising: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    if (!animate) {
        Text(text = text, style = style, modifier = modifier)
        return
    }
    // Digits on screen from the start stay put; digits that arrive later roll in from blank.
    val mounted = remember { booleanArrayOf(false) }
    SideEffect { mounted[0] = true }
    // The sliding digits must not drag the baseline with them, so the line sits on an unmoving
    // copy of the text (measured, never drawn).
    Layout(
        content = {
            Text(text = text, style = style)
            Row {
                text.forEachIndexed { index, char ->
                    key(text.length - index) {
                        val state = remember { MutableTransitionState(if (mounted[0]) ' ' else char) }
                        state.targetState = char
                        rememberTransition(state, label = "digit").AnimatedContent(
                            transitionSpec = {
                                val dir = if (rising) 1 else -1
                                (slideInVertically(tween(220, easing = TrackittEaseOut)) { dir * it / 2 } + fadeIn(tween(160)))
                                    .togetherWith(slideOutVertically(tween(160, easing = TrackittEaseOut)) { -dir * it / 2 } + fadeOut(tween(100)))
                                    .using(SizeTransform(clip = true))
                            },
                        ) { c ->
                            Text(text = c.toString(), style = style)
                        }
                    }
                }
            }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val still = measurables[0].measure(loose)
        val rolling = measurables[1].measure(loose)
        layout(
            rolling.width,
            still.height,
            mapOf(FirstBaseline to still[FirstBaseline], LastBaseline to still[LastBaseline]),
        ) {
            rolling.place(0, 0)
        }
    }
}
