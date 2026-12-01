package com.example.campusconnect

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Stores information about an organization member.
data class OrganizationMember(
    val userId: String,
    val name: String,
    val role: String
)
object OrganizationRoleRepository {

    // Retrieves the current user's role within an organization.
    fun getRole(
        organizationId: String,
        onResult: (String) -> Unit
    ) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            onResult("none")
            return
        }

        FirebaseFirestore.getInstance()
            .collection("organizations")
            .document(organizationId)
            .collection("members")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                onResult(document.getString("role") ?: "none")
            }
            .addOnFailureListener {
                onResult("none")
            }
    }

    // Checks whether the user has management permissions.
    fun canManage(role: String): Boolean {
        return role == "president" || role == "officer"
    }

    // Allows the current user to join an organization as a member.
    fun joinOrganization(
        organizationId: String,
        onResult: (Boolean) -> Unit
    ) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            onResult(false)
            return
        }

        val db = FirebaseFirestore.getInstance()

        val memberRef = db.collection("organizations")
            .document(organizationId)
            .collection("members")
            .document(userId)

        db.runTransaction { transaction ->
            val document = transaction.get(memberRef)

            if (!document.exists()) {
                val userRef = db.collection("users").document(userId)
                val userDocument = transaction.get(userRef)

                val name = userDocument.getString("name")
                    ?: throw IllegalStateException("User profile not found")

                transaction.set(
                    memberRef,
                    mapOf(
                        "role" to "member",
                        "name" to name
                    )
                )
            }
        }
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    // Allows the current user to leave an organization.
    fun leaveOrganization(
        organizationId: String,
        onResult: (Boolean) -> Unit
    ) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            onResult(false)
            return
        }

        FirebaseFirestore.getInstance()
            .collection("organizations")
            .document(organizationId)
            .collection("members")
            .document(userId)
            .delete()
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    // Retrieves all members of an organization.
    fun getMembers(
        organizationId: String,
        onResult: (List<OrganizationMember>?) -> Unit
    ) {
        FirebaseFirestore.getInstance()
            .collection("organizations")
            .document(organizationId)
            .collection("members")
            .get()
            .addOnSuccessListener { result ->
                val members = result.documents.map { document ->
                    OrganizationMember(
                        userId = document.id,
                        name = document.getString("name") ?: "Unknown Member",
                        role = document.getString("role") ?: "none"
                    )
                }

                onResult(members)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    // Allows presidents to remove members and officers.
    fun removeMember(
        organizationId: String,
        memberId: String,
        onResult: (Boolean) -> Unit
    ) {
        FirebaseFirestore.getInstance()
            .collection("organizations")
            .document(organizationId)
            .collection("members")
            .document(memberId)
            .delete()
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    // Allows presidents to promote or demote members.
    fun updateMemberRole(
        organizationId: String,
        memberId: String,
        newRole: String,
        onResult: (Boolean) -> Unit
    ) {
        if (newRole != "member" && newRole != "officer") {
            onResult(false)
            return
        }

        FirebaseFirestore.getInstance()
            .collection("organizations")
            .document(organizationId)
            .collection("members")
            .document(memberId)
            .update("role", newRole)
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

}