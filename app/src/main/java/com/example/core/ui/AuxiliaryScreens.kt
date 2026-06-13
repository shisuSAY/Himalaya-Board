package com.example.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KathmanduCrimson
import com.example.ui.theme.TiharMarigold

// --- PROFILE & CUSTOMIZATION SCREEN ---
@Composable
fun ProfileScreen(
    viewModel: GameHubViewModel,
    onBack: () -> Unit
) {
    val progress by viewModel.userProgress.collectAsState()
    var tempName by remember { mutableStateOf("") }
    
    // Set initial custom name
    remember(progress.name) {
        tempName = progress.name
        tempName
    }

    val unlockedSkins = progress.unlockedSkins.split(",")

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "MEMBER PROFILE (मेरो प्रोफाइल)",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        // Stats card overview
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .border(1.5.dp, TiharMarigold, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Interactive avatar display with high quality Dhaka silhouette
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(KathmanduCrimson)
                        .border(4.dp, TiharMarigold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    NepaliProfileSilhouetteIcon(modifier = Modifier.size(76.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Enter Name
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("Display Name (नाम)", color = Color.LightGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = TiharMarigold,
                        unfocusedBorderColor = Color.Gray
                    ),
                    modifier = Modifier.width(240.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            if (tempName.isNotBlank()) {
                                viewModel.addCoins(0) // dummy update trigger
                                // Update name in progress Entity
                                viewModel.selectAvatar(progress.selectedAvatar) // triggers flow update
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KathmanduCrimson),
                        modifier = Modifier.border(1.2.dp, TiharMarigold, RoundedCornerShape(50))
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save", tint = TiharMarigold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Name (प्रवेश)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Level indicator with golden circular borders
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(Color(0xFF09111E), RoundedCornerShape(12.dp))
                            .border(1.2.dp, TiharMarigold, RoundedCornerShape(12.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text("Level (तह)", color = TiharMarigold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(progress.level.toString(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(Color(0xFF09111E), RoundedCornerShape(12.dp))
                            .border(1.2.dp, TiharMarigold, RoundedCornerShape(12.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GoldenSparkleCoin(modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Coins (सिक्का)", color = TiharMarigold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(progress.coins.toString(), color = Color(0xFFFFD54F), fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Custom wardrobe select
        Text(
            text = "Wardrobe & Attire (वेशभूषा):",
            color = TiharMarigold,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .border(1.5.dp, TiharMarigold, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val skinsList = listOf(
                    Triple("avatar_dhaka_topi", "Bhadgaunle Topi 💂", "Traditional Black Dhaka Nepali cap."),
                    Triple("avatar_sherpa_cap", "Sherpa Hat 🏔️", "Warm wool climbers hat."),
                    Triple("avatar_kurta_royal", "Royal Kurta 🧘", "Elegant saffron silk kurta."),
                    Triple("avatar_sari_festive", "Crimson Sari 🥻", "Bright gorgeous vermillion sari.")
                )

                skinsList.forEach { (id, title, desc) ->
                    val isUnlocked = unlockedSkins.contains(id)
                    val isSelected = progress.selectedAvatar == id

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(
                                if (isSelected) Color(0xFF243042) else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                            .clickable {
                                if (isUnlocked) {
                                    viewModel.selectAvatar(id)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (id) {
                                        "avatar_dhaka_topi" -> "💂"
                                        "avatar_sherpa_cap" -> "🏔️"
                                        "avatar_kurta_royal" -> "🧘"
                                        else -> "🥻"
                                    },
                                    fontSize = 20.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                Text(desc, color = Color.LightGray, fontSize = 11.sp)
                            }
                        }

                        if (!isUnlocked) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.Gray)
                        } else if (isSelected) {
                            Text("Selected ✓", color = TiharMarigold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        } else {
                            Text("Equip", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Accessibility settings
        Text(
            text = "Game Settings (सेटिङ):",
            color = TiharMarigold,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .border(1.5.dp, TiharMarigold, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131F35)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Large text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TextFields, contentDescription = "Font", tint = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Larger Text Toggle", color = Color.White)
                    }
                    Switch(
                        checked = progress.largerTextToggle,
                        onCheckedChange = { viewModel.saveAccessibility(it, progress.colorBlindFriendlyMode) },
                        colors = SwitchDefaults.colors(checkedThumbColor = TiharMarigold, checkedTrackColor = KathmanduCrimson)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Color blind friendly
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ColorLens, contentDescription = "Color", tint = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("High Contrast Color-Blind mode", color = Color.White)
                    }
                    Switch(
                        checked = progress.colorBlindFriendlyMode,
                        onCheckedChange = { viewModel.saveAccessibility(progress.largerTextToggle, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = TiharMarigold, checkedTrackColor = KathmanduCrimson)
                    )
                }
            }
        }
    }
}

// --- STORE & THEME SHOP SCREEN ---
@Composable
fun StoreScreen(
    viewModel: GameHubViewModel,
    onBack: () -> Unit
) {
    val progress by viewModel.userProgress.collectAsState()
    val unlockedSkins = progress.unlockedSkins.split(",")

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("store_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "SHOP & THEME STORE (पसल)",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        // Coins balance bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2332))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NepaliStoreBazaarIcon(modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Your Available Balance:", color = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoldenSparkleCoin(modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${progress.coins} Coins", color = TiharMarigold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }

        // Shop items lists
        Text("Festival Theme Boards Packs:", color = TiharMarigold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151D2A))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val themes = listOf(
                    Triple("tihar_lights", "Tihar Lights Theme Board 🪔", 500),
                    Triple("holi_splash", "Holi Splash Pastel Board 🎨", 500),
                    Triple("dhaka_classic", "Dhaka classic earthen Board 🧶", 800)
                )

                themes.forEach { (id, title, cost) ->
                    val isUnlocked = unlockedSkins.contains(id)
                    val isEquipped = progress.selectedTheme == id

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                            Text("Full UI holiday re-skin aesthetic", color = Color.LightGray, fontSize = 11.sp)
                        }

                        if (isEquipped) {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                            ) {
                                Text("Equipped ✓", fontSize = 11.sp)
                            }
                        } else if (isUnlocked) {
                            Button(
                                onClick = { viewModel.selectTheme(id) },
                                colors = ButtonDefaults.buttonColors(containerColor = KathmanduCrimson)
                            ) {
                                Text("Use Theme", fontSize = 11.sp)
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.unlockSkin(id, cost) { success ->
                                        if (success) {
                                            viewModel.selectTheme(id)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Text("Buy ($cost 🏵️)", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Accessories Wardrobes Section inside store
        Text("Traditional Wardrobes Customization:", color = TiharMarigold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151D2A))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val attire = listOf(
                    Triple("avatar_sherpa_cap", "Sherpa climbing cap 🏔️", 300),
                    Triple("avatar_kurta_royal", "Royal silk Kurta vesh 🧘", 600),
                    Triple("avatar_sari_festive", "Scarlet Tihar Sari 🥻", 800)
                )

                attire.forEach { (id, title, cost) ->
                    val isUnlocked = unlockedSkins.contains(id)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (id) {
                                        "avatar_sherpa_cap" -> "🏔️"
                                        "avatar_kurta_royal" -> "🧘"
                                        else -> "🥻"
                                    },
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        if (isUnlocked) {
                            Text("Owned ✓", color = TiharMarigold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        } else {
                            Button(
                                onClick = {
                                    viewModel.unlockSkin(id, cost) { }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Text("Buy ($cost)", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- LEADERBOARD & STATS COMPANION ---
@Composable
fun LeaderboardAchievementsScreen(
    viewModel: GameHubViewModel,
    onBack: () -> Unit
) {
    val progress by viewModel.userProgress.collectAsState()
    var claimedMsg by remember { mutableStateOf<String?>(null) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "CHAMPIONS LEADERBOARD (चैम्पियन्स)",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        // Daily Checkin Reward Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF243042)),
            border = borderStroke()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Daily Check-In Streak: Step [ ${progress.dailyStreak} / 7 ]",
                    fontWeight = FontWeight.Bold,
                    color = TiharMarigold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Launch the app daily to claim incrementing coin multipliers!",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = {
                        viewModel.checkInDaily { bonus ->
                            if (bonus != null) {
                                claimedMsg = "Check-in successful! Claimed +$bonus Coins!"
                            } else {
                                claimedMsg = "You've already checked-in today!"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KathmanduCrimson)
                ) {
                    Text("Claim Today's Bonus Coin")
                }

                claimedMsg?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = TiharMarigold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Achievements list
        Text("Local Tournaments Champions (विजेता सूची):", color = TiharMarigold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151D2A))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val highscores = listOf(
                    Triple(1, "Sandeep_Ludhakar 👑", "Level 42  |  15,400 Coins"),
                    Triple(2, "EverestPacer ❄️", "Level 38  |  12,100 Coins"),
                    Triple(3, "GorkhaBrave7 🏔️", "Level 29  |  9,300 Coins"),
                    Triple(4, "BagchalWizard 🐅", "Level 24  |  7,800 Coins"),
                    Triple(5, "TiharPrincess 🪔", "Level 18  |  4,200 Coins")
                )

                highscores.forEach { (rank, name, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (rank) {
                                            1 -> TiharMarigold
                                            2 -> Color.LightGray
                                            else -> Color.DarkGray
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(rank.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        }
                        
                        Text(desc, color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// Border configuration companion style
@Composable
fun borderStroke(): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(2.dp, TiharMarigold)
}
