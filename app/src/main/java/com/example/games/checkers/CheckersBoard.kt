package com.example.games.checkers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

data class CheckerPiece(
    val id: Int,
    var row: Int,
    var col: Int,
    val isRed: Boolean, // Red user, gold/yellow AI
    var isKing: Boolean = false
)

enum class CheckersMode { VS_AI, LOCAL, ONLINE }

@Composable
fun CheckersBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit,
    viewModel: com.example.core.ui.GameHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var gameMode by remember { mutableStateOf(CheckersMode.VS_AI) }
    var pieces by remember { mutableStateOf(generateInitialCheckers()) }
    var selectedPieceId by remember { mutableStateOf<Int?>(null) }
    var isUserTurn by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf("Red player: select a checker token to begin.") }
    
    var playerCaptured by remember { mutableStateOf(0) }
    var opponentCaptured by remember { mutableStateOf(0) }

    var showChatPanel by remember { mutableStateOf(false) }
    var chatMessages by remember { mutableStateOf(listOf("System: Connected to Royal Checkers!")) }
    var enteredChat by remember { mutableStateOf("") }
    
    var showRules by remember { mutableStateOf(false) }
    var isSearchingOnline by remember { mutableStateOf(false) }

    fun addChat(msg: String) {
        val current = chatMessages.toMutableList()
        current.add(msg)
        chatMessages = current
    }

    fun findPieceAt(row: Int, col: Int): CheckerPiece? {
        return pieces.find { it.row == row && it.col == col }
    }

    // AI logic
    fun performAIMove() {
        if (pieces.none { !it.isRed }) return
        
        coroutineScope.launch {
            statusMessage = "Sherpa Bot AI thinking..."
            delay(1200)
            
            val aiPieces = pieces.filter { !it.isRed }
            var moved = false
            
            // Try jump move first
            for (p in aiPieces) {
                val directions = if (p.isKing) listOf(-1, 1) else listOf(1) // Gold pieces move down (increasing row)
                for (dr in directions) {
                    for (dc in listOf(-1, 1)) {
                        val targetRow = p.row + dr
                        val targetCol = p.col + dc
                        val jumpRow = p.row + dr * 2
                        val jumpCol = p.col + dc * 2
                        
                        if (jumpRow in 0..7 && jumpCol in 0..7) {
                            val target = findPieceAt(targetRow, targetCol)
                            val dest = findPieceAt(jumpRow, jumpCol)
                            if (target != null && target.isRed && dest == null) {
                                // Capture!
                                pieces = pieces.filter { it.id != target.id }.map {
                                    if (it.id == p.id) {
                                        val kingStatus = p.isKing || jumpRow == 7
                                        it.copy(row = jumpRow, col = jumpCol, isKing = kingStatus)
                                    } else it
                                }
                                opponentCaptured += 1
                                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
                                addChat("Sherpa Bot: Captured your red checker piece!")
                                moved = true
                                break
                            }
                        }
                    }
                    if (moved) break
                }
                if (moved) break
            }
            
            // Try standard move
            if (!moved) {
                for (p in aiPieces.shuffled()) {
                    val directions = if (p.isKing) listOf(-1, 1) else listOf(1)
                    var possibleMoves = mutableListOf<Pair<Int, Int>>()
                    for (dr in directions) {
                        for (dc in listOf(-1, 1)) {
                            val r = p.row + dr
                            val c = p.col + dc
                            if (r in 0..7 && c in 0..7 && findPieceAt(r, c) == null) {
                                possibleMoves.add(Pair(r, c))
                            }
                        }
                    }
                    if (possibleMoves.isNotEmpty()) {
                        val chosen = possibleMoves.random()
                        pieces = pieces.map {
                            if (it.id == p.id) {
                                val kingStatus = p.isKing || chosen.first == 7
                                it.copy(row = chosen.first, col = chosen.second, isKing = kingStatus)
                            } else it
                        }
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                        moved = true
                        break
                    }
                }
            }
            
            // Determine winner
            if (pieces.none { it.isRed }) {
                statusMessage = "Defeat! Sherpa Bot AI captured all pieces."
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_LOSE)
                delay(2000)
                onGameFinished(50)
            } else {
                isUserTurn = true
                statusMessage = "Your Turn! Direct a Red checker."
            }
        }
    }

    // Handles grid tile selection
    fun onTileClicked(row: Int, col: Int) {
        if (!isUserTurn && gameMode == CheckersMode.VS_AI) return

        val clickedPiece = findPieceAt(row, col)
        
        if (clickedPiece != null) {
            if (clickedPiece.isRed == isUserTurn) {
                // Select piece
                selectedPieceId = clickedPiece.id
                statusMessage = "Selected Piece at ($row, $col). Tap destination square."
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
            } else {
                statusMessage = "Error: That piece is owned by your opponent."
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            }
        } else if (selectedPieceId != null) {
            // Destination selected
            val p = pieces.find { it.id == selectedPieceId } ?: return
            
            val rowDiff = row - p.row
            val colDiff = col - p.col
            
            // Standard slide or Jump check
            val isDiagonal = abs(rowDiff) == abs(colDiff)
            val isValidDirection = p.isKing || (p.isRed && rowDiff < 0) || (!p.isRed && rowDiff > 0)
            
            if (isDiagonal && isValidDirection) {
                if (abs(rowDiff) == 1) {
                    // Standard move
                    pieces = pieces.map {
                        if (it.id == p.id) {
                            val kingPromote = p.isKing || (p.isRed && row == 0)
                            it.copy(row = row, col = col, isKing = kingPromote)
                        } else it
                    }
                    selectedPieceId = null
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
                    
                    if (gameMode == CheckersMode.VS_AI) {
                        isUserTurn = false
                        performAIMove()
                    } else {
                        isUserTurn = !isUserTurn
                        statusMessage = "${if (isUserTurn) "Red" else "Gold"}'s Turn!"
                    }
                } else if (abs(rowDiff) == 2) {
                    // Jump/Capture move
                    val middleRow = p.row + rowDiff / 2
                    val middleCol = p.col + colDiff / 2
                    val middlePiece = findPieceAt(middleRow, middleCol)
                    
                    if (middlePiece != null && middlePiece.isRed != p.isRed) {
                        // Capture! Remove opponent piece
                        pieces = pieces.filter { it.id != middlePiece.id }.map {
                            if (it.id == p.id) {
                                val kingPromote = p.isKing || (p.isRed && row == 0)
                                it.copy(row = row, col = col, isKing = kingPromote)
                            } else it
                        }
                        selectedPieceId = null
                        playerCaptured += 1
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                        addChat("You: Captured a checker piece!")
                        
                        // Check win
                        if (pieces.none { !it.isRed }) {
                            statusMessage = "Congratulations! You won the Checkers battle! 🎉"
                            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                            coroutineScope.launch {
                                delay(2000)
                                onGameFinished(300)
                            }
                        } else {
                            if (gameMode == CheckersMode.VS_AI) {
                                isUserTurn = false
                                performAIMove()
                            } else {
                                isUserTurn = !isUserTurn
                                statusMessage = "${if (isUserTurn) "Red" else "Gold"}'s Turn!"
                            }
                        }
                    } else {
                        statusMessage = "Failed: No diagonal opponent to jump."
                        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
                    }
                } else {
                    statusMessage = "Invalid slide. Maximum move is diagonal jump (2 tiles)."
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
                }
            } else {
                statusMessage = "Invalid move: must slide diagonally forwards!"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            }
        }
    }

    fun startOnlineMatch() {
        isSearchingOnline = true
        coroutineScope.launch {
            delay(1500)
            isSearchingOnline = false
            gameMode = CheckersMode.ONLINE
            addChat("System: Match with GorkhaPilot live!")
            statusMessage = "Connected! You are RED - slide diagonal downwards."
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09111E)) // Theme Blue
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper App Navbar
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
                "HIMALAYAN CHECKERS",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = TiharMarigold,
                letterSpacing = 1.sp
            )
            IconButton(onClick = {
                pieces = generateInitialCheckers()
                playerCaptured = 0
                opponentCaptured = 0
                isUserTurn = true
                selectedPieceId = null
                statusMessage = "Board resets. Red starts first."
            }) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
            }
        }

        // Mode Navigation Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = { gameMode = CheckersMode.VS_AI; isUserTurn = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gameMode == CheckersMode.VS_AI) KathmanduCrimson else Color(0xFF131F35)
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TiharMarigold)
            ) {
                Text("vs Sherpa AI", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Button(
                modifier = Modifier.weight(1.5f),
                onClick = { startOnlineMatch() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gameMode == CheckersMode.ONLINE) KathmanduCrimson else Color(0xFF131F35)
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TiharMarigold)
            ) {
                Text(
                    if (isSearchingOnline) "Searching..." else "Online Match 🌐",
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
                    Text("Checkers Guide & Promotion:", fontWeight = FontWeight.Bold, color = TiharMarigold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("1. Red pieces begin at bottom rows and slide diagonally forwards (Upward direction).", fontSize = 12.sp, color = Color.White)
                    Text("2. Jump over adjacent enemy tokens diagonally to capture them.", fontSize = 12.sp, color = Color.White)
                    Text("3. Reach the 8th row (topmost) to PROMOTE to Crimson Emperor King 👑!", fontSize = 12.sp, color = Color.White)
                    Text("4. King pieces can slide diagonally backwards and forwards.", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Capture score ticker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Red (You)", color = Color.LightGray, fontSize = 11.sp)
                Text("Captured: $playerCaptured", color = TiharMarigold, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
            Box(
                modifier = Modifier
                    .background(KathmanduCrimson, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isUserTurn) "RED TURN" else "GOLD TURN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Gold (AI)", color = Color.LightGray, fontSize = 11.sp)
                Text("Captured: $opponentCaptured", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 8x8 CHECKERBOARD INTERACTIVE GRID
        Column(
            modifier = Modifier
                .size(320.dp)
                .border(6.dp, Color(0xFF5D4037), RoundedCornerShape(8.dp)) // Wooden outer boundary
                .clip(RoundedCornerShape(8.dp))
        ) {
            for (r in 0..7) {
                Row(modifier = Modifier.weight(1f)) {
                    for (c in 0..7) {
                        val isDarkSquare = (r + c) % 2 == 1
                        val squareBg = if (isDarkSquare) Color(0xFF131F35) else Color(0xFFE5C090) // Alternating slate / wood
                        
                        val piece = findPieceAt(r, c)
                        val isSelected = piece != null && selectedPieceId == piece.id

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(squareBg)
                                .border(
                                    width = if (isSelected) 2.5.dp else 0.dp,
                                    color = if (isSelected) TiharMarigold else Color.Transparent
                                )
                                .clickable { onTileClicked(r, c) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != null) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (piece.isRed) KathmanduCrimson else TiharMarigold)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (piece.isKing) {
                                        Text("👑", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chat Console for online local lobbies
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .border(1.2.dp, TiharMarigold.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1422))
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showChatPanel = !showChatPanel }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💬 CHECKERS LOBBY TALK", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Black)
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
                                placeholder = { Text("Exchange tactics...", fontSize = 11.sp, color = Color.Gray) },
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
                                        coroutineScope.launch {
                                            delay(1500)
                                            addChat("GorkhaPilot: Sharp tactic! Let the pieces move.")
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

        // System bottom notification label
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

private fun generateInitialCheckers(): List<CheckerPiece> {
    val list = mutableListOf<CheckerPiece>()
    var id = 1

    // Gold/AI pieces top 3 rows (0, 1, 2) on dark squares
    for (r in 0..2) {
        for (c in 0..7) {
            if ((r + c) % 2 == 1) {
                list.add(CheckerPiece(id++, r, c, isRed = false))
            }
        }
    }

    // Red/User pieces bottom 3 rows (5, 6, 7) on dark squares
    for (r in 5..7) {
        for (c in 0..7) {
            if ((r + c) % 2 == 1) {
                list.add(CheckerPiece(id++, r, c, isRed = true))
            }
        }
    }

    return list
}
