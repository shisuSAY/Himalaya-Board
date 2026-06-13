package com.example.core.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders high-fidelity, polished, vector-based game icons for each game id.
 */
@Composable
fun HimalayanGameIcon(
    gameId: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "icon_anim")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1B2A47), Color(0xFF09111E))
                )
            )
            .border(1.5.dp, TiharMarigold, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (gameId) {
                "baghchal" -> drawBaghchalIcon(cx, cy, w, h)
                "ludo" -> drawLudoIcon(cx, cy, w, h)
                "snakes" -> drawSnakesIcon(cx, cy, w, h)
                "tictactoe" -> drawTrishulDamruIcon(cx, cy, w, h)
                "sudoku" -> drawSudokuIcon(cx, cy, w, h)
                "marriage" -> drawMarriageIcon(cx, cy, w, h)
                "chess" -> drawChessIcon(cx, cy, w, h)
                "carrom" -> drawCarromIcon(cx, cy, w, h)
                "checkers" -> drawCheckersIcon(cx, cy, w, h)
                else -> {
                    // Fallback
                    drawCircle(
                        color = TiharMarigold,
                        radius = w * 0.35f,
                        style = Stroke(width = 3f)
                    )
                }
            }
        }
    }
}

/**
 * Draws tiger & goats carved symbol
 */
private fun DrawScope.drawBaghchalIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // Elegant Mahogany wood circle border
    drawCircle(
        color = Color(0xFF5D4037),
        radius = w * 0.45f
    )
    drawCircle(
        color = TiharMarigold,
        radius = w * 0.42f,
        style = Stroke(width = 2f)
    )

    // Draw stylized tiger head
    val tigerPath = Path().apply {
        moveTo(cx, cy - h * 0.25f) // top head
        lineTo(cx - w * 0.2f, cy - h * 0.1f) // left ear tip
        lineTo(cx - w * 0.15f, cy + h * 0.05f) // left jaw
        lineTo(cx - w * 0.25f, cy + h * 0.1f) // cheek whisker
        lineTo(cx, cy + h * 0.3f) // chin
        lineTo(cx + w * 0.25f, cy + h * 0.1f) // right whisker
        lineTo(cx + w * 0.15f, cy + h * 0.05f) // right jaw
        lineTo(cx + w * 0.2f, cy - h * 0.1f) // right ear
        close()
    }
    drawPath(tigerPath, TiharMarigold)

    // Black stripes details on Tiger
    drawLine(Color.Black, Offset(cx - w * 0.1f, cy - h * 0.05f), Offset(cx, cy - h * 0.03f), strokeWidth = 2.5f)
    drawLine(Color.Black, Offset(cx + w * 0.1f, cy - h * 0.05f), Offset(cx, cy - h * 0.03f), strokeWidth = 2.5f)
    drawLine(Color.Black, Offset(cx, cy + h * 0.05f), Offset(cx, cy + h * 0.18f), strokeWidth = 3f)

    // Two glowing green eyes
    drawCircle(Color(0xFF2E7D32), radius = 3f, center = Offset(cx - w * 0.07f, cy - h * 0.08f))
    drawCircle(Color(0xFF2E7D32), radius = 3f, center = Offset(cx + w * 0.07f, cy - h * 0.08f))

    // Tiny goat token at the top corner
    drawCircle(Color.White, radius = 5f, center = Offset(cx + w * 0.25f, cy - h * 0.25f))
    drawCircle(KathmanduCrimson, radius = 5f, center = Offset(cx + w * 0.25f, cy - h * 0.25f), style = Stroke(width = 1.5f))
}

/**
 * Draws Dhaka-patterned dice and ludo tokens
 */
