package com.example.campusconnect

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GroupRewardsCard(organizationId: String) {

    var totalAttendance by remember(organizationId) {
        mutableStateOf<Int?>(null)
    }

    var isLoading by remember(organizationId) {
        mutableStateOf(true)
    }

    // Retrieves shared attendance from Firebase.
    LaunchedEffect(organizationId) {
        GroupAttendanceRepository.getTotalAttendance(
            organizationId
        ) { total ->
            totalAttendance = total
            isLoading = false
        }
    }

    val milestones = listOf(
        10 to "Community Starter",
        25 to "Pizza Party",
        50 to "Coffee Social",
        100 to "Organization Celebration"
    )

    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Community Rewards",
                style = MaterialTheme.typography.titleLarge
            )

            Text("Attend events together to unlock group rewards.")

            if (isLoading) {
                CircularProgressIndicator()
            } else if (totalAttendance == null) {
                Text("Unable to load group rewards.")
            } else {

                val total = totalAttendance ?: 0

                Text(
                    "$total Collective Check-Ins",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                milestones.forEach { (goal, reward) ->

                    val unlocked = total >= goal

                    Text(
                        if (unlocked) "✓ $reward"
                        else "🔒 $reward"
                    )

                    LinearProgressIndicator(
                        progress = {
                            (total.toFloat() / goal)
                                .coerceIn(0f, 1f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        if (unlocked) "Goal reached!"
                        else "$total / $goal check-ins",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}