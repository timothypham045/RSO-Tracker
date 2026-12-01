package com.example.campusconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.auth.FirebaseAuth
import android.widget.Toast

// Information about a meeting poll
data class MeetingPoll(
    val id: String,
    val organizationId: String,
    val title: String,
    val startDate: String = "",
    val endDate: String = "",
    val startHour: Int = 16,
    val endHour: Int = 20
)


// Information about an organization
data class RSOOrganization(
    val id: String,
    val name: String,
    val meetings: List<MeetingPoll>
)

// Sample organizations and meetings
val sampleOrganizations = listOf(
    RSOOrganization(
        id = "sia",
        name = "Hermandad de Sigma Iota Alpha, Inc.",
        meetings = listOf(
            MeetingPoll(
                "sia_chapter",
                "sia",
                "Chapter Meeting"
            ),
            MeetingPoll(
                "sia_board",
                "sia",
                "Executive Board Meeting"
            )
        )
    ),

    RSOOrganization(
        id = "alma",
        name = "ALMA",
        meetings = listOf(
            MeetingPoll(
                "alma_board",
                "alma",
                "General Board Meeting"
            ),
            MeetingPoll(
                "alma_latido",
                "alma",
                "Latido Planning Meeting"
            )
        )
    ),

    RSOOrganization(
        id = "shpe",
        name = "Society of Hispanic Professional Engineers",
        meetings = listOf(
            MeetingPoll(
                "shpe_general",
                "shpe",
                "General Meeting"
            ),
            MeetingPoll(
                "shpe_project",
                "shpe",
                "Project Team Meeting"
            )
        )
    ),

    RSOOrganization(
        id = "art",
        name = "Art Club",
        meetings = emptyList()
    )
)

