package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.AzLocale
import com.example.data.PlayerProgress
import com.example.data.WordInsightsBank
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class SocialRepository(context: Context) {

    private val databaseId: String = context.getString(R.string.firestore_database_id)
    val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun currentUid(): String? = auth.currentUser?.uid

    fun currentDisplayName(): String {
        val raw = auth.currentUser?.displayName?.trim().orEmpty()
        return if (raw.isNotEmpty()) raw.take(36) else "Söz Ustası"
    }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.isEmailVerified && user.email == ADMIN_EMAIL) return true
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            snap.exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun syncUserProfileAndLeaderboard(progress: PlayerProgress): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("İstifadəçi daxil olmayıb"))
        val uid = user.uid
        val displayName = currentDisplayName()
        val weekKey = WordInsightsBank.getCurrentIsoWeekKey()
        val weeklyScore = if (progress.weeklyScoreWeekKey == weekKey) progress.weeklyScore else 0

        return try {
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val badgeList = progress.unlockedBadges.sorted().take(30)

            if (!userSnap.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "coins" to progress.coins.coerceIn(0, 10_000_000),
                    "totalWordsSolved" to progress.totalWordsSolved.coerceAtLeast(0),
                    "totalStagesCompleted" to progress.totalStagesCompleted.coerceAtLeast(0),
                    "currentStreak" to progress.currentStreak.coerceAtLeast(0),
                    "longestStreak" to progress.longestStreak.coerceAtLeast(0),
                    "badges" to badgeList,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "displayName" to displayName,
                    "coins" to progress.coins.coerceIn(0, 10_000_000),
                    "totalWordsSolved" to progress.totalWordsSolved.coerceAtLeast(0),
                    "totalStagesCompleted" to progress.totalStagesCompleted.coerceAtLeast(0),
                    "currentStreak" to progress.currentStreak.coerceAtLeast(0),
                    "longestStreak" to progress.longestStreak.coerceAtLeast(0),
                    "badges" to badgeList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.update(updateMap).await()
            }

            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (!lbSnap.exists()) {
                val createLb = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "totalScore" to progress.totalScore.coerceIn(0, 100_000_000),
                    "weeklyScore" to weeklyScore.coerceIn(0, 100_000_000),
                    "weekKey" to weekKey,
                    "wordsSolved" to progress.totalWordsSolved.coerceAtLeast(0),
                    "streak" to progress.currentStreak.coerceAtLeast(0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                lbRef.set(createLb).await()
            } else {
                val updateLb = mapOf(
                    "displayName" to displayName,
                    "totalScore" to progress.totalScore.coerceIn(0, 100_000_000),
                    "weeklyScore" to weeklyScore.coerceIn(0, 100_000_000),
                    "weekKey" to weekKey,
                    "wordsSolved" to progress.totalWordsSolved.coerceAtLeast(0),
                    "streak" to progress.currentStreak.coerceAtLeast(0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                lbRef.update(updateLb).await()
            }
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(auth, e, OperationType.WRITE, "users/$uid"))
        }
    }

    fun observeOverallLeaderboard(): Flow<List<LeaderboardDoc>> = callbackFlow {
        val reg = db.collection("leaderboard")
            .orderBy("totalScore", Query.Direction.DESCENDING)
            .limit(25)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(auth, err, OperationType.LIST, "leaderboard"))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(LeaderboardDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeWeeklyLeaderboard(weekKey: String): Flow<List<LeaderboardDoc>> = callbackFlow {
        val reg = db.collection("leaderboard")
            .whereEqualTo("weekKey", weekKey)
            .limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(auth, err, OperationType.LIST, "leaderboard"))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(LeaderboardDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }?.sortedByDescending { it.weeklyScore }?.take(25).orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun createRaceRoom(): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş tələb olunur"))
        val roomCode = "AZ" + Random.nextInt(1000, 9999)
        val stageSeed = Random.nextInt(1, 100_000)
        val path = "race_rooms/$roomCode"
        return try {
            val payload = mapOf(
                "hostUid" to uid,
                "hostName" to currentDisplayName(),
                "stageSeed" to stageSeed,
                "questionCount" to 5,
                "hostSolved" to 0,
                "guestSolved" to 0,
                "hostElapsedMs" to 0L,
                "guestElapsedMs" to 0L,
                "status" to "waiting",
                "participantUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("race_rooms").document(roomCode).set(payload).await()
            Result.success(roomCode)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(auth, e, OperationType.CREATE, path))
        }
    }

    suspend fun joinRaceRoom(rawCode: String): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş tələb olunur"))
        val roomCode = rawCode.trim().uppercase(AzLocale.LOCALE)
        if (!roomCode.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("Otaq kodu düzgün deyil"))
        }
        val path = "race_rooms/$roomCode"
        return try {
            val ref = db.collection("race_rooms").document(roomCode)
            val snap = ref.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Belə yarış otağı tapılmadı"))
            }
            val room = snap.toObject(RaceRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Otaq oxunmadı"))

            if (room.hostUid == uid || uid in room.participantUids) {
                return Result.success(roomCode)
            }
            if (room.status != "waiting" || room.guestUid != null) {
                return Result.failure(IllegalStateException("Bu yarış otağı artıq doludur və ya bitib"))
            }

            val updatePayload = mapOf(
                "guestUid" to uid,
                "guestName" to currentDisplayName(),
                "status" to "playing",
                "participantUids" to listOf(room.hostUid, uid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(updatePayload).await()
            Result.success(roomCode)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(auth, e, OperationType.UPDATE, path))
        }
    }

    fun observeRaceRoom(roomCode: String): Flow<RaceRoomDoc?> = callbackFlow {
        val path = "race_rooms/$roomCode"
        val reg = db.collection("race_rooms").document(roomCode)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(auth, err, OperationType.GET, path))
                    return@addSnapshotListener
                }
                val doc = snap?.toObject(RaceRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                trySend(doc)
            }
        awaitClose { reg.remove() }
    }

    suspend fun updateRaceProgress(
        roomCode: String,
        solvedCount: Int,
        elapsedMs: Long,
        finished: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş tələb olunur"))
        val path = "race_rooms/$roomCode"
        return try {
            val ref = db.collection("race_rooms").document(roomCode)
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                val room = snap.toObject(RaceRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Otaq tapılmadı")
                if (room.status == "finished" || room.status == "waiting") {
                    return@runTransaction null
                }
                val isHost = room.hostUid == uid
                val safeSolved = solvedCount.coerceIn(
                    if (isHost) room.hostSolved else room.guestSolved,
                    5
                )
                val safeElapsed = elapsedMs.coerceAtLeast(0L)

                val updates = HashMap<String, Any>()
                if (isHost) {
                    updates["hostSolved"] = safeSolved
                    updates["hostElapsedMs"] = safeElapsed
                } else {
                    updates["guestSolved"] = safeSolved
                    updates["guestElapsedMs"] = safeElapsed
                }
                if (finished) {
                    updates["status"] = "finished"
                    updates["winnerUid"] = uid
                } else {
                    updates["status"] = "playing"
                }
                updates["updatedAt"] = FieldValue.serverTimestamp()
                tx.update(ref, updates)
                null
            }.await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(auth, e, OperationType.UPDATE, path))
        }
    }

    suspend fun submitQuestion(
        questionTypeRaw: String,
        questionText: String,
        answerRaw: String,
        wordInfo: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş tələb olunur"))
        val cleanAnswer = AzLocale.upper(answerRaw.trim())
        val cleanQuestion = questionText.trim()
        val cleanInfo = wordInfo.trim().take(240)
        if (cleanQuestion.length !in 5..240) {
            return Result.failure(IllegalArgumentException("Sual mətni 5–240 simvol olmalıdır"))
        }
        if (cleanAnswer.length !in 5..7 || !AzLocale.isValidAnswer(cleanAnswer, cleanAnswer.length)) {
            return Result.failure(IllegalArgumentException("Cavab 5–7 Azərbaycan hərfindən ibarət olmalıdır"))
        }

        val allowedTypes = setOf("classic", "idiom", "poem", "synonym", "antonym", "dialect")
        val safeType = if (questionTypeRaw in allowedTypes) questionTypeRaw else "classic"
        val docRef = db.collection("question_submissions").document()
        val path = "question_submissions/${docRef.id}"
        return try {
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to currentDisplayName(),
                "questionType" to safeType,
                "questionText" to cleanQuestion,
                "answer" to cleanAnswer,
                "wordInfo" to cleanInfo,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(auth, e, OperationType.CREATE, path))
        }
    }

    fun observeApprovedSubmissions(): Flow<List<QuestionSubmissionDoc>> = callbackFlow {
        val reg = db.collection("question_submissions")
            .whereEqualTo("status", "approved")
            .limit(30)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(auth, err, OperationType.LIST, "question_submissions"))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(QuestionSubmissionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeMySubmissions(uid: String): Flow<List<QuestionSubmissionDoc>> = callbackFlow {
        val reg = db.collection("question_submissions")
            .whereEqualTo("authorId", uid)
            .limit(30)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(auth, err, OperationType.LIST, "question_submissions"))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(QuestionSubmissionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observePendingSubmissionsForAdmin(): Flow<List<QuestionSubmissionDoc>> = callbackFlow {
        val reg = db.collection("question_submissions")
            .whereEqualTo("status", "pending")
            .limit(30)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(auth, err, OperationType.LIST, "question_submissions"))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(QuestionSubmissionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun moderateSubmission(submissionId: String, newStatus: String): Result<Unit> {
        if (newStatus !in setOf("approved", "rejected")) {
            return Result.failure(IllegalArgumentException("Yanlış status"))
        }
        val path = "question_submissions/$submissionId"
        return try {
            db.collection("question_submissions").document(submissionId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(auth, e, OperationType.UPDATE, path))
        }
    }

    companion object {
        private const val ADMIN_EMAIL = "atmanganat@gmail.com"
    }
}