private fun DrawScope.drawLudoIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // Ludo colored quad segments background
    val padding = w * 0.08f
    val rSide = w * 0.42f
    drawRect(Color(0xFFD32F2F), topLeft = Offset(padding, padding), size = Size(rSide, rSide)) // Red
    drawRect(Color(0xFFFFA000), topLeft = Offset(cx, padding), size = Size(rSide, rSide))      // Yellow
    drawRect(Color(0xFF2E7D32), topLeft = Offset(padding, cy), size = Size(rSide, rSide))      // Green
    drawRect(Color(0xFF0288D1), topLeft = Offset(cx, cy), size = Size(rSide, rSide))       // Blue

    // Draw central circular border
    drawCircle(Color.White, radius = w * 0.28f, style = Stroke(width = 3f))

    // Glossy dice in the center
    val dSize = w * 0.35f
    val dX = cx - dSize / 2f
    val dY = cy - dSize / 2f
    drawRoundRect(
        color = DhakaWhite,
        topLeft = Offset(dX, dY),
        size = Size(dSize, dSize),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawRoundRect(
        color = Color.Black,
        topLeft = Offset(dX, dY),
        size = Size(dSize, dSize),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = 1.5f)
    )

    // Dice dots representing "6" (or ornate Nepali pattern)
    val dotR = 2.5f
    // Two columns of 3
    drawCircle(KathmanduCrimson, dotR, Offset(cx - dSize * 0.25f, cy - dSize * 0.25f))
    drawCircle(KathmanduCrimson, dotR, Offset(cx - dSize * 0.25f, cy))
    drawCircle(KathmanduCrimson, dotR, Offset(cx - dSize * 0.25f, cy + dSize * 0.25f))
    drawCircle(KathmanduCrimson, dotR, Offset(cx + dSize * 0.25f, cy - dSize * 0.25f))
    drawCircle(KathmanduCrimson, dotR, Offset(cx + dSize * 0.25f, cy))
    drawCircle(KathmanduCrimson, dotR, Offset(cx + dSize * 0.25f, cy + dSize * 0.25f))
}

/**
 * Draws Naga snake & temple ladder
 */
private fun DrawScope.drawSnakesIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // Draw golden ladder upright
    val lWidth = w * 0.22f
    val lx1 = cx - lWidth / 2f
    val lx2 = cx + lWidth / 2f
    
    drawLine(TiharMarigold, Offset(lx1, h * 0.1f), Offset(lx1, h * 0.9f), strokeWidth = 3f)
    drawLine(TiharMarigold, Offset(lx2, h * 0.1f), Offset(lx2, h * 0.9f), strokeWidth = 3f)
    
    // Rungs of ladder
    var yStep = h * 0.2f
    while (yStep < h * 0.9f) {
        drawLine(TiharMarigold, Offset(lx1, yStep), Offset(lx2, yStep), strokeWidth = 2f)
        yStep += h * 0.15f
    }

    // Draw winding Naga cobra wrapping around ladder
    val snakePath = Path().apply {
        moveTo(cx - w * 0.3f, h * 0.75f) // tail
        quadraticTo(cx, h * 0.7f, cx + w * 0.25f, h * 0.55f)
        quadraticTo(cx - w * 0.25f, h * 0.4f, cx, h * 0.25f) // head base
    }
    drawPath(snakePath, Color(0xFF2E7D32), style = Stroke(width = 4.5f))

    // Shiny snake head
    drawCircle(Color(0xFF2E7D32), radius = 6.5f, center = Offset(cx, h * 0.22f))
    drawCircle(TiharMarigold, radius = 2.5f, center = Offset(cx + 2f, h * 0.21f)) // glowing eye
    
    // Red forked tongue
    drawLine(KathmanduCrimson, Offset(cx, h * 0.22f), Offset(cx - 3f, h * 0.14f), strokeWidth = 1.5f)
}

/**
 * Draws Trishul (Trident) and Damru (Tibetan drum)
 */
private fun DrawScope.drawTrishulDamruIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // Trishul (Golden Trident) slanted left
    val tPath = Path().apply {
        // Central spear
        moveTo(cx - 5f, h * 0.85f)
        lineTo(cx - 5f, h * 0.22f) // shaft
        
        // Trident horns
        moveTo(cx - 18f, h * 0.35f)
        quadraticTo(cx - 16f, h * 0.52f, cx - 5f, h * 0.52f)
        quadraticTo(cx + 6f, h * 0.52f, cx + 8f, h * 0.35f)
    }
    drawPath(tPath, TiharMarigold, style = Stroke(width = 2.5f))
    
    // Spear tip center
    drawCircle(TiharMarigold, radius = 3.5f, center = Offset(cx - 5f, h * 0.18f))

    // Damru (Crimson drum) on the right crossing over
    val damruW = w * 0.3f
    val damruH = h * 0.35f
    val dx = cx + w * 0.12f
    val dy = cy + h * 0.05f

    val damruPath = Path().apply {
        moveTo(dx - damruW / 2f, dy - damruH / 2f)
        lineTo(dx + damruW / 2f, dy - damruH / 2f)
        lineTo(dx, dy) // central wrap
        lineTo(dx + damruW / 2f, dy + damruH / 2f)
        lineTo(dx - damruW / 2f, dy + damruH / 2f)
        close()
    }
    drawPath(damruPath, KathmanduCrimson)
    
    // Damru center ribbon
    drawCircle(TiharMarigold, radius = 3f, center = Offset(dx, dy))
}

