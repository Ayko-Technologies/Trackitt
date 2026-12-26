package com.ayko.trackitt.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayko.trackitt.domain.model.TransactionCategory
import com.ayko.trackitt.ui.theme.FrauncesFamily
import com.ayko.trackitt.ui.theme.TrackittBodyFamily
import com.ayko.trackitt.ui.theme.OnSurface
import com.ayko.trackitt.ui.theme.Primary
import com.ayko.trackitt.ui.theme.Secondary
import com.ayko.trackitt.ui.theme.Surface
import com.ayko.trackitt.ui.theme.SurfaceContainerHigh
import java.util.Locale

data class ChartCategory(
    val category: TransactionCategory,
    val total: Double,
)

@Composable
fun MonthChart(
    categories: List<ChartCategory>,
    totalFormatted: String,
    monthLabel: String = "APRIL",
    empty: Boolean = false,
    onCategoryTap: (TransactionCategory) -> Unit = {},
    /** Room under the bars, so floating buttons over the chart don't cover them. */
    barsBottomPadding: Dp = 100.dp,
    modifier: Modifier = Modifier,
) {
    val leadCategory = categories.firstOrNull()
    val leadBg = leadCategory?.category?.bgColor ?: SurfaceContainerHigh
    val cardBg = if (empty) SurfaceContainerHigh else leadBg.copy(alpha = 0.3f).compositeOver(Surface)
    val blobFg = if (empty) Secondary else leadBg.copy(alpha = 0.6f).compositeOver(Surface)

    val maxVal = remember(categories) { categories.maxOfOrNull { it.total } ?: 1.0 }

    Box(
        modifier = modifier
            .fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(cardBg),
        ) {
            ChartHeader(
                cardBg = cardBg,
                empty = empty,
                totalFormatted = totalFormatted,
                monthLabel = monthLabel,
            )

            Box(modifier = Modifier.weight(1f)) {
                if (!empty) Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 40.dp)
                        .size(240.dp),
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val path = Path().apply {
                            moveTo(0.20f * w, 0.47f * h)
                            cubicTo(0.13f * w, 0.30f * h, 0.30f * w, 0.10f * h, 0.53f * w, 0.13f * h)
                            cubicTo(0.77f * w, 0.17f * h, 0.93f * w, 0.37f * h, 0.90f * w, 0.60f * h)
                            cubicTo(0.87f * w, 0.83f * h, 0.60f * w, 0.93f * h, 0.40f * w, 0.87f * h)
                            cubicTo(0.20f * w, 0.80f * h, 0.27f * w, 0.63f * h, 0.20f * w, 0.47f * h)
                            close()
                        }
                        drawPath(path, blobFg, style = Fill)
                    }
                }

                if (empty) {
                    // A slow breath says "waiting"; with animations off it simply stays still.
                    val still = rememberReduceMotion()
                    val breathe = rememberInfiniteTransition(label = "breathe")
                    val ghostHeights = listOf(0.82f, 0.60f, 0.46f, 0.26f)

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        ghostHeights.forEachIndexed { i, h ->
                            val pulse by breathe.animateFloat(
                                initialValue = h,
                                targetValue = if (still) h else h - 0.06f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1800 + i * 200, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse,
                                ),
                                label = "ghost$i",
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(pulse)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Secondary),
                            )
                        }
                    }

                    val bobY by breathe.animateFloat(
                        initialValue = 0f,
                        targetValue = if (still) 0f else -8f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "bob",
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.graphicsLayer { translationY = bobY },
                        ) {
                            Text(
                                text = "Your transactions will show up here",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = (-0.1).sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Add one with +",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontFamily = TrackittBodyFamily,
                            )
                        }
                    }
                } else BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    // Bars widen to use the whole card on wide screens and scroll when there are too many.
                    val barWidth = ((maxWidth - 46.dp - 10.dp * (categories.size - 1)) / categories.size)
                        .coerceIn(BAR_WIDTH, MAX_BAR_WIDTH)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState())
                            .padding(start = 18.dp, end = 28.dp, top = 10.dp, bottom = barsBottomPadding),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        categories.forEachIndexed { index, cat ->
                            val fraction = (cat.total / maxVal).toFloat().coerceIn(0f, 1f)
                            val isLead = cat == categories.first()
                            val barBg = if (isLead) cat.category.fgColor else cat.category.bgColor
                            val iconColor = if (isLead) Color.White.copy(alpha = 0.7f) else cat.category.fgColor
                            val amountColor = if (isLead) Color.White else OnSurface

                            val animatedFraction by animateFloatAsState(
                                targetValue = fraction.coerceAtLeast(0.16f),
                                animationSpec = tween(
                                    durationMillis = 400,
                                    delayMillis = index * 60,
                                    easing = FastOutSlowInEasing,
                                ),
                                label = "barHeight$index",
                            )

                            Column(
                                modifier = Modifier
                                    .width(barWidth)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        // Small amounts still need room for the icon and the number.
                                        .heightIn(min = MIN_BAR_HEIGHT)
                                        .fillMaxHeight(animatedFraction)
                                        .scalePressEffect()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(barBg)
                                        .clickable { onCategoryTap(cat.category) }
                                        .padding(vertical = 14.dp),
                                ) {
                                    Icon(
                                        imageVector = cat.category.icon,
                                        contentDescription = cat.category.label,
                                        tint = iconColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = formatBarAmount(cat.total),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = (-0.4).sp,
                                        color = amountColor,
                                        fontFamily = FrauncesFamily,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartHeader(
    cardBg: Color,
    empty: Boolean,
    totalFormatted: String,
    monthLabel: String = "APRIL",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .background(Primary, RoundedCornerShape(8.dp)),
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.size(12.dp)) {
                val path = Path().apply {
                    moveTo(size.width / 2, 0f)
                    lineTo(size.width, size.height * 0.4f)
                    lineTo(size.width * 0.76f, size.height * 0.88f)
                    lineTo(size.width * 0.24f, size.height * 0.88f)
                    lineTo(0f, size.height * 0.4f)
                    close()
                }
                drawPath(path, cardBg, style = Fill)
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = "TRACKITT · ${monthLabel.uppercase()}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            color = Primary,
        )
        Spacer(Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Primary, CircleShape)
                .padding(start = 10.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
        ) {
            Text(
                text = if (empty) "READY" else "LIVE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = cardBg,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (empty) "0.00" else totalFormatted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = OnSurface,
                modifier = Modifier
                    .background(cardBg, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

private fun formatBarAmount(value: Double): String {
    return if (value >= 1000) {
        val thousands = value / 1000
        if (thousands >= 10 || thousands == thousands.toLong().toDouble()) {
            String.format(Locale.US, "%.0fk", thousands)
        } else {
            String.format(Locale.US, "%.1fk", thousands)
        }
    } else if (value == value.toLong().toDouble()) {
        String.format(Locale.US, "%.0f", value)
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

private val MIN_BAR_HEIGHT = 84.dp
private val BAR_WIDTH = 72.dp
private val MAX_BAR_WIDTH = 160.dp
