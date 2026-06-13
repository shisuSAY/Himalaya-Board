package com.example.games.chess

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

data class ChessPiece(
    val id: String,
    val name: String, // "Raja", "Mantri", "Hathi", "Unt", "Ghora", "Pyada"
    val isRed: Boolean,
    val icon: String
)

@Composable
fun ChessBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var board by remember {
        mutableStateOf(generateInitialChessBoard())
    }
    
    var selectedIdx by remember { mutableIntStateOf(-1) }
    var redTurn by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf("Red Turn: Tap a red piece to view and slide.") }
    var showChessInstructions by remember { mutableStateOf(false) }

    fun resetChess() {
        board = generateInitialChessBoard()
        selectedIdx = -1
        redTurn = true
        statusMessage = "Court setup complete. Red King starts first."
    }

    fun makeMove(index: Int) {
        val clickedPiece = board[index]
        
        if (selectedIdx == -1) {
            if (clickedPiece != null && clickedPiece.isRed == redTurn) {
                selectedIdx = index
                statusMessage = "Selected ${clickedPiece.name}. Select destination block."
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
            } else if (clickedPiece != null) {
                statusMessage = "It's ${if (redTurn) "Red" else "Gold"} players Turn!"
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            }
        } else {
            val fromPiece = board[selectedIdx]!!
            if (index == selectedIdx) {
                selectedIdx = -1
                statusMessage = "Deselected."
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
                return
            }

            // Simple movement slide execution
            val nextBoard = board.toMutableList()
            nextBoard[index] = fromPiece
            nextBoard[selectedIdx] = null
            board = nextBoard
            
            selectedIdx = -1
            redTurn = !redTurn
            
            // Capture checking summary
            if (clickedPiece != null) {
                statusMessage = "Captured opponent's ${clickedPiece.name}! " +
                        "${if (redTurn) "Red" else "Gold"} Turn takes over."
                if (clickedPiece.name == "Raja") {
                    statusMessage = "THE RAJA CAPTURED! MATCH WINNER! 🎉"
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                    onGameFinished(350)
                } else {
                    com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN) // Celebration double click
                }
            } else {
                statusMessage = "${if (redTurn) "Red" else "Gold"} players Turn."
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("chess_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "NEPALI CHESS (बुद्धिचाल)",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            IconButton(onClick = { resetChess() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
            }
        }

        // Instructions Toggle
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Offline 2-Player Court Match", color = Color.LightGray, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
                IconButton(onClick = { showChessInstructions = !showChessInstructions }) {
                    Icon(Icons.Default.Info, contentDescription = "Rules", tint = Color.White)
                }
            }
        }

        AnimatedVisibility(visible = showChessInstructions) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Court Roles Naming (बुद्धिचाल दर्जा):", fontWeight = FontWeight.Bold, color = TiharMarigold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Raja (King - 👑): Core crown holding monarch.", fontSize = 13.sp)
                    Text("• Mantri (Minister/Queen - 💂): Direct adviser with open omnidirectional lines.", fontSize = 13.sp)
                    Text("• Hathi (Elephant/Rook - 🐘): Strong straight orthogonal strides.", fontSize = 13.sp)
                    Text("• Unt (Camel/Bishop - 🐫): Elegant diagonal routes.", fontSize = 13.sp)
                    Text("• Ghora (Knight/Horse - 🐎): L-shaped leaps over obstructions.", fontSize = 13.sp)
                    Text("• Pyada (Soldier - 💂): Brave foot soldiers advancing forward.", fontSize = 13.sp)
                }
            }
        }

        // Active State Status companion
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
                Text("Turn Info Tracker", fontSize = 11.sp, color = Color.LightGray)
                Text(statusMessage, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            }
        }

        // Traditional 8x8 Chess Board Layout Grid
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF211515))
                .border(3.dp, TiharMarigold, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (row in 0..7) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (col in 0..7) {
                            val index = row * 8 + col
                            val piece = board[index]
                            val isDarkBlock = (row + col) % 2 == 1
                            val isSelected = selectedIdx == index

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        when {
                                            isSelected -> TiharMarigold
                                            isDarkBlock -> Color(0xFF332020)
                                            else -> Color(0xFF4E342E).copy(alpha = 0.3f)
                                        }
                                    )
                                    .border(1.dp, Color.Black.copy(alpha = 0.15f))
                                    .clickable { makeMove(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (piece != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (piece.isRed) KathmanduCrimson else TiharMarigold
                                            )
                                            .border(1.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(piece.icon, fontSize = 15.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun generateInitialChessBoard(): List<ChessPiece?> {
    val b = MutableList<ChessPiece?>(64) { null }
    
    // Pieces Configuration templates
    val redPieces = listOf(
        ChessPiece("rH1", "Hathi", true, "🐘"),
        ChessPiece("rG1", "Ghora", true, "🐎"),
        ChessPiece("rU1", "Unt", true, "🐫"),
        ChessPiece("rM", "Mantri", true, "💂"),
        ChessPiece("rR", "Raja", true, "👑"),
        ChessPiece("rU2", "Unt", true, "🐫"),
        ChessPiece("rG2", "Ghora", true, "🐎"),
        ChessPiece("rH2", "Hathi", true, "🐘")
    )

    val goldPieces = listOf(
        ChessPiece("gH1", "Hathi", false, "🐘"),
        ChessPiece("gG1", "Ghora", false, "🐎"),
        ChessPiece("gU1", "Unt", false, "🐫"),
        ChessPiece("gM", "Mantri", false, "💂"),
        ChessPiece("gR", "Raja", false, "👑"),
        ChessPiece("gU2", "Unt", false, "🐫"),
        ChessPiece("gG2", "Ghora", false, "🐎"),
        ChessPiece("gH2", "Hathi", false, "🐘")
    )

    // Layout row 0 (Gold player back row)
    for (i in 0..7) {
        b[i] = goldPieces[i]
        b[8 + i] = ChessPiece("gP$i", "Pyada", false, "💂")
    }

    // Layout row 7 (Red player back row)
    for (i in 0..7) {
        b[48 + i] = ChessPiece("rP$i", "Pyada", true, "💂")
        b[56 + i] = redPieces[i]
    }

    return b
}
