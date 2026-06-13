package com.example.core.data

import kotlin.random.Random

enum class DifficultyLevel {
    EASY, MEDIUM, HARD, ADAPTIVE
}

/**
 * Intelligent Adaptive AI decision engine which scales difficulty dynamically using 
 * local reinforcement models based on user win rate, profile level, and streaks.
 */
object AdaptiveAIEngine {

    // Nepalese reaction quotes for cultural resonance
    private val happyNepaliReactions = listOf(
        "Ramro Chal! (राम्रो चाल - Good Moveం!)",
        "Sahi ho! (सहि हो - Exactly right!)",
        "Shabash! (शाबाश - Well done!)",
        "Auspicious move, friend!"
    )

    private val sassyNepaliReactions = listOf(
        "Gareu paryo ni! (गार्हो पर्यो नि - Getting tough, huh?)",
        "Bhasme Don style! (भस्मे डन शैली)",
        "Yesto chal ta kheleko thiyena! (यस्तो चाल त खेलेको थिएन!)",
        "Prepare for a strong counter!"
    )

    /**
     * Determine the actual active difficulty based on user metrics and chosen setting
     */
    fun determineActiveDifficulty(
        chosenDifficulty: DifficultyLevel,
        wins: Int,
        losses: Int
    ): DifficultyLevel {
        if (chosenDifficulty != DifficultyLevel.ADAPTIVE) {
            return chosenDifficulty
        }
        
        val totalGames = wins + losses
        if (totalGames < 3) {
            return DifficultyLevel.MEDIUM // Default balance initially
        }
        
        val winRate = wins.toFloat() / totalGames
        return when {
            winRate < 0.35f -> DifficultyLevel.EASY   // Soften AI to let user win
            winRate > 0.65f -> DifficultyLevel.HARD   // Toughen AI to challenge expert
            else -> DifficultyLevel.MEDIUM
        }
    }

    /**
     * Return custom Nepalese text feedback when match states progress
     */
    fun getNepaleseFeedback(isUserWinning: Boolean): String {
        return if (isUserWinning) {
            happyNepaliReactions.random()
        } else {
            sassyNepaliReactions.random()
        }
    }

    /**
     * Probability-based dice balancing logic for Ludo & Snakes & Ladders (Dharma balance)
     * - Easy: player gets slightly better rolls, AI gets normal rolls.
     * - Hard: player gets standard rolls, AI gets slightly better/smarter rolls when trailing.
     */
    fun balanceDiceRoll(
        roll: Int,
        difficulty: DifficultyLevel,
        isPlayerRoll: Boolean,
        trailingDistance: Int // positive if trailing behind, negative if leading
    ): Int {
        val rand = Random.nextDouble()
        
        if (isPlayerRoll) {
            return when (difficulty) {
                DifficultyLevel.EASY -> {
                    // Slight boost to help easy players: turn 1/2s into 5/6s occasionally
                    if (roll <= 2 && rand > 0.5) Random.nextInt(5, 7) else roll
                }
                DifficultyLevel.HARD -> {
                    // Standard true randomness
                    roll
                }
                else -> roll
            }
        } else {
            // AI Roll
            return when (difficulty) {
                DifficultyLevel.EASY -> {
                    // Reduce AI sixes occasionally to avoid crushing easy player
                    if (roll == 6 && rand > 0.4) Random.nextInt(1, 5) else roll
                }
                DifficultyLevel.HARD -> {
                    // Boost AI when trailing behind dramatically
                    if (trailingDistance > 15 && roll < 4 && rand > 0.5) {
                        Random.nextInt(5, 7)
                    } else {
                        roll
                    }
                }
                else -> roll
            }
        }
    }
}
