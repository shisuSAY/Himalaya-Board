package com.example.games.baghchal

import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ui.DhakaBorderPane
import com.example.ui.theme.ButterLampOrange
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlinx.coroutines.delay

import androidx.compose.runtime.collectAsState
import com.example.core.data.DifficultyLevel
import com.example.core.data.AdaptiveAIEngine

@Composable
fun BaghchalBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit,
    viewModel: com.example.core.ui.GameHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val progressFlow = viewModel.userProgress.collectAsState(initial = com.example.core.data.UserProgress())
    val progress = progressFlow.value

    var state by remember { mutableStateOf(BaghchalEngine.getInitialState()) }
    var useAI by remember { mutableStateOf(true) }
    var userIsGoat by remember { mutableStateOf(true) }
    var showTutorial by remember { mutableStateOf(false) }
    var chosenDifficulty by remember { mutableStateOf(DifficultyLevel.ADAPTIVE) }

    val activeDifficulty = AdaptiveAIEngine.determineActiveDifficulty(
        chosenDifficulty,
        progress.baghchalWins,
        progress.baghchalLosses
    )

    var nepaliReaction by remember { mutableStateOf("खेल सुरु गरौ! (Let's start the game!)") }

    LaunchedEffect(state.tigersCapturedGoats, state.goatsActiveCount) {
        if (state.tigersCapturedGoats > 0 || state.goatsActiveCount < 20) {
            val isUserWinning = if (userIsGoat) state.goatsActiveCount > 12 else state.tigersCapturedGoats > 2
            nepaliReaction = AdaptiveAIEngine.getNepaleseFeedback(isUserWinning)
        }
    }
    
    // Tutorial states
    var tutorialStep by remember { mutableStateOf(0) }
    val tutorialLessons = listOf(
        "Introduction: Baghchal is a 2-player board game. There are 4 Tigers (corners) and 20 Goats.",
        "GOAT Placement Phase: Goats start. You must place all 20 goats on any free intersection node. Tigers can leap to capture them.",
        "TIGER Jump Attack: Tigers slide 1 step, or leap over a Goat to an empty spot behind it to capture/kill it!",
        "GOAT Squeezing Phase: Once placed, slide goats to adjacent connected nodes to encircle and trap the Tigers.",
        "Winning Condition: Goats win if ALL 4 tigers cannot move. Tigers win if they hunt/capture 5 goats!"
    )

    // Real Text To Speech vocal auxiliary tutoring engine
    var voiceOverEnabled by remember { mutableStateOf(false) }
    val tts = remember {
        var ttsInstance: android.speech.tts.TextToSpeech? = null
        ttsInstance = android.speech.tts.TextToSpeech(context) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                ttsInstance?.language = java.util.Locale.US
            }
        }
        ttsInstance
    }
    
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            tts?.shutdown()
        }
    }

    LaunchedEffect(tutorialStep, voiceOverEnabled, showTutorial) {
        if (showTutorial && voiceOverEnabled) {
            tts?.speak(tutorialLessons[tutorialStep], android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "baghchal_tutorial")
        } else {
            tts?.stop()
        }
    }

    // AI triggers
    LaunchedEffect(state.isGoatTurn, useAI, userIsGoat, state.winningPiece) {
        if (state.winningPiece == null) {
            if (!state.isGoatTurn && useAI && userIsGoat) {
                // AI controls tigers
                delay(800)
                state = BaghchalEngine.getAITigerMove(state, activeDifficulty)
            } else if (state.isGoatTurn && useAI && !userIsGoat) {
                // AI controls goats
                delay(800)
                state = BaghchalEngine.getAIGoatMove(state, activeDifficulty)
            }
        } else {
            // Game Finished
            val winner = state.winningPiece
            val userWon = (winner == Piece.GOAT && userIsGoat) || (winner == Piece.TIGER && !userIsGoat)
            val hapticEvent = if (userWon) com.example.core.ui.GameHapticEvent.GAME_WIN else com.example.core.ui.GameHapticEvent.GAME_LOSE
            com.example.core.ui.HapticHelper.trigger(context, hapticEvent)
            
            val baseReward = if (userWon) 250 else 50
            onGameFinished(baseReward)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "BAGHCHAL (बाघ चाल)",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontSize = 20.sp
            )
            Row {
                IconButton(onClick = { showTutorial = !showTutorial }) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = "Tutorial",
                        tint = if (showTutorial) TiharMarigold else Color.Gray
                    )
                }
                IconButton(onClick = { state = BaghchalEngine.getInitialState() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Game", tint = Color.White)
                }
            }
        }

        // Mode switchers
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
                    onClick = { useAI = !useAI },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (useAI) KathmanduCrimson else Color.Gray
                    )
                ) {
                    Text(if (useAI) "AI Opponent" else "Pass & Play")
                }

                Button(
                    onClick = {
                        userIsGoat = !userIsGoat
                        state = BaghchalEngine.getInitialState()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (userIsGoat) ButterLampOrange else Color(0xFF2E7D32)
                    )
                ) {
                    Text(if (userIsGoat) "Play as Goats 🐐" else "Play as Tigers 🐅")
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
                        listOf(com.example.core.data.DifficultyLevel.EASY, com.example.core.data.DifficultyLevel.MEDIUM, com.example.core.data.DifficultyLevel.HARD, com.example.core.data.DifficultyLevel.ADAPTIVE).forEach { d ->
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
                        text = if (chosenDifficulty == com.example.core.data.DifficultyLevel.ADAPTIVE) {
                            "Adaptive Mode: Auto-scaled to ${activeDifficulty.name} (Win rate: ${(progress.baghchalWins * 100 / maxOf(1, progress.baghchalWins + progress.baghchalLosses))}% 📈)"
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

        // Active Tutorial Panel with premium borders and audible voice-over narration controls
        AnimatedVisibility(visible = showTutorial) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .border(2.2.dp, TiharMarigold, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = "Guide", tint = TiharMarigold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "How to Play (पाठशाला)",
                                style = MaterialTheme.typography.titleMedium,
                                color = TiharMarigold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        // Voice-over toggle or pulsing equalizer
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (voiceOverEnabled) {
                                // Mini reactive animated equalizer wave bars representing voice audio playing!
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    val infiniteTransition = rememberInfiniteTransition(label = "eq")
                                    val ratio1 by infiniteTransition.animateFloat(
                                        initialValue = 0.2f, targetValue = 0.9f,
                                        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
                                        label = "v1"
                                    )
                                    val ratio2 by infiniteTransition.animateFloat(
                                        initialValue = 0.8f, targetValue = 0.3f,
                                        animationSpec = infiniteRepeatable(tween(350), RepeatMode.Reverse),
                                        label = "v2"
                                    )
                                    val ratio3 by infiniteTransition.animateFloat(
                                        initialValue = 0.4f, targetValue = 0.95f,
                                        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
                                        label = "v3"
                                    )
                                    listOf(ratio1, ratio2, ratio3).forEach { ratio ->
                                        Canvas(modifier = Modifier.size(width = 3.dp, height = 14.dp)) {
                                            drawRect(
                                                color = TiharMarigold,
                                                topLeft = Offset(0f, size.height * (1f - ratio)),
                                                size = size.copy(height = size.height * ratio)
                                            )
                                        }
                                    }
                                }
                            }
                            
                            IconButton(
                                onClick = { 
                                    voiceOverEnabled = !voiceOverEnabled 
                                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Voice Tutor",
                                    tint = if (voiceOverEnabled) KathmanduCrimson else Color.Gray,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = tutorialLessons[tutorialStep],
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (tutorialStep > 0) {
                            Button(
                                onClick = { 
                                    tutorialStep--
                                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = KathmanduCrimson),
                                modifier = Modifier.border(1.2.dp, TiharMarigold, RoundedCornerShape(50))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Prev",
                                    tint = TiharMarigold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Prev", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        if (tutorialStep < tutorialLessons.size - 1) {
                            Button(
                                onClick = { 
                                    tutorialStep++
                                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = KathmanduCrimson),
                                modifier = Modifier.border(1.2.dp, TiharMarigold, RoundedCornerShape(50))
                            ) {
                                Text("Next", color = Color.White, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "Next",
                                    tint = TiharMarigold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = { 
                                    showTutorial = false 
                                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.border(1.2.dp, TiharMarigold, RoundedCornerShape(50))
                            ) {
                                Text("Got It!", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Status Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF243042))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontSize = 15.sp
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Text(
                        text = "Goats Placed: ${state.goatsPlaced}/20",
                        color = ButterLampOrange,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Goats Captured: ${state.tigersCapturedGoats}/5",
                        color = KathmanduCrimson,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Play Grid Board Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF211515))
                .border(6.dp, TiharMarigold, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Draw Baghchal connections grid lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = 40f
                val w = size.width - pad * 2f
                val h = size.height - pad * 2f
                val stepX = w / 4f
                val stepY = h / 4f
                
                // Draw Board outer border and square lines
                for (i in 0..4) {
                    val x = pad + i * stepX
                    val y = pad + i * stepY
                    
                    // Orthogonal Column lines
                    drawLine(
                        color = TiharMarigold,
                        start = Offset(x, pad),
                        end = Offset(x, pad + h),
                        strokeWidth = 4f
                    )
                    
                    // Orthogonal Row lines
                    drawLine(
                        color = TiharMarigold,
                        start = Offset(pad, y),
                        end = Offset(pad + w, y),
                        strokeWidth = 4f
                    )
                }
                
                // Draw Diagonal lines
                // Primary diagonals: (0,0) to (4,4), and (4,0) to (0,4)
                drawLine(
                    color = TiharMarigold,
                    start = Offset(pad, pad),
                    end = Offset(pad + w, pad + h),
                    strokeWidth = 4f
                )
                drawLine(
                    color = TiharMarigold,
                    start = Offset(pad + w, pad),
                    end = Offset(pad, pad + h),
                    strokeWidth = 4f
                )
                
                // Mid diamonds lines: (2,0)-(4,2)-(2,4)-(0,2)-(2,0)
                drawLine(
                    color = TiharMarigold,
                    start = Offset(pad + stepX * 2f, pad),
                    end = Offset(pad + w, pad + stepY * 2f),
                    strokeWidth = 4f
                )
                drawLine(
                    color = TiharMarigold,
                    start = Offset(pad + w, pad + stepY * 2f),
                    end = Offset(pad + stepX * 2f, pad + h),
                    strokeWidth = 4f
                )
                drawLine(
                    color = TiharMarigold,
                    start = Offset(pad + stepX * 2f, pad + h),
                    end = Offset(pad, pad + stepY * 2f),
                    strokeWidth = 4f
                )
                drawLine(
                    color = TiharMarigold,
                    start = Offset(pad, pad + stepY * 2f),
                    end = Offset(pad + stepX * 2f, pad),
                    strokeWidth = 4f
                )
                
                // Secondary diagonals corners to mids
                // (0,0) to center diamond
                drawLine(
                    color = TiharMarigold,
                    start = Offset(pad + stepX * 2f, pad + stepY * 2f),
                    end = Offset(pad, pad),
                    strokeWidth = 4f
                )
            }

            // Interactive Intersections UI
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (row in 0..4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0..4) {
                            val index = row * 5 + col
                            val piece = state.board[index]
                            val isSelected = state.selectedPosition == index
                            val validDestinations = state.selectedPosition?.let { BaghchalEngine.getValidMoves(state, it) } ?: emptyList()
                            val isValidTarget = validDestinations.contains(index)
                            
                            BaghchalIntersection(
                                piece = piece,
                                isSelected = isSelected,
                                isValidTarget = isValidTarget,
                                onClick = {
                                    val oldBoard = state.board
                                    val oldSel = state.selectedPosition
                                    val nextState = BaghchalEngine.handleCellClick(state, index)
                                    if (nextState != state) {
                                        if (nextState.board != oldBoard) {
                                            // Actively moved or placed piece
                                            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
                                        } else if (nextState.selectedPosition != oldSel) {
                                            // Simply changed selection
                                            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                                        }
                                        state = nextState
                                    } else {
                                        // Tried invalid cell action click
                                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Footer note
        Text(
            text = "Tip: Tigers must eat goats, Goats must corner tigers. Enjoy!",
            color = Color.LightGray,
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 24.dp)
        )
    }
}

@Composable
fun BaghchalIntersection(
    piece: Piece,
    isSelected: Boolean,
    isValidTarget: Boolean,
    onClick: () -> Unit
) {
    val highlightColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color.Yellow
            isValidTarget -> Color(0xFF2E7D32).copy(alpha = 0.8f)
            else -> Color.Transparent
        },
        animationSpec = tween(150),
        label = "highlight"
    )

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(highlightColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Draw the visual pieces
        when (piece) {
            Piece.EMPTY -> {
                // Little intersection point indicator
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.5f))
                )
            }
            Piece.TIGER -> {
                // Visual Tiger Token
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFE65100), KathmanduCrimson)
                            )
                        )
                        .border(2.dp, TiharMarigold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐅", fontSize = 20.sp)
                }
            }
            Piece.GOAT -> {
                // Visual Goat Token
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color.White, Color(0xFFB0BEC5))
                            )
                        )
                        .border(2.dp, Color.DarkGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐐", fontSize = 16.sp)
                }
            }
        }
    }
}
