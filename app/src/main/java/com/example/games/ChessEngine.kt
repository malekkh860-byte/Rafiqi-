package com.example.games

import kotlin.math.abs

enum class ChessColor { WHITE, BLACK }

enum class ChessOutcome { ONGOING, WHITE_WINS, BLACK_WINS, DRAW }

data class ChessCoord(val row: Int, val col: Int)

data class ChessBoard(
    val grid: List<List<Char?>>, // 8x8: Uppercase = White, Lowercase = Black
    val turn: ChessColor = ChessColor.WHITE,
    val castlingRights: String = "KQkq"
) {
    fun serialize(): String {
        val ranks = (0..7).joinToString("/") { r ->
            val sb = StringBuilder()
            var empty = 0
            for (c in 0..7) {
                val p = grid[r][c]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p)
                }
            }
            if (empty > 0) sb.append(empty)
            sb.toString()
        }
        val t = if (turn == ChessColor.WHITE) "w" else "b"
        val rights = castlingRights.ifBlank { "-" }
        return "$ranks|$t|$rights"
    }

    companion object {
        fun initial(): ChessBoard = deserialize("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR|w|KQkq")

        fun deserialize(encoded: String): ChessBoard {
            val parts = encoded.split("|")
            val ranks = parts.getOrNull(0)?.split("/") ?: emptyList()
            val grid = MutableList(8) { MutableList<Char?>(8) { null } }
            for (r in 0..7) {
                val rankStr = ranks.getOrNull(r) ?: "8"
                var c = 0
                for (ch in rankStr) {
                    if (c >= 8) break
                    if (ch.isDigit()) {
                        c += ch.digitToInt()
                    } else {
                        grid[r][c] = ch
                        c++
                    }
                }
            }
            val turn = if (parts.getOrNull(1) == "b") ChessColor.BLACK else ChessColor.WHITE
            val rights = parts.getOrNull(2)?.takeIf { it != "-" } ?: ""
            return ChessBoard(grid = grid, turn = turn, castlingRights = rights)
        }
    }
}

object ChessEngine {

    fun pieceColor(piece: Char?): ChessColor? = when {
        piece == null -> null
        piece.isUpperCase() -> ChessColor.WHITE
        else -> ChessColor.BLACK
    }

    fun pieceSymbol(piece: Char): String = when (piece) {
        'K' -> "♔"
        'Q' -> "♕"
        'R' -> "♖"
        'B' -> "♗"
        'N' -> "♘"
        'P' -> "♙"
        'k' -> "♚"
        'q' -> "♛"
        'r' -> "♜"
        'b' -> "♝"
        'n' -> "♞"
        'p' -> "♟"
        else -> ""
    }

    fun algebraicName(row: Int, col: Int): String {
        val file = ('a' + col)
        val rank = 8 - row
        return "$file$rank"
    }

    fun legalMovesFrom(board: ChessBoard, row: Int, col: Int): List<ChessCoord> {
        val piece = board.grid[row][col] ?: return emptyList()
        val color = pieceColor(piece) ?: return emptyList()
        if (color != board.turn) return emptyList()

        val pseudo = pseudoMoves(board, row, col, piece, includeCastling = true)
        return pseudo.filter { target ->
            val next = applyRawMove(board, row, col, target.row, target.col)
            !isKingInCheck(next, color)
        }
    }

    fun makeMove(
        board: ChessBoard,
        fromRow: Int,
        fromCol: Int,
        toRow: Int,
        toCol: Int
    ): Pair<ChessBoard, String>? {
        val legal = legalMovesFrom(board, fromRow, fromCol)
        if (ChessCoord(toRow, toCol) !in legal) return null
        val piece = board.grid[fromRow][fromCol] ?: return null
        val captured = board.grid[toRow][toCol]
        val next = applyRawMove(board, fromRow, fromCol, toRow, toCol)
        val note = "${pieceSymbol(piece)} ${algebraicName(fromRow, fromCol)} → ${algebraicName(toRow, toCol)}" +
            if (captured != null) " ×${pieceSymbol(captured)}" else ""
        return next to note
    }

