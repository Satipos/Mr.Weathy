package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 300, // Start with 300 coins so user can unlock a couple things immediately!
    val equippedHat: String = "none",
    val equippedFace: String = "none",
    val equippedTorso: String = "none",
    val equippedHandheld: String = "none",
    val selectedCity: String = "Moscow",
    val styleScore: Int = 0,
    val highScore: Int = 0,
    val weatherChecksCount: Int = 0,
    val lastDailyCollectTime: Long = 0L
)

@Entity(tableName = "unlocked_items")
data class UnlockedItem(
    @PrimaryKey val itemId: String
)

@Entity(tableName = "leaderboard_friends")
data class Friend(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val styleScore: Int,
    val equippedHat: String = "none",
    val equippedFace: String = "none",
    val equippedTorso: String = "none",
    val equippedHandheld: String = "none",
    val avatarColorHex: String = "#FF6B6B",
    val status: String = "Chillin'"
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val progress: Int = 0,
    val maxProgress: Int = 1,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false,
    val coinReward: Int = 150
)
