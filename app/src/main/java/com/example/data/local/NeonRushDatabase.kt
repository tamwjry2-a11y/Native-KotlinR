package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val playerName: String = "CYBER-RUNNER",
    val coins: Int = 150,
    val totalXp: Int = 0,
    val bestScore: Int = 0,
    val bestDistance: Int = 0,
    val totalRuns: Int = 0,
    val totalCoinsCollected: Int = 0,
    val totalNearMisses: Int = 0,
    val selectedCharacterId: String = "volt_7",
    val selectedSkinId: String = "skin_pulse",
    val unlockedCharactersCsv: String = "volt_7",
    val unlockedSkinsCsv: String = "skin_pulse",
    val dailyStreakDay: Int = 0,
    val lastClaimedRewardEpochDay: Long = -1L,
    val lastMissionResetEpochDay: Long = -1L,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

@Entity(tableName = "run_records")
data class RunRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerName: String,
    val characterId: String,
    val score: Int,
    val distanceMeters: Int,
    val coinsCollected: Int,
    val maxCombo: Int,
    val nearMisses: Int,
    val timestampMillis: Long
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val current: Int,
    val claimed: Boolean
)

@Entity(tableName = "achievement_state")
data class AchievementStateEntity(
    @PrimaryKey val achievementId: String,
    val unlocked: Boolean,
    val claimed: Boolean
)

@Dao
interface NeonRushDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfile(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM run_records ORDER BY score DESC LIMIT 25")
    fun observeTopRunsAllTime(): Flow<List<RunRecordEntity>>

    @Query("SELECT * FROM run_records WHERE timestampMillis >= :sinceMillis ORDER BY score DESC LIMIT 25")
    fun observeTopRunsSince(sinceMillis: Long): Flow<List<RunRecordEntity>>

    @Insert
    suspend fun insertRunRecord(record: RunRecordEntity)

    @Query("DELETE FROM run_records")
    suspend fun clearRunRecords()

    @Query("SELECT * FROM mission_progress")
    fun observeMissions(): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress")
    suspend fun getMissions(): List<MissionProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(missions: List<MissionProgressEntity>)

    @Query("DELETE FROM mission_progress")
    suspend fun clearMissions()

    @Query("SELECT * FROM achievement_state")
    fun observeAchievements(): Flow<List<AchievementStateEntity>>

    @Query("SELECT * FROM achievement_state")
    suspend fun getAchievements(): List<AchievementStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementStateEntity>)

    @Query("DELETE FROM achievement_state")
    suspend fun clearAchievements()
}

@Database(
    entities = [
        PlayerProfileEntity::class,
        RunRecordEntity::class,
        MissionProgressEntity::class,
        AchievementStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NeonRushDatabase : RoomDatabase() {
    abstract fun dao(): NeonRushDao

    companion object {
        @Volatile
        private var INSTANCE: NeonRushDatabase? = null

        fun getInstance(context: Context): NeonRushDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NeonRushDatabase::class.java,
                    "neon_rush_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
