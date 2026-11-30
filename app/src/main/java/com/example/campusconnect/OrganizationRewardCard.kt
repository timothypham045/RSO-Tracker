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

            Text("$attendanceCount events attended")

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
        }
    }
}