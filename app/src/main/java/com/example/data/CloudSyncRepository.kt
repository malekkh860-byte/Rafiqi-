package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Locale

class CloudSyncRepository(context: Context) {

    private val databaseId = context.getString(R.string.firestore_database_id)
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    companion object {
        fun generateFriendCode(uid: String): String {
            val clean = uid.replace(Regex("[^A-Za-z0-9]"), "").uppercase(Locale.US)
            val suffix = (clean + "RAFEEQ").take(6)
            return "SYR$suffix"
        }

        fun deterministicEdgeId(uidA: String, uidB: String): String {
            return if (uidA < uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"
        }
    }

    suspend fun ensureUserProfiles(
        uid: String,
        displayName: String,
        photoUrl: String,
        language: AppLanguage = AppLanguage.ARABIC
    ): Result<UserAccountDoc> = runCatching {
        val defaultName = if (language == AppLanguage.ENGLISH) "Rafeeqi User" else "مستخدم رفيقي"
        val safeName = displayName.trim().ifBlank { defaultName }.take(60)
        val safeCode = generateFriendCode(uid)
        val safePhoto = photoUrl.take(512)

        val userRef = firestore.collection("users").document(uid)
        val snap = userRef.get().await()
        if (!snap.exists()) {
            val createMap = mapOf(
                "uid" to uid,
                "displayName" to safeName,
                "friendCode" to safeCode,
                "totalTasbeeh" to 0,
                "homeLat" to 0.0,
                "homeLng" to 0.0,
                "homeSaved" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(createMap).await()
        } else {
            val updateMap = mapOf(
                "displayName" to safeName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.update(updateMap).await()
        }

        val publicRef = firestore.collection("publicProfiles").document(uid)
        val publicMap = mapOf(
            "uid" to uid,
            "displayName" to safeName,
            "friendCode" to safeCode,
            "photoUrl" to safePhoto,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        publicRef.set(publicMap).await()

        val updatedSnap = userRef.get().await()
        updatedSnap.toObject(UserAccountDoc::class.java, ServerTimestampBehavior.ESTIMATE)
            ?: UserAccountDoc(id = uid, uid = uid, displayName = safeName, friendCode = safeCode)
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("ensureUserProfiles", it, language)
    }

    fun observeUserAccount(uid: String): Flow<UserAccountDoc?> = callbackFlow {
        val reg = firestore.collection("users").document(uid)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    FirestoreErrorHandler.handleFirestoreError("observeUserAccount", error)
                    return@addSnapshotListener
                }
                val item = snap?.toObject(UserAccountDoc::class.java, ServerTimestampBehavior.ESTIMATE)
                trySend(item)
            }
        awaitClose { reg.remove() }
    }

    suspend fun syncTasbeehToCloud(uid: String, totalTasbeeh: Int): Result<Unit> = runCatching {
        firestore.collection("users").document(uid)
            .update(
                mapOf(
                    "totalTasbeeh" to totalTasbeeh.coerceAtLeast(0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("syncTasbeehToCloud", it)
    }

    suspend fun syncHomeLocationToCloud(uid: String, lat: Double, lng: Double, saved: Boolean): Result<Unit> = runCatching {
        firestore.collection("users").document(uid)
            .update(
                mapOf(
                    "homeLat" to lat.coerceIn(-90.0, 90.0),
                    "homeLng" to lng.coerceIn(-180.0, 180.0),
                    "homeSaved" to saved,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("syncHomeLocationToCloud", it)
    }

    fun observePrayerLog(uid: String, dateKey: String): Flow<PrayerLogDoc> = callbackFlow {
        val reg = firestore.collection("users").document(uid)
            .collection("prayerLogs").document(dateKey)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    FirestoreErrorHandler.handleFirestoreError("observePrayerLog", error)
                    return@addSnapshotListener
                }
                val doc = snap?.toObject(PrayerLogDoc::class.java, ServerTimestampBehavior.ESTIMATE)
                    ?: PrayerLogDoc(id = dateKey, uid = uid, dateKey = dateKey)
                trySend(doc)
            }
        awaitClose { reg.remove() }
    }

    fun observeRecentPrayerLogs(uid: String): Flow<List<PrayerLogDoc>> = callbackFlow {
        val reg = firestore.collection("users").document(uid)
            .collection("prayerLogs")
            .orderBy("dateKey", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    FirestoreErrorHandler.handleFirestoreError("observeRecentPrayerLogs", error)
                    return@addSnapshotListener
                }
                val docs = snap?.documents?.mapNotNull {
                    it.toObject(PrayerLogDoc::class.java, ServerTimestampBehavior.ESTIMATE)
                } ?: emptyList()
                trySend(docs)
            }
        awaitClose { reg.remove() }
    }

    suspend fun savePrayerLog(
        uid: String,
        log: PrayerLogDoc
    ): Result<Unit> = runCatching {
        val payload = mapOf(
            "uid" to uid,
            "dateKey" to log.dateKey,
            "duha" to log.duha,
            "fajr" to log.fajr,
            "dhuhr" to log.dhuhr,
            "asr" to log.asr,
            "maghrib" to log.maghrib,
            "isha" to log.isha,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection("users").document(uid)
            .collection("prayerLogs").document(log.dateKey)
            .set(payload)
            .await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("savePrayerLog", it)
    }

    suspend fun findFriendByCode(code: String): Result<PublicProfileDoc?> = runCatching {
        val clean = code.trim().uppercase(Locale.US)
        if (clean.length < 4) return@runCatching null
        val snap = firestore.collection("publicProfiles")
            .whereEqualTo("friendCode", clean)
            .limit(5)
            .get()
            .await()
        snap.documents.firstOrNull()?.toObject(PublicProfileDoc::class.java, ServerTimestampBehavior.ESTIMATE)
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("findFriendByCode", it)
    }

    fun observeFriendRequests(uid: String): Flow<List<FriendRequestDoc>> = callbackFlow {
        val reg = firestore.collection("friendRequests")
            .whereArrayContains("memberUids", uid)
            .limit(50)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    FirestoreErrorHandler.handleFirestoreError("observeFriendRequests", error)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull {
                    it.toObject(FriendRequestDoc::class.java, ServerTimestampBehavior.ESTIMATE)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun sendFriendRequest(
        fromUid: String,
        fromName: String,
        target: PublicProfileDoc,
        language: AppLanguage = AppLanguage.ARABIC
    ): Result<Unit> = runCatching {
        val en = language == AppLanguage.ENGLISH
        require(target.uid != fromUid) {
            if (en) "You cannot send a friend request to yourself" else "لا يمكنك إرسال طلب صداقة لنفسك"
        }
        val docId = deterministicEdgeId(fromUid, target.uid)
        val docRef = firestore.collection("friendRequests").document(docId)
        val existing = runCatching { docRef.get().await() }.getOrNull()
        if (existing != null && existing.exists()) {
            val status = existing.getString("status")
            if (status == "accepted") {
                error(if (en) "You are already friends" else "أنتما أصدقاء بالفعل")
            }
            if (status == "pending") {
                error(if (en) "A friend request is already pending" else "يوجد طلب صداقة معلق بينكما")
            }
            docRef.delete().await()
        }
        val fallbackFriend = if (en) "Friend" else "صديق"
        val payload = mapOf(
            "fromUid" to fromUid,
            "fromName" to fromName.trim().ifBlank { fallbackFriend }.take(60),
            "toUid" to target.uid,
            "toName" to target.displayName.trim().ifBlank { fallbackFriend }.take(60),
            "memberUids" to listOf(fromUid, target.uid),
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("sendFriendRequest", it, language)
    }

    suspend fun respondFriendRequest(requestId: String, accept: Boolean): Result<Unit> = runCatching {
        firestore.collection("friendRequests").document(requestId)
            .update(
                mapOf(
                    "status" to if (accept) "accepted" else "declined",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("respondFriendRequest", it)
    }

    suspend fun removeFriendRequest(requestId: String): Result<Unit> = runCatching {
        firestore.collection("friendRequests").document(requestId).delete().await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("removeFriendRequest", it)
    }

    fun observeGameMatches(uid: String): Flow<List<GameMatchDoc>> = callbackFlow {
        val reg = firestore.collection("gameMatches")
            .whereArrayContains("memberUids", uid)
            .limit(30)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    FirestoreErrorHandler.handleFirestoreError("observeGameMatches", error)
                    return@addSnapshotListener
                }
                val items = snap?.documents?.mapNotNull {
                    it.toObject(GameMatchDoc::class.java, ServerTimestampBehavior.ESTIMATE)
                }?.sortedByDescending { it.updatedAt?.seconds ?: 0L } ?: emptyList()
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    suspend fun createGameMatch(
        gameType: String,
        hostUid: String,
        hostName: String,
        guestUid: String,
        guestName: String,
        initialBoardState: String,
        language: AppLanguage = AppLanguage.ARABIC
    ): Result<String> = runCatching {
        val en = language == AppLanguage.ENGLISH
        val docRef = firestore.collection("gameMatches").document()
        val payload = mapOf(
            "gameType" to gameType,
            "hostUid" to hostUid,
            "hostName" to hostName.trim().ifBlank { if (en) "Host" else "المضيف" }.take(60),
            "guestUid" to guestUid,
            "guestName" to guestName.trim().ifBlank { if (en) "Guest" else "الضيف" }.take(60),
            "memberUids" to listOf(hostUid, guestUid),
            "boardState" to initialBoardState.take(500),
            "turnUid" to hostUid,
            "moveCount" to 0,
            "status" to "active",
            "winnerUid" to "",
            "lastMoveNote" to if (en) "Match Started" else "بداية المباراة",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        docRef.id
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("createGameMatch", it, language)
    }

    suspend fun submitGameMove(
        matchId: String,
        newBoardState: String,
        nextTurnUid: String,
        nextMoveCount: Int,
        finished: Boolean,
        winnerUid: String,
        moveNote: String
    ): Result<Unit> = runCatching {
        firestore.collection("gameMatches").document(matchId)
            .update(
                mapOf(
                    "boardState" to newBoardState.take(500),
                    "turnUid" to nextTurnUid,
                    "moveCount" to nextMoveCount,
                    "status" to if (finished) "finished" else "active",
                    "winnerUid" to if (finished) winnerUid else "",
                    "lastMoveNote" to moveNote.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("submitGameMove", it)
    }

    suspend fun resignGameMatch(
        matchId: String,
        opponentUid: String,
        resignerName: String,
        language: AppLanguage = AppLanguage.ARABIC
    ): Result<Unit> = runCatching {
        val en = language == AppLanguage.ENGLISH
        firestore.collection("gameMatches").document(matchId)
            .update(
                mapOf(
                    "status" to "finished",
                    "winnerUid" to opponentUid,
                    "lastMoveNote" to if (en) "$resignerName resigned the match" else "انسحب $resignerName من المباراة",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("resignGameMatch", it, language)
    }

    suspend fun deleteFinishedMatch(matchId: String): Result<Unit> = runCatching {
        firestore.collection("gameMatches").document(matchId).delete().await()
        Unit
    }.onFailure {
        FirestoreErrorHandler.handleFirestoreError("deleteFinishedMatch", it)
    }
}
