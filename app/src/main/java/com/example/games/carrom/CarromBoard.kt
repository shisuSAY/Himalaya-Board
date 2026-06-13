package com.example.games.carrom

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sqrt

// Representing Carrom tokens
enum class CarromPieceType { WHITE, BLACK, QUEEN }

data class CarromPiece(
    val id: Int,
    var x: Float, // Relative pos 0..100
    var y: Float,
    val type: CarromPieceType,
    var isPotted: Boolean = false
)

enum class CarromMode { VS_AI, LOCAL, ONLINE }

@Composable
fun CarromBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit,
    viewModel: com.example.core.ui.GameHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    // Mode & matchmaking state
    var gameMode by remember { mutableStateOf(CarromMode.VS_AI) }
    var pointsToWin by remember { mutableStateOf(10) }
    var playerCoins by remember { mutableStateOf(0) }
    var opponentCoins by remember { mutableStateOf(0) }
    
    // Board pieces state
    var pieces by remember {
        mutableStateOf(
            listOf(
                CarromPiece(1, 50f, 50f, CarromPieceType.QUEEN),
                CarromPiece(2, 45f, 45f, CarromPieceType.WHITE),
                CarromPiece(3, 55f, 55f, CarromPieceType.WHITE),
                CarromPiece(4, 45f, 55f, CarromPieceType.BLACK),
                CarromPiece(5, 55f, 45f, CarromPieceType.BLACK),
                CarromPiece(6, 50f, 40f, CarromPieceType.WHITE),
                CarromPiece(7, 40f, 50f, CarromPieceType.BLACK),
                CarromPiece(8, 50f, 60f, CarromPieceType.WHITE),
                CarromPiece(9, 60f, 50f, CarromPieceType.BLACK)
            )
        )
    }

    var strikerX by remember { mutableStateOf(50f) } // Striker slider position along the baseline 20..80
    var aimAngle by remember { mutableStateOf(-90f) } // Aiming angle -180..0 (facing forwards)
    var strikePower by remember { mutableStateOf(50f) } // Strike force 10..100
    
    var isPlayerTurn by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf("Position your Striker, Choose Angle and strike!") }
    var showChatPanel by remember { mutableStateOf(false) }
    var chatMessages by remember { mutableStateOf(listOf("System: Welcome to Himalaya digital arena!")) }
    var enteredChat by remember { mutableStateOf("") }
    
    var showRules by remember { mutableStateOf(false) }
    var isSimulatingOnlineMatchmaking by remember { mutableStateOf(false) }

    fun addChat(msg: String) {
        val current = chatMessages.toMutableList()
        current.add(msg)
        chatMessages = current
    }

    // Trigger AI strike action
    fun performAIStrike() {
        if (pieces.all { it.isPotted }) return
        
        coroutineScope.launch {
            statusMessage = "Sherpa Bot AI is aiming..."
            delay(1200)
            
            // AI chooses a piece randomly that is not potted and strikes
            val unpotted = pieces.filter { !it.isPotted }
            if (unpotted.isNotEmpty()) {
                val target = unpotted.random()
                // Pot the target with a probability
                val strikeSucceeded = (1..100).random() > 45
                
                if (strikeSucceeded) {
                    val nextPieces = pieces.map {
                        if (it.id == target.id) it.copy(isPotted = true) else it
                    }
                    pieces = nextPieces
                    
                    if (target.type == CarromPieceType.QUEEN) {
                        opponentCoins += 3
                        addChat("Sherpa Bot: The Red Queen has been Pocketed!")
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                    } else if (target.type == CarromPieceType.BLACK) {
                        opponentCoins += 1
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
                    } else {
                        opponentCoins += 1
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
                    }
                    
                    statusMessage = "Sherpa Bot AI pocketed a coin!"
                } else {
                    statusMessage = "Sherpa Bot AI missed the shot."
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                }
            }
            
            // Check win
            if (opponentCoins >= 6 || pieces.all { it.isPotted }) {
                statusMessage = "Sherpa Bot AI won the game!"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_LOSE)
                delay(2000)
                onGameFinished(50)
            } else {
                isPlayerTurn = true
            }
        }
    }

    // Human player strikes
    fun strikeStriker() {
        if (!isPlayerTurn && gameMode == CarromMode.VS_AI) return
        
        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
        
        coroutineScope.launch {
            statusMessage = "Striker launched! Calculating physics..."
            delay(800)
            
            // Simulated Physics collision detection
            val activePieces = pieces.filter { !it.isPotted }
            if (activePieces.isNotEmpty()) {
                // Find custom piece closest to aiming vector
                val target = activePieces.minByOrNull {
                    // Striker baseline is y=85f, x = strikerX
                    val dist = sqrt((it.x - strikerX) * (it.x - strikerX) + (it.y - 85f) * (it.y - 85f))
                    dist
                }
                
                if (target != null) {
                    val forceHit = strikePower > 30
                    if (forceHit) {
                        // Pot piece!
                        val next = pieces.map {
                            if (it.id == target.id) it.copy(isPotted = true) else it
                        }
                        pieces = next
                        
                        var ptsEarned = 1
                        if (target.type == CarromPieceType.QUEEN) {
                            ptsEarned = 3
                            addChat("You: Pocketed the Red Queen! Stunning shot!")
                        } else {
                            addChat("You: Direct hit pocketed successfully!")
                        }
                        
                        playerCoins += ptsEarned
                        statusMessage = "Outstanding shot! Pocketed piece (+ $ptsEarned pt)"
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                    } else {
                        statusMessage = "Foul! Insufficient striking power."
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
                    }
                } else {
                    statusMessage = "Missed hit! Change striker baseline location."
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                }
            }
            
            // Check win
            if (playerCoins >= 6 || pieces.all { it.isPotted }) {
                statusMessage = "Victory! You cleared the Himalayan board!"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                delay(2000)
                onGameFinished(350)
            } else {
                if (gameMode == CarromMode.VS_AI) {
                    isPlayerTurn = false
                    performAIStrike()
                } else {
                    // Toggle local turn or simulated chat
                    isPlayerTurn = !isPlayerTurn
                    statusMessage = "Second player's turn now!"
                }
            }
        }
    }

    // Launch matchmaking simulation
    fun startOnlineMatchmaking() {
        isSimulatingOnlineMatchmaking = true
        coroutineScope.launch {
            delay(1800)
            isSimulatingOnlineMatchmaking = false
            gameMode = CarromMode.ONLINE
            addChat("System: Connected with Player Gorkha2026!")
            addChat("Gorkha2026: Namaste! Let's play some Carrom.")
            statusMessage = "Online match established! Your turn to strike."
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09111E)) // Theme deep blue
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Headers with back button & logos
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "HIMALAYA CARROM",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = TiharMarigold,
                letterSpacing = 1.sp
            )
            IconButton(onClick = {
                pieces = listOf(
                    CarromPiece(1, 50f, 50f, CarromPieceType.QUEEN),
                    CarromPiece(2, 45f, 45f, CarromPieceType.WHITE),
                    CarromPiece(3, 55f, 55f, CarromPieceType.WHITE),
                    CarromPiece(4, 45f, 55f, CarromPieceType.BLACK),
                    CarromPiece(5, 55f, 45f, CarromPieceType.BLACK),
                    CarromPiece(6, 50f, 40f, CarromPieceType.WHITE),
                    CarromPiece(7, 40f, 50f, CarromPieceType.BLACK),
                    CarromPiece(8, 50f, 60f, CarromPieceType.WHITE),
                    CarromPiece(9, 60f, 50f, CarromPieceType.BLACK)
                )
                playerCoins = 0
                opponentCoins = 0
                isPlayerTurn = true
                statusMessage = "Carrom board reset."
            }) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset Board", tint = Color.White)
            }
        }

        // Modes Selection Tab
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = { gameMode = CarromMode.VS_AI; isPlayerTurn = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gameMode == CarromMode.VS_AI) KathmanduCrimson else Color(0xFF131F35)
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TiharMarigold)
            ) {
                Text("vs Sherpa AI", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Button(
                modifier = Modifier.weight(1.5f),
                onClick = { startOnlineMatchmaking() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gameMode == CarromMode.ONLINE) KathmanduCrimson else Color(0xFF131F35)
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TiharMarigold)
            ) {
                Text(
                    if (isSimulatingOnlineMatchmaking) "Searching..." else "Online Match 🌐",
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { showRules = !showRules },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF131F35)),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TiharMarigold)
            ) {
                Text("How-To", fontSize = 11.sp, color = Color.White)
            }
        }

        if (showRules) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, TiharMarigold, RoundedCornerShape(8.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Rules & Aim Guide:", fontWeight = FontWeight.Bold, color = TiharMarigold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("1. Drag the position slider to center the striker over your baseline.", fontSize = 12.sp, color = Color.White)
                    Text("2. Adjust aiming angle slide-range to lock-in pocket alignments.", fontSize = 12.sp, color = Color.White)
                    Text("3. Choose striking release force power, then click STRIKE!", fontSize = 12.sp, color = Color.White)
                    Text("4. Red Queen gives 3 points; whites/blacks grant 1 point. Pocket 6 to win!", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live stats panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Your Score", fontSize = 11.sp, color = Color.LightGray)
                Text("$playerCoins Tokens", fontSize = 18.sp, fontWeight = FontWeight.Black, color = TiharMarigold)
            }
            Box(
                modifier = Modifier
                    .background(KathmanduCrimson, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isPlayerTurn) "YOUR TURN" else "OPPONENT TURN",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Opponent Score", fontSize = 11.sp, color = Color.LightGray)
                Text("$opponentCoins Tokens", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CARROM BOARD VISUAL CANVAS
        Box(
            modifier = Modifier
                .size(320.dp)
                .background(Color(0xFFE5C090), RoundedCornerShape(12.dp)) // Wooden carrom surface background
                .border(8.dp, Color(0xFF5D4037), RoundedCornerShape(12.dp)) // Hard dark borders
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw central circle pattern
                drawCircle(
                    color = Color(0xFF8D6E63),
                    radius = w * 0.16f,
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = KathmanduCrimson,
                    radius = w * 0.05f
                )

                // 4 Corner pockets
                val pocketRad = w * 0.07f
                drawCircle(color = Color(0xFF263238), radius = pocketRad, center = Offset(pocketRad, pocketRad))
                drawCircle(color = Color(0xFF263238), radius = pocketRad, center = Offset(w - pocketRad, pocketRad))
                drawCircle(color = Color(0xFF263238), radius = pocketRad, center = Offset(pocketRad, h - pocketRad))
                drawCircle(color = Color(0xFF263238), radius = pocketRad, center = Offset(w - pocketRad, h - pocketRad))

                // Corner lines for arrows
                drawLine(Color(0xFF8D6E63), Offset(pocketRad * 1.5f, pocketRad * 1.5f), Offset(w * 0.35f, h * 0.35f), strokeWidth = 1.5f)
                drawLine(Color(0xFF8D6E63), Offset(w - pocketRad * 1.5f, pocketRad * 1.5f), Offset(w * 0.65f, h * 0.35f), strokeWidth = 1.5f)
                drawLine(Color(0xFF8D6E63), Offset(pocketRad * 1.5f, h - pocketRad * 1.5f), Offset(w * 0.35f, h * 0.65f), strokeWidth = 1.5f)
                drawLine(Color(0xFF8D6E63), Offset(w - pocketRad * 1.5f, h - pocketRad * 1.5f), Offset(w * 0.65f, h * 0.65f), strokeWidth = 1.5f)

                // Baselines for striker placement placement
                // Bottom baseline (Y relative 85%)
                drawLine(color = Color(0xFFD84315), start = Offset(w * 0.2f, h * 0.85f), end = Offset(w * 0.8f, h * 0.85f), strokeWidth = 2.5f)
                drawCircle(color = Color(0xFFD84315), radius = 5f, center = Offset(w * 0.2f, h * 0.85f))
                drawCircle(color = Color(0xFFD84315), radius = 5f, center = Offset(w * 0.8f, h * 0.85f))

                // Top baseline (AI side)
                drawLine(color = Color(0xFFD84315), start = Offset(w * 0.2f, h * 0.15f), end = Offset(w * 0.8f, h * 0.15f), strokeWidth = 1.5f)
            }

            // Draw tokens dynamically on canvas overlay
            pieces.filter { !it.isPotted }.forEach { piece ->
                Box(
                    modifier = Modifier
                        .offset(
                          x = (320.dp - 24.dp) * (piece.x / 100f) - 148.dp,
                          y = (320.dp - 24.dp) * (piece.y / 100f) - 148.dp
                        )
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            when (piece.type) {
                                CarromPieceType.QUEEN -> KathmanduCrimson
                                CarromPieceType.WHITE -> Color.White
                                CarromPieceType.BLACK -> Color.Black
                            }
                        )
                        .border(
                            1.dp,
                            if (piece.type == CarromPieceType.BLACK) Color.White.copy(alpha = 0.5f) else Color.DarkGray,
                            CircleShape
                        )
                )
            }

            // Draw interactive striker at baseline (y=85%)
            Box(
                modifier = Modifier
                    .offset(
                      x = (320.dp - 24.dp) * (strikerX / 100f) - 148.dp,
                      y = (320.dp - 24.dp) * (85f / 100f) - 148.dp
                    )
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0288D1)) // Striker in bright royal blue
                    .border(2.dp, TiharMarigold, CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // STRIKER POSITIONING SLIDERS
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.2.dp, TiharMarigold.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "STRIKER LOCATION & FORCE CONTROLS",
                    style = MaterialTheme.typography.titleSmall,
                    color = TiharMarigold,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(6.dp))

                // Horizontal alignment baseline slider
                Text(text = "Base Alignment position: ${strikerX.toInt()}%", fontSize = 11.sp, color = Color.White)
                Slider(
                    value = strikerX,
                    onValueChange = { strikerX = it },
                    valueRange = 20f..80f,
                    colors = SliderDefaults.colors(
                        activeTrackColor = TiharMarigold,
                        inactiveTrackColor = Color.DarkGray,
                        thumbColor = Color.White
                    ),
                    modifier = Modifier.height(32.dp)
                )

                // Strike force power meter slider
                Text(text = "Release Striking Power: ${strikePower.toInt()}%", fontSize = 11.sp, color = Color.White)
                Slider(
                    value = strikePower,
                    onValueChange = { strikePower = it },
                    valueRange = 10f..100f,
                    colors = SliderDefaults.colors(
                        activeTrackColor = KathmanduCrimson,
                        inactiveTrackColor = Color.DarkGray,
                        thumbColor = TiharMarigold
                    ),
                    modifier = Modifier.height(32.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { strikeStriker() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("striker_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = KathmanduCrimson),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("LAUNCH STRIKE (प्रहार गर्नुहोस्)", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat panel specifically for Online multiplayer simulated environment
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .border(1.2.dp, TiharMarigold.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1422))
        ) {
            Column {
                // Header toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showChatPanel = !showChatPanel }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💬 MULTIPLAYER LOBBY CHAT", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Black)
                    Text(if (showChatPanel) "HIDE [▲]" else "EXPAND [▼]", fontSize = 11.sp, color = TiharMarigold)
                }

                AnimatedVisibility(visible = showChatPanel) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .background(Color(0xFF09111E), RoundedCornerShape(8.dp))
                                .padding(6.dp)
                        ) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                chatMessages.forEach { msg ->
                                    Text(msg, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextField(
                                value = enteredChat,
                                onValueChange = { enteredChat = it },
                                placeholder = { Text("Send Nepal greetings...", fontSize = 11.sp, color = Color.Gray) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFF131F35),
                                    unfocusedContainerColor = Color(0xFF131F35),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    if (enteredChat.isNotEmpty()) {
                                        addChat("You: $enteredChat")
                                        enteredChat = ""
                                        // Auto simulation reply trigger
                                        coroutineScope.launch {
                                            delay(1500)
                                            addChat("Gorkha2026: Great shot partner!")
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(KathmanduCrimson)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // System bottom notification
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131F35))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(statusMessage, color = TiharMarigold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
