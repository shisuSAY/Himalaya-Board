package com.example.core.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1,
    val name: String = "Nepali Hero",
    val coins: Int = 1500,
    val level: Int = 1,
    val xp: Int = 0,
    
    // Customization selections
    val selectedAvatar: String = "avatar_dhaka_topi", // "avatar_dhaka_topi", "avatar_sari_festive", "avatar_kurta_royal"
    val selectedTheme: String = "dashain_red", // "dashain_red", "tihar_lights", "holi_splash", "dhaka_classic"
    val unlockedSkins: String = "avatar_dhaka_topi,dashain_red", // comma-separated list of unlocked assets
    
    // Stats across games
    val baghchalWins: Int = 0,
    val baghchalLosses: Int = 0,
    val ludoWins: Int = 0,
    val ludoLosses: Int = 0,
    val snakesWins: Int = 0,
    val snakesLosses: Int = 0,
    val tictactoeWins: Int = 0,
    val tictactoeLosses: Int = 0,
    val sudokuWins: Int = 0,
    val sudokuLosses: Int = 0,
    val chessWins: Int = 0,
    val chessLosses: Int = 0,
    
    // Engagement
    val dailyStreak: Int = 1,
    val lastCheckInMillis: Long = 0L,
    val volumeMusic: Float = 0.8f,
    val volumeSfx: Float = 0.8f,
    val largerTextToggle: Boolean = false,
    val colorBlindFriendlyMode: Boolean = false
)

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun getProgressFlow(): Flow<UserProgress?>

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    suspend fun getProgressDirect(): UserProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: UserProgress)
}

@Database(entities = [UserProgress::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract val progressDao: UserProgressDao
}
