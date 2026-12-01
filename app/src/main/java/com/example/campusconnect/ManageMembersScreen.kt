package com.example.campusconnect

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun ManageMembersScreen(
    organization: RSOOrganization,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var members by remember(organization.id) {
        mutableStateOf<List<OrganizationMember>>(emptyList())
    }

    var isLoading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var isUpdating by remember { mutableStateOf(false) }

    var memberToRemove by remember {
        mutableStateOf<OrganizationMember?>(null)
    }

    // Retrieves the organization's current members.
    fun refreshMembers() {
        isLoading = true
        loadFailed = false

        OrganizationRoleRepository.getMembers(
            organization.id
        ) { result ->
            members = result ?: emptyList()
            loadFailed = result == null
            isLoading = false
        }
    }

    LaunchedEffect(organization.id) {
        refreshMembers()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back to Organization")
        }

        Text(
            "Manage Members",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(organization.name)

        HorizontalDivider()

        if (isLoading) {
            CircularProgressIndicator()
        } else if (loadFailed) {
            Text("Unable to load members.")

            Button(onClick = { refreshMembers() }) {
                Text("Retry")
            }
        } else {
            Text("Total members: ${members.size}")

            members.forEach { member ->

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            member.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "Role: ${member.role.replaceFirstChar { it.uppercase() }}"
                        )

                        // Presidents can manage members and officers.
                        if (member.role in listOf("member", "officer")) {

                            val newRole =
                                if (member.role == "member")
                                    "officer"
                                else
                                    "member"

                            Button(
                                enabled = !isUpdating,
                                onClick = {
                                    isUpdating = true

                                    OrganizationRoleRepository.updateMemberRole(
                                        organization.id,
                                        member.userId,
                                        newRole
                                    ) { success ->
                                        isUpdating = false

                                        if (success) {
                                            refreshMembers()
                                        }

                                        Toast.makeText(
                                            context,
                                            if (success)
                                                "Role updated."
                                            else
                                                "Unable to update role.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (member.role == "member")
                                        "Promote to Officer"
                                    else
                                        "Demote to Member"
                                )
                            }

                            OutlinedButton(
                                enabled = !isUpdating,
                                onClick = {
                                    memberToRemove = member
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Remove Member")
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirms before removing a member.
    memberToRemove?.let { member ->

        AlertDialog(
            onDismissRequest = { memberToRemove = null },

            title = {
                Text("Remove Member?")
            },

            text = {
                Text("Remove ${member.name} from ${organization.name}?")
            },

            confirmButton = {
                TextButton(
                    enabled = !isUpdating,
                    onClick = {
                        memberToRemove = null
                        isUpdating = true

                        OrganizationRoleRepository.removeMember(
                            organization.id,
                            member.userId
                        ) { success ->
                            isUpdating = false

                            if (success) {
                                refreshMembers()
                            }

                            Toast.makeText(
                                context,
                                if (success)
                                    "Member removed."
                                else
                                    "Unable to remove member.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Text(
                        "Remove",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = { memberToRemove = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}