package com.example.games.sudoku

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
import androidx.compose.material.icons.filled.Check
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

@Composable
fun SudokuBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // 1-9 formatting mappings and Nepali translations
    val nepaliDigits = listOf("", "१", "२", "३", "४", "५", "६", "७", "८", "९")
    var useNepaliNumerals by remember { mutableStateOf(true) }
    
    // Default valid prefilled board coordinates and values
    val originalGrid = listOf(
        listOf(5,3,0, 0,7,0, 0,0,0),
        listOf(6,0,0, 1,9,5, 0,0,0),
        listOf(0,9,8, 0,0,0, 0,6,0),
        
        listOf(8,0,0, 0,6,0, 0,0,3),
        listOf(4,0,0, 8,0,3, 0,0,1),
        listOf(7,0,0, 0,2,0, 0,0,6),
        
        listOf(0,6,0, 0,0,0, 2,8,0),
        listOf(0,0,0, 4,1,9, 0,0,5),
        listOf(0,0,0, 0,8,0, 0,7,9)
    )

    val solvedGrid = listOf(
        listOf(5,3,4, 6,7,8, 9,1,2),
        listOf(6,7,2, 1,9,5, 3,4,8),
        listOf(1,9,8, 3,4,2, 5,6,7),
        
        listOf(8,5,9, 7,6,1, 4,2,3),
        listOf(4,2,6, 8,5,3, 7,9,1),
        listOf(7,1,3, 9,2,4, 8,5,6),
        
        listOf(9,6,1, 5,3,7, 2,8,4),
        listOf(2,8,7, 4,1,9, 6,3,5),
        listOf(3,4,5, 2,8,6, 1,7,9)
    )

    var currentGrid by remember {
        mutableStateOf(originalGrid.map { it.toMutableList() })
    }

    var selectedRow by remember { mutableIntStateOf(-1) }
    var selectedCol by remember { mutableIntStateOf(-1) }
    var statusMessage by remember { mutableStateOf("Tap any block, then tap a number below to fill.") }
    var showSudokuRules by remember { mutableStateOf(false) }

    fun resetSudoku() {
        currentGrid = originalGrid.map { it.toMutableList() }
        selectedRow = -1
        selectedCol = -1
        statusMessage = "Board reset completed successfully!"
    }

    fun enterNumber(num: Int) {
        if (selectedRow == -1 || selectedCol == -1) {
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            return
        }
        
        // Cannot change prefilled values
        if (originalGrid[selectedRow][selectedCol] != 0) {
            statusMessage = "Cannot change prefilled original blocks."
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            return
        }

        val updated = currentGrid.map { it.toMutableList() }
        updated[selectedRow][selectedCol] = num
        currentGrid = updated
        statusMessage = "Entered ${if (useNepaliNumerals) nepaliDigits[num] else num.toString()}."
        com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.MOVE_SUCCESS)
    }

    fun verifyBoard() {
        var completed = true
        var matches = true
        
        for (r in 0..8) {
            for (c in 0..8) {
                val value = currentGrid[r][c]
                if (value == 0) {
                    completed = false
                } else if (value != solvedGrid[r][c]) {
                    matches = false
                }
            }
        }

        if (completed && matches) {
            statusMessage = "Excellent! Perfect Sudoku Solver. Winner! 🎉"
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
            onGameFinished(300)
        } else if (!completed) {
            statusMessage = "Some blocks are still empty. Please complete them."
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
        } else {
            statusMessage = "The Sudoku has some errors. Please check and correct them!"
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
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
            IconButton(onClick = onBack, modifier = Modifier.testTag("sudoku_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "HIMALAYAN SUDOKU",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { resetSudoku() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
            }
        }

        // Action Config row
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
                    onClick = { useNepaliNumerals = !useNepaliNumerals },
                    colors = ButtonDefaults.buttonColors(containerColor = if (useNepaliNumerals) KathmanduCrimson else Color.Gray)
                ) {
                    Text(if (useNepaliNumerals) "Nepali numbers: active" else "Western numbers: active")
                }

                IconButton(onClick = { showSudokuRules = !showSudokuRules }) {
                    Icon(Icons.Default.Info, contentDescription = "Rules", tint = Color.White)
                }
            }
        }

        // Rules text
        AnimatedVisibility(visible = showSudokuRules) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sudoku Rules (सुडोकु निर्देशिका):", fontWeight = FontWeight.Bold, color = TiharMarigold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Each row, column, and 3x3 block box must contain numbers 1-9 exactly once.", fontSize = 13.sp)
                    Text("• Local heritage numerals १ (1) to ९ (9) are supported!", fontSize = 13.sp)
                }
            }
        }

        // Action Status message Companion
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
                Text(statusMessage, fontSize = 13.sp, color = Color.White, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = { verifyBoard() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Check", tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Submit")
                }
            }
        }

        // Sudoku 9x9 Grid board representation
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
                for (row in 0..8) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (col in 0..8) {
                            val value = currentGrid[row][col]
                            val isOriginal = originalGrid[row][col] != 0
                            val isSelected = selectedRow == row && selectedCol == col
                            
                            // Visual thick grid line margins separators (for 3x3 blocks boundaries)
                            val borderThickness = when {
                                isSelected -> 2.dp
                                else -> 0.5.dp
                            }
                            
                            val borderColor = when {
                                isSelected -> TiharMarigold
                                (row % 3 == 0 || col % 3 == 0) -> TiharMarigold.copy(alpha = 0.6f)
                                else -> Color.DarkGray
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        when {
                                            isSelected -> Color(0xFF421D1D)
                                            isOriginal -> Color(0xFF2A2323)
                                            else -> Color(0xFF1B1212)
                                        }
                                    )
                                    .border(borderThickness, borderColor)
                                    .clickable {
                                        selectedRow = row
                                        selectedCol = col
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                val textValue = if (value != 0) {
                                    if (useNepaliNumerals) nepaliDigits[value] else value.toString()
                                } else ""
                                
                                Text(
                                    text = textValue,
                                    color = if (isOriginal) TiharMarigold else Color.White,
                                    fontWeight = if (isOriginal) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Numeric keypad row for inserting numbers
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2332))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select Number to Fill:", fontSize = 12.sp, color = Color.LightGray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (i in 1..9) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(KathmanduCrimson)
                                .clickable { enterNumber(i) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (useNepaliNumerals) nepaliDigits[i] else i.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                    // Eraser option
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.DarkGray)
                            .clickable { enterNumber(0) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("❌", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
