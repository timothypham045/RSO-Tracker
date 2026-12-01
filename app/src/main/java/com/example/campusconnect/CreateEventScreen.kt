package com.example.campusconnect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(
    selectedOrganization: RSOOrganization,
    onCreateEvent: (RSOEvent) -> Unit,
    onBack: () -> Unit
) {
    var eventName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Professional") }
    var expanded by remember { mutableStateOf(false) }

    // Uses the organization selected on the previous screen.
    val organization = selectedOrganization.name

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    var canManage by remember(userId, selectedOrganization.id) {
        mutableStateOf(false)
    }

    var isLoading by remember(userId, selectedOrganization.id) {
        mutableStateOf(true)
    }

    // Verifies permission to create events for this organization.
    LaunchedEffect(userId, selectedOrganization.id) {
        canManage = false
        isLoading = true

        if (userId != null) {
            OrganizationRoleRepository.getRole(
                selectedOrganization.id
            ) { role ->
                canManage = OrganizationRoleRepository.canManage(role)
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    val categories = listOf(
        "Professional", "Multicultural",
        "Social", "Academic", "Art"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back to Organizations")
        }

        Text(
            "Create New Event",
            style = MaterialTheme.typography.headlineMedium
        )

        // Displays the organization without allowing changes.
        OutlinedTextField(
            value = organization,
            onValueChange = {},
            readOnly = true,
            label = { Text("Organization") },
            modifier = Modifier.fillMaxWidth()
        )

        if (isLoading) {
            Text("Checking permissions...")
        } else if (!canManage) {
            Text(
                "You do not have permission to create events.",
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = eventName,
            onValueChange = { eventName = it },
            label = { Text("Event Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Date (e.g. December 3, 2026)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = time,
            onValueChange = { time = it },
            label = { Text("Time (e.g. 6:00 PM)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            category = option
                            expanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                // Prevents unauthorized event creation.
                if (!canManage || isLoading) {
                    return@Button
                }

                val event = RSOEvent(
                    name = eventName.trim(),
                    organization = organization.trim(),
                    date = date.trim(),
                    time = time.trim(),
                    location = location.trim(),
                    category = category
                )

                onCreateEvent(event)
            },
            enabled = canManage && !isLoading &&
                    listOf(
                        eventName, organization,
                        date, time, location
                    ).all { it.isNotBlank() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Event")
        }
    }
}