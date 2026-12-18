package com.example.games

import kotlin.math.abs

enum class DamaColor { WHITE, BLACK }

enum class DamaOutcome { ONGOING, WHITE_WINS, BLACK_WINS }

data class DamaCoord(val row: Int, val col: Int)

data class DamaBoard(
    val grid: List<List<Char>>, // '.' empty, 'w'/'W' white(host), 'b'/'B' black(guest)
    val turn: DamaColor = DamaColor.WHITE
) {
    fun serialize(): String {
        val cells = (0..7).joinToString("") { r ->
            (0..7).joinToString("") { c -> grid[r][c].toString() }
        }
        val t = if (turn == DamaColor.WHITE) "w" else "b"
        return "$cells|$t"
    }

    companion object {
        fun initial(): DamaBoard {
            val grid = MutableList(8) { r ->
                MutableList(8) { c ->
                    val dark = (r + c) % 2 == 1
                    when {
                        dark && r <= 2 -> 'b'
                        dark && r >= 5 -> 'w'
                        else -> '.'
                    }
                }
            }
            return DamaBoard(grid = grid, turn = DamaColor.WHITE)
        }

        fun deserialize(encoded: String): DamaBoard {
            val parts = encoded.split("|")
            val flat = parts.getOrNull(0) ?: ""
            if (flat.length < 64) return initial()
            val grid = (0..7).map { r ->
                (0..7).map { c -> flat[r * 8 + c] }
            }
            val turn = if (parts.getOrNull(1) == "b") DamaColor.BLACK else DamaColor.WHITE
            return DamaBoard(grid = grid, turn = turn)
        }
    }
}

object DamaEngine {

    fun pieceColor(ch: Char): DamaColor? = when (ch) {
        'w', 'W' -> DamaColor.WHITE
        'b', 'B' -> DamaColor.BLACK
        else -> null
    }

    fun isKing(ch: Char): Boolean = ch == 'W' || ch == 'B'

    fun legalTargetsFrom(board: DamaBoard, row: Int, col: Int, forceJumpOnly: Boolean = false): List<DamaCoord> {
        val piece = board.grid[row][col]
        if (pieceColor(piece) != board.turn) return emptyList()

        val anyCaptureExists = hasAnyCapture(board, board.turn)
        val captures = captureTargetsFrom(board, row, col, piece)
        if (anyCaptureExists || forceJumpOnly) {
            return captures
        }
        return stepTargetsFrom(board, row, col, piece)
    }

