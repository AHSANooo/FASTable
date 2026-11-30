package com.example.fastable.utils

import com.example.fastable.data.models.DashboardSession
import java.util.Locale

/**
 * Deterministic, idempotent state persistence engine for schedule synchronization (D5B Rec 1 / REG-03).
 * Decouples roll-synced / batch base courses (isCustom = false) from user-added custom electives
 * (isCustom = true), normalizing keys by canonical course name + section + day + normalized time slot.
 */
object SchedulePersistenceEngine {

    /**
     * Produces a stable lookup key for a dashboard session independent of "Cancelled" suffix
     * or whitespace differences in time slots.
     */
    fun sessionKey(session: DashboardSession): String {
        val cleanName = session.courseName
            .replace(" Cancelled", "", ignoreCase = true)
            .replace("Cancelled", "", ignoreCase = true)
            .trim()
        val canonical = CourseNameMatcher.getCanonicalName(cleanName).lowercase(Locale.ROOT)
        val normTime = TimeParser.normalizeTimeSlot(session.timeSlot).lowercase(Locale.ROOT)
        val normSection = session.section.trim().lowercase(Locale.ROOT)
        val normDay = session.day.trim().lowercase(Locale.ROOT)
        return "$canonical|$normSection|$normDay|$normTime"
    }

    /**
     * Upserts sessions into a deterministic map keyed by [sessionKey], ensuring zero duplicates
     * across repeated fetches or partial fallback merges.
     */
    fun deduplicateSessions(sessions: List<DashboardSession>): List<DashboardSession> {
        val map = LinkedHashMap<String, DashboardSession>(sessions.size)
        for (session in sessions) {
            val normalized = session.copy(
                id = 0,
                timeSlot = TimeParser.normalizeTimeSlot(session.timeSlot)
            )
            map[sessionKey(normalized)] = normalized
        }
        return map.values.toList()
    }

    /**
     * Merges newly synced base roster sessions (isCustom = false) with existing local sessions
     * while strictly preserving all user-added custom electives (isCustom = true).
     */
    fun mergeRosterAndCustomSessions(
        existingSessions: List<DashboardSession>,
        incomingRosterSessions: List<DashboardSession>
    ): List<DashboardSession> {
        val merged = LinkedHashMap<String, DashboardSession>()

        // 1. Upsert base roster sessions (isCustom = false)
        for (session in incomingRosterSessions) {
            val normalized = session.copy(
                id = 0,
                isCustom = false,
                timeSlot = TimeParser.normalizeTimeSlot(session.timeSlot)
            )
            merged[sessionKey(normalized)] = normalized
        }

        // 2. Preserve user-added custom electives without overwriting them
        for (existing in existingSessions) {
            if (existing.isCustom) {
                val normalizedCustom = existing.copy(
                    id = 0,
                    timeSlot = TimeParser.normalizeTimeSlot(existing.timeSlot)
                )
                val key = sessionKey(normalizedCustom)
                if (!merged.containsKey(key)) {
                    merged[key] = normalizedCustom
                }
            }
        }

        return merged.values.toList()
    }
}
