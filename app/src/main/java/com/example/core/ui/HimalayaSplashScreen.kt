package com.example.core.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HimalayaSplashScreen(
    onTimeout: () -> Unit
) {
    // Autostart timer for transition
    LaunchedEffect(Unit) {
        delay(3200)
        onTimeout()
    }

    // Entering and breathing animation transitions
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    
    // Rotation of background sun rays
    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sun_rays"
    )

    // Breathing glow animation
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    // Entering scaling effect of the main logo on load
    var startAnim by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        startAnim = true
    }
    val logoScale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    // Prayer flags flutter offset
    val flutterOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flutter"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070F1A), // Extreme Midnight Blue
                        Color(0xFF0F1B2E), // Rich Slate-Navy
                        Color(0xFF1B2E47)  // Mountain Blue
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // LAYER 1: Rotating Golden Sun Rays in background
        Canvas(
            modifier = Modifier
                .size(450.dp)
                .rotate(rayRotation)
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            val rayCount = 18
            val maxRadius = size.width / 2
            val minRadius = size.height / 4
            
            for (i in 0 until rayCount) {
                val angle = (2 * Math.PI * i / rayCount).toFloat()
                val nextAngle = (2 * Math.PI * (i + 0.35) / rayCount).toFloat()
                
                val p1 = Offset(
                    center.x + minRadius * cos(angle).toFloat(),
                    center.y + minRadius * sin(angle).toFloat()
                )
                val p2 = Offset(
                    center.x + maxRadius * cos(angle).toFloat(),
                    center.y + maxRadius * sin(angle).toFloat()
                )
                val p3 = Offset(
                    center.x + maxRadius * cos(nextAngle).toFloat(),
                    center.y + maxRadius * sin(nextAngle).toFloat()
                )
                val p4 = Offset(
                    center.x + minRadius * cos(nextAngle).toFloat(),
                    center.y + minRadius * sin(nextAngle).toFloat()
                )
                
                val path = Path().apply {
                    moveTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    lineTo(p4.x, p4.y)
                    close()
                }
                
                drawPath(
                    path = path,
                    color = TiharMarigold.copy(alpha = 0.06f)
                )
            }
        }

        // LAYER 2: Breathing Radial Golden Glow directly beneath the logo
        Box(
            modifier = Modifier
                .size(240.dp)
                .scale(glowScale)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            TiharMarigold.copy(alpha = 0.35f),
                            TiharMarigold.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .align(Alignment.Center)
        )

        // LAYER 3: Tibetan Prayer Flags Fluttering at structural top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .align(Alignment.TopCenter)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawSplashPrayerFlags(size.width, size.height, flutterOffset)
            }
        }

        // LAYER 4: Centered Brand Logo & Typography combo
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(logoScale)
                .padding(32.dp)
        ) {
            Card(
                modifier = Modifier
                    .size(220.dp)
                    .border(3.1.dp, TiharMarigold, CircleShape),
                shape = CircleShape,
                elevation = CardDefaults.cardElevation(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_himalaya_logo),
                    contentDescription = "Himalaya Board Emblem Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Text titles matching theme
            Text(
                text = "HIMALAYA BOARD",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                fontSize = 28.sp
            )
            
            Text(
                text = "हिमालया बोर्ड",
                style = MaterialTheme.typography.titleMedium,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = "Traditional Games Compendium",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 1.sp,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // LAYER 5: Quick Skip "Continue" red banner button at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 54.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onTimeout,
                colors = ButtonDefaults.buttonColors(containerColor = KathmanduCrimson),
                modifier = Modifier
                    .border(1.5.dp, TiharMarigold, RoundedCornerShape(24.dp))
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Text(
                    text = "ENTER COMPENDIUM (प्रवेश गर्नुहोस्)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Highly polished decorative prayer flag drawing for the splash top banner.
 */
private fun DrawScope.drawSplashPrayerFlags(width: Float, height: Float, waveOffset: Float) {
    val flagColors = listOf(
        Color(0xFF0288D1), // Sky Blue
        Color.White,       // Air White
        Color(0xFFD32F2F), // Fire Red
        Color(0xFF2E7D32), // Water Green
        Color(0xFFFFA000)  // Earth Yellow
    )

    val segmentCount = 9
    val segmentOffset = width / segmentCount.toFloat()
    val waveAmplitude = 14f
    
    // Draw rope curve
    val ropePath = Path()
    for (i in 0..segmentCount) {
        val x = i * segmentOffset
        val y = 20f + sin(i * 0.7f + waveOffset) * waveAmplitude
        if (i == 0) ropePath.moveTo(x, y) else ropePath.lineTo(x, y)
    }
    drawPath(ropePath, Color.White.copy(alpha = 0.35f), style = Stroke(width = 2.5f))

    // Draw fluttering individual tags
    for (i in 0 until segmentCount) {
        val xBefore = i * segmentOffset
        val yBefore = 20f + sin(i * 0.7f + waveOffset) * waveAmplitude
        val xAfter = (i + 1) * segmentOffset
        val yAfter = 20f + sin((i + 1) * 0.7f + waveOffset) * waveAmplitude
        
        val flagColor = flagColors[i % flagColors.size]
        
        // Dynamic wind flapping
        val flapEffect = sin(i * 1.5f + waveOffset * 2f) * 8f
        
        val flagPath = Path().apply {
            moveTo(xBefore + 2f, yBefore)
            lineTo(xAfter - 2f, yAfter)
            lineTo(xAfter - 5f, yAfter + 42f + flapEffect)
            // Indent back or triangle dip for flapping motion
            lineTo((xBefore + xAfter) / 2f, ((yBefore + yAfter) / 2f) + 48f + flapEffect)
            lineTo(xBefore + 5f, yBefore + 42f - flapEffect)
            close()
        }
        drawPath(flagPath, flagColor.copy(alpha = 0.9f))
        
        // Prayer mantras lines
        drawLine(
            color = Color.Black.copy(alpha = 0.12f),
            start = Offset(xBefore + 10f, yBefore + 15f),
            end = Offset(xAfter - 10f, yAfter + 15f),
            strokeWidth = 1.5f
        )
        drawLine(
            color = Color.Black.copy(alpha = 0.12f),
            start = Offset(xBefore + 10f, yBefore + 23f),
            end = Offset(xAfter - 10f, yAfter + 23f),
            strokeWidth = 1.5f
        )
    }
}
