package io.github.caffelatte23.curio.item

import java.time.Instant

val T0: Instant = Instant.parse("2026-12-28T00:00:00Z")

fun item(state: ItemState = ItemState.Box, wasStarted: Boolean = false, updatedAt: Instant = T0) = ItemEntity(
    id = "01JG0000000000000000000000",
    source = ItemSource.Manual,
    title = "家の電気代を毎朝まとめる",
    line = "",
    note = "",
    field = null,
    size = null,
    details = null,
    state = state,
    wasStarted = wasStarted,
    duoProjectId = null,
    createdAt = T0,
    updatedAt = updatedAt,
    seq = null,
)
