package io.fluin.stoic.data

import java.time.LocalDate

data class Meditation(
    val date: LocalDate,
    val title: String,
    val description: String,
    val theme: String?,
)
