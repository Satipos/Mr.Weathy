package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfile)

    // Unlocked Items
    @Query("SELECT * FROM unlocked_items")
    fun getUnlockedItemsFlow(): Flow<List<UnlockedItem>>

    @Query("SELECT * FROM unlocked_items")
    suspend fun getUnlockedItems(): List<UnlockedItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun unlockItem(item: UnlockedItem)

    // Leaders/Friends
    @Query("SELECT * FROM leaderboard_friends ORDER BY styleScore DESC")
    fun getFriendsFlow(): Flow<List<Friend>>

    @Query("SELECT * FROM leaderboard_friends")
    suspend fun getFriends(): List<Friend>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend)

    @Delete
    suspend fun deleteFriend(friend: Friend)

    // Achievements
    @Query("SELECT * FROM achievements")
    fun getAchievementsFlow(): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements WHERE id = :id")
    suspend fun getAchievement(id: String): Achievement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAchievements(achievements: List<Achievement>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAchievement(achievement: Achievement)
}

@Database(
    entities = [UserProfile::class, UnlockedItem::class, Friend::class, Achievement::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}
