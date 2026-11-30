package com.example.campusconnect

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun AttendanceCheckInScreen(
    eventId: String,
    eventName: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // Checks whether the app is running in debug mode.
    val isDebug = (context.applicationInfo.flags
            and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    var checkedIn by remember(eventId) {
        mutableStateOf(false)
    }

    var points by remember(eventId) {
        mutableIntStateOf(0)
    }

    var message by remember(eventId) {
        mutableStateOf("")
    }

    // Processes an attendance QR code.
    fun processAttendance(scannedCode: String) {

        if (scannedCode != "RSO_ATTENDANCE:$eventId") {
            message = "Invalid attendance QR code."
        } else if (checkedIn) {
            message = "You have already checked in!"
        } else {
            checkedIn = true
            points += 10
            message = "Attendance recorded! +10 points"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Event Check-In",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(eventName)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (checkedIn) "Checked In!"
            else "Not Checked In"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Testing button only available in debug mode.
        if (isDebug) {
            Button(
                onClick = {
                    processAttendance(
                        "RSO_ATTENDANCE:$eventId"
                    )
                }
            ) {
                Text("Simulate QR Scan")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(message)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "$points Points Earned",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(onClick = onBack) {
            Text("Back to Event")
        }
    }
}