/**
 * Draws Nepali grid Sudoku
 */
private fun DrawScope.drawSudokuIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // 3x3 Grid mesh lines
    val side = w * 0.78f
    val ox = cx - side / 2f
    val oy = cy - side / 2f

    drawRect(
        color = TiharMarigold.copy(alpha = 0.4f),
        topLeft = Offset(ox, oy),
        size = Size(side, side),
        style = Stroke(width = 1.5f)
    )

    // Inner lines
    val step = side / 3f
    drawLine(TiharMarigold.copy(alpha = 0.4f), Offset(ox + step, oy), Offset(ox + step, oy + side), strokeWidth = 1f)
    drawLine(TiharMarigold.copy(alpha = 0.4f), Offset(ox + step * 2, oy), Offset(ox + step * 2, oy + side), strokeWidth = 1f)
    drawLine(TiharMarigold.copy(alpha = 0.4f), Offset(ox, oy + step), Offset(ox + side, oy + step), strokeWidth = 1f)
    drawLine(TiharMarigold.copy(alpha = 0.4f), Offset(ox, oy + step * 2), Offset(ox + side, oy + step * 2), strokeWidth = 1f)

    // Highlight center box with Nepali "१" (one) symbol beautifully drawn
    drawCircle(
        color = KathmanduCrimson,
        radius = step * 0.42f,
        center = Offset(cx, cy)
    )
    
    // Draw simple white Nepali numeral '1' (१) inside center
    // Let's sketch curve for '१'
    val numeralPath = Path().apply {
        moveTo(cx, cy - step * 0.2f)
        quadraticTo(cx + step * 0.15f, cy, cx, cy + step * 0.2f)
        quadraticTo(cx - step * 0.15f, cy + step * 0.1f, cx - step * 0.1f, cy)
    }
    drawPath(numeralPath, Color.White, style = Stroke(width = 2f))
}

/**
 * Draws fancy marriage cards
 */
private fun DrawScope.drawMarriageIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // Fan of 3 playing cards
    val cardW = w * 0.32f
    val cardH = h * 0.58f

    // Card 1 slanted left
    val card1Path = Path().apply {
        moveTo(cx - w * 0.28f, cy - h * 0.05f)
        lineTo(cx - w * 0.1f, cy - h * 0.35f)
        lineTo(cx + w * 0.12f, cy - h * 0.22f)
        lineTo(cx - w * 0.06f, cy + h * 0.08f)
        close()
    }
    drawPath(card1Path, Color.White)
    drawPath(card1Path, Color.LightGray, style = Stroke(width = 1f))

    // Card 2 straight center
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - cardW / 2f, cy - cardH / 2f),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawRoundRect(
        color = KathmanduCrimson,
        topLeft = Offset(cx - cardW / 2f, cy - cardH / 2f),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        style = Stroke(width = 1.5f)
    )

    // Card Suit Red Heart inside center card
    val suitPath = Path().apply {
        moveTo(cx, cy - 4f)
        cubicTo(cx - 5f, cy - 10f, cx - 10f, cy - 3f, cx, cy + 8f)
        cubicTo(cx + 10f, cy - 3f, cx + 5f, cy - 10f, cx, cy - 4f)
        close()
    }
    drawPath(suitPath, KathmanduCrimson)
}

/**
 * Draws Golden Imperial Chess King Crown
 */
