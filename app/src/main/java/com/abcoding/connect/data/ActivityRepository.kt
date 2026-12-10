package com.abcoding.connect.data

import com.abcoding.connect.domain.models.Activity
import javax.inject.Inject
import javax.inject.Singleton

/** The server's activity route, answered from [DemoDatabase]. */
@Singleton
class ActivityRepository @Inject constructor(
    private val db: DemoDatabase,
) {
    /** Newest first. */
    fun activities(): List<Activity> {
        val tables = db.tables
        return tables.activities
            .sortedByDescending { it.timestamp }
            .mapNotNull { row ->
                val user = tables.users.find { it.id == row.byUserId } ?: return@mapNotNull null
                Activity(
                    id = row.id,
                    timestamp = row.timestamp,
                    userId = user.id,
                    parentId = row.parentId,
                    type = row.type,
                    username = user.username,
                )
            }
    }
}
