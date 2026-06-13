package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.ui.GameHubViewModel
import com.example.core.ui.LeaderboardAchievementsScreen
import com.example.core.ui.MainHubScreen
import com.example.core.ui.ProfileScreen
import com.example.core.ui.StoreScreen
import com.example.games.baghchal.BaghchalBoardScreen
import com.example.games.chess.ChessBoardScreen
import com.example.games.ludo.LudoBoardScreen
import com.example.games.marriage.MarriageBoardScreen
import com.example.games.snakes_ladders.SnakesLaddersBoardScreen
import com.example.games.sudoku.SudokuBoardScreen
import com.example.games.tictactoe.TicTacToeBoardScreen
import com.example.ui.theme.MyApplicationTheme

enum class GameScreen {
    HUB,
    BAGHCHAL,
    LUDO,
    SNAKES,
    TICTACTOE,
    SUDOKU,
    MARRIAGE,
    CHESS,
    CARROM,
    CHECKERS,
    PROFILE,
    STORE,
    LEADERBOARD
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameHubViewModel = viewModel()
            val progress by viewModel.userProgress.collectAsState()
            
            // Screen route state manager
            var currentScreen by remember { mutableStateOf(GameScreen.HUB) }
            val backStack = remember { mutableListOf<GameScreen>() }

            fun navigateTo(screen: GameScreen) {
                backStack.add(currentScreen)
                currentScreen = screen
            }

            fun navigateBack() {
                if (backStack.isNotEmpty()) {
                    currentScreen = backStack.removeAt(backStack.size - 1)
                } else {
                    currentScreen = GameScreen.HUB
                }
            }

            var showSplash by remember { mutableStateOf(true) }

            MyApplicationTheme(selectedTheme = progress.selectedTheme) {
                if (showSplash) {
                    com.example.core.ui.HimalayaSplashScreen(onTimeout = { showSplash = false })
                } else {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (currentScreen) {
                            GameScreen.HUB -> {
                                MainHubScreen(
                                    viewModel = viewModel,
                                    onNavigateToGame = { gameUrl ->
                                        when (gameUrl) {
                                            "baghchal" -> navigateTo(GameScreen.BAGHCHAL)
                                            "ludo" -> navigateTo(GameScreen.LUDO)
                                            "snakes" -> navigateTo(GameScreen.SNAKES)
                                            "tictactoe" -> navigateTo(GameScreen.TICTACTOE)
                                            "sudoku" -> navigateTo(GameScreen.SUDOKU)
                                            "marriage" -> navigateTo(GameScreen.MARRIAGE)
                                            "chess" -> navigateTo(GameScreen.CHESS)
                                            "carrom" -> navigateTo(GameScreen.CARROM)
                                            "checkers" -> navigateTo(GameScreen.CHECKERS)
                                        }
                                    },
                                    onNavigateToProfile = { navigateTo(GameScreen.PROFILE) },
                                    onNavigateToStore = { navigateTo(GameScreen.STORE) },
                                    onNavigateToLeaderboard = { navigateTo(GameScreen.LEADERBOARD) }
                                )
                            }
                            
                            GameScreen.BAGHCHAL -> {
                                BaghchalBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("baghchal", reward)
                                        navigateBack()
                                    }
                                )
                            }
                            
                            GameScreen.LUDO -> {
                                LudoBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("ludo", reward)
                                        navigateBack()
                                    }
                                )
                            }
                            
                            GameScreen.SNAKES -> {
                                SnakesLaddersBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("snakes", reward)
                                        navigateBack()
                                    }
                                )
                            }
                            
                            GameScreen.TICTACTOE -> {
                                TicTacToeBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("tictactoe", reward)
                                        navigateBack()
                                    }
                                )
                            }
                            
                            GameScreen.SUDOKU -> {
                                SudokuBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("sudoku", reward)
                                        navigateBack()
                                    }
                                )
                            }
                            
                            GameScreen.MARRIAGE -> {
                                MarriageBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { rewardCoins ->
                                        viewModel.addCoins(rewardCoins)
                                        navigateBack()
                                    }
                                )
                            }
                            
                            GameScreen.CHESS -> {
                                ChessBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("chess", reward)
                                        navigateBack()
                                    }
                                )
                            }

                            GameScreen.CARROM -> {
                                com.example.games.carrom.CarromBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("carrom", reward)
                                        navigateBack()
                                    }
                                )
                            }

                            GameScreen.CHECKERS -> {
                                com.example.games.checkers.CheckersBoardScreen(
                                    onBack = { navigateBack() },
                                    onGameFinished = { reward ->
                                        viewModel.registerWin("checkers", reward)
                                        navigateBack()
                                    }
                                )
                            }
                            
                            GameScreen.PROFILE -> {
                                ProfileScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            
                            GameScreen.STORE -> {
                                StoreScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            
                            GameScreen.LEADERBOARD -> {
                                LeaderboardAchievementsScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }
}
