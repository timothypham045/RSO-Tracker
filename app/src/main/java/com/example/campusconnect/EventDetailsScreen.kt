package com.example.campusconnect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EventDetailsScreen(
    event: RSOEvent,
    isSaved: Boolean,
    onSaveClick: () -> Unit,
    onBack: () -> Unit,
    onShowQR: () -> Unit,
    onCheckIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Back to Events")
        }

        Text(
            text = event.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Hosted by ${event.organization}",
            style = MaterialTheme.typography.titleMedium
        )

        HorizontalDivider()

        Text(
            text = "Event Information",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Date: ${event.date}")
        Text("Time: ${event.time}")
        Text("Location: ${event.location}")
        Text("Category: ${event.category}")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isSaved) "✓ Saved Event"
                else "Save Event"
            )
        }

        HorizontalDivider()

        // Attendance and rewards section
        Text(
            text = "Attendance & Rewards",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Earn 10 points for attending this event!")

        // Opens the student check-in screen
        Button(
            onClick = onCheckIn,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Check In")
        }

        // Opens the event's attendance QR code
        OutlinedButton(
            onClick = onShowQR,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Show Attendance QR Code")
        }

        HorizontalDivider()

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Return to Home")
        }
    }
}