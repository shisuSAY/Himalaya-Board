package com.example.core.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val context: Context) {
    
    private val database: GameDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            GameDatabase::class.java,
            "himalaya_board_games_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val progressDao = database.progressDao

    // Reactive flow of user stats
    val userProgress: Flow<UserProgress> = progressDao.getProgressFlow()
        .map { it ?: UserProgress() }

    suspend fun getProgressDirect(): UserProgress {
        return progressDao.getProgressDirect() ?: UserProgress()
    }

    suspend fun updateProgress(action: (UserProgress) -> UserProgress) {
        val current = getProgressDirect()
        val updated = action(current)
        progressDao.saveProgress(updated)
    }

    // Helper functions for common transactions
    suspend fun addCoins(amount: Int) {
        updateProgress { it.copy(coins = it.coins + amount) }
    }

    suspend fun useCoins(amount: Int): Boolean {
        var success = false
        updateProgress {
            if (it.coins >= amount) {
                success = true
                it.copy(coins = it.coins - amount)
            } else {
                success = false
                it
            }
        }
        return success
    }

    suspend fun addXp(amount: Int) {
        updateProgress {
            val totalXp = it.xp + amount
            val nextLevelXp = it.level * 1000
            if (totalXp >= nextLevelXp) {
                it.copy(level = it.level + 1, xp = totalXp - nextLevelXp, coins = it.coins + 200)
            } else {
                it.copy(xp = totalXp)
            }
        }
    }

    suspend fun registerWin(game: String, coinsReward: Int = 100) {
        addXp(150)
        addCoins(coinsReward)
        updateProgress { current ->
            when (game.lowercase()) {
                "baghchal" -> current.copy(baghchalWins = current.baghchalWins + 1)
                "ludo" -> current.copy(ludoWins = current.ludoWins + 1)
                "snakes" -> current.copy(snakesWins = current.snakesWins + 1)
                "tictactoe" -> current.copy(tictactoeWins = current.tictactoeWins + 1)
                "sudoku" -> current.copy(sudokuWins = current.sudokuWins + 1)
                "chess" -> current.copy(chessWins = current.chessWins + 1)
                else -> current
            }
        }
    }

    suspend fun registerLoss(game: String) {
        addXp(30)
        updateProgress { current ->
            when (game.lowercase()) {
                "baghchal" -> current.copy(baghchalLosses = current.baghchalLosses + 1)
                "ludo" -> current.copy(ludoLosses = current.ludoLosses + 1)
                "snakes" -> current.copy(snakesLosses = current.snakesLosses + 1)
                "tictactoe" -> current.copy(tictactoeLosses = current.tictactoeLosses + 1)
                "sudoku" -> current.copy(sudokuLosses = current.sudokuLosses + 1)
                "chess" -> current.copy(chessLosses = current.chessLosses + 1)
                else -> current
            }
        }
    }

    suspend fun selectAvatar(avatarId: String) {
        updateProgress { it.copy(selectedAvatar = avatarId) }
    }

    suspend fun selectTheme(themeId: String) {
        updateProgress { it.copy(selectedTheme = themeId) }
    }

    suspend fun unlockSkin(skinId: String, cost: Int): Boolean {
        val current = getProgressDirect()
        val skins = current.unlockedSkins.split(",").toSet()
        if (skins.contains(skinId)) {
            return true // Already unlocked
        }
        if (current.coins >= cost) {
            updateProgress { it.copy(
                coins = it.coins - cost,
                unlockedSkins = if (it.unlockedSkins.isEmpty()) skinId else "${it.unlockedSkins},$skinId"
            ) }
            return true
        }
        return false
    }

    suspend fun checkInDaily(): Int? {
        val current = getProgressDirect()
        val now = System.currentTimeMillis()
        val oneDayMillis = 24 * 60 * 60 * 1000L
        
        // If last checked in was less than 24h, check if constructive day
        if (now - current.lastCheckInMillis > oneDayMillis * 2) {
            // Missed streak
            updateProgress { it.copy(dailyStreak = 1, lastCheckInMillis = now, coins = it.coins + 100) }
            return 100
        } else if (now - current.lastCheckInMillis >= oneDayMillis) {
            val newStreak = (current.dailyStreak % 7) + 1
            val streakBonus = newStreak * 100
            updateProgress { it.copy(dailyStreak = newStreak, lastCheckInMillis = now, coins = it.coins + streakBonus) }
            return streakBonus
        }
        return null // Already checked in today
    }

    suspend fun saveAccessibilitySettings(largerText: Boolean, colorBlind: Boolean) {
        updateProgress { it.copy(largerTextToggle = largerText, colorBlindFriendlyMode = colorBlind) }
    }
}
