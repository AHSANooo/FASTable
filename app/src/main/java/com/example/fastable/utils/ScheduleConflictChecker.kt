package com.example.fastable.utils

import com.example.fastable.data.models.Course
import com.example.fastable.data.models.DashboardSession
import com.example.fastable.data.models.TimetableSession
import java.util.Locale

/**
 * Pure-Kotlin temporal interval conflict detector for course/section selection (D5B Rec 4).
 */
object ScheduleConflictChecker {

    /**
     * Parses "HH:MM - HH:MM" into a [startMinutes, endMinutes] pair from midnight.
     * Uses university daytime convention (08:30 AM .. 08:05 PM).
     */
    fun parseIntervalMinutes(timeSlot: String): Pair<Int, Int>? {
        val tokens = Regex("(\\d{1,2}:\\d{2})").findAll(timeSlot).map { it.value }.toList()
        if (tokens.isEmpty()) return null

        fun toMinutes(token: String, isEnd: Boolean): Int? {
            val parts = token.split(":")
            if (parts.size != 2) return null
            var h = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            if (h in 1..7) {
                h += 12
            } else if (h == 8 && (m < 30 || isEnd)) {
                h += 12
            }
            return h * 60 + m
        }

        val start = toMinutes(tokens[0], false) ?: return null
        val end = if (tokens.size >= 2) {
            toMinutes(tokens[1], true) ?: (start + 80)
        } else {
            start + 80
        }
        return if (end > start) Pair(start, end) else Pair(start, start + 80)
    }

    /**
     * Returns true if two time intervals [s1, e1) and [s2, e2) overlap.
     */
    fun intervalsOverlap(first: Pair<Int, Int>, second: Pair<Int, Int>): Boolean {
        return first.first < second.second && second.first < first.second
    }

    /**
     * Finds the first clash message between a candidate [Course] (using cached [TimetableSession]s)
     * and the student's active [DashboardSession]s (or other selected courses' sessions).
     */
    fun findCourseConflict(
        candidate: Course,
        allCachedSessions: List<TimetableSession>,
        existingSchedule: List<DashboardSession>
    ): String? {
        if (existingSchedule.isEmpty() || allCachedSessions.isEmpty()) return null

        val candidateCanonical = CourseNameMatcher.getCanonicalName(candidate.name).lowercase(Locale.ROOT)
        val candidateSessions = allCachedSessions.filter { s ->
            val sCanonical = CourseNameMatcher.getCanonicalName(s.courseName).lowercase(Locale.ROOT)
            sCanonical == candidateCanonical &&
                (candidate.section.isBlank() || s.section.equals(candidate.section, ignoreCase = true))
        }

        for (cand in candidateSessions) {
            val candInterval = parseIntervalMinutes(cand.timeSlot) ?: continue
            for (existing in existingSchedule) {
                if (!existing.day.equals(cand.day, ignoreCase = true)) continue
                val existCanonical = CourseNameMatcher.getCanonicalName(
                    existing.courseName.replace(" Cancelled", "", ignoreCase = true).trim()
                ).lowercase(Locale.ROOT)
                if (existCanonical == candidateCanonical &&
                    existing.section.equals(cand.section, ignoreCase = true)
                ) {
                    continue // Same course/section already on dashboard
                }
                val existInterval = parseIntervalMinutes(existing.timeSlot) ?: continue
                if (intervalsOverlap(candInterval, existInterval)) {
                    val shortDay = cand.day.take(3)
                    return "Clashes $shortDay ${TimeParser.normalizeTimeSlot(cand.timeSlot)} with ${existing.courseName}"
                }
            }
        }
        return null
    }

    /**
     * Computes a conflict map keyed by [Course.id] for all available courses against
     * the user's existing dashboard sessions.
     */
    fun computeConflictMap(
        courses: List<Course>,
        allCachedSessions: List<TimetableSession>,
        existingSchedule: List<DashboardSession>
    ): Map<Long, String> {
        if (courses.isEmpty() || allCachedSessions.isEmpty() || existingSchedule.isEmpty()) {
            return emptyMap()
        }
        val conflicts = HashMap<Long, String>()
        for (course in courses) {
            val msg = findCourseConflict(course, allCachedSessions, existingSchedule)
            if (msg != null) {
                conflicts[course.id] = msg
            }
        }
        return conflicts
    }
}