    fun chooseAiMove(board: ChessBoard): Pair<ChessCoord, ChessCoord>? {
        val side = board.turn
        val candidates = mutableListOf<Triple<ChessCoord, ChessCoord, Int>>()
        fun pieceValue(ch: Char?): Int = when (ch?.lowercaseChar()) {
            'q' -> 90
            'r' -> 50
            'b', 'n' -> 30
            'p' -> 10
            'k' -> 500
            else -> 0
        }
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board.grid[r][c] ?: continue
                if (pieceColor(p) != side) continue
                for (target in legalMovesFrom(board, r, c)) {
                    val captured = board.grid[target.row][target.col]
                    var score = pieceValue(captured) * 10
                    val next = applyRawMove(board, r, c, target.row, target.col)
                    val enemy = if (side == ChessColor.WHITE) ChessColor.BLACK else ChessColor.WHITE
                    if (isKingInCheck(next, enemy)) score += 35
                    if (target.row in 3..4 && target.col in 3..4) score += 6
                    candidates.add(Triple(ChessCoord(r, c), target, score))
                }
            }
        }
        val best = candidates.maxByOrNull { it.third } ?: return null
        return best.first to best.second
    }

    fun evaluateOutcome(board: ChessBoard): ChessOutcome {
        val side = board.turn
        val anyLegal = hasAnyLegalMove(board, side)
        if (anyLegal) return ChessOutcome.ONGOING
        return if (isKingInCheck(board, side)) {
            if (side == ChessColor.WHITE) ChessOutcome.BLACK_WINS else ChessOutcome.WHITE_WINS
        } else {
            ChessOutcome.DRAW
        }
    }

    fun isKingInCheck(board: ChessBoard, color: ChessColor): Boolean {
        val kingChar = if (color == ChessColor.WHITE) 'K' else 'k'
        var kr = -1
        var kc = -1
        for (r in 0..7) {
            for (c in 0..7) {
                if (board.grid[r][c] == kingChar) {
                    kr = r
                    kc = c
                    break
                }
            }
            if (kr != -1) break
        }
        if (kr == -1) return true
        val attacker = if (color == ChessColor.WHITE) ChessColor.BLACK else ChessColor.WHITE
        return isSquareAttacked(board, kr, kc, attacker)
    }

    private fun hasAnyLegalMove(board: ChessBoard, color: ChessColor): Boolean {
        if (board.turn != color) return true
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board.grid[r][c] ?: continue
                if (pieceColor(p) == color && legalMovesFrom(board, r, c).isNotEmpty()) {
                    return true
                }
            }
        }
        return false
    }

    private fun isSquareAttacked(board: ChessBoard, targetRow: Int, targetCol: Int, byColor: ChessColor): Boolean {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board.grid[r][c] ?: continue
                if (pieceColor(p) != byColor) continue
                val attacks = if (p.lowercaseChar() == 'p') {
                    val dir = if (byColor == ChessColor.WHITE) -1 else 1
                    listOf(ChessCoord(r + dir, c - 1), ChessCoord(r + dir, c + 1))
                } else {
                    pseudoMoves(board, r, c, p, includeCastling = false)
                }
                if (attacks.any { it.row == targetRow && it.col == targetCol }) {
                    return true
                }
            }
        }
        return false
    }

    private fun pseudoMoves(
        board: ChessBoard,
        row: Int,
        col: Int,
        piece: Char,
        includeCastling: Boolean
    ): List<ChessCoord> {
        val color = pieceColor(piece) ?: return emptyList()
        val enemy = if (color == ChessColor.WHITE) ChessColor.BLACK else ChessColor.WHITE
        val moves = mutableListOf<ChessCoord>()

        fun inBounds(r: Int, c: Int) = r in 0..7 && c in 0..7

        fun addRay(dr: Int, dc: Int) {
            var r = row + dr
            var c = col + dc
            while (inBounds(r, c)) {
                val target = board.grid[r][c]
                if (target == null) {
                    moves.add(ChessCoord(r, c))
                } else {
                    if (pieceColor(target) == enemy) moves.add(ChessCoord(r, c))
                    break
                }
                r += dr
                c += dc
            }
        }

        when (piece.lowercaseChar()) {
            'p' -> {
                val dir = if (color == ChessColor.WHITE) -1 else 1
                val startRow = if (color == ChessColor.WHITE) 6 else 1
                if (inBounds(row + dir, col) && board.grid[row + dir][col] == null) {
                    moves.add(ChessCoord(row + dir, col))
                    if (row == startRow && board.grid[row + 2 * dir][col] == null) {
                        moves.add(ChessCoord(row + 2 * dir, col))
                    }
                }
                for (dc in listOf(-1, 1)) {
                    val nr = row + dir
                    val nc = col + dc
                    if (inBounds(nr, nc) && pieceColor(board.grid[nr][nc]) == enemy) {
                        moves.add(ChessCoord(nr, nc))
                    }
                }
            }
            'n' -> {
                val offsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
                for ((dr, dc) in offsets) {
                    val nr = row + dr
                    val nc = col + dc
                    if (inBounds(nr, nc) && pieceColor(board.grid[nr][nc]) != color) {
                        moves.add(ChessCoord(nr, nc))
                    }
                }
            }
            'b' -> {
                addRay(-1, -1); addRay(-1, 1); addRay(1, -1); addRay(1, 1)
            }
            'r' -> {
                addRay(-1, 0); addRay(1, 0); addRay(0, -1); addRay(0, 1)
            }
            'q' -> {
                addRay(-1, -1); addRay(-1, 1); addRay(1, -1); addRay(1, 1)
                addRay(-1, 0); addRay(1, 0); addRay(0, -1); addRay(0, 1)
            }
            'k' -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nr = row + dr
                        val nc = col + dc
                        if (inBounds(nr, nc) && pieceColor(board.grid[nr][nc]) != color) {
                            moves.add(ChessCoord(nr, nc))
                        }
                    }
                }
                if (includeCastling && !isSquareAttacked(board, row, col, enemy)) {
                    val backRank = if (color == ChessColor.WHITE) 7 else 0
                    if (row == backRank && col == 4) {
                        val kingSideRight = if (color == ChessColor.WHITE) 'K' else 'k'
                        val queenSideRight = if (color == ChessColor.WHITE) 'Q' else 'q'
                        if (kingSideRight in board.castlingRights &&
                            board.grid[backRank][5] == null &&
                            board.grid[backRank][6] == null &&
                            !isSquareAttacked(board, backRank, 5, enemy) &&
                            !isSquareAttacked(board, backRank, 6, enemy)
                        ) {
                            moves.add(ChessCoord(backRank, 6))
                        }
                        if (queenSideRight in board.castlingRights &&
                            board.grid[backRank][1] == null &&
                            board.grid[backRank][2] == null &&
                            board.grid[backRank][3] == null &&
                            !isSquareAttacked(board, backRank, 3, enemy) &&
                            !isSquareAttacked(board, backRank, 2, enemy)
                        ) {
                            moves.add(ChessCoord(backRank, 2))
                        }
                    }
                }
            }
        }
        return moves
    }

    private fun applyRawMove(board: ChessBoard, fromR: Int, fromC: Int, toR: Int, toC: Int): ChessBoard {
        val nextGrid = board.grid.map { it.toMutableList() }.toMutableList()
        val piece = nextGrid[fromR][fromC]!!
        nextGrid[fromR][fromC] = null

        // Pawn promotion to Queen
        val placedPiece = when {
            piece == 'P' && toR == 0 -> 'Q'
            piece == 'p' && toR == 7 -> 'q'
            else -> piece
        }
        nextGrid[toR][toC] = placedPiece

        // Handle Castling Rook move
        if (piece.lowercaseChar() == 'k' && abs(toC - fromC) == 2) {
            if (toC == 6) {
                nextGrid[fromR][5] = nextGrid[fromR][7]
                nextGrid[fromR][7] = null
            } else if (toC == 2) {
                nextGrid[fromR][3] = nextGrid[fromR][0]
                nextGrid[fromR][0] = null
            }
        }

        // Update castling rights
        var rights = board.castlingRights
        if (piece == 'K') rights = rights.replace("K", "").replace("Q", "")
        if (piece == 'k') rights = rights.replace("k", "").replace("q", "")
        if ((fromR == 7 && fromC == 7) || (toR == 7 && toC == 7)) rights = rights.replace("K", "")
        if ((fromR == 7 && fromC == 0) || (toR == 7 && toC == 0)) rights = rights.replace("Q", "")
        if ((fromR == 0 && fromC == 7) || (toR == 0 && toC == 7)) rights = rights.replace("k", "")
        if ((fromR == 0 && fromC == 0) || (toR == 0 && toC == 0)) rights = rights.replace("q", "")

        return ChessBoard(
            grid = nextGrid,
            turn = if (board.turn == ChessColor.WHITE) ChessColor.BLACK else ChessColor.WHITE,
            castlingRights = rights
        )
    }
}