private fun DrawScope.drawChessIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // Slate checkered tiny background
    drawRect(
        color = Color(0x2AFFFFFF),
        topLeft = Offset(cx - w * 0.35f, cy - h * 0.35f),
        size = Size(w * 0.7f, h * 0.7f)
    )

    // King crown
    val crownPath = Path().apply {
        moveTo(cx - w * 0.25f, cy + h * 0.22f) // base left
        lineTo(cx + w * 0.25f, cy + h * 0.22f) // base right
        lineTo(cx + w * 0.22f, cy - h * 0.15f) // right peak right
        lineTo(cx + w * 0.1f, cy)               // dip
        lineTo(cx, cy - h * 0.28f)               // center peak!
        lineTo(cx - w * 0.1f, cy)               // dip
        lineTo(cx - w * 0.22f, cy - h * 0.15f) // left peak left
        close()
    }
    drawPath(crownPath, TiharMarigold)

    // Crimson jewels inside crown
    drawCircle(KathmanduCrimson, radius = 3f, center = Offset(cx, cy - h * 0.12f))
    drawCircle(Color(0xFF2E7D32), radius = 2.5f, center = Offset(cx - w * 0.11f, cy + h * 0.08f))
    drawCircle(Color(0xFF0288D1), radius = 2.5f, center = Offset(cx + w * 0.11f, cy + h * 0.08f))
    
    // Cross symbol on top peak
    drawLine(Color.White, Offset(cx, cy - h * 0.36f), Offset(cx, cy - h * 0.26f), strokeWidth = 2.5f)
    drawLine(Color.White, Offset(cx - 5f, cy - h * 0.32f), Offset(cx + 5f, cy - h * 0.32f), strokeWidth = 2.5f)
}

/**
 * Draws Carrom wooden board and striker
 */
private fun DrawScope.drawCarromIcon(cx: Float, cy: Float, w: Float, h: Float) {
    // Border rim
    drawRect(
        color = Color(0xFF5D4037),
        topLeft = Offset(2f, 2f),
        size = Size(w - 4f, h - 4f),
        style = Stroke(width = w * 0.08f)
    )

    // Main surface
    drawRect(
        color = Color(0xFFE5C090),
        topLeft = Offset(w * 0.08f, h * 0.08f),
        size = Size(w * 0.84f, h * 0.84f)
    )

    // Center pattern ring
    drawCircle(
        color = Color(0xFF8D6E63),
        radius = w * 0.18f,
        style = Stroke(width = 1.5f)
    )

    // Red Queen piece
    drawCircle(
        color = KathmanduCrimson,
        radius = w * 0.07f
    )

    // Bright Blue Striker ready
    drawCircle(
        color = Color(0xFF01579B),
        radius = w * 0.09f,
        center = Offset(cx - w * 0.2f, cy + h * 0.2f)
    )
    drawCircle(
        color = TiharMarigold,
        radius = w * 0.09f,
        center = Offset(cx - w * 0.2f, cy + h * 0.2f),
        style = Stroke(width = 1f)
    )
}

/**
 * Draws Overlapping glossy Dhaka tokens
 */
private fun DrawScope.drawCheckersIcon(cx: Float, cy: Float, w: Float, h: Float) {
    val r = w * 0.22f

    // Checker token 1 (Marigold) bottom left shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.3f),
        radius = r,
        center = Offset(cx - w * 0.12f + 2f, cy + h * 0.12f + 2f)
    )
    // Front Marigold token
    drawCircle(
        color = TiharMarigold,
        radius = r,
        center = Offset(cx - w * 0.12f, cy + h * 0.12f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.4f),
        radius = r * 0.7f,
        center = Offset(cx - w * 0.12f, cy + h * 0.12f),
        style = Stroke(width = 1.8f)
    )

    // Checker token 2 (Crimson King crown overlay) top right
    drawCircle(
        color = Color.Black.copy(alpha = 0.3f),
        radius = r,
        center = Offset(cx + w * 0.12f + 2f, cy - h * 0.12f + 2f)
    )
    drawCircle(
        color = KathmanduCrimson,
        radius = r,
        center = Offset(cx + w * 0.12f, cy - h * 0.12f)
    )
    drawCircle(
        color = Color.White,
        radius = r * 0.7f,
        center = Offset(cx + w * 0.12f, cy - h * 0.12f),
        style = Stroke(width = 1.8f)
    )

    // Draw little yellow crown inside the top token to represent King status
    val kc = Offset(cx + w * 0.12f, cy - h * 0.12f)
    val cp = Path().apply {
        moveTo(kc.x - 5f, kc.y + 4f)
        lineTo(kc.x + 5f, kc.y + 4f)
        lineTo(kc.x + 4f, kc.y - 4f)
        lineTo(kc.x, kc.y - 1f)
        lineTo(kc.x - 4f, kc.y - 4f)
        close()
    }
    drawPath(cp, TiharMarigold)
}

