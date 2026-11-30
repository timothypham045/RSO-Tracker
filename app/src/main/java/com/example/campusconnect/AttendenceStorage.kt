package com.example.campusconnect

import android.content.Context

object AttendanceStorage {

    private const val PREFS_NAME = "rso_attendance"
    private const val POINTS_PER_EVENT = 10

    // Creates a separate storage key for each user and RSO.
    private fun getKey(
        userId: String,
        organization: String
    ): String {
        return "attendance_${userId}_$organization"
    }

    // Retrieves attended events for a specific RSO.
    fun getAttendedEvents(
        context: Context,
        userId: String,
        organization: String
    ): Set<String> {

        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getStringSet(
            getKey(userId, organization),
            emptySet()
        )?.toSet() ?: emptySet()
    }

    // Checks if the student already attended an event.
    fun hasCheckedIn(
        context: Context,
        userId: String,
        organization: String,
        eventId: String
    ): Boolean {

        return getAttendedEvents(
            context,
            userId,
            organization
        ).contains(eventId)
    }

    // Records attendance for a specific organization.
    fun checkIn(
        context: Context,
        userId: String,
        organization: String,
        eventId: String
    ): Boolean {

        val attendedEvents = getAttendedEvents(
            context,
            userId,
            organization
        ).toMutableSet()

        // Prevents duplicate check-ins.
        if (attendedEvents.contains(eventId)) {
            return false
        }

        attendedEvents.add(eventId)

        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putStringSet(
                getKey(userId, organization),
                attendedEvents
            )
            .apply()

        return true
    }

    // Calculates points for one organization only.
    fun getTotalPoints(
        context: Context,
        userId: String,
        organization: String
    ): Int {

        return getAttendedEvents(
            context,
            userId,
            organization
        ).size * POINTS_PER_EVENT
    }

    // Counts attended events for one organization.
    fun getAttendanceCount(
        context: Context,
        userId: String,
        organization: String
    ): Int {

        return getAttendedEvents(
            context,
            userId,
            organization
        ).size
    }
}