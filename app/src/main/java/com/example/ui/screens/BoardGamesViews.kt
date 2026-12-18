package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.ChessBoard
import com.example.games.ChessColor
import com.example.games.ChessCoord
import com.example.games.ChessEngine
import com.example.games.Connect4Board
import com.example.games.Connect4Engine
import com.example.games.DamaBoard
import com.example.games.DamaColor
import com.example.games.DamaCoord
import com.example.games.DamaEngine
import com.example.games.MancalaBoard
import com.example.games.MancalaEngine
import com.example.games.MancalaMoveResult
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.BrassGold
import com.example.ui.theme.DamasceneEmerald
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.localize
import com.example.ui.theme.tr

@Composable
fun ChessInteractiveBoard(
    boardEncoded: String,
    isWhitePlayer: Boolean,
    canInteract: Boolean,
    onMoveCommit: (ChessBoard, String) -> Unit
) {
    val board = remember(boardEncoded) { ChessBoard.deserialize(boardEncoded) }
    val myColor = if (isWhitePlayer) ChessColor.WHITE else ChessColor.BLACK
    var selected by remember(boardEncoded) { mutableStateOf<ChessCoord?>(null) }
    val legalTargets = remember(board, selected) {
        val s = selected ?: return@remember emptyList()
        ChessEngine.legalMovesFrom(board, s.row, s.col)
    }
    val inCheck = remember(board) { ChessEngine.isKingInCheck(board, board.turn) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (inCheck) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Text(
                    text = tr("تحذير: كش ملك!", "Check!"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(8.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        val rowIndices = if (isWhitePlayer) (0..7) else (7 downTo 0)
                        val colIndices = if (isWhitePlayer) (0..7) else (7 downTo 0)
                        for (r in rowIndices) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                for (c in colIndices) {
                                    val isLight = (r + c) % 2 == 0
                                    val isSel = selected?.row == r && selected?.col == c
                                    val isTarget = ChessCoord(r, c) in legalTargets
                                    val piece = board.grid[r][c]

                                    val cellBg = when {
                                        isSel -> BrassGold.copy(alpha = 0.65f)
                                        isTarget -> DamasceneEmerald.copy(alpha = 0.55f)
                                        isLight -> Color(0xFFF6EFDF)
                                        else -> Color(0xFF286B4A)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .background(cellBg)
                                            .clickable(enabled = canInteract) {
                                                val currentSel = selected
                                                if (currentSel != null && ChessCoord(r, c) in legalTargets) {
                                                    val res = ChessEngine.makeMove(board, currentSel.row, currentSel.col, r, c)
                                                    if (res != null) {
                                                        selected = null
                                                        onMoveCommit(res.first, res.second)
                                                    }
                                                } else if (piece != null && ChessEngine.pieceColor(piece) == myColor) {
                                                    selected = ChessCoord(r, c)
                                                } else {
                                                    selected = null
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (piece != null) {
                                            val isWhitePiece = piece.isUpperCase()
                                            Text(
                                                text = ChessEngine.pieceSymbol(piece),
                                                fontSize = 26.sp,
                                                color = if (isWhitePiece) Color(0xFFFFFDF8) else Color(0xFF1A1714)
                                            )
                                        } else if (isTarget) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.78f))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DamaInteractiveBoard(
    boardEncoded: String,
    isWhitePlayer: Boolean,
    canInteract: Boolean,
    onTurnCommit: (DamaBoard, String) -> Unit
) {
    val appLang = LocalAppLanguage.current
    val serverBoard = remember(boardEncoded) { DamaBoard.deserialize(boardEncoded) }
    var workingBoard by remember(boardEncoded) { mutableStateOf(serverBoard) }
    var selected by remember(boardEncoded) { mutableStateOf<DamaCoord?>(null) }
    var lockedChainPiece by remember(boardEncoded) { mutableStateOf<DamaCoord?>(null) }
    var chainCaptures by remember(boardEncoded) { mutableIntStateOf(0) }

    val myColor = if (isWhitePlayer) DamaColor.WHITE else DamaColor.BLACK
    val legalTargets = remember(workingBoard, selected, lockedChainPiece) {
        val s = selected ?: return@remember emptyList()
        DamaEngine.legalTargetsFrom(
            workingBoard,
            s.row,
            s.col,
            forceJumpOnly = lockedChainPiece != null
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (lockedChainPiece != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("واصل القفز المتتالي!", "Continue multi-jump!"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                OutlinedButton(
                    onClick = {
                        val finalBoard = DamaEngine.endTurnAfterPartialJump(workingBoard)
                        val note = localize(
                            appLang,
                            "أسر $chainCaptures قطعة",
                            "Captured $chainCaptures piece(s)"
                        )
                        lockedChainPiece = null
                        selected = null
                        onTurnCommit(finalBoard, note)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("إنهاء الدور", "End Turn"))
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            LiquidGlassCard(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    val rowIndices = if (isWhitePlayer) (0..7) else (7 downTo 0)
                    val colIndices = if (isWhitePlayer) (0..7) else (7 downTo 0)
                    for (r in rowIndices) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            for (c in colIndices) {
                                val isDark = (r + c) % 2 == 1
                                val isSel = selected?.row == r && selected?.col == c
                                val isTarget = DamaCoord(r, c) in legalTargets
                                val cell = workingBoard.grid[r][c]

                                val cellBg = when {
                                    isSel -> BrassGold.copy(alpha = 0.68f)
                                    isTarget -> DamasceneEmerald.copy(alpha = 0.60f)
                                    !isDark -> Color(0xFFF6EFDF)
                                    else -> Color(0xFF1F4E37)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(cellBg)
                                        .clickable(enabled = canInteract && isDark) {
                                            val curSel = selected
                                            if (curSel != null && DamaCoord(r, c) in legalTargets) {
                                                val step = DamaEngine.applyStep(
                                                    workingBoard,
                                                    curSel.row,
                                                    curSel.col,
                                                    r,
                                                    c,
                                                    forceJumpOnly = lockedChainPiece != null
                                                )
                                                if (step != null) {
                                                    val (nextBoard, captured, canContinue) = step
                                                    val nextCaps = chainCaptures + if (captured) 1 else 0
                                                    if (canContinue) {
                                                        workingBoard = nextBoard
                                                        lockedChainPiece = DamaCoord(r, c)
                                                        selected = DamaCoord(r, c)
                                                        chainCaptures = nextCaps
                                                    } else {
                                                        lockedChainPiece = null
                                                        selected = null
                                                        val note = if (nextCaps > 0) {
                                                            localize(appLang, "أسر $nextCaps قطعة", "Captured $nextCaps piece(s)")
                                                        } else {
                                                            localize(appLang, "نقلة داما", "Dama move")
                                                        }
                                                        onTurnCommit(nextBoard, note)
                                                    }
                                                }
                                            } else if (lockedChainPiece == null && DamaEngine.pieceColor(cell) == myColor) {
                                                selected = DamaCoord(r, c)
                                            } else if (lockedChainPiece == null) {
                                                selected = null
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (cell != '.') {
                                        val isWhitePiece = DamaEngine.pieceColor(cell) == DamaColor.WHITE
                                        val isKing = DamaEngine.isKing(cell)
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(if (isWhitePiece) Color(0xFFFAF3E0) else Color(0xFF1D1A16))
                                                .border(
                                                    width = if (isKing) 2.5.dp else 1.dp,
                                                    color = if (isKing) BrassGold else Color.Gray,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isKing) {
                                                Text(
                                                    text = "★",
                                                    fontSize = 14.sp,
                                                    color = BrassGold
                                                )
                                            }
                                        }
                                    } else if (isTarget) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.8f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MancalaInteractiveBoard(
    boardEncoded: String,
    isFirstPlayer: Boolean,
    canInteract: Boolean,
    onMoveCommit: (MancalaMoveResult, String) -> Unit
) {
    val appLang = LocalAppLanguage.current
    val board = remember(boardEncoded) { MancalaEngine.deserialize(boardEncoded) }
    val mySideChar = if (isFirstPlayer) 'w' else 'b'
    val myTurn = canInteract && board.activeSide == mySideChar

    val topPits = if (isFirstPlayer) listOf(12, 11, 10, 9, 8, 7) else listOf(5, 4, 3, 2, 1, 0)
    val bottomPits = if (isFirstPlayer) listOf(0, 1, 2, 3, 4, 5) else listOf(7, 8, 9, 10, 11, 12)
    val oppStoreIdx = if (isFirstPlayer) MancalaEngine.P2_STORE else MancalaEngine.P1_STORE
    val myStoreIdx = if (isFirstPlayer) MancalaEngine.P1_STORE else MancalaEngine.P2_STORE

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr("لوح المنقلة الشامية • التوزيع عكس عقارب الساعة", "Syrian Mancala • Sow counter-clockwise"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF3E2723))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Opponent Store
                    StoreWell(
                        label = tr("الخصم", "Opp"),
                        stones = board.pits[oppStoreIdx],
                        isOwn = false,
                        modifier = Modifier.widthIn(min = 50.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Top Row (Opponent pits, non-clickable)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            topPits.forEach { pitIdx ->
                                PitWell(
                                    stones = board.pits[pitIdx],
                                    enabled = false,
                                    isOwn = false,
                                    onClick = {},
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mancala_pit_$pitIdx")
                                )
                            }
                        }

                        // Bottom Row (My pits)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            bottomPits.forEach { pitIdx ->
                                val stones = board.pits[pitIdx]
                                val playable = myTurn && stones > 0
                                PitWell(
                                    stones = stones,
                                    enabled = playable,
                                    isOwn = true,
                                    onClick = {
                                        val res = MancalaEngine.sowPit(board, pitIdx) ?: return@PitWell
                                        val note = when {
                                            res.capturedCount > 0 -> localize(
                                                appLang,
                                                "التقاط ${res.capturedCount} حصاة!",
                                                "Captured ${res.capturedCount} stones!"
                                            )
                                            res.bonusTurn -> localize(
                                                appLang,
                                                "دور إضافي في الخزنة!",
                                                "Bonus turn in store!"
                                            )
                                            else -> localize(appLang, "توزيع المنقلة", "Mancala sow")
                                        }
                                        onMoveCommit(res, note)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mancala_pit_$pitIdx")
                                )
                            }
                        }
                    }

                    // Right Own Store
                    StoreWell(
                        label = tr("أنت", "You"),
                        stones = board.pits[myStoreIdx],
                        isOwn = true,
                        modifier = Modifier.widthIn(min = 50.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreWell(
    label: String,
    stones: Int,
    isOwn: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isOwn) DamasceneEmerald.copy(alpha = 0.85f) else Color(0xFF5D4037),
        border = BorderStrokeCompat(width = 1.5.dp, color = if (isOwn) BrassGold else Color(0xFF8D6E63)),
        modifier = modifier.heightIn(min = 122.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFF8E1)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stones.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BrassGold
            )
        }
    }
}

@Composable
private fun PitWell(
    stones: Int,
    enabled: Boolean,
    isOwn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        enabled -> Color(0xFF286B4A)
        isOwn -> Color(0xFF4E342E)
        else -> Color(0xFF33211C)
    }
    Surface(
        shape = CircleShape,
        color = bg,
        border = BorderStrokeCompat(
            width = if (enabled) 2.dp else 1.dp,
            color = if (enabled) BrassGold else Color(0xFF795548)
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stones.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (stones > 0) Color(0xFFFFF8E1) else Color(0xFF9E8A7E)
            )
        }
    }
}

@Composable
fun Connect4InteractiveBoard(
    boardEncoded: String,
    canInteract: Boolean,
    onMoveCommit: (Connect4Board, String) -> Unit
) {
    val appLang = LocalAppLanguage.current
    val board = remember(boardEncoded) { Connect4Engine.deserialize(boardEncoded) }
    val validCols = remember(board) { Connect4Engine.validColumns(board).toSet() }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Column drop arrow strip + full-column click target
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF15384B))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (c in 0 until Connect4Engine.COLS) {
                        val colEnabled = canInteract && (c in validCols)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (colEnabled) Color.White.copy(alpha = 0.06f)
                                    else Color.Transparent
                                )
                                .clickable(enabled = colEnabled) {
                                    val res = Connect4Engine.dropDisc(board, c) ?: return@clickable
                                    val note = localize(
                                        appLang,
                                        "عمود ${c + 1}",
                                        "Column ${c + 1}"
                                    )
                                    onMoveCommit(res.nextBoard, note)
                                }
                                .padding(vertical = 4.dp)
                                .testTag("connect4_col_$c"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "${tr("إسقاط في العمود", "Drop in column")} ${c + 1}",
                                tint = if (colEnabled) BrassGold else Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.size(22.dp)
                            )
                            for (r in 0 until Connect4Engine.ROWS) {
                                val cell = board.rows[r][c]
                                val discColor = when (cell) {
                                    'w' -> BrassGold
                                    'b' -> Color(0xFFD94F4F)
                                    else -> Color(0xFF0C2230)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(discColor)
                                        .border(
                                            width = if (cell == '.') 1.dp else 1.5.dp,
                                            color = if (cell == '.') Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.65f),
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun BorderStrokeCompat(width: androidx.compose.ui.unit.Dp, color: Color) =
    androidx.compose.foundation.BorderStroke(width, color)
