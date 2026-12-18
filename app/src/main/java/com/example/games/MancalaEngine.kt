package com.example.games

/**
 * Syrian Mancala (المنقلة الشامية / Kalah-style 2x6 board with 2 stores).
 * Layout indices 0..13:
 * - P1 (White / Bottom, moves rightwards 0..5 -> store 6): pits 0..5, store = 6
 * - P2 (Black / Top, moves leftwards 7..12 -> store 13): pits 7..12, store = 13
 */
data class MancalaBoard(
    val pits: List<Int>,
    val activeSide: Char // 'w' (bottom P1) or 'b' (top P2)
)

data class MancalaMoveResult(
    val nextBoard: MancalaBoard,
    val bonusTurn: Boolean,
    val capturedCount: Int
)

enum class MancalaOutcome { ONGOING, WHITE_WINS, BLACK_WINS, DRAW }

object MancalaEngine {

    const val P1_STORE = 6
    const val P2_STORE = 13

    fun initialBoard(): MancalaBoard {
        // [4,4,4,4,4,4, 0, 4,4,4,4,4,4, 0]
        return MancalaBoard(
            pits = listOf(4, 4, 4, 4, 4, 4, 0, 4, 4, 4, 4, 4, 4, 0),
            activeSide = 'w'
        )
    }

    fun serialize(board: MancalaBoard): String {
        return "${board.pits.joinToString(",")}|${board.activeSide}"
    }

    fun deserialize(raw: String): MancalaBoard {
        if (raw.isBlank()) return initialBoard()
        val parts = raw.split("|")
        val nums = parts[0].split(",").mapNotNull { it.trim().toIntOrNull() }
        if (nums.size != 14) return initialBoard()
        val side = parts.getOrNull(1)?.firstOrNull() ?: 'w'
        return MancalaBoard(nums, if (side == 'b') 'b' else 'w')
    }

    fun isOwnPit(pitIndex: Int, side: Char): Boolean {
        return if (side == 'w') pitIndex in 0..5 else pitIndex in 7..12
    }

    fun validPits(board: MancalaBoard): List<Int> {
        val range = if (board.activeSide == 'w') 0..5 else 7..12
        return range.filter { board.pits[it] > 0 }
    }

    fun sowPit(board: MancalaBoard, pitIndex: Int): MancalaMoveResult? {
        if (!isOwnPit(pitIndex, board.activeSide)) return null
        val stones = board.pits.getOrNull(pitIndex) ?: return null
        if (stones <= 0) return null

        val next = board.pits.toMutableList()
        next[pitIndex] = 0

        val ownStore = if (board.activeSide == 'w') P1_STORE else P2_STORE
        val oppStore = if (board.activeSide == 'w') P2_STORE else P1_STORE

        var idx = pitIndex
        var remaining = stones
        while (remaining > 0) {
            idx = (idx + 1) % 14
            if (idx == oppStore) continue
            next[idx] += 1
            remaining -= 1
        }

        var captured = 0
        // Capture if last stone landed in an empty own pit and opposite pit has stones
        if (isOwnPit(idx, board.activeSide) && next[idx] == 1) {
            val oppositeIdx = 12 - idx
            if (next[oppositeIdx] > 0) {
                captured = next[oppositeIdx] + 1
                next[ownStore] += captured
                next[idx] = 0
                next[oppositeIdx] = 0
            }
        }

        // Check if either player's row is completely empty -> sweep remaining stones into opponent store
        val p1Empty = (0..5).all { next[it] == 0 }
        val p2Empty = (7..12).all { next[it] == 0 }
        if (p1Empty || p2Empty) {
            for (i in 0..5) {
                next[P1_STORE] += next[i]
                next[i] = 0
            }
            for (i in 7..12) {
                next[P2_STORE] += next[i]
                next[i] = 0
            }
            return MancalaMoveResult(
                nextBoard = MancalaBoard(next, if (board.activeSide == 'w') 'b' else 'w'),
                bonusTurn = false,
                capturedCount = captured
            )
        }

        val bonusTurn = (idx == ownStore)
        val nextSide = if (bonusTurn) board.activeSide else if (board.activeSide == 'w') 'b' else 'w'
        return MancalaMoveResult(
            nextBoard = MancalaBoard(next, nextSide),
            bonusTurn = bonusTurn,
            capturedCount = captured
        )
    }

    fun evaluateOutcome(board: MancalaBoard): MancalaOutcome {
        val p1SideEmpty = (0..5).all { board.pits[it] == 0 }
        val p2SideEmpty = (7..12).all { board.pits[it] == 0 }
        if (!p1SideEmpty && !p2SideEmpty) return MancalaOutcome.ONGOING

        val p1Total = board.pits[P1_STORE] + (0..5).sumOf { board.pits[it] }
        val p2Total = board.pits[P2_STORE] + (7..12).sumOf { board.pits[it] }
        return when {
            p1Total > p2Total -> MancalaOutcome.WHITE_WINS
            p2Total > p1Total -> MancalaOutcome.BLACK_WINS
            else -> MancalaOutcome.DRAW
        }
    }

    fun chooseAiPit(board: MancalaBoard): Int? {
        val options = validPits(board)
        if (options.isEmpty()) return null
        val aiSide = board.activeSide
        val storeIdx = if (aiSide == 'w') P1_STORE else P2_STORE

        var bestPit = options.first()
        var bestScore = Int.MIN_VALUE
        for (pit in options) {
            val res = sowPit(board, pit) ?: continue
            var score = res.nextBoard.pits[storeIdx] * 10
            if (res.bonusTurn) score += 18
            score += res.capturedCount * 12
            if (score > bestScore) {
                bestScore = score
                bestPit = pit
            }
        }
        return bestPit
    }
}
