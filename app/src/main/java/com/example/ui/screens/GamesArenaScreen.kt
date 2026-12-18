package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.FriendRequestDoc
import com.example.data.GameMatchDoc
import com.example.data.PublicProfileDoc
import com.example.games.ChessBoard
import com.example.games.ChessColor
import com.example.games.ChessEngine
import com.example.games.ChessOutcome
import com.example.games.Connect4Engine
import com.example.games.Connect4Outcome
import com.example.games.DamaBoard
import com.example.games.DamaColor
import com.example.games.DamaCoord
import com.example.games.DamaEngine
import com.example.games.DamaOutcome
import com.example.games.MancalaEngine
import com.example.games.MancalaOutcome
import com.example.ui.FriendSearchState
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.DamasceneEmerald
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.localize
import com.example.ui.theme.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private fun gameDisplayTitle(gameType: String, lang: AppLanguage): String = when (gameType) {
    "chess" -> localize(lang, "شطرنج", "Chess")
    "dama" -> localize(lang, "داما", "Dama")
    "mancala" -> localize(lang, "المنقلة", "Mancala")
    "connect4" -> localize(lang, "أربعة على التوالي", "Connect 4")
    else -> gameType
}

@Composable
fun GamesArenaScreen(
    myUid: String,
    myFriendCode: String,
    friendRequests: List<FriendRequestDoc>,
    friendSearchState: FriendSearchState,
    matches: List<GameMatchDoc>,
    onSearchFriendByCode: (String) -> Unit,
    onSendFriendRequest: (PublicProfileDoc) -> Unit,
    onRespondFriendRequest: (String, Boolean) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onChallengeFriend: (String, String, String, (String) -> Unit) -> Unit,
    onSubmitMove: (GameMatchDoc, String, String, Boolean, String, String) -> Unit,
    onResignMatch: (GameMatchDoc) -> Unit,
    onDeleteMatch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0=Solo AI, 1=Matches, 2=Friends
    var openedMatchId by rememberSaveable { mutableStateOf<String?>(null) }

    val openedMatch = matches.firstOrNull { it.id == openedMatchId }
    if (openedMatch != null) {
        BackHandler { openedMatchId = null }
        ActiveMatchView(
            match = openedMatch,
            myUid = myUid,
            onBack = { openedMatchId = null },
            onSubmitMove = onSubmitMove,
            onResignMatch = onResignMatch,
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    SegmentedButton(
                        selected = subTab == 0,
                        onClick = { subTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        modifier = Modifier.testTag("games_subtab_solo")
                    ) {
                        Text(tr("فردي AI", "Solo AI"))
                    }
                    SegmentedButton(
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        modifier = Modifier.testTag("games_subtab_matches")
                    ) {
                        Text(tr("المباريات (${matches.size})", "Matches (${matches.size})"))
                    }
                    val pendingIncoming = friendRequests.count { it.status == "pending" && it.toUid == myUid }
                    SegmentedButton(
                        selected = subTab == 2,
                        onClick = { subTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        modifier = Modifier.testTag("games_subtab_friends")
                    ) {
                        val badge = if (pendingIncoming > 0) " ($pendingIncoming)" else ""
                        Text("${tr("الأصدقاء", "Friends")}$badge")
                    }
                }
            }
        }

        when (subTab) {
            0 -> SoloAiArenaView(modifier = Modifier.weight(1f))
            1 -> MatchesLobbyView(
                myUid = myUid,
                matches = matches,
                acceptedFriends = friendRequests.filter { it.status == "accepted" },
                onOpenMatch = { openedMatchId = it },
                onChallengeFriend = { friendUid, friendName, gameType ->
                    onChallengeFriend(friendUid, friendName, gameType) { newId ->
                        openedMatchId = newId
                    }
                },
                onDeleteMatch = onDeleteMatch,
                onSwitchToFriends = { subTab = 2 },
                modifier = Modifier.weight(1f)
            )
            else -> FriendsDirectoryView(
                myUid = myUid,
                myFriendCode = myFriendCode,
                friendRequests = friendRequests,
                searchState = friendSearchState,
                onSearchCode = onSearchFriendByCode,
                onSendRequest = onSendFriendRequest,
                onRespondRequest = onRespondFriendRequest,
                onRemoveFriend = onRemoveFriend,
                onChallengeFriend = { friendUid, friendName, gameType ->
                    onChallengeFriend(friendUid, friendName, gameType) { newId ->
                        openedMatchId = newId
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoloAiArenaView(modifier: Modifier = Modifier) {
    val appLang = LocalAppLanguage.current
    var selectedGame by rememberSaveable { mutableStateOf("chess") }
    var chessRaw by rememberSaveable { mutableStateOf(ChessBoard.initial().serialize()) }
    var damaRaw by rememberSaveable { mutableStateOf(DamaBoard.initial().serialize()) }
    var mancalaRaw by rememberSaveable { mutableStateOf(MancalaEngine.serialize(MancalaEngine.initialBoard())) }
    var connect4Raw by rememberSaveable { mutableStateOf(Connect4Engine.serialize(Connect4Engine.initialBoard())) }
    var lastNote by rememberSaveable { mutableStateOf("") }

    val outcomeState: String = when (selectedGame) {
        "chess" -> when (ChessEngine.evaluateOutcome(ChessBoard.deserialize(chessRaw))) {
            ChessOutcome.WHITE_WINS -> "WIN"
            ChessOutcome.BLACK_WINS -> "LOSS"
            ChessOutcome.DRAW -> "DRAW"
            ChessOutcome.ONGOING -> "ONGOING"
        }
        "dama" -> when (DamaEngine.evaluateOutcome(DamaBoard.deserialize(damaRaw))) {
            DamaOutcome.WHITE_WINS -> "WIN"
            DamaOutcome.BLACK_WINS -> "LOSS"
            DamaOutcome.ONGOING -> "ONGOING"
        }
        "mancala" -> when (MancalaEngine.evaluateOutcome(MancalaEngine.deserialize(mancalaRaw))) {
            MancalaOutcome.WHITE_WINS -> "WIN"
            MancalaOutcome.BLACK_WINS -> "LOSS"
            MancalaOutcome.DRAW -> "DRAW"
            MancalaOutcome.ONGOING -> "ONGOING"
        }
        else -> when (Connect4Engine.evaluateOutcome(Connect4Engine.deserialize(connect4Raw))) {
            Connect4Outcome.WHITE_WINS -> "WIN"
            Connect4Outcome.BLACK_WINS -> "LOSS"
            Connect4Outcome.DRAW -> "DRAW"
            Connect4Outcome.ONGOING -> "ONGOING"
        }
    }

    val isAiTurn = outcomeState == "ONGOING" && when (selectedGame) {
        "chess" -> ChessBoard.deserialize(chessRaw).turn == ChessColor.BLACK
        "dama" -> DamaBoard.deserialize(damaRaw).turn == DamaColor.BLACK
        "mancala" -> MancalaEngine.deserialize(mancalaRaw).activeSide == 'b'
        else -> Connect4Engine.deserialize(connect4Raw).activeSide == 'b'
    }

    LaunchedEffect(selectedGame, chessRaw, damaRaw, mancalaRaw, connect4Raw) {
        if (!isAiTurn) return@LaunchedEffect
        delay(420)
        when (selectedGame) {
            "chess" -> {
                val res = withContext(Dispatchers.Default) {
                    val b = ChessBoard.deserialize(chessRaw)
                    if (b.turn == ChessColor.BLACK && ChessEngine.evaluateOutcome(b) == ChessOutcome.ONGOING) {
                        ChessEngine.chooseAiMove(b)?.let { (from, to) ->
                            ChessEngine.makeMove(b, from.row, from.col, to.row, to.col)
                        }
                    } else null
                }
                if (res != null) {
                    chessRaw = res.first.serialize()
                    lastNote = "${localize(appLang, "الذكاء الاصطناعي:", "AI:")} ${res.second}"
                }
            }
            "dama" -> {
                val finalPair = withContext(Dispatchers.Default) {
                    var cur = DamaBoard.deserialize(damaRaw)
                    var forced: DamaCoord? = null
                    var steps = 0
                    var captures = 0
                    while (cur.turn == DamaColor.BLACK && DamaEngine.evaluateOutcome(cur) == DamaOutcome.ONGOING && steps++ < 10) {
                        val move = DamaEngine.chooseAiStep(cur, forced) ?: break
                        val step = DamaEngine.applyStep(
                            cur,
                            move.first.row,
                            move.first.col,
                            move.second.row,
                            move.second.col,
                            forceJumpOnly = forced != null
                        ) ?: break
                        cur = step.first
                        if (step.second) captures++
                        if (step.third) {
                            forced = move.second
                        } else {
                            forced = null
                            break
                        }
                    }
                    cur to captures
                }
                damaRaw = finalPair.first.serialize()
                lastNote = if (finalPair.second > 0) {
                    localize(appLang, "الذكاء أسر ${finalPair.second} قطعة", "AI captured ${finalPair.second} piece(s)")
                } else {
                    localize(appLang, "الذكاء حرّك قطعة", "AI moved a piece")
                }
            }
            "mancala" -> {
                val b = MancalaEngine.deserialize(mancalaRaw)
                if (b.activeSide == 'b' && MancalaEngine.evaluateOutcome(b) == MancalaOutcome.ONGOING) {
                    val moveResult = withContext(Dispatchers.Default) {
                        val pit = MancalaEngine.chooseAiPit(b) ?: return@withContext null
                        MancalaEngine.sowPit(b, pit)
                    }
                    if (moveResult != null) {
                        mancalaRaw = MancalaEngine.serialize(moveResult.nextBoard)
                        lastNote = when {
                            moveResult.capturedCount > 0 -> localize(
                                appLang,
                                "الذكاء التقط ${moveResult.capturedCount} حصاة!",
                                "AI captured ${moveResult.capturedCount} stones!"
                            )
                            moveResult.bonusTurn -> localize(appLang, "الذكاء حصل على دور إضافي!", "AI earned a bonus turn!")
                            else -> localize(appLang, "دور الذكاء بالمنقلة", "AI sowed Mankala")
                        }
                    }
                }
            }
            else -> {
                val cBoard = Connect4Engine.deserialize(connect4Raw)
                if (cBoard.activeSide == 'b' && Connect4Engine.evaluateOutcome(cBoard) == Connect4Outcome.ONGOING) {
                    val moveResult = withContext(Dispatchers.Default) {
                        val col = Connect4Engine.chooseAiColumn(cBoard) ?: return@withContext null
                        Connect4Engine.dropDisc(cBoard, col)
                    }
                    if (moveResult != null) {
                        connect4Raw = Connect4Engine.serialize(moveResult.nextBoard)
                        lastNote = localize(
                            appLang,
                            "الذكاء أسقط بالعمود ${moveResult.col + 1}",
                            "AI dropped in column ${moveResult.col + 1}"
                        )
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiquidGlassCard(
            modifier = Modifier.widthIn(max = 540.dp),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Outlined.SmartToy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = tr("اللعب الفردي ضد الذكاء", "Solo vs Local AI"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = when (outcomeState) {
                                    "WIN" -> tr("أحسنت! فزت على الذكاء", "Well played! You won")
                                    "LOSS" -> tr("فاز الذكاء الاصطناعي", "Local AI won")
                                    "DRAW" -> tr("تعادل", "Draw")
                                    else -> if (isAiTurn) tr("الذكاء يفكر...", "AI is thinking...") else tr("دورك الآن", "Your turn now")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isAiTurn) MaterialTheme.colorScheme.secondary else DamasceneEmerald
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            when (selectedGame) {
                                "chess" -> chessRaw = ChessBoard.initial().serialize()
                                "dama" -> damaRaw = DamaBoard.initial().serialize()
                                "mancala" -> mancalaRaw = MancalaEngine.serialize(MancalaEngine.initialBoard())
                                else -> connect4Raw = Connect4Engine.serialize(Connect4Engine.initialBoard())
                            }
                            lastNote = localize(appLang, "بدأت جولة جديدة", "Started new round")
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("solo_new_game_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("جديدة", "Reset"))
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("chess", "dama", "mancala", "connect4").forEach { type ->
                        FilterChip(
                            selected = selectedGame == type,
                            onClick = { selectedGame = type },
                            label = { Text(gameDisplayTitle(type, appLang)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("solo_game_$type")
                        )
                    }
                }

                if (lastNote.isNotBlank()) {
                    Text(
                        text = lastNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val canHumanInteract = outcomeState == "ONGOING" && !isAiTurn
        when (selectedGame) {
            "chess" -> ChessInteractiveBoard(
                boardEncoded = chessRaw,
                isWhitePlayer = true,
                canInteract = canHumanInteract,
                onMoveCommit = { newBoard, note ->
                    chessRaw = newBoard.serialize()
                    lastNote = note
                }
            )
            "dama" -> DamaInteractiveBoard(
                boardEncoded = damaRaw,
                isWhitePlayer = true,
                canInteract = canHumanInteract,
                onTurnCommit = { finalBoard, note ->
                    damaRaw = finalBoard.serialize()
                    lastNote = note
                }
            )
            "mancala" -> MancalaInteractiveBoard(
                boardEncoded = mancalaRaw,
                isFirstPlayer = true,
                canInteract = canHumanInteract,
                onMoveCommit = { res, note ->
                    mancalaRaw = MancalaEngine.serialize(res.nextBoard)
                    lastNote = note
                }
            )
            else -> Connect4InteractiveBoard(
                boardEncoded = connect4Raw,
                canInteract = canHumanInteract,
                onMoveCommit = { newBoard, note ->
                    connect4Raw = Connect4Engine.serialize(newBoard)
                    lastNote = note
                }
            )
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchesLobbyView(
    myUid: String,
    matches: List<GameMatchDoc>,
    acceptedFriends: List<FriendRequestDoc>,
    onOpenMatch: (String) -> Unit,
    onChallengeFriend: (String, String, String) -> Unit,
    onDeleteMatch: (String) -> Unit,
    onSwitchToFriends: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (acceptedFriends.isEmpty()) {
                LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("تحدَّ أصدقاءك في الألعاب التراثية", "Challenge Friends in Classic Games"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr(
                                    "أضف صديقاً برمزه الشخصي للعب الشطرنج والداما والمنقلة وأربعة على التوالي.",
                                    "Add a friend by Friend Code to play Chess, Dama, Mancala, and Connect 4 live."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onSwitchToFriends,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(tr("الانتقال للأصدقاء", "Go to Friends"))
                    }
                }
            } else {
                LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = tr("بدء مباراة جديدة", "Start New Match"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    acceptedFriends.forEach { edge ->
                        val friendUid = if (edge.fromUid == myUid) edge.toUid else edge.fromUid
                        val friendName = if (edge.fromUid == myUid) edge.toName else edge.fromName
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = friendName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("chess", "dama", "mancala", "connect4").forEach { gameType ->
                                    OutlinedButton(
                                        onClick = { onChallengeFriend(friendUid, friendName, gameType) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(gameDisplayTitle(gameType, appLang))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (matches.isEmpty()) {
                LiquidGlassCard(contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = tr("لا توجد مباريات حالية بعد.", "No active matches yet."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                matches.forEach { match ->
                    val opponentName = if (match.hostUid == myUid) match.guestName else match.hostName
                    val isMyTurn = match.status == "active" && match.turnUid == myUid
                    val finished = match.status == "finished"

                    LiquidGlassCard(
                        contentPadding = PaddingValues(16.dp),
                        onClick = { onOpenMatch(match.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (finished) Icons.Outlined.EmojiEvents else Icons.Outlined.Casino,
                                    contentDescription = null,
                                    tint = if (isMyTurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${gameDisplayTitle(match.gameType, appLang)} • $opponentName",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = match.lastMoveNote.ifBlank { tr("اضغط للمتابعة", "Tap to open") },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        finished -> MaterialTheme.colorScheme.secondaryContainer
                                        isMyTurn -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            finished && match.winnerUid == myUid -> tr("فزت!", "Won!")
                                            finished && match.winnerUid == "draw" -> tr("تعادل", "Draw")
                                            finished -> tr("انتهت", "Ended")
                                            isMyTurn -> tr("دورك", "Your Turn")
                                            else -> tr("بانتظار الخصم", "Waiting")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (finished) {
                                    IconButton(onClick = { onDeleteMatch(match.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = tr("حذف المباراة", "Delete match"),
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FriendsDirectoryView(
    myUid: String,
    myFriendCode: String,
    friendRequests: List<FriendRequestDoc>,
    searchState: FriendSearchState,
    onSearchCode: (String) -> Unit,
    onSendRequest: (PublicProfileDoc) -> Unit,
    onRespondRequest: (String, Boolean) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onChallengeFriend: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appLang = LocalAppLanguage.current
    var queryCode by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = tr("رمز الصداقة الخاص بك", "Your Friend Code"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = myFriendCode,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("FriendCode", myFriendCode))
                            Toast.makeText(
                                context,
                                localize(appLang, "تم نسخ رمز الصداقة", "Friend code copied"),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("نسخ", "Copy"))
                    }
                }
            }

            LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = tr("إضافة صديق برمزه", "Add Friend by Code"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = queryCode,
                        onValueChange = { queryCode = it },
                        label = { Text(tr("مثال: SYR12AB34", "e.g. SYR12AB34")) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("friend_code_input")
                    )
                    Button(
                        onClick = { onSearchCode(queryCode) },
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("search_friend_button")
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = tr("بحث", "Search"))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                when (searchState) {
                    FriendSearchState.Idle -> Unit
                    FriendSearchState.Searching -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    FriendSearchState.NotFound -> Text(
                        text = tr("لم يُعثر على مستخدم بهذا الرمز.", "No user found with this code."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    is FriendSearchState.Error -> Text(
                        text = searchState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    is FriendSearchState.Found -> {
                        val profile = searchState.profile
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(profile.displayName, style = MaterialTheme.typography.titleSmall)
                                Text(profile.friendCode, style = MaterialTheme.typography.labelSmall)
                            }
                            if (profile.uid != myUid) {
                                Button(
                                    onClick = { onSendRequest(profile) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("إضافة", "Add"))
                                }
                            } else {
                                Text(tr("هذا حسابك", "That's you"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            val incoming = friendRequests.filter { it.status == "pending" && it.toUid == myUid }
            if (incoming.isNotEmpty()) {
                LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = tr("طلبات صداقة واردة", "Incoming Friend Requests"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    incoming.forEach { req ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(req.fromName, style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = { onRespondRequest(req.id, true) }) {
                                    Icon(Icons.Filled.Check, contentDescription = tr("قبول", "Accept"), tint = DamasceneEmerald)
                                }
                                IconButton(onClick = { onRespondRequest(req.id, false) }) {
                                    Icon(Icons.Filled.Close, contentDescription = tr("رفض", "Decline"), tint = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    }
                }
            }

            val accepted = friendRequests.filter { it.status == "accepted" }
            LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "${tr("الأصدقاء", "Friends")} (${accepted.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (accepted.isEmpty()) {
                    Text(
                        text = tr("لا يوجد أصدقاء بعد — شارك رمزك للبدء.", "No friends yet — share your code to start."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    accepted.forEach { edge ->
                        val fUid = if (edge.fromUid == myUid) edge.toUid else edge.fromUid
                        val fName = if (edge.fromUid == myUid) edge.toName else edge.fromName
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(fName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onRemoveFriend(edge.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = tr("إزالة", "Remove"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("chess", "dama", "mancala", "connect4").forEach { gameType ->
                                    OutlinedButton(
                                        onClick = { onChallengeFriend(fUid, fName, gameType) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(gameDisplayTitle(gameType, appLang))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun ActiveMatchView(
    match: GameMatchDoc,
    myUid: String,
    onBack: () -> Unit,
    onSubmitMove: (GameMatchDoc, String, String, Boolean, String, String) -> Unit,
    onResignMatch: (GameMatchDoc) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val isHost = match.hostUid == myUid
    val opponentUid = if (isHost) match.guestUid else match.hostUid
    val opponentName = if (isHost) match.guestName else match.hostName
    val isMyTurn = match.status == "active" && match.turnUid == myUid

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiquidGlassCard(
            modifier = Modifier.widthIn(max = 560.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("رجوع", "Back"))
                    }
                    Column {
                        Text(
                            text = "${gameDisplayTitle(match.gameType, appLang)} • $opponentName",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                match.status == "finished" && match.winnerUid == myUid -> tr("مبارك! لقد فزت", "Victory! You won")
                                match.status == "finished" && match.winnerUid == "draw" -> tr("تعادل", "Draw")
                                match.status == "finished" -> tr("انتهت المباراة", "Match finished")
                                isMyTurn -> tr("دورك الآن", "Your turn now")
                                else -> tr("بانتظار نقلة $opponentName...", "Waiting for $opponentName...")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isMyTurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                if (match.status == "active") {
                    OutlinedButton(
                        onClick = { onResignMatch(match) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("انسحاب", "Resign"))
                    }
                }
            }
            if (match.lastMoveNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = match.lastMoveNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        when (match.gameType) {
            "chess" -> ChessInteractiveBoard(
                boardEncoded = match.boardState,
                isWhitePlayer = isHost,
                canInteract = isMyTurn,
                onMoveCommit = { newBoard, note ->
                    val outcome = ChessEngine.evaluateOutcome(newBoard)
                    val finished = outcome != ChessOutcome.ONGOING
                    val winnerUid = when (outcome) {
                        ChessOutcome.WHITE_WINS -> match.hostUid
                        ChessOutcome.BLACK_WINS -> match.guestUid
                        ChessOutcome.DRAW -> "draw"
                        ChessOutcome.ONGOING -> ""
                    }
                    onSubmitMove(match, newBoard.serialize(), opponentUid, finished, winnerUid, note)
                }
            )
            "dama" -> DamaInteractiveBoard(
                boardEncoded = match.boardState,
                isWhitePlayer = isHost,
                canInteract = isMyTurn,
                onTurnCommit = { finalBoard, note ->
                    val outcome = DamaEngine.evaluateOutcome(finalBoard)
                    val finished = outcome != DamaOutcome.ONGOING
                    val winnerUid = when (outcome) {
                        DamaOutcome.WHITE_WINS -> match.hostUid
                        DamaOutcome.BLACK_WINS -> match.guestUid
                        DamaOutcome.ONGOING -> ""
                    }
                    onSubmitMove(match, finalBoard.serialize(), opponentUid, finished, winnerUid, note)
                }
            )
            "mancala" -> MancalaInteractiveBoard(
                boardEncoded = match.boardState,
                isFirstPlayer = isHost,
                canInteract = isMyTurn,
                onMoveCommit = { res, note ->
                    val outcome = MancalaEngine.evaluateOutcome(res.nextBoard)
                    val finished = outcome != MancalaOutcome.ONGOING
                    val winnerUid = when (outcome) {
                        MancalaOutcome.WHITE_WINS -> match.hostUid
                        MancalaOutcome.BLACK_WINS -> match.guestUid
                        MancalaOutcome.DRAW -> "draw"
                        MancalaOutcome.ONGOING -> ""
                    }
                    val nextTurn = if (res.bonusTurn && !finished) myUid else opponentUid
                    onSubmitMove(
                        match,
                        MancalaEngine.serialize(res.nextBoard),
                        nextTurn,
                        finished,
                        winnerUid,
                        note
                    )
                }
            )
            else -> Connect4InteractiveBoard(
                boardEncoded = match.boardState,
                canInteract = isMyTurn,
                onMoveCommit = { newBoard, note ->
                    val outcome = Connect4Engine.evaluateOutcome(newBoard)
                    val finished = outcome != Connect4Outcome.ONGOING
                    val winnerUid = when (outcome) {
                        Connect4Outcome.WHITE_WINS -> match.hostUid
                        Connect4Outcome.BLACK_WINS -> match.guestUid
                        Connect4Outcome.DRAW -> "draw"
                        Connect4Outcome.ONGOING -> ""
                    }
                    onSubmitMove(
                        match,
                        Connect4Engine.serialize(newBoard),
                        opponentUid,
                        finished,
                        winnerUid,
                        note
                    )
                }
            )
        }
        Spacer(modifier = Modifier.height(72.dp))
    }
}
