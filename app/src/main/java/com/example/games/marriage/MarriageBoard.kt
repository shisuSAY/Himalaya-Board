package com.example.games.marriage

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

data class MarriageCard(
    val suit: String, // "♥️", "♦️", "♠️", "♣️"
    val rank: String, // "A", "2"-"10", "J", "Q", "K"
    val isMaal: Boolean = false
)

@Composable
fun MarriageBoardScreen(
    onBack: () -> Unit,
    onGameFinished: (coinsReward: Int) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedCards by remember { mutableStateOf<List<MarriageCard>>(emptyList()) }
    var currentMaalPoint by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf("Combine 3 cards to check if they form a Tunnela, Sequence, or Maal!") }
    var showMarriageRules by remember { mutableStateOf(false) }

    // Cards generator
    val suits = listOf("♥️", "♦️", "♠️", "♣️")
    val ranks = listOf("7", "8", "9", "10", "J", "Q", "K", "A")
    val cardDeck = remember {
        suits.flatMap { suit ->
            ranks.map { rank ->
                MarriageCard(suit, rank, isMaal = (rank == "10" || rank == "J"))
            }
        }.shuffled()
    }

    fun resetDeck() {
        selectedCards = emptyList()
        currentMaalPoint = 0
        statusMessage = "Deck shuffled! Build your series combinations."
    }

    fun calculateCombinationPoints(cards: List<MarriageCard>): Pair<String, Int> {
        if (cards.size < 3) return Pair("Select at least 3 cards", 0)
        
        val c1 = cards[0]
        val c2 = cards[1]
        val c3 = cards[2]

        // 1. Check Tunnela (three identical cards)
        if (c1.rank == c2.rank && c1.rank == c3.rank && c1.suit == c2.suit && c1.suit == c3.suit) {
            return Pair("TUNNELA (तुरुप) - Extremely Rare! 💎", 15)
        }

        // 2. Check Three of a Kind (different suits same rank)
        if (c1.rank == c2.rank && c1.rank == c3.rank) {
            return Pair("TRIO (तिन पत्ती) - Valid Set!", 5)
        }

        // 3. Check Pure Sequence / Run (same suit, consecutive ranks)
        val sortedRanks = cards.map { ranks.indexOf(it.rank) }.sorted()
        val sameSuit = c1.suit == c2.suit && c2.suit == c3.suit
        if (sameSuit && sortedRanks[2] - sortedRanks[1] == 1 && sortedRanks[1] - sortedRanks[0] == 1) {
            return Pair("PURE RUN (क्रमबद्ध सिक्वेंस) - Excellent!", 10)
        }

        // 4. Dirty sequence with Maal wildcard
        val hasWild = cards.any { it.isMaal }
        if (hasWild && sortedRanks[2] - sortedRanks[0] <= 3) {
            return Pair("DIRTY RUN (मिस्रित रन) with Wildcard!", 3)
        }

        // Baseline card points
        var totalCoins = 0
        cards.forEach { if (it.isMaal) totalCoins += 5 }
        return Pair("Simple Combination Configuration", totalCoins)
    }

    fun selectCard(card: MarriageCard) {
        if (selectedCards.contains(card)) {
            selectedCards = selectedCards.filter { it != card }
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
        } else {
            if (selectedCards.size >= 3) {
                selectedCards = listOf(card)
            } else {
                selectedCards = selectedCards + card
            }
            com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.UI_CLICK)
        }

        if (selectedCards.size == 3) {
            val (desc, pts) = calculateCombinationPoints(selectedCards)
            currentMaalPoint = pts
            statusMessage = "$desc (Points: $pts)"
            
            if (pts > 0) {
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.GAME_WIN)
                onGameFinished(pts * 10)
            } else {
                com.example.core.ui.HapticHelper.trigger(context, com.example.core.ui.GameHapticEvent.ERROR_INVALID)
            }
        } else {
            statusMessage = "Add ${3 - selectedCards.size} more card(s) to verify combo."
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
            IconButton(onClick = onBack, modifier = Modifier.testTag("marriage_back")) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "MARRIAGE PRACTICE DECK",
                style = MaterialTheme.typography.titleLarge,
                color = TiharMarigold,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            IconButton(onClick = { resetDeck() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Shuffle", tint = Color.White)
            }
        }

        // Switch instructions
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
                Text("Practice forming winning Hands", color = Color.LightGray, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
                IconButton(onClick = { showMarriageRules = !showMarriageRules }) {
                    Icon(Icons.Default.Info, contentDescription = "Rules", tint = Color.White)
                }
            }
        }

        AnimatedVisibility(visible = showMarriageRules) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Marriage Card Rules (म्यारिज नियमहरू):", fontWeight = FontWeight.Bold, color = TiharMarigold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• Tunnela (तुरुप): Three exact same card ranks & suits (e.g. 7♥️ + 7♥️ + 7♥️). Highly valued!", fontSize = 13.sp)
                    Text("• Pure Run (रन): 3 sequential cards same suit (e.g. 8♣️ + 9♣️ + 10♣️).", fontSize = 13.sp)
                    Text("• Maal (माल): Special wildcard cards which carry direct bonus multiplier points.", fontSize = 13.sp)
                }
            }
        }

        // Combined score indicator
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2332))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(statusMessage, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                if (currentMaalPoint > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Reward Awarded: +${currentMaalPoint * 10} Coins! 🏵️", color = TiharMarigold, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Active Selected Hand Visual list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(130.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            if (selectedCards.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(2.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No cards selected. Select 3 cards below!", color = Color.Gray, fontSize = 14.sp)
                }
            } else {
                selectedCards.forEach { card ->
                    MarriageCardToken(card = card, isSelected = true, onClick = { selectCard(card) })
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        }

        // Deck selection scrolling list
        Text("Traditional Deck Practice Rows:", color = TiharMarigold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .height(120.dp)
                .background(Color(0xFF15181F), RoundedCornerShape(12.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Display first 6 cards
            cardDeck.take(6).forEach { card ->
                val active = selectedCards.contains(card)
                MarriageCardToken(card = card, isSelected = active, onClick = { selectCard(card) })
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .height(120.dp)
                .background(Color(0xFF15181F), RoundedCornerShape(12.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Display next 6 cards
            cardDeck.drop(6).take(6).forEach { card ->
                val active = selectedCards.contains(card)
                MarriageCardToken(card = card, isSelected = active, onClick = { selectCard(card) })
            }
        }
    }
}

@Composable
fun MarriageCardToken(
    card: MarriageCard,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isRedSuit = (card.suit == "♥️" || card.suit == "♦️")
    
    Card(
        modifier = Modifier
            .width(62.dp)
            .height(96.dp)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) TiharMarigold else Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFECEFF1) else Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    card.rank,
                    color = if (isRedSuit) KathmanduCrimson else Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(card.suit, fontSize = 12.sp)
            }
            
            // Central symbol icon
            Text(
                text = if (card.isMaal) "🌟" else card.suit,
                fontSize = 24.sp
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (card.isMaal) "Maal" else "",
                    fontSize = 9.sp,
                    color = KathmanduCrimson,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
