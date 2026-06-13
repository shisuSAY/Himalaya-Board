package com.example.games.tictactoe

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlinx.coroutines.delay
import androidx.compose.runtime.collectAsState
import com.example.core.data.DifficultyLevel
import com.example.core.data.AdaptiveAIEngine

@Composable
fun TicTacToeBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit,
    viewModel: com.example.core.ui.GameHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val progressFlow = viewModel.userProgress.collectAsState(initial = com.example.core.data.UserProgress())
    val progress = progressFlow.value

    var board by remember { mutableStateOf(List(9) { "" }) }
    var userIsTrishul by remember { mutableStateOf(true) } // Trishul = "🔱", Damru = "🪘"
    var isUserTurn by remember { mutableStateOf(true) }
    var useAI by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf("Your turn! Place Trishul (🔱)") }
    var winningIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    var winnerMessage by remember { mutableStateOf<String?>(null) }
    var chosenDifficulty by remember { mutableStateOf(DifficultyLevel.ADAPTIVE) }

    val activeDifficulty = AdaptiveAIEngine.determineActiveDifficulty(
        chosenDifficulty,
        progress.tictactoeWins,
        progress.tictactoeLosses
    )

    var nepaliReaction by remember { mutableStateOf("त्रिशूल चलाउ! (Strike your Trishul!)") }

    val userSymbol = if (userIsTrishul) "🔱" else "🪘"
    val opponentSymbol = if (userIsTrishul) "🪘" else "🔱"

    fun resetBoard() {
        board = List(9) { "" }
        winningIndices = emptyList()
        winnerMessage = null
        isUserTurn = userIsTrishul // Whoever is Trishul starts first
        statusMessage = if (isUserTurn) "Your turn! Place $userSymbol" else "Opponent thinking..."
    }

    fun checkWinner(b: List<String>): Pair<String?, List<Int>> {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Rows
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Cols
            listOf(0, 4, 8), listOf(2, 4, 6)                  // Diags
        )
        for (line in lines) {
            val s0 = b[line[0]]
            val s1 = b[line[1]]
            val s2 = b[line[2]]
            if (s0.isNotEmpty() && s0 == s1 && s0 == s2) {
                return Pair(s0, line)
            }
        }
        return Pair(null, emptyList())
    }

    // Adaptive Nepali reaction generation
    LaunchedEffect(board, winnerMessage) {
        if (board.count { it.isNotEmpty() } > 1) {
            val userScore = if (winnerMessage != null && winnerMessage!!.contains("You")) true else false
            nepaliReaction = AdaptiveAIEngine.getNepaleseFeedback(userScore || board.count { it == userSymbol } > board.count { it == opponentSymbol })
        }
    }

    // AI Opponent Strategy
    LaunchedEffect(isUserTurn, board, useAI, activeDifficulty) {
        if (!isUserTurn && useAI && winnerMessage == null) {
            statusMessage = "Shiva Opponent thinking... 🧘‍♂️"
            delay(800)
            
            // Collect open spots
            val openSpots = board.indices.filter { board[it].isEmpty() }
            if (openSpots.isNotEmpty()) {
                var chosenIdx = -1
                
                // EASY difficulty: sometimes intentionally miss blocks / wins
                val makeMistake = activeDifficulty == DifficultyLevel.EASY && kotlin.random.Random.nextDouble() < 0.35
                
                if (!makeMistake) {
                    // See if AI can win
                    for (spot in openSpots) {
                        val testBoard = board.toMutableList()
                        testBoard[spot] = opponentSymbol
                        if (checkWinner(testBoard).first == opponentSymbol) {
                            chosenIdx = spot
                            break
                        }
                    }
                    
                    // See if AI must block User
                    if (chosenIdx == -1) {
                        for (spot in openSpots) {
                            val testBoard = board.toMutableList()
                            testBoard[spot] = userSymbol
                            if (checkWinner(testBoard).first == userSymbol) {
                                chosenIdx = spot
                                break
                            }
                        }
                    }
                }
                
                // Otherwise random or center heuristic
                if (chosenIdx == -1) {
                    // Center is best
                    chosenIdx = if (openSpots.contains(4)) 4 else openSpots.random()
                }

                val nextBoard = board.toMutableList()
                nextBoard[chosenIdx] = opponentSymbol
                board = nextBoard

                val (winner, indices) = checkWinner(nextBoard)
                if (winner != null) {
                    winningIndices = indices
                    winnerMessage = "Shiva Opponent ($opponentSymbol) won!"
                    statusMessage = "Defeat! Try again to earn coins."
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_LOSE)
                    onGameFinished(50)
                } else if (nextBoard.none { it.isEmpty() }) {
                    winnerMessage = "It's a peace draw! 🤝"
                    statusMessage = "Draw! Both players fought well."
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)  // Draw is mild click
                    onGameFinished(100)
                } else {
                    isUserTurn = true
                    statusMessage = "Your turn! Place $userSymbol"
                }
            }
        }
    }

    fun makeMove(index: Int) {
        if (winnerMessage != null) return
        if (board[index].isNotEmpty() || (!isUserTurn && useAI)) {
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            return
        }

        val nextBoard = board.toMutableList()
        nextBoard[index] = if (isUserTurn) userSymbol else opponentSymbol
        board = nextBoard
        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)

        val (winner, indices) = checkWinner(nextBoard)
        if (winner != null) {
            winningIndices = indices
            winnerMessage = if (isUserTurn) "You ($userSymbol) Win! 🏆" else "Opponent ($opponentSymbol) Wins!"
            statusMessage = if (isUserTurn) "Victory! You earned bonus coins." else "Defeat!"
            val hapticEvent = if (isUserTurn) com.example.core.ui.GameHapticEvent.GAME_WIN else com.example.core.ui.GameHapticEvent.GAME_LOSE
            com.example.core.ui.HapticHelper.trigger(context, hapticEvent)
            onGameFinished(if (isUserTurn) 200 else 50)
        } else if (nextBoard.none { it.isEmpty() }) {
            winnerMessage = "It's a peace draw! 🤝"
            statusMessage = "A peaceful draw!"
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
            onGameFinished(100)
        } else {
            isUserTurn = !isUserTurn
            statusMessage = if (isUserTurn) "Your turn! Place $userSymbol" else "Opponent taking turn..."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("ttt_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "TRISHUL & DAMRU",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { resetBoard() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
            }
        }

        // Configuration
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { useAI = !useAI; resetBoard() },
                    colors = ButtonDefaults.buttonColors(containerColor = if (useAI) KathmanduCrimson else Color.Gray)
                ) {
                    Text(if (useAI) "AI Opponent" else "Local Pass & Play")
                }
                
                Button(
                    onClick = {
                        userIsTrishul = !userIsTrishul
                        resetBoard()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (userIsTrishul) TiharMarigold else Color(0xFF0288D1))
                ) {
                    Text(if (userIsTrishul) "Play as 🔱" else "Play as 🪘")
                }
            }
        }

        if (useAI) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141F2E)),
                border = androidx.compose.foundation.BorderStroke(1.dp, TiharMarigold.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "AI DIFFICULTY (बुद्धिचाल स्तर)",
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
                                    .clickable { chosenDifficulty = d },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = d.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.Black else Color.White,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (chosenDifficulty == DifficultyLevel.ADAPTIVE) {
                            "Adaptive Mode: Auto-scaled to ${activeDifficulty.name} (Win rate: ${(progress.tictactoeWins * 100 / maxOf(1, progress.tictactoeWins + progress.tictactoeLosses))}% 📈)"
                        } else {
                            "Manual Mode: Fixed at ${chosenDifficulty.name}"
                        },
                        fontSize = 11.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Nepali Voice: \"$nepaliReaction\"",
                        fontSize = 11.sp,
                        color = TiharMarigold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Active state status
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2332))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(statusMessage, fontWeight = FontWeight.Bold, color = Color.White)
                winnerMessage?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(it, fontSize = 18.sp, color = TiharMarigold, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Game Grid Board Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF211515))
                .border(4.dp, TiharMarigold, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (row in 0..2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0..2) {
                            val index = row * 3 + col
                            val symbol = board[index]
                            val isWinnerSpan = winningIndices.contains(index)
                            
                            val cellColor by animateColorAsState(
                                targetValue = when {
                                    isWinnerSpan -> TiharMarigold
                                    symbol.isNotEmpty() -> Color(0xFF352222)
                                    else -> Color(0xFF2B1B1B)
                                },
                                label = "color"
                            )

                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cellColor)
                                    .border(2.dp, TiharMarigold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable { makeMove(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    symbol,
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
