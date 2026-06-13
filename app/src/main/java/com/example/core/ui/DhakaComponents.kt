package com.example.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlin.math.sin

/**
 * Programmatic Dhaka Fabric Pattern Canvas background or border.
 * Draws traditional Nepali Dhaka diamond/zigzag stripes using traditional colors.
 */
@Composable
fun DhakaPatternBackground(
    modifier: Modifier = Modifier,
    alpha: Float = 0.15f
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val stepX = 40f
        val stepY = 25f
        
        // Traditional colors
        val red = KathmanduCrimson.copy(alpha = alpha)
        val black = Color(0xFF1E1E1E).copy(alpha = alpha)
        val yellow = TiharMarigold.copy(alpha = alpha)
        val green = Color(0xFF2E7D32).copy(alpha = alpha)
        
        var y = 0f
        var row = 0
        while (y < height) {
            val color = when (row % 4) {
                0 -> red
                1 -> black
                2 -> yellow
                else -> green
            }
            
            val path = Path()
            var x = 0f
            var up = true
            path.moveTo(0f, y + stepY)
            
            while (x < width) {
                val nextY = if (up) y else y + stepY * 1.5f
                path.lineTo(x + stepX, nextY)
                x += stepX
                up = !up
            }
            path.lineTo(width, height)
            path.lineTo(0f, height)
            path.close()
            
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 4f)
            )
            
            y += stepY * 1.8f
            row++
        }
    }
}

/**
 * Elegant Dhaka Fabric Border that can frame custom cards.
 */
@Composable
fun DhakaBorderPane(
    modifier: Modifier = Modifier,
    borderWidth: Dp = 6.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Draw Dhaka border lines
        Canvas(modifier = Modifier.matchParentSize()) {
            val thickness = borderWidth.toPx()
            val w = size.width
            val h = size.height
            
            // Draw four borders with Dhaka colored stripes
            val colors = listOf(KathmanduCrimson, TiharMarigold, Color(0xFF2E7D32), Color.Black)
            
            // Outer rectangle
            drawRect(
                color = KathmanduCrimson,
                topLeft = Offset(0f, 0f),
                size = Size(w, h),
                style = Stroke(width = thickness)
            )
            
            // Draw small diagonal stitches inside the border for that real Dhaka weaving look
            var i = 0f
            while (i < w) {
                drawLine(
                    color = colors[(i / 30).toInt() % colors.size],
                    start = Offset(i, 0f),
                    end = Offset(i + 15f, thickness),
                    strokeWidth = 3f
                )
                drawLine(
                    color = colors[(i / 30).toInt() % colors.size],
                    start = Offset(i, h - thickness),
                    end = Offset(i + 15f, h),
                    strokeWidth = 3f
                )
                i += 30f
            }
            
            var j = 0f
            while (j < h) {
                drawLine(
                    color = colors[(j / 30).toInt() % colors.size],
                    start = Offset(0f, j),
                    end = Offset(thickness, j + 15f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = colors[(j / 30).toInt() % colors.size],
                    start = Offset(w - thickness, j),
                    end = Offset(w, j + 15f),
                    strokeWidth = 3f
                )
                j += 30f
            }
        }
        
        Box(modifier = Modifier.padding(borderWidth + 8.dp)) {
            content()
        }
    }
}

/**
 * Panoramic majestic mountain landscape with layers representing Everest / Annapurna sunrise,
 * topped with colorful prayer flags.
 */
