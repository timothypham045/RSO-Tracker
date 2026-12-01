package com.example.campusconnect

// Represents a level and its required points.
data class RewardLevel(
    val level: Int,
    val title: String,
    val requiredPoints: Int
)

// Represents an achievement and its attendance requirement.
data class Achievement(
    val title: String,
    val requiredEvents: Int,
    val symbol: String
)

object Gamification {

    private val levels = listOf(
        RewardLevel(1, "New Member", 0),
        RewardLevel(2, "Campus Explorer", 20),
        RewardLevel(3, "Active Member", 50),
        RewardLevel(4, "Dedicated Member", 100),
        RewardLevel(5, "Campus Veteran", 150),
        RewardLevel(6, "RSO Champion", 200)
    )
    // Available achievements based on event participation.
    val achievements = listOf(
        Achievement("First Steps", 1, "🎯"),
        Achievement("Explorer", 3, "🧭"),
        Achievement("Active Member", 5, "⭐"),
        Achievement("Dedicated", 10, "🔥"),
        Achievement("Veteran", 15, "🏅"),
        Achievement("Champion", 20, "🏆")
    )

    // Determines the current level based on earned points.
    fun getCurrentLevel(points: Int): RewardLevel {
        return levels.lastOrNull {
            points >= it.requiredPoints
        } ?: levels.first()
    }

    // Determines the next available level.
    fun getNextLevel(points: Int): RewardLevel? {
        return levels.firstOrNull {
            points < it.requiredPoints
        }
    }

    // Checks if the student has earned an achievement.
    fun isUnlocked(
        achievement: Achievement,
        attendanceCount: Int
    ): Boolean {
        return attendanceCount >= achievement.requiredEvents
    }


}