/**
 * Utility icon: Interactive golden coin drawing
 */
@Composable
fun GoldenSparkleCoin(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "coin_rotation")
    val scaleF by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .size(32.dp)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val rad = (w / 2f) * scaleF

            // Inner gold circles 3D bevel
            drawCircle(Color(0xFFE65100), radius = rad) // Dark border rim
            drawCircle(TiharMarigold, radius = rad * 0.88f) // Main Gold fill
            drawCircle(GoldenPinnacle, radius = rad * 0.7f) // Front inner bezel rim

            // Concentric design lines
            drawCircle(
                color = Color(0xFFF57C00),
                radius = rad * 0.52f,
                style = Stroke(width = 1.5f)
            )

            // Pagoda/Butter lamp golden imprint symbol inside coin
            val path = Path().apply {
                moveTo(cx, cy - rad * 0.35f) // top
                lineTo(cx + rad * 0.22f, cy + rad * 0.2f) // right base
                lineTo(cx - rad * 0.22f, cy + rad * 0.2f) // left base
                close()
            }
            drawPath(path, Color(0xFFE65100))
        }
    }
}

/**
 * Utility icon: Majestic Trophy Cup decorated with colorful prayer flags
 */
@Composable
fun AchievementsTrophyIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(32.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw prayer flag strings left and right attached to handles
        drawLine(Color.White.copy(alpha = 0.6f), Offset(2f, cy - 2f), Offset(w - 2f, cy - 2f), strokeWidth = 1f)
        // Little prayer flags triangles hanging
        drawRect(Color(0xFF0288D1), topLeft = Offset(4f, cy - 2f), size = Size(5f, 6f))
        drawRect(Color.White, topLeft = Offset(10f, cy - 2f), size = Size(5f, 6f))
        drawRect(KathmanduCrimson, topLeft = Offset(16f, cy - 2f), size = Size(5f, 6f))
        drawRect(Color(0xFF2E7D32), topLeft = Offset(22f, cy - 2f), size = Size(5f, 6f))

        // Left & Right elaborate handles
        drawCircle(
            color = TiharMarigold,
            radius = h * 0.24f,
            center = Offset(cx - w * 0.22f, cy - h * 0.1f),
            style = Stroke(width = 2.5f)
        )
        drawCircle(
            color = TiharMarigold,
            radius = h * 0.24f,
            center = Offset(cx + w * 0.22f, cy - h * 0.1f),
            style = Stroke(width = 2.5f)
        )

        // Trophy primary gold cup
        val cupPath = Path().apply {
            moveTo(cx - w * 0.25f, cy - h * 0.3f)
            lineTo(cx + w * 0.25f, cy - h * 0.3f)
            quadraticTo(cx + w * 0.22f, cy + h * 0.12f, cx + w * 0.08f, cy + h * 0.18f)
            lineTo(cx - w * 0.08f, cy + h * 0.18f)
            quadraticTo(cx - w * 0.22f, cy + h * 0.12f, cx - w * 0.25f, cy - h * 0.3f)
        }
        drawPath(cupPath, GoldenPinnacle)

        // Slim connector pillar stem
        drawRect(
            color = TiharMarigold,
            topLeft = Offset(cx - w * 0.05f, cy + h * 0.15f),
            size = Size(w * 0.1f, h * 0.12f)
        )

        // Stable pedestal display base
        drawRoundRect(
            color = Color(0xFF131F35),
            topLeft = Offset(cx - w * 0.24f, cy + h * 0.24f),
            size = Size(w * 0.48f, h * 0.14f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = TiharMarigold,
            topLeft = Offset(cx - w * 0.24f, cy + h * 0.24f),
            size = Size(w * 0.48f, h * 0.14f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = 1f)
        )
    }
}

/**
 * Utility icon: Pagoda victory tier podium
 */
