package com.example.fastable.data.local

import androidx.room.*
import com.example.fastable.data.models.DashboardSession
import kotlinx.coroutines.flow.Flow

@Dao
interface DashboardDao {

    // Dashboard Sessions
    @Query("SELECT * FROM dashboard_sessions WHERE day = :day ORDER BY timeSlot ASC")
    fun getSessionsByDay(day: String): Flow<List<DashboardSession>>

    @Query("SELECT * FROM dashboard_sessions")
    fun getAllDashboardSessions(): Flow<List<DashboardSession>>

    @Query("SELECT * FROM dashboard_sessions")
    suspend fun getAllDashboardSessionsOnce(): List<DashboardSession>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: DashboardSession)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDashboardSessions(sessions: List<DashboardSession>)

    @Delete
    suspend fun deleteDashboardSession(session: DashboardSession)

    @Query("DELETE FROM dashboard_sessions WHERE isCustom = 0")
    suspend fun deleteBatchSessions()

    @Query("DELETE FROM dashboard_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)

    @Query("DELETE FROM dashboard_sessions WHERE id IN (:sessionIds)")
    suspend fun deleteSessionsByIds(sessionIds: List<Long>)

    @Query("DELETE FROM dashboard_sessions WHERE courseName = :courseName")
    suspend fun deleteSessionsByExactCourseName(courseName: String)

    @Query("DELETE FROM dashboard_sessions")
    suspend fun clearAllSessions()

    /**
     * Atomically replaces all dashboard sessions inside a single Room transaction so
     * Flow observers never receive an intermediate empty snapshot during navigation or sync.
     */
    @Transaction
    suspend fun replaceAllSessionsAtomically(sessions: List<DashboardSession>) {
        clearAllSessions()
        if (sessions.isNotEmpty()) {
            insertDashboardSessions(sessions)
        }
    }

    /**
     * Atomically replaces only batch/roster base sessions (isCustom = 0) while preserving
     * user-added custom electives (isCustom = 1).
     */
    @Transaction
    suspend fun replaceBatchSessionsAtomically(sessions: List<DashboardSession>) {
        deleteBatchSessions()
        if (sessions.isNotEmpty()) {
            insertDashboardSessions(sessions)
        }
    }

    // Get batch and custom sessions separately
    @Query("SELECT * FROM dashboard_sessions WHERE isCustom = 0 AND day = :day")
    fun getBatchSessionsByDay(day: String): Flow<List<DashboardSession>>

    @Query("SELECT * FROM dashboard_sessions WHERE isCustom = 1 AND day = :day")
    fun getCustomSessionsByDay(day: String): Flow<List<DashboardSession>>
}

