package com.example.core.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.GameRepository
import com.example.core.data.UserProgress
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameHubViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)

    // Expose active user stats reactively to Jetpack Compose UI
    val userProgress: StateFlow<UserProgress> = repository.userProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProgress()
        )

    fun addCoins(amount: Int) {
        viewModelScope.launch {
            repository.addCoins(amount)
        }
    }

    fun useCoins(amount: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.useCoins(amount)
            onResult(success)
        }
    }

    fun registerWin(game: String, coinsReward: Int) {
        viewModelScope.launch {
            repository.registerWin(game, coinsReward)
        }
    }

    fun registerLoss(game: String) {
        viewModelScope.launch {
            repository.registerLoss(game)
        }
    }

    fun selectAvatar(avatarId: String) {
        viewModelScope.launch {
            repository.selectAvatar(avatarId)
        }
    }

    fun selectTheme(themeId: String) {
        viewModelScope.launch {
            repository.selectTheme(themeId)
        }
    }

    fun unlockSkin(skinId: String, cost: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.unlockSkin(skinId, cost)
            onResult(success)
        }
    }

    fun checkInDaily(onStreakBonus: (Int?) -> Unit) {
        viewModelScope.launch {
            val bonus = repository.checkInDaily()
            onStreakBonus(bonus)
        }
    }

    fun saveAccessibility(largerText: Boolean, colorBlind: Boolean) {
        viewModelScope.launch {
            repository.saveAccessibilitySettings(largerText, colorBlind)
        }
    }
}
