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
    onCreateEvent: (RSOEvent) -> Unit,
    onBack: () -> Unit
) {
    var eventName by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Professional") }
    var expanded by remember { mutableStateOf(false) }

    var organizationExpanded by remember { mutableStateOf(false) }

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    val manageableOrganizations = remember(userId) {
        mutableStateListOf<RSOOrganization>()
    }

    // Retrieves organizations the user has permission to manage.
    LaunchedEffect(userId) {
        manageableOrganizations.clear()
        organization = ""

        sampleOrganizations.forEach { org ->
            OrganizationRoleRepository.getRole(org.id) { role ->
                if (OrganizationRoleRepository.canManage(role)) {
                    manageableOrganizations.add(org)
                }
            }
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
            Text("← Back to Events")
        }

        Text(
            "Create New Event",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = eventName,
            onValueChange = { eventName = it },
            label = { Text("Event Name") },
            modifier = Modifier.fillMaxWidth()
        )

        // Only displays organizations the user can manage.
        ExposedDropdownMenuBox(
            expanded = organizationExpanded,
            onExpandedChange = {
                organizationExpanded = !organizationExpanded
            }
        ) {
            OutlinedTextField(
                value = organization,
                onValueChange = {},
                readOnly = true,
                label = { Text("Organization") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = organizationExpanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = organizationExpanded,
                onDismissRequest = {
                    organizationExpanded = false
                }
            ) {
                manageableOrganizations.forEach { org ->
                    DropdownMenuItem(
                        text = { Text(org.name) },
                        onClick = {
                            organization = org.name
                            organizationExpanded = false
                        }
                    )
                }
            }
        }

        if (manageableOrganizations.isEmpty()) {
            Text(
                "No manageable organizations available.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Date (e.g. November 20, 2026)") },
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
                //Prevents unauthorized event creation
                if (manageableOrganizations.none {
                        it.name == organization
                    }) {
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
            enabled = listOf(
                eventName, organization, date, time, location
            ).all { it.isNotBlank() } &&
                    manageableOrganizations.any {
                        it.name == organization
                    },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Event")
        }
    }
}
