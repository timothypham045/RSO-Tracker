package com.example.campusconnect

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue


object GroupAttendanceRepository {

    private val db = FirebaseFirestore.getInstance()


    // Creates a unique attendance ID for each user and event.
    private fun getAttendanceId(
        userId: String,
        eventId: String
    ): String {
        return "${userId}_$eventId"
    }

    // Records attendance in the shared database.
    fun recordAttendance(
        organizationId: String,
        eventId: String,
        onResult: (Boolean) -> Unit
    ) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            onResult(false)
            return
        }

        val attendanceRef = db.collection("organizations")
            .document(organizationId)
            .collection("attendance")
            .document(getAttendanceId(userId, eventId))

        db.runTransaction { transaction ->

            val document = transaction.get(attendanceRef)

            // Prevents duplicate attendance records.
            if (!document.exists()) {
                transaction.set(
                    attendanceRef,
                    mapOf(
                        "userId" to userId,
                        "eventId" to eventId,
                        "timestamp" to FieldValue.serverTimestamp()
                    )
                )
            }
        }.addOnSuccessListener {
            onResult(true)
        }.addOnFailureListener {
            onResult(false)
        }
    }

    // Retrieves the organization's total attendance.
    fun getTotalAttendance(
        organizationId: String,
        onResult: (Int?) -> Unit
    ) {
        db.collection("organizations")
            .document(organizationId)
            .collection("attendance")
            .get()
            .addOnSuccessListener { documents ->
                onResult(documents.size())
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}