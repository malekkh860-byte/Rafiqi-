package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.calendar.SyrianCalendarEngine
import com.example.data.AppLanguage
import com.example.data.CloudSyncRepository
import com.example.data.FriendRequestDoc
import com.example.data.GameMatchDoc
import com.example.data.PrayerLogDoc
import com.example.data.PrayerStatus
import com.example.data.PreferencesRepository
import com.example.data.PublicProfileDoc
import com.example.data.TrackedPrayer
import com.example.data.UserAccountDoc
import com.example.games.ChessBoard
import com.example.games.Connect4Engine
import com.example.games.DamaBoard
import com.example.games.MancalaEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface FriendSearchState {
    data object Idle : FriendSearchState
    data object Searching : FriendSearchState
    data class Found(val profile: PublicProfileDoc) : FriendSearchState
    data object NotFound : FriendSearchState
    data class Error(val message: String) : FriendSearchState
}

class CloudUserViewModel(
    application: Application,
    val uid: String,
    private val displayName: String,
    private val photoUrl: String
) : AndroidViewModel(application) {

    private val repo = CloudSyncRepository(application.applicationContext)
    private val prefsRepo = PreferencesRepository(application.applicationContext)

    val todayDateKey: String = run {
        val t = SyrianCalendarEngine.todayGregorian()
        String.format(Locale.US, "%04d-%02d-%02d", t.year, t.month, t.day)
    }

    val userAccount: StateFlow<UserAccountDoc?> = repo.observeUserAccount(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val todayPrayerLog: StateFlow<PrayerLogDoc> = repo.observePrayerLog(uid, todayDateKey)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            PrayerLogDoc(id = todayDateKey, uid = uid, dateKey = todayDateKey)
        )

    val recentPrayerLogs: StateFlow<List<PrayerLogDoc>> = repo.observeRecentPrayerLogs(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val friendRequests: StateFlow<List<FriendRequestDoc>> = repo.observeFriendRequests(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val gameMatches: StateFlow<List<GameMatchDoc>> = repo.observeGameMatches(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _friendSearchState = MutableStateFlow<FriendSearchState>(FriendSearchState.Idle)
    val friendSearchState: StateFlow<FriendSearchState> = _friendSearchState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val myFriendCode: String = CloudSyncRepository.generateFriendCode(uid)

    init {
        viewModelScope.launch {
            val lang = prefsRepo.preferencesFlow.first().language
            repo.ensureUserProfiles(uid, displayName, photoUrl, lang)
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage
                }
        }
    }

    private suspend fun activeLang(): AppLanguage =
        runCatching { prefsRepo.preferencesFlow.first().language }.getOrDefault(AppLanguage.ARABIC)

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun setPrayerStatus(prayer: TrackedPrayer, status: PrayerStatus) {
        val current = todayPrayerLog.value
        val updated = when (prayer) {
            TrackedPrayer.DUHA -> current.copy(duha = status.code)
            TrackedPrayer.FAJR -> current.copy(fajr = status.code)
            TrackedPrayer.DHUHR -> current.copy(dhuhr = status.code)
            TrackedPrayer.ASR -> current.copy(asr = status.code)
            TrackedPrayer.MAGHRIB -> current.copy(maghrib = status.code)
            TrackedPrayer.ISHA -> current.copy(isha = status.code)
        }
        viewModelScope.launch {
            repo.savePrayerLog(uid, updated)
                .onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun syncTasbeehTotal(total: Int) {
        viewModelScope.launch {
            repo.syncTasbeehToCloud(uid, total)
        }
    }

    fun syncHomeLocation(lat: Double, lng: Double, saved: Boolean) {
        viewModelScope.launch {
            repo.syncHomeLocationToCloud(uid, lat, lng, saved)
        }
    }

    fun searchFriendByCode(code: String) {
        val clean = code.trim().uppercase(Locale.US)
        viewModelScope.launch {
            val en = activeLang() == AppLanguage.ENGLISH
            if (clean.length < 4) {
                _friendSearchState.value = FriendSearchState.Error(
                    if (en) "Enter friend code (at least 4 characters)" else "أدخل رمز الصديق (٤ أحرف على الأقل)"
                )
                return@launch
            }
            _friendSearchState.value = FriendSearchState.Searching
            repo.findFriendByCode(clean)
                .onSuccess { profile ->
                    _friendSearchState.value = if (profile == null) {
                        FriendSearchState.NotFound
                    } else {
                        FriendSearchState.Found(profile)
                    }
                }
                .onFailure { err ->
                    _friendSearchState.value = FriendSearchState.Error(
                        err.localizedMessage ?: if (en) "Unable to search for friend" else "تعذر البحث عن الصديق"
                    )
                }
        }
    }

    fun resetFriendSearch() {
        _friendSearchState.value = FriendSearchState.Idle
    }

    fun sendFriendRequest(target: PublicProfileDoc) {
        val myName = userAccount.value?.displayName?.ifBlank { displayName } ?: displayName
        viewModelScope.launch {
            val lang = activeLang()
            val en = lang == AppLanguage.ENGLISH
            repo.sendFriendRequest(uid, myName, target, lang)
                .onSuccess {
                    _feedbackMessage.value = if (en) {
                        "Friend request sent to ${target.displayName}"
                    } else {
                        "تم إرسال طلب الصداقة إلى ${target.displayName}"
                    }
                    _friendSearchState.value = FriendSearchState.Idle
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: if (en) {
                        "Unable to send friend request"
                    } else {
                        "تعذر إرسال طلب الصداقة"
                    }
                }
        }
    }

    fun respondFriendRequest(requestId: String, accept: Boolean) {
        viewModelScope.launch {
            val en = activeLang() == AppLanguage.ENGLISH
            repo.respondFriendRequest(requestId, accept)
                .onSuccess {
                    _feedbackMessage.value = if (en) {
                        if (accept) "Friend request accepted" else "Friend request declined"
                    } else {
                        if (accept) "تم قبول طلب الصداقة" else "تم رفض الطلب"
                    }
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: if (en) {
                        "Unable to update request"
                    } else {
                        "تعذر تحديث الطلب"
                    }
                }
        }
    }

    fun removeFriend(requestId: String) {
        viewModelScope.launch {
            repo.removeFriendRequest(requestId)
                .onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun challengeFriend(
        friendUid: String,
        friendName: String,
        gameType: String,
        onCreated: (String) -> Unit
    ) {
        val myName = userAccount.value?.displayName?.ifBlank { displayName } ?: displayName
        val initialBoard = when (gameType) {
            "chess" -> ChessBoard.initial().serialize()
            "mancala" -> MancalaEngine.serialize(MancalaEngine.initialBoard())
            "connect4" -> Connect4Engine.serialize(Connect4Engine.initialBoard())
            else -> DamaBoard.initial().serialize()
        }
        viewModelScope.launch {
            val lang = activeLang()
            val en = lang == AppLanguage.ENGLISH
            repo.createGameMatch(
                gameType = gameType,
                hostUid = uid,
                hostName = myName,
                guestUid = friendUid,
                guestName = friendName,
                initialBoardState = initialBoard,
                language = lang
            ).onSuccess { matchId ->
                onCreated(matchId)
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: if (en) {
                    "Unable to start match"
                } else {
                    "تعذر بدء المباراة"
                }
            }
        }
    }

    fun submitGameMove(
        match: GameMatchDoc,
        newBoardState: String,
        nextTurnUid: String,
        finished: Boolean,
        winnerUid: String,
        moveNote: String
    ) {
        viewModelScope.launch {
            val en = activeLang() == AppLanguage.ENGLISH
            repo.submitGameMove(
                matchId = match.id,
                newBoardState = newBoardState,
                nextTurnUid = nextTurnUid,
                nextMoveCount = match.moveCount + 1,
                finished = finished,
                winnerUid = winnerUid,
                moveNote = moveNote
            ).onFailure {
                _feedbackMessage.value = it.localizedMessage ?: if (en) {
                    "Unable to submit move"
                } else {
                    "تعذر إرسال الحركة"
                }
            }
        }
    }

    fun resignGameMatch(match: GameMatchDoc) {
        val opponentUid = if (match.hostUid == uid) match.guestUid else match.hostUid
        val myName = userAccount.value?.displayName?.ifBlank { displayName } ?: displayName
        viewModelScope.launch {
            val lang = activeLang()
            repo.resignGameMatch(match.id, opponentUid, myName, lang)
                .onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun deleteFinishedMatch(matchId: String) {
        viewModelScope.launch {
            repo.deleteFinishedMatch(matchId)
                .onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    companion object {
        fun provideFactory(
            application: Application,
            uid: String,
            displayName: String,
            photoUrl: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CloudUserViewModel(
                    application = application,
                    uid = uid,
                    displayName = displayName,
                    photoUrl = photoUrl
                )
            }
        }
    }
}
