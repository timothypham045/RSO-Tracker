package com.example.campusconnect

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp

@Composable
fun AttendanceQRCodeScreen(
    eventId: String,
    eventName: String,
    onBack: () -> Unit
) {
    // Generates a QR code using the event ID.
    val qrCode = remember(eventId) {
        generateQRCode("RSO_ATTENDANCE:$eventId")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Attendance Check-In",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = eventName)

        Spacer(modifier = Modifier.height(24.dp))

        // Displays the event's QR code.
        Image(
            bitmap = qrCode.asImageBitmap(),
            contentDescription = "Attendance QR Code",
            modifier = Modifier.size(280.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Scan this QR code to check in!")

        Spacer(modifier = Modifier.height(8.dp))

        Text("Earn points for attending this event.")

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onBack) {
            Text("Back to Event")
        }
    }
}