    fun hasAnyCapture(board: DamaBoard, color: DamaColor): Boolean {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board.grid[r][c]
                if (pieceColor(p) == color && captureTargetsFrom(board, r, c, p).isNotEmpty()) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * Applies one step (simple move or capture jump).
     * Returns Triple(updatedBoardWithSameOrNextTurn, didCapture, canContinueMultiJump).
     */
    fun applyStep(
        board: DamaBoard,
        fromRow: Int,
        fromCol: Int,
        toRow: Int,
        toCol: Int,
        forceJumpOnly: Boolean = false
    ): Triple<DamaBoard, Boolean, Boolean>? {
        if (DamaCoord(toRow, toCol) !in legalTargetsFrom(board, fromRow, fromCol, forceJumpOnly)) {
            return null
        }
        val nextGrid = board.grid.map { it.toMutableList() }.toMutableList()
        val piece = nextGrid[fromRow][fromCol]
        nextGrid[fromRow][fromCol] = '.'

        val isCapture = abs(toRow - fromRow) == 2
        if (isCapture) {
            val midR = (fromRow + toRow) / 2
            val midC = (fromCol + toCol) / 2
            nextGrid[midR][midC] = '.'
        }

        val promoted = when {
            piece == 'w' && toRow == 0 -> 'W'
            piece == 'b' && toRow == 7 -> 'B'
            else -> piece
        }
        val justCrowned = promoted != piece
        nextGrid[toRow][toCol] = promoted

        val boardSameTurn = DamaBoard(grid = nextGrid, turn = board.turn)
        val canChainJump = isCapture && !justCrowned && captureTargetsFrom(boardSameTurn, toRow, toCol, promoted).isNotEmpty()

        val finalBoard = if (canChainJump) {
            boardSameTurn
        } else {
            boardSameTurn.copy(turn = if (board.turn == DamaColor.WHITE) DamaColor.BLACK else DamaColor.WHITE)
        }
        return Triple(finalBoard, isCapture, canChainJump)
    }

    fun endTurnAfterPartialJump(board: DamaBoard): DamaBoard {
        return board.copy(turn = if (board.turn == DamaColor.WHITE) DamaColor.BLACK else DamaColor.WHITE)
    }

    fun chooseAiStep(
        board: DamaBoard,
        forcedFrom: DamaCoord? = null
    ): Pair<DamaCoord, DamaCoord>? {
        val side = board.turn
        val candidates = mutableListOf<Triple<DamaCoord, DamaCoord, Int>>()
        val rows = if (forcedFrom != null) listOf(forcedFrom.row) else (0..7).toList()
        val cols = if (forcedFrom != null) listOf(forcedFrom.col) else (0..7).toList()
        for (r in rows) {
            for (c in cols) {
                val piece = board.grid[r][c]
                if (pieceColor(piece) != side) continue
                val targets = legalTargetsFrom(board, r, c, forceJumpOnly = forcedFrom != null)
                for (t in targets) {
                    val isCapture = abs(t.row - r) == 2
                    val crowns = (side == DamaColor.WHITE && t.row == 0) || (side == DamaColor.BLACK && t.row == 7)
                    var score = if (isCapture) 50 else 5
                    if (crowns) score += 25
                    if (t.col in 2..5) score += 3
                    candidates.add(Triple(DamaCoord(r, c), t, score))
                }
            }
        }
        val best = candidates.maxByOrNull { it.third } ?: return null
        return best.first to best.second
    }

    fun evaluateOutcome(board: DamaBoard): DamaOutcome {
        var whitePieces = 0
        var blackPieces = 0
        for (r in 0..7) {
            for (c in 0..7) {
                when (pieceColor(board.grid[r][c])) {
                    DamaColor.WHITE -> whitePieces++
                    DamaColor.BLACK -> blackPieces++
                    null -> Unit
                }
            }
        }
        if (whitePieces == 0) return DamaOutcome.BLACK_WINS
        if (blackPieces == 0) return DamaOutcome.WHITE_WINS

        var hasMove = false
        for (r in 0..7) {
            for (c in 0..7) {
                if (pieceColor(board.grid[r][c]) == board.turn && legalTargetsFrom(board, r, c).isNotEmpty()) {
                    hasMove = true
                    break
                }
            }
            if (hasMove) break
        }
        if (!hasMove) {
            return if (board.turn == DamaColor.WHITE) DamaOutcome.BLACK_WINS else DamaOutcome.WHITE_WINS
        }
        return DamaOutcome.ONGOING
    }

    private fun allowedRowDirs(piece: Char): List<Int> = when {
        isKing(piece) -> listOf(-1, 1)
        piece == 'w' -> listOf(-1)
        else -> listOf(1)
    }

    private fun stepTargetsFrom(board: DamaBoard, row: Int, col: Int, piece: Char): List<DamaCoord> {
        val list = mutableListOf<DamaCoord>()
        for (dr in allowedRowDirs(piece)) {
            for (dc in listOf(-1, 1)) {
                val nr = row + dr
                val nc = col + dc
                if (nr in 0..7 && nc in 0..7 && board.grid[nr][nc] == '.') {
                    list.add(DamaCoord(nr, nc))
                }
            }
        }
        return list
    }

    private fun captureTargetsFrom(board: DamaBoard, row: Int, col: Int, piece: Char): List<DamaCoord> {
        val myColor = pieceColor(piece) ?: return emptyList()
        val enemyColor = if (myColor == DamaColor.WHITE) DamaColor.BLACK else DamaColor.WHITE
        val list = mutableListOf<DamaCoord>()
        for (dr in allowedRowDirs(piece)) {
            for (dc in listOf(-1, 1)) {
                val midR = row + dr
                val midC = col + dc
                val landR = row + 2 * dr
                val landC = col + 2 * dc
                if (landR in 0..7 && landC in 0..7) {
                    val midPiece = board.grid[midR][midC]
                    if (pieceColor(midPiece) == enemyColor && board.grid[landR][landC] == '.') {
                        list.add(DamaCoord(landR, landC))
                    }
                }
            }
        }
        return list
    }
}
