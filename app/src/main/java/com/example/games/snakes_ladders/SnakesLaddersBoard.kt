package com.example.games.snakes_ladders

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.collectAsState
import com.example.core.data.DifficultyLevel
import com.example.core.data.AdaptiveAIEngine
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun SnakesLaddersBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit,
    viewModel: com.example.core.ui.GameHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val progressFlow = viewModel.userProgress.collectAsState(initial = com.example.core.data.UserProgress())
    val progress = progressFlow.value

    var chosenDifficulty by remember { mutableStateOf(DifficultyLevel.ADAPTIVE) }

    val activeDifficulty = AdaptiveAIEngine.determineActiveDifficulty(
        chosenDifficulty,
        progress.snakesWins,
        progress.snakesLosses
    )

    var nepaliReaction by remember { mutableStateOf("सर्प र सिढी! Let's climb safely!") }

    var playerPosition by remember { mutableIntStateOf(1) }
    var aiPosition by remember { mutableIntStateOf(1) }
    var playerTurn by remember { mutableStateOf(true) }
    var currentRoll by remember { mutableIntStateOf(1) }
    var actionLog by remember { mutableStateOf("Welcome! Take your turn to roll the dice.") }
    var isRolling by remember { mutableStateOf(false) }
    var showNagaRules by remember { mutableStateOf(false) }

    // Ladders (Temple Stairs)
    val ladders = mapOf(
        4 to 14,
        9 to 31,
        21 to 42,
        28 to 84,
        51 to 67,
        71 to 91,
        80 to 99
    )

    // Snakes (Holy Naga)
    val snakes = mapOf(
        17 to 7,
        54 to 34,
        62 to 19,
        64 to 60,
        87 to 36,
        93 to 73,
        98 to 79
    )

    // Localized reaction triggers when positions or rolls shift
    LaunchedEffect(currentRoll) {
        if (currentRoll > 0) {
            val userIsAhead = playerPosition >= aiPosition
            nepaliReaction = AdaptiveAIEngine.getNepaleseFeedback(userIsAhead)
        }
    }

    // AI Turn engine
    LaunchedEffect(playerTurn, activeDifficulty) {
        if (!playerTurn) {
            actionLog = "Sherpa Guide (AI) is rolling... 🎲"
            delay(1200)
            isRolling = true
            delay(600)
            val rawRoll = Random.nextInt(1, 7)
            val roll = AdaptiveAIEngine.balanceDiceRoll(
                rawRoll,
                activeDifficulty,
                isPlayerRoll = false,
                trailingDistance = playerPosition - aiPosition
            )
            currentRoll = roll
            isRolling = false
            
            var nextPos = aiPosition + roll
            if (nextPos > 100) {
                actionLog = "AI rolled a $roll but needed exact points. Stuck!"
            } else {
                aiPosition = nextPos
                actionLog = "AI rolled a $roll and moved to block $nextPos!"
                delay(800)
                
                // Check Ladder
                if (ladders.containsKey(nextPos)) {
                    val ladderEnd = ladders[nextPos]!!
                    aiPosition = ladderEnd
                    actionLog = "Incredible! AI found a Temple Stair climbing from $nextPos to $ladderEnd! 🪜"
                    delay(800)
                }
                // Check Snake
                else if (snakes.containsKey(nextPos)) {
                    val snakeEnd = snakes[nextPos]!!
                    aiPosition = snakeEnd
                    actionLog = "Oh no! AI got bitten by a Naga sliding down from $nextPos to $snakeEnd! 🐍"
                    delay(800)
                }
            }

            if (aiPosition == 100) {
                actionLog = "Game Over. Sherpa Guide (AI) wins!"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_LOSE)
                delay(1200)
                onGameFinished(50)
            } else {
                playerTurn = true
                actionLog = "Your turn! Tap dice to roll and climb."
            }
        }
    }

    val coroutineScope = rememberCoroutineScope()

    fun rollDiceManual() {
        if (isRolling || !playerTurn) return
        
        isRolling = true
        actionLog = "Rolling..."
        
        coroutineScope.launch {
            delay(600)
            val rawRoll = Random.nextInt(1, 7)
            val roll = AdaptiveAIEngine.balanceDiceRoll(
                rawRoll,
                activeDifficulty,
                isPlayerRoll = true,
                trailingDistance = aiPosition - playerPosition
            )
            currentRoll = roll
            isRolling = false
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.DICE_ROLL)
            
            var nextPos = playerPosition + roll
            if (nextPos > 100) {
                actionLog = "You rolled a $roll but need exact points to reach 100. Still on $playerPosition."
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            } else {
                playerPosition = nextPos
                actionLog = "You rolled a $roll and advanced to block $nextPos!"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
                delay(800)
                
                // Check Ladder
                if (ladders.containsKey(nextPos)) {
                    val ladderEnd = ladders[nextPos]!!
                    playerPosition = ladderEnd
                    actionLog = "Auspicious! You scaled Temple Stairs from $nextPos up to $ladderEnd! 🪜"
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN) // Double pulse for success climbs!
                    delay(800)
                }
                // Check Snakely
                else if (snakes.containsKey(nextPos)) {
                    val snakeEnd = snakes[nextPos]!!
                    playerPosition = snakeEnd
                    actionLog = "Watch out! Holy Naga slid you down from $nextPos to $snakeEnd! 🐍"
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID) // Warning vibration
                    delay(800)
                }
            }

            if (playerPosition == 100) {
                actionLog = "JAI HO! You won first prize! 🎉🏆"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                delay(1500)
                onGameFinished(300)
            } else {
                playerTurn = false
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
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("naga_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "NAGA & TEMPLE STAIRS",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            IconButton(onClick = { showNagaRules = !showNagaRules }) {
                Icon(Icons.Default.Info, contentDescription = "Rules", tint = Color.White)
            }
        }

        // Adaptive AI Difficulty selector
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
                        "Adaptive Mode: Scaled to ${activeDifficulty.name} (Snakes Win rate: ${(progress.snakesWins * 100 / maxOf(1, progress.snakesWins + progress.snakesLosses))}% 🏆)"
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

        // Rules panel
        AnimatedVisibility(visible = showNagaRules) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Naga & Temple Stairs Guide (निर्देशिका):", fontWeight = FontWeight.Bold, color = TiharMarigold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Climb Up Temple Stairs (Ladders): 🪜 4→14, 9→31, 21→42, 28→84, 51→67, 71→91, 80→99.", fontSize = 13.sp)
                    Text("• Slide Down Holy Nagas (Snakes): 🐍 17→7, 54→34, 62→19, 87→36, 93→73, 98→79.", fontSize = 13.sp)
                }
            }
        }

        // Action Status Hub Card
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (playerTurn) "YOUR TURN" else "SHERPA OPPONENT TURN",
                        fontWeight = FontWeight.Bold,
                        color = if (playerTurn) TiharMarigold else KathmanduCrimson,
                        fontSize = 13.sp
                    )
                    Text(actionLog, fontSize = 12.sp, color = Color.White)
                }
                
                // Interactive Dice roller widget
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(3.dp, KathmanduCrimson, RoundedCornerShape(12.dp))
                        .clickable { if (playerTurn && !isRolling) rollDiceManual() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        currentRoll.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = KathmanduCrimson
                    )
                }
            }
        }

        // Simplified Grid Board Visualizer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF2B1D16))
                .border(4.dp, TiharMarigold, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Draw 10x10 Snake & Ladders Grid
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (row in 9 downTo 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0..9) {
                            // Zigzag block number calculation
                            val blockNum = if (row % 2 == 1) {
                                row * 10 + (10 - col)
                            } else {
                                row * 10 + (col + 1)
                            }
                            
                            val isPlayerHere = playerPosition == blockNum
                            val isAiHere = aiPosition == blockNum
                            
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when {
                                            blockNum == 100 -> TiharMarigold
                                            blockNum % 2 == 0 -> Color(0xFF1F1D1D)
                                            else -> Color(0xFF332020)
                                        }
                                    )
                                    .border(0.5.dp, Color.DarkGray),
                                contentAlignment = Alignment.Center
                            ) {
                                // Background icons for Snakes and Ladders
                                when {
                                    ladders.containsKey(blockNum) -> {
                                        Text("🪜", fontSize = 10.sp)
                                    }
                                    snakes.containsKey(blockNum) -> {
                                        Text("🐍", fontSize = 10.sp)
                                    }
                                }

                                if (isPlayerHere && isAiHere) {
                                    Row {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Red))
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Green))
                                    }
                                } else if (isPlayerHere) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color.Red)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                } else if (isAiHere) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color.Green)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                } else {
                                    Text(
                                        blockNum.toString(),
                                        fontSize = 8.sp,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Stats Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2332))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Current Standings:", fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.Red))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("You: $playerPosition / 100", color = Color.White)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.Green))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Yeti Opponent: $aiPosition / 100", color = Color.White)
                    }
                }
            }
        }
    }
}
