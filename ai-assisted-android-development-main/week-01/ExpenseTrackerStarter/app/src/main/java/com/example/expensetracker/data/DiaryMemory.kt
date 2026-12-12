package com.example.expensetracker.data

import java.util.UUID

/** A diary entry whose timestamps are stored as milliseconds since the Unix epoch. */
data class DiaryMemory(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val mood: Mood = Mood.NORMAL,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
)

enum class Mood(val labelFa: String, val emoji: String) {
    SAD("ناراحت", "😔"),
    NORMAL("معمولی", "😐"),
    HAPPY("شاد", "😊")
}
