package com.example.campusconnect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun EventDetailsScreen(
    event: RSOEvent,
    isSaved: Boolean,
    onSaveClick: () -> Unit,
    onBack: () -> Unit,
    onShowQR: () -> Unit,
    onCheckIn: () -> Unit
) {
    val context = LocalContext.current

    // Finds the organization hosting the event.
    val organizationId = sampleOrganizations.find {
        it.name.equals(event.organization, ignoreCase = true) ||
                it.id.equals(event.organization, ignoreCase = true)
    }?.id

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    var organizationRole by remember(organizationId, userId) {
        mutableStateOf("none")
    }

    // Retrieves the user's role for the event's organization.
    LaunchedEffect(organizationId, userId) {
        organizationId?.let { id ->
            OrganizationRoleRepository.getRole(id) { role ->
                organizationRole = role
            }
        }
    }

    val canManage = OrganizationRoleRepository.canManage(organizationRole)

    // Requests permission to display event notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            Toast.makeText(
                context,
                "Permission granted. Tap Set Event Reminder again.",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                "Notification permission denied",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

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

        // Schedules a notification before the event
        OutlinedButton(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                } else {
                    val reminderTime =
                        EventReminderScheduler.getReminderTime(event)

                    if (reminderTime == null) {
                        Toast.makeText(
                            context,
                            "Invalid event date or time",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (reminderTime <= System.currentTimeMillis()) {
                        Toast.makeText(
                            context,
                            "Reminder time has already passed",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        EventReminderScheduler.scheduleReminder(
                            context,
                            event,
                            reminderTime
                        )

                        Toast.makeText(
                            context,
                            "Reminder scheduled for 30 minutes before event",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Set Event Reminder")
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

        // Only presidents and officers can generate attendance QR codes.
        if (canManage) {
            OutlinedButton(
                onClick = onShowQR,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Show Attendance QR Code")
            }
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