@Composable
fun LeaderboardPodiumIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(32.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw 3 tiered mountain/pagoda steps
        // Rank 3 block (Bronze/Rhododendron)
        drawRoundRect(
            color = Color(0xFF8D6E63),
            topLeft = Offset(2f, cy + h * 0.12f),
            size = Size(w * 0.28f, h * 0.28f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Rank 2 block (Silver)
        drawRoundRect(
            color = Color(0xFFB0BEC5),
            topLeft = Offset(w * 0.7f, cy),
            size = Size(w * 0.28f, h * 0.4f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Rank 1 center block (Gold Pagoda pillars theme)
        drawRoundRect(
            color = TiharMarigold,
            topLeft = Offset(w * 0.33f, cy - h * 0.15f),
            size = Size(w * 0.34f, h * 0.55f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )

        // Tiny floating crown over Rank 1
        drawCircle(
            color = Color.White,
            radius = 2.5f,
            center = Offset(cx, cy - h * 0.24f)
        )
    }
}

/**
 * Utility icon: traditional Nepalese bazaar merchant shop stall
 */
@Composable
fun NepaliStoreBazaarIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(32.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Main bazaar wood platform base
        drawRect(
            color = Color(0xFF5D4037),
            topLeft = Offset(4f, cy + h * 0.22f),
            size = Size(w - 8f, h * 0.14f)
        )

        // Support columns left & right
        drawLine(Color(0xFF8D6E63), Offset(5f, cy + h * 0.22f), Offset(5f, cy - h * 0.22f), strokeWidth = 2f)
        drawLine(Color(0xFF8D6E63), Offset(w - 5f, cy + h * 0.22f), Offset(w - 5f, cy - h * 0.22f), strokeWidth = 2f)

        // Traditional striped red-yellow cloth sunshade awning canopy
        val cHeight = h * 0.24f
        val cWidth = w - 6f
        drawRect(
            color = KathmanduCrimson,
            topLeft = Offset(3f, cy - h * 0.25f),
            size = Size(cWidth, cHeight)
        )

        // Dhaka yellow zig stripes inside awning
        var sx = 6f
        while (sx + 4f < w - 6f) {
            drawLine(TiharMarigold, Offset(sx, cy - h * 0.25f), Offset(sx + 3f, cy - h * 0.05f), strokeWidth = 1.5f)
            sx += 6f
        }
    }
}

/**
 * Utility icon: Traditional mechanical settings gear decorated with Dhaka mesh
 */
@Composable
fun DhakaSettingsGearIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(32.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val rad = w * 0.35f

        // Draw mechanical outer teeth of the gear (8 spikes)
        for (i in 0..7) {
            val angle = i * Math.PI / 4f
            val spX = cx + (rad + 5f) * cos(angle).toFloat()
            val spY = cy + (rad + 5f) * sin(angle).toFloat()
            drawCircle(TiharMarigold, radius = 3.5f, center = Offset(spX, spY))
        }

        // Inner solid gear plate with Dhaka golden circular stroke
        drawCircle(TiharMarigold, radius = rad)
        drawCircle(Color(0xFF09111E), radius = rad * 0.72f) // cutout core

        // Center golden axis dot
        drawCircle(TiharMarigold, radius = 3f, center = Offset(cx, cy))
    }
}

/**
 * Utility icon: Explorer silhouette wear traditional Dhaka Topi
 */
@Composable
fun NepaliProfileSilhouetteIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(32.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw body shoulders
        val shoulderPath = Path().apply {
            moveTo(cx - w * 0.35f, h * 0.9f)
            quadraticTo(cx - w * 0.28f, h * 0.55f, cx, h * 0.55f)
            quadraticTo(cx + w * 0.28f, h * 0.55f, cx + w * 0.35f, h * 0.9f)
            close()
        }
        drawPath(shoulderPath, Color(0xFF1B2A47))

        // Head silhouette
        drawCircle(Color(0xFFE0F7FA), radius = h * 0.18f, center = Offset(cx, h * 0.42f))

        // Traditional Bhadgaunle slanted Nepali Topi (golden/black cap) on head
        val capPath = Path().apply {
            moveTo(cx - w * 0.18f, h * 0.32f)
            lineTo(cx - w * 0.05f, h * 0.18f) // Left side upward slant
            lineTo(cx + w * 0.18f, h * 0.26f) // Right slanted downward
            lineTo(cx + w * 0.12f, h * 0.33f)
            close()
        }
        drawPath(capPath, KathmanduCrimson)

        // Dhaka golden diagonal brooch detail on cap
        drawLine(TiharMarigold, Offset(cx, h * 0.22f), Offset(cx - 3f, h * 0.31f), strokeWidth = 2f)
    }
}
