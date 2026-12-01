package com.example.campusconnect

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun OrganizationRewardsCard(
    organization: String
) {
    val context = LocalContext.current
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    // Matches organization names used by event storage.
    val storageName = when (organization) {
        "Society of Hispanic Professional Engineers" -> "SHPE"
        else -> organization
    }

    // Retrieves points for this organization.
    val points = if (userId != null) {
        AttendanceStorage.getTotalPoints(
            context,
            userId,
            storageName
        )
    } else {
        0
    }

    // Retrieves the number of events attended.
    val attendanceCount = if (userId != null) {
        AttendanceStorage.getAttendanceCount(
            context,
            userId,
            storageName
        )
    } else {
        0
    }

    val rewardGoal = 50

    // Calculates the student's current and upcoming levels.
    val currentLevel = Gamification.getCurrentLevel(points)
    val nextLevel = Gamification.getNextLevel(points)

// Counts the number of unlocked achievements.
    val unlockedCount = Gamification.achievements.count {
        Gamification.isUnlocked(it, attendanceCount)
    }

    val remainingPoints =
        (rewardGoal - points).coerceAtLeast(0)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                "Attendance & Rewards",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                "$points Points",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "$attendanceCount ${if (attendanceCount == 1) "event" else "events"} attended"
            )

            // Displays the student's current level.
            Text(
                "Level ${currentLevel.level} - ${currentLevel.title}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Displays progress toward the next level.
            if (nextLevel != null) {

                val levelProgress =
                    (points - currentLevel.requiredPoints).toFloat() /
                            (nextLevel.requiredPoints - currentLevel.requiredPoints)

                LinearProgressIndicator(
                    progress = { levelProgress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "${nextLevel.requiredPoints - points} XP until ${nextLevel.title}",
                    style = MaterialTheme.typography.bodySmall
                )

            } else {
                Text("Maximum level reached! 🏆")
            }

            HorizontalDivider()

            Text(
                "Next Reward: Free Coffee",
                style = MaterialTheme.typography.titleMedium
            )

            LinearProgressIndicator(
                progress = {
                    (points.toFloat() / rewardGoal)
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Text("$points / $rewardGoal points")

            Text(
                if (remainingPoints == 0) {
                    "You've reached the reward goal!"
                } else {
                    "$remainingPoints more points until your reward!"
                }
            )

            Text(
                "Attend more $storageName events to earn points.",
                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider()

            Text(
                "Achievements",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                "$unlockedCount / ${Gamification.achievements.size} unlocked",
                style = MaterialTheme.typography.bodyMedium
            )

            // Displays achievements in rows of three.
            Gamification.achievements.chunked(3).forEach { achievementsRow ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    achievementsRow.forEach { achievement ->

                        val unlocked = Gamification.isUnlocked(
                            achievement,
                            attendanceCount
                        )

                        ElevatedCard(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = if (unlocked) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalAlignment =
                                    androidx.compose.ui.Alignment.CenterHorizontally
                            ) {
                                Text(
                                    if (unlocked) achievement.symbol else "🔒",
                                    style = MaterialTheme.typography.headlineMedium
                                )

                                Text(
                                    achievement.title,
                                    style = MaterialTheme.typography.labelMedium
                                )

                                Text(
                                    "${achievement.requiredEvents} ${if (achievement.requiredEvents == 1) "event" else "events"}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    if (unlocked) "Unlocked" else "Locked",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}