@Composable
fun MyOrganizationsScreen(
    onBack: () -> Unit,
    onPollSelected: (MeetingPoll) -> Unit,
    onCreateEvent: (RSOOrganization) -> Unit
) {

    var selectedOrganizationId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val context = LocalContext.current

    val createdPolls = remember(context) {
        mutableStateListOf<MeetingPoll>().apply {
            addAll(MeetingPollStorage.load(context))
        }
    }

    var showCreatePoll by rememberSaveable {
        mutableStateOf(false)
    }


    val selectedOrganization = sampleOrganizations
        .find { it.id == selectedOrganizationId }

    // Retrieves the user's role for the selected organization.
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    // Stores the current user's role in each organization.
    val organizationRoles = remember(userId) {
        mutableStateMapOf<String, String>()
    }

    // Retrieves membership information for all organizations.
    LaunchedEffect(userId) {
        organizationRoles.clear()

        sampleOrganizations.forEach { organization ->
            OrganizationRoleRepository.getRole(organization.id) { role ->
                organizationRoles[organization.id] = role
            }
        }
    }

    // Separates joined organizations from available organizations.
    val joinedOrganizations = sampleOrganizations.filter {
        organizationRoles[it.id] in listOf("member", "officer", "president")
    }

    val availableOrganizations = sampleOrganizations.filter {
        organizationRoles[it.id] == "none"
    }

    var organizationRole by remember(selectedOrganizationId, userId) {
        mutableStateOf("loading")
    }

    LaunchedEffect(selectedOrganizationId, userId) {
        selectedOrganizationId?.let { organizationId ->
            OrganizationRoleRepository.getRole(organizationId) { role ->
                organizationRole = role
            }
        }
    }

    val canManage = OrganizationRoleRepository.canManage(organizationRole)

    // Controls the leave organization confirmation dialog.
    var showLeaveDialog by remember(selectedOrganizationId) {
        mutableStateOf(false)
    }

    // Controls navigation to the member management screen.
    var showManageMembers by remember(selectedOrganizationId) {
        mutableStateOf(false)
    }


    // Only presidents can access member management.
    if (showManageMembers &&
        selectedOrganization != null &&
        organizationRole == "president"
    ) {
        ManageMembersScreen(
            organization = selectedOrganization,
            onBack = {
                showManageMembers = false
            }
        )
        return
    }

    if (showCreatePoll && selectedOrganization != null && canManage) {
        CreateMeetingPollScreen(
            organization = selectedOrganization,

            onCreatePoll = { newPoll ->
                createdPolls.add(newPoll)

                MeetingPollStorage.save(
                    context,
                    createdPolls.toList()
                )

                showCreatePoll = false
            },

            onBack = {
                showCreatePoll = false
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Back button
        TextButton(
            onClick = {
                if (selectedOrganizationId != null) {
                    selectedOrganizationId = null
                    showCreatePoll = false
                } else {
                    onBack()
                }
            }
        ) {
            Text(
                if (selectedOrganizationId != null)
                    "← My Organizations"
                else
                    "← Back to Home"
            )
        }

        if (selectedOrganization == null) {

            Text(
                "My Organizations",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                "Select an organization to view its meetings."
            )

            if (organizationRoles.size < sampleOrganizations.size) {
                Text("Loading organizations...")
            } else if (joinedOrganizations.isEmpty()) {
                Text("You haven't joined any organizations yet.")
            }
            // Displays organizations the current user has joined.
            joinedOrganizations.forEach { organization ->

                ElevatedCard(
                    onClick = {
                        selectedOrganizationId = organization.id
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            organization.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "${organization.meetings.size} meeting polls"
                        )
                    }
                }
            }
            HorizontalDivider()

            Text(
                "Discover Organizations",
                style = MaterialTheme.typography.headlineMedium
            )

            Text("Explore and join campus organizations.")

            availableOrganizations.forEach { organization ->

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            organization.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Button(
                            onClick = {
                                OrganizationRoleRepository.joinOrganization(
                                    organization.id
                                ) { success ->
                                    if (success) {
                                        OrganizationRoleRepository.getRole(
                                            organization.id
                                        ) { role ->
                                            organizationRoles[organization.id] = role
                                        }

                                        Toast.makeText(
                                            context,
                                            "Organization joined!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Unable to join organization.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Join Organization")
                        }
                    }
                }
            }
        } else {

// Displays the organization name and membership role.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFF9D2235),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = selectedOrganization.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )

                Text(
                    text = when (organizationRole) {
                        "president" -> "Role: President"
                        "officer" -> "Role: Officer"
                        "member" -> "Role: Member"
                        "loading" -> "Loading role..."
                        else -> "Role: Unassigned"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
            }


            // Displays member management for presidents only.
            if (organizationRole == "president") {
                Button(
                    onClick = { showManageMembers = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Manage Members")
                }
            }

            // Only presidents and officers can create events.
            if (canManage) {
                Button(
                    onClick = {
                        onCreateEvent(selectedOrganization)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Create New Event")
                }
            }

            // Members and officers can leave an organization.
            if (organizationRole == "member" || organizationRole == "officer") {
                OutlinedButton(
                    onClick = { showLeaveDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Leave Organization")
                }
            }

            // Confirms before removing the user's membership.
            if (showLeaveDialog) {
                AlertDialog(
                    onDismissRequest = { showLeaveDialog = false },

                    title = {
                        Text("Leave Organization?")
                    },

                    text = {
                        Text("Are you sure you want to leave ${selectedOrganization.name}?")
                    },

                    confirmButton = {
                        TextButton(
                            onClick = {
                                showLeaveDialog = false

                                OrganizationRoleRepository.leaveOrganization(
                                    selectedOrganization.id
                                ) { success ->
                                    if (success) {
                                        organizationRoles[selectedOrganization.id] = "none"
                                        selectedOrganizationId = null
                                        showCreatePoll = false

                                        Toast.makeText(
                                            context,
                                            "Organization left successfully.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Unable to leave organization.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        ) {
                            Text(
                                "Leave",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },

                    dismissButton = {
                        TextButton(
                            onClick = { showLeaveDialog = false }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Expandable individual rewards section.
            ExpandableSection(
                title = "Individual Rewards"
            ) {
                OrganizationRewardsCard(
                    organization = selectedOrganization.name
                )
            }

            // Expandable group rewards section.
            ExpandableSection(
                title = "Group Rewards",
                initiallyExpanded = true
            ) {
                GroupRewardsCard(
                    organizationId = selectedOrganization.id
                )
            }

            // Expandable individual achievements section.
            ExpandableSection(
                title = "Achievements"
            ) {
                OrganizationAchievementsCard(
                    organization = selectedOrganization.name
                )
            }

            ExpandableSection(
                title = "Meeting Polls"
            ) {

                Text(
                    "Select a meeting to submit availability."
                )


                // Only presidents and officers can create meeting polls.
                if (canManage) {
                    Button(
                        onClick = { showCreatePoll = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Create Meeting Poll")
                    }
                }

                // Display meetings for selected organization
                val organizationMeetings =
                    selectedOrganization.meetings +
                            createdPolls.filter {
                                it.organizationId == selectedOrganization.id
                            }

                organizationMeetings.forEach { meeting ->


                    ElevatedCard(
                        onClick = {
                            onPollSelected(meeting)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                meeting.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("View Meeting Availability")
                        }
                    }
                }
            }
        }
    }
}
