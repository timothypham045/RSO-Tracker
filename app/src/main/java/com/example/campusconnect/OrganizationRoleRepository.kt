package com.example.campusconnect

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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
}