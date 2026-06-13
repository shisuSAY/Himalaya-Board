package com.example.games.ludo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ui.DhakaBorderPane
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import androidx.compose.runtime.collectAsState
import com.example.core.data.DifficultyLevel
import com.example.core.data.AdaptiveAIEngine

data class LudoPlayer(
    val id: Int,
    val name: String,
    val color: Color,
    val tokenPosition: Int = 0, // 0 to 57 (0 is home yard, 57 is final home base)
    val isAI: Boolean = false
)

@Composable
fun LudoBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit,
    viewModel: com.example.core.ui.GameHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val progressFlow = viewModel.userProgress.collectAsState(initial = com.example.core.data.UserProgress())
    val progress = progressFlow.value

    var chosenDifficulty by remember { mutableStateOf(DifficultyLevel.ADAPTIVE) }

    val activeDifficulty = AdaptiveAIEngine.determineActiveDifficulty(
        chosenDifficulty,
        progress.ludoWins,
        progress.ludoLosses
    )

    var nepaliReaction by remember { mutableStateOf("खेलम न त लुडो! (Let's throw some Ludo!)") }

    var players by remember {
        mutableStateOf(
            listOf(
                LudoPlayer(1, "Brave Gorkha (You)", KathmanduCrimson, 0, false),
                LudoPlayer(2, "Sherpa Climber (AI)", Color(0xFF2E7D32), 0, true),
                LudoPlayer(3, "Newar Merchant (AI)", TiharMarigold, 0, true),
                LudoPlayer(4, "Yeti Warrior (AI)", Color(0xFF0288D1), 0, true)
            )
        )
    }

    var activePlayerIdx by remember { mutableIntStateOf(0) }
    var currentDiceRoll by remember { mutableIntStateOf(1) }
    var isRolling by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Welcome to Ludo! Tap Dice to roll.") }
    var diceRotation by remember { mutableStateOf(0f) }
    var showInstructions by remember { mutableStateOf(false) }

    val activePlayer = players[activePlayerIdx]

    // Rotate animation while rolling dice
    val infiniteTransition = rememberInfiniteTransition(label = "dice")
    val rollingAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    // Localized reaction triggers when rolls occur
    LaunchedEffect(currentDiceRoll) {
        if (currentDiceRoll > 0) {
            val userIsAhead = players[0].tokenPosition >= (players.drop(1).maxOfOrNull { it.tokenPosition } ?: 0)
            nepaliReaction = AdaptiveAIEngine.getNepaleseFeedback(userIsAhead)
        }
    }

    // AI turn processor
    LaunchedEffect(activePlayerIdx, players, activeDifficulty) {
        val curr = players[activePlayerIdx]
        if (curr.isAI) {
            statusMessage = "${curr.name} is thinking... 🤔"
            delay(1000)
            
            // Auto roll dice
            isRolling = true
            delay(600)
            val rawRoll = Random.nextInt(1, 7)
            val humanPosition = players[0].tokenPosition
            val aiPosition = curr.tokenPosition
            val roll = AdaptiveAIEngine.balanceDiceRoll(
                rawRoll,
                activeDifficulty,
                isPlayerRoll = false,
                trailingDistance = humanPosition - aiPosition
            )
            currentDiceRoll = roll
            isRolling = false
            
            statusMessage = "${curr.name} rolled a $roll! 🎲"
            delay(800)
            
            // Advance token piece
            players = players.map { p ->
                if (p.id == curr.id) {
                    val nextPos = (p.tokenPosition + roll).coerceAtMost(57)
                    if (nextPos == 57) {
                        statusMessage = "${p.name} reached HOME! 🎉"
                    }
                    p.copy(tokenPosition = nextPos)
                } else {
                    p
                }
            }
            
            delay(1000)
            
            // Check winning condition
            val winner = players.firstOrNull { it.tokenPosition == 57 }
            if (winner != null) {
                statusMessage = "Congratulations! ${winner.name} wins!"
                val reward = if (winner.id == 1) 300 else 50
                onGameFinished(reward)
            } else {
                // Next turn
                activePlayerIdx = (activePlayerIdx + 1) * 1 % 4
                statusMessage = "It's players Turn. Roll the dice!"
            }
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    fun rollDiceManual() {
        if (isRolling || players[activePlayerIdx].isAI) return
        
        isRolling = true
        statusMessage = "Rolling..."
        
        coroutineScope.launch {
            delay(600)
            val rawRoll = Random.nextInt(1, 7)
            val humanPosition = players[0].tokenPosition
            val highestAiPosition = players.drop(1).maxOfOrNull { it.tokenPosition } ?: 0
            val roll = AdaptiveAIEngine.balanceDiceRoll(
                rawRoll,
                activeDifficulty,
                isPlayerRoll = true,
                trailingDistance = highestAiPosition - humanPosition
            )
            currentDiceRoll = roll
            isRolling = false
            statusMessage = "You rolled a $roll! 🎲"
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.DICE_ROLL)
            
            delay(500)
            
            // Move player
            players = players.map { p ->
                if (p.id == activePlayer.id) {
                    val nextPos = (p.tokenPosition + roll).coerceAtMost(57)
                    p.copy(tokenPosition = nextPos)
                } else {
                    p
                }
            }
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
            
            // Winner check
            val winner = players.firstOrNull { it.tokenPosition == 57 }
            if (winner != null) {
                statusMessage = "YOU WIN! Congratulations!"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                onGameFinished(350)
            } else {
                // Next player
                activePlayerIdx = 1 // Switch to AI index 1
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Appbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("ludo_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "KATHMANDU LUDO",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            IconButton(onClick = { showInstructions = !showInstructions }) {
                Icon(Icons.Default.Info, contentDescription = "Rules", tint = Color.White)
            }
        }

        // Adaptive AI Difficulty selection hud
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF141F2E)),
            border = androidx.compose.foundation.BorderStroke(1.dp, TiharMarigold.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    "Adaptive AI Engine (धर्म व्यवस्थापक)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(DifficultyLevel.EASY, DifficultyLevel.MEDIUM, DifficultyLevel.HARD, DifficultyLevel.ADAPTIVE).forEach { d ->
                        val isSel = chosenDifficulty == d
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) TiharMarigold else Color(0xFF1B2332))
                                .border(1.dp, if (isSel) TiharMarigold else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable { chosenDifficulty = d }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = d.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.Black else Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (chosenDifficulty == DifficultyLevel.ADAPTIVE) {
                        "Adaptive Mode: Scaled to ${activeDifficulty.name} (Ludo Win rate: ${(progress.ludoWins * 100 / maxOf(1, progress.ludoWins + progress.ludoLosses))}% 🏆)"
                    } else {
                        "Manual Mode: Fixed at ${chosenDifficulty.name}"
                    },
                    fontSize = 11.sp,
                    color = Color.White
                )
                Text(
                    text = "Nepali voice: \"$nepaliReaction\"",
                    fontSize = 11.sp,
                    color = TiharMarigold,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Instructions
        AnimatedVisibility(visible = showInstructions) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ludo Rules (लुडो निर्देशिका):", fontWeight = FontWeight.Bold, color = TiharMarigold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• Move your token along the pathway to reach the main temple home (center).", fontSize = 13.sp)
                    Text("• The number rolled on the traditional dice rolls blocks to advance.", fontSize = 13.sp)
                    Text("• First player to reach 57 blocks wins the jackpot coins!", fontSize = 13.sp)
                }
            }
        }

        // Active Turn Hub stats
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2332))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(activePlayer.color)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(activePlayer.name, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(statusMessage, fontSize = 12.sp, color = Color.LightGray)
                    }
                }

                // Dice Trigger
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color.White, Color(0xFFE0E0E0))
                            )
                        )
                        .border(3.dp, TiharMarigold, RoundedCornerShape(12.dp))
                        .rotate(if (isRolling) rollingAngle else 0f)
                        .clickable { rollDiceManual() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        currentDiceRoll.toString(),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = KathmanduCrimson
                    )
                }
            }
        }

        // Simplified Ludo visual grid representations
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF2C1919))
                .border(4.dp, TiharMarigold, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Visual Ludo board quadrants representing Himalayan temple yards
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Half Yards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LudoYard(color = KathmanduCrimson, label = "Gorkha Red 🌺", player = players[0], modifier = Modifier.weight(1f))
                    LudoTrackColumn(color = Color.LightGray, isVertical = true, modifier = Modifier.width(60.dp))
                    LudoYard(color = Color(0xFF2E7D32), label = "Forest Green 🌲", player = players[1], modifier = Modifier.weight(1f))
                }
                
                // Middle divider/base path and Home
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LudoTrackColumn(color = Color.LightGray, isVertical = false, modifier = Modifier.weight(1f))
                    
                    // Central Temple Base Home
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(TiharMarigold)
                            .border(2.dp, Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🙏", fontSize = 28.sp)
                    }
                    
                    LudoTrackColumn(color = Color.LightGray, isVertical = false, modifier = Modifier.weight(1f))
                }
                
                // Bottom Half Yards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LudoYard(color = Color(0xFF0288D1), label = "Everest Blue ❄️", player = players[3], modifier = Modifier.weight(1f))
                    LudoTrackColumn(color = Color.LightGray, isVertical = true, modifier = Modifier.width(60.dp))
                    LudoYard(color = TiharMarigold, label = "Marigold Yellow 🌼", player = players[2], modifier = Modifier.weight(1f))
                }
            }
        }

        // Progress bar overview for tokens
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2332))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Token Progression Tracker:", fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                players.forEach { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(p.color))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(p.name, fontSize = 12.sp, color = Color.White)
                        }
                        Text("${p.tokenPosition}/57 Steps", fontWeight = FontWeight.Bold, color = TiharMarigold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun LudoYard(
    color: Color,
    label: String,
    player: LudoPlayer,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(4.dp)
            .background(color.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .border(2.dp, color, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                // If player token is still at yard
                if (player.tokenPosition == 0) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("♟", color = Color.White, fontSize = 16.sp)
                    }
                } else {
                    Text("Safe Yard", color = Color.LightGray, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun LudoTrackColumn(
    color: Color,
    isVertical: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.3f))
    ) {
        // Just abstract visual track spaces lines decoration
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = if (isVertical) size.height / 3f else size.width / 3f
            for (i in 1..2) {
                if (isVertical) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.3f),
                        start = Offset(0f, i * step),
                        end = Offset(size.width, i * step),
                        strokeWidth = 2f
                    )
                } else {
                    drawLine(
                        color = Color.White.copy(alpha = 0.3f),
                        start = Offset(i * step, 0f),
                        end = Offset(i * step, size.height),
                        strokeWidth = 2f
                    )
                }
            }
        }
    }
}
