package com.example.campusconnect

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AttendanceCheckInScreen(
    eventId: String,
    eventName: String,
    organization: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // Retrieves the logged-in student's Firebase ID.
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    // Checks whether the app is running in debug mode.
    val isDebug = (context.applicationInfo.flags
            and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    // Retrieves existing attendance for this event.
    var checkedIn by remember(userId, organization, eventId) {
        mutableStateOf(
            userId != null && AttendanceStorage.hasCheckedIn(
                context,
                userId,
                organization,
                eventId
            )
        )
    }

    // Retrieves points earned specifically for this RSO.
    var points by remember(userId, organization, eventId) {
        mutableIntStateOf(
            if (userId != null) {
                AttendanceStorage.getTotalPoints(
                    context,
                    userId,
                    organization
                )
            } else {
                0
            }
        )
    }

    var message by remember {
        mutableStateOf("")
    }

    // Prevents multiple check-in requests at the same time.
    var isCheckingIn by remember {
        mutableStateOf(false)
    }
    // Processes and saves individual and group attendance.
    fun processAttendance(scannedCode: String) {

        if (isCheckingIn) return

        if (userId == null) {
            message = "Please log in before checking in."
            return
        }

        // Verifies the attendance QR code.
        if (scannedCode != "RSO_ATTENDANCE:$eventId") {
            message = "Invalid attendance QR code."
            return
        }

        // Finds the organization's Firestore ID.
        val organizationId = sampleOrganizations.find {
            it.name.equals(organization, ignoreCase = true)
        }?.id

        if (organizationId == null) {
            message = "Organization not found."
            return
        }

        isCheckingIn = true

        // Records shared attendance in Firebase.
        GroupAttendanceRepository.recordAttendance(
            organizationId,
            eventId
        ) { success ->

            isCheckingIn = false

            if (success) {

                // Records individual attendance locally.
                val individualSuccess = AttendanceStorage.checkIn(
                    context,
                    userId,
                    organization,
                    eventId
                )

                checkedIn = true

                points = AttendanceStorage.getTotalPoints(
                    context,
                    userId,
                    organization
                )

                message = if (individualSuccess) {
                    "Attendance recorded! +10 $organization points"
                } else {
                    "You have already checked in!"
                }

            } else {
                message = "Check-in failed. Verify membership and connection."
            }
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

        Text(
            text = "Hosted by $organization",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (checkedIn) "✓ Checked In!"
            else "Not Checked In"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Simulates scanning for emulator testing.
        if (isDebug) {
            Button(
                enabled = !isCheckingIn,
                onClick = {
                    processAttendance(
                        "RSO_ATTENDANCE:$eventId"
                    )
                }
            ) {
                Text(
                    if (isCheckingIn) "Checking In..."
                    else "Simulate QR Scan"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(message)

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // Displays organization-specific rewards points.
        Text(
            text = "$organization Rewards",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "$points Points",
            style = MaterialTheme.typography.headlineLarge
        )

        Text("Earn points by attending $organization events.")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(onClick = onBack) {
            Text("Back to Event")
        }
    }
}