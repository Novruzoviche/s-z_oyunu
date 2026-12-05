package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Söz Ustası",
    val coins: Int = 1250,
    val totalWordsSolved: Int = 0,
    val totalStagesCompleted: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val badges: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Söz Ustası",
    val totalScore: Int = 0,
    val weeklyScore: Int = 0,
    val weekKey: String = "",
    val wordsSolved: Int = 0,
    val streak: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RaceRoomDoc(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String? = null,
    val guestName: String? = null,
    val stageSeed: Int = 1,
    val questionCount: Int = 5,
    val hostSolved: Int = 0,
    val guestSolved: Int = 0,
    val hostElapsedMs: Long = 0L,
    val guestElapsedMs: Long = 0L,
    val status: String = "waiting",
    val winnerUid: String? = null,
    val participantUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionSubmissionDoc(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val questionType: String = "classic",
    val questionText: String = "",
    val answer: String = "",
    val wordInfo: String = "",
    val status: String = "pending",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
