package com.abcoding.connect.data

/** A fixed moment, so seeded ages and new rows' timestamps are predictable. */
const val NOW = 1_800_000_000_000L

const val ME = DemoData.CURRENT_USER_ID

fun testDatabase(): DemoDatabase = DemoDatabase(
    initial = DemoData.tables(now = NOW),
    currentUserId = ME,
    clock = { NOW },
)

/** The seeded user with this username. */
fun DemoDatabase.idOf(username: String): String = tables.users.single { it.username == username }.id
