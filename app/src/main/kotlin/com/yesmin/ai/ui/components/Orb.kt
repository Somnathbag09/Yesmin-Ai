package com.yesmin.ai.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yesmin.ai.ui.theme.YesminBlue
import com.yesmin.ai.ui.theme.YesminCyan
import com.yesmin.ai.ui.theme.YesminPurple

/** Animated assistant avatar / voice visualizer. `level` (0..1) is the live mic level. */
@Composable
fun Orb(modifier: Modifier = Modifier, level: Float = 0f, active: Boolean = false, diameter: Dp = 200.dp) {
    val t = rememberInfiniteTransition(label = "orb")
    val pulse by t.animateFloat(
        initialValue = 0.96f, targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val spin by t.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "spin"
    )
    Canvas(modifier.size(diameter)) {
        val c = center
        val r = this.size.minDimension / 2f
        val scale = pulse + level * 0.15f
        drawCircle(
            brush = Brush.radialGradient(listOf(YesminCyan.copy(alpha = 0.35f), Color.Transparent), center = c, radius = r),
            radius = r * scale
        )
        rotate(spin, c) {
            drawArc(
                brush = Brush.sweepGradient(listOf(YesminPurple, YesminBlue, YesminCyan, YesminPurple), c),
                startAngle = 0f,
                sweepAngle = if (active) 300f else 220f,
                useCenter = false,
                style = Stroke(width = 6f, cap = StrokeCap.Round),
                topLeft = Offset(c.x - r * 0.8f, c.y - r * 0.8f),
                size = Size(r * 1.6f, r * 1.6f)
            )
        }
        val core = r * 0.55f * scale
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.9f), YesminCyan, YesminPurple, Color.Transparent),
                center = c, radius = core
            ),
            radius = core
        )
    }
}