@Composable
fun HimalayanSkyBanner(
    modifier: Modifier = Modifier,
    titleText: String = "HIMALAYA BOARD",
    subtitleText: String = "Nepali Board Game Compendium"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "flutter")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1B2A), // Midnight
                        Color(0xFF1B4965), // Indigo Dawn
                        Color(0xFFF15B50)  // Golden Himalayan Dawn light
                    )
                )
            )
    ) {
        // Draw layered mountains and flying birds
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            
            // Ambient sun rising behind peaks
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF176).copy(alpha = 0.8f), Color.Transparent),
                    center = Offset(w * 0.7f, h * 0.5f),
                    radius = 200f
                ),
                radius = 200f,
                center = Offset(w * 0.7f, h * 0.5f)
            )

            // Back Peaks (Annapurna Light Slate)
            val pathBack = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.15f, h * 0.4f)
                lineTo(w * 0.35f, h * 0.65f)
                lineTo(w * 0.65f, h * 0.3f)
                lineTo(w * 0.85f, h * 0.5f)
                lineTo(w, h * 0.25f)
                lineTo(w, h)
                close()
            }
            drawPath(pathBack, Color(0x3BBDD4E7))

            // Front Peaks (Everest snow shadow)
            val pathFront = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.25f, h * 0.5f)
                lineTo(w * 0.5f, h * 0.42f)
                lineTo(w * 0.75f, h * 0.6f)
                lineTo(w * 0.9f, h * 0.45f)
                lineTo(w, h * 0.55f)
                lineTo(w, h)
                close()
            }
            drawPath(pathFront, Color(0xFF1B4965).copy(alpha = 0.6f))
            
            // Draw snow caps overlay on peaks
            val snowCap1 = Path().apply {
                moveTo(w * 0.5f, h * 0.42f)
                lineTo(w * 0.46f, h * 0.48f)
                lineTo(w * 0.54f, h * 0.49f)
                close()
            }
            drawPath(snowCap1, Color.White.copy(alpha = 0.8f))
            
            val snowCap2 = Path().apply {
                moveTo(w * 0.25f, h * 0.5f)
                lineTo(w * 0.21f, h * 0.55f)
                lineTo(w * 0.29f, h * 0.56f)
                close()
            }
            drawPath(snowCap2, Color.White.copy(alpha = 0.8f))

            // Draw strings and prayer flags at the top
            drawPrayerFlags(w, h, waveOffset)
        }

        // Layer overlay for brand title & logo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterStart)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TiharMarigold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Central Logo circular display
            Image(
                painter = painterResource(id = com.example.R.drawable.img_himalaya_logo),
                contentDescription = "Himalaya Board Logo",
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, TiharMarigold, CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

/**
 * Draw animated prayer flags hanging between peaks.
 * Yellow, Green, Blue, White, Red flags.
 */
private fun DrawScope.drawPrayerFlags(width: Float, height: Float, waveOffset: Float) {
    val flagColors = listOf(
        Color(0xFF0288D1), // Blue (sky)
        Color.White,       // White (air/clouds)
        Color(0xFFD32F2F), // Red (fire)
        Color(0xFF2E7D32), // Green (water)
        Color(0xFFFFA000)  // Yellow (earth)
    )

    val segmentOffset = width / 12f
    val waveAmplitude = 12f
    
    // Draw string line
    val linePath = Path()
    linePath.moveTo(0f, 25f)
    for (i in 0..12) {
        val x = i * segmentOffset
        val y = 25f + sin(i * 0.5f + waveOffset) * waveAmplitude
        if (i == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
    }
    drawPath(linePath, Color.White.copy(alpha = 0.4f), style = Stroke(width = 2f))

    // Draw individual decorative flapping triangle/rectangle flags
    for (i in 0 until 12) {
        val xBefore = i * segmentOffset
        val yBefore = 25f + sin(i * 0.5f + waveOffset) * waveAmplitude
        val xAfter = (i + 1) * segmentOffset
        val yAfter = 25f + sin((i + 1) * 0.5f + waveOffset) * waveAmplitude
        
        val flagColor = flagColors[i % flagColors.size]
        
        // Draw hanging rectangle flag
        val flagPath = Path().apply {
            moveTo(xBefore + 2f, yBefore)
            lineTo(xAfter - 2f, yAfter)
            lineTo(xAfter - 2f, yAfter + 35f + sin(i + waveOffset) * 6f)
            lineTo(xBefore + 2f, yBefore + 35f + sin(i + 1f + waveOffset) * 6f)
            close()
        }
        drawPath(flagPath, flagColor.copy(alpha = 0.85f))
        
        // Draw Tibetan print stamp marks inside flags (fine horizontal lines)
        drawLine(
            color = Color.Black.copy(alpha = 0.15f),
            start = Offset(xBefore + 6f, yBefore + 10f),
            end = Offset(xAfter - 6f, yAfter + 10f),
            strokeWidth = 2f
        )
        drawLine(
            color = Color.Black.copy(alpha = 0.15f),
            start = Offset(xBefore + 6f, yBefore + 20f),
            end = Offset(xAfter - 6f, yAfter + 20f),
            strokeWidth = 2f
        )
    }
}
