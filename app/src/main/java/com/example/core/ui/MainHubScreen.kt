package com.example.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold

data class BoardGameItem(
    val id: String,
    val title: String,
    val nepaliTranslation: String,
    val emoji: String,
    val category: String,
    val playersCount: String
)

@Composable
fun MainHubScreen(
    viewModel: GameHubViewModel,
    onNavigateToGame: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToStore: () -> Unit,
    onNavigateToLeaderboard: () -> Unit
) {
    val progress by viewModel.userProgress.collectAsState()

    // Traditional local music beat configurations
    var activeRhythmIdx by remember { mutableStateOf(0) }
    val rhythms = listOf(
        "Madal Slow Beat (मादल ताल)",
        "Sarangi folk Melody (सारङ्गी धुन)",
        "Tihar Folk Lights (देउसी भैलो)",
        "Everest calm Wind (मन्द हावा)"
    )

    // Sound waves animation variables
    val infiniteTransition = rememberInfiniteTransition(label = "music")
    val barHeightRatio by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bars"
    )

    // Complete Board compilation game items
    val games = listOf(
        BoardGameItem("baghchal", "BAGHCHAL", "बाघ चाल", "🐅", "Classic Board", "2 Players"),
        BoardGameItem("ludo", "KATHMANDU LUDO", "लुडो", "🎲", "Party Dice", "2-4 Players"),
        BoardGameItem("snakes", "NAGA & LADDERS", "साँप सिढी", "🐍", "Casual Dice", "2 Players"),
        BoardGameItem("tictactoe", "TRISHUL & DAMRU", "त्रिशूल र डमरु", "🔱", "Alignment Grid", "2 Players"),
        BoardGameItem("sudoku", "HIMALAYA SUDOKU", "सुडोकु", "🧩", "Grid Puzzle", "Single Player"),
        BoardGameItem("marriage", "MARRIAGE DECK", "म्यारिज", "🃏", "Card Practice", "Single Player"),
        BoardGameItem("chess", "COURT CHESS", "बुद्धिचाल", "👑", "Strategy Board", "2 Players"),
        BoardGameItem("carrom", "HIMALAYA CARROM", "क्यारम", "🎯", "Classic Slider", "2 Players"),
        BoardGameItem("checkers", "ROYAL CHECKERS", "चेकर्स", "🏁", "Strategy Board", "2 Players")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Upper Dawn Skies and Mountain panorama with flutter prayer flags
        HimalayanSkyBanner()

        // Reactive Stats widget toolbar below the banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile entry
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1B2332))
                    .clickable { onNavigateToProfile() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(KathmanduCrimson),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (progress.selectedAvatar) {
                            "avatar_dhaka_topi" -> "💂"
                            "avatar_sherpa_cap" -> "🏔️"
                            "avatar_kurta_royal" -> "🧘"
                            else -> "🥻"
                        },
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(progress.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    Text("Level ${progress.level}", color = TiharMarigold, fontSize = 10.sp)
                }
            }

            // Wallet Coins
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1B2332))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldenSparkleCoin(modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${progress.coins} Coins", color = TiharMarigold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Horizontal Menu widgets links: Shop, Achievements, Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Store shortcut
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToStore() }
                    .border(1.5.dp, TiharMarigold, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
                elevation = CardDefaults.cardElevation(6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NepaliStoreBazaarIcon(modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Store (पसल)", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                        Text("Topis & Outfits", color = Color.LightGray, fontSize = 9.sp)
                    }
                }
            }

            // Leaderboard shortcut
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToLeaderboard() }
                    .border(1.5.dp, TiharMarigold, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
                elevation = CardDefaults.cardElevation(6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeaderboardPodiumIcon(modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Champs (तह)", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                        Text("Daily Streak Coins", color = Color.LightGray, fontSize = 9.sp)
                    }
                }
            }
        }

        // Music rhythm box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .border(1.5.dp, TiharMarigold, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = {
                        activeRhythmIdx = (activeRhythmIdx + 1) % rhythms.size
                    }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Music", tint = TiharMarigold)
                    }
                    Column {
                        Text("Himalayan Ambient Rhythm:", fontSize = 11.sp, color = Color.LightGray)
                        Text(rhythms[activeRhythmIdx], fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    }
                }

                // Interactive bouncing audio waves indicator bars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(24.dp)
                ) {
                    for (i in 1..4) {
                        Canvas(modifier = Modifier.size(width = 4.dp, height = 24.dp)) {
                            drawRect(
                                color = TiharMarigold,
                                topLeft = Offset(0f, size.height * (1f - (barHeightRatio * (i * 0.25f)))),
                                size = size.copy(height = size.height * (barHeightRatio * (i * 0.25f)))
                            )
                        }
                    }
                }
            }
        }

        // Grid Title Selection Label
        Text(
            text = "Select Traditional Board Game:",
            color = TiharMarigold,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp)
        )

        // Custom Grid Row selection layout for high speed compilation compliance
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Display games in pairs
            games.chunked(2).forEach { rowList ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowList.forEach { game ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                        ) {
                            GridGameCard(game = game, onClick = { onNavigateToGame(game.id) })
                        }
                    }
                    if (rowList.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// Modular beautiful game action card item grid with custom vector icons & haptic hover pressing feedback
@Composable
fun GridGameCard(
    game: BoardGameItem,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "press_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .border(2.dp, TiharMarigold, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (isPressed) 2.dp else 10.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Background subtle Kathmandu Dhaka weave watermark
            DhakaPatternBackground(
                modifier = Modifier.matchParentSize(),
                alpha = 0.04f
            )

            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    HimalayanGameIcon(
                        gameId = game.id,
                        modifier = Modifier.size(54.dp)
                    )
                    
                    Text(
                        text = game.playersCount,
                        fontSize = 10.sp,
                        color = Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                
                Text(
                    text = game.nepaliTranslation,
                    style = MaterialTheme.typography.bodySmall,
                    color = TiharMarigold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
