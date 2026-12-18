package com.example.games

/**
 * Connect Four (أربعة على التوالي) 6 rows x 7 columns gravity board.
 * Stored as 42 cells row-major (row 0 = top .. row 5 = bottom): '.' empty, 'w' Player 1, 'b' Player 2.
 */
data class Connect4Board(
    val rows: List<String>,
    val activeSide: Char // 'w' or 'b'
)

data class Connect4MoveResult(
    val nextBoard: Connect4Board,
    val row: Int,
    val col: Int
)

enum class Connect4Outcome { ONGOING, WHITE_WINS, BLACK_WINS, DRAW }

object Connect4Engine {

    const val ROWS = 6
    const val COLS = 7

    fun initialBoard(): Connect4Board {
        return Connect4Board(
            rows = List(ROWS) { ".".repeat(COLS) },
            activeSide = 'w'
        )
    }

    fun serialize(board: Connect4Board): String =
        "${board.rows.joinToString("/")}|${board.activeSide}"

    fun deserialize(raw: String): Connect4Board {
        if (raw.isBlank()) return initialBoard()
        val parts = raw.split("|")
        val rowList = parts[0].split("/")
        if (rowList.size != ROWS || rowList.any { it.length != COLS }) return initialBoard()
        val side = parts.getOrNull(1)?.firstOrNull() ?: 'w'
        return Connect4Board(rowList, if (side == 'b') 'b' else 'w')
    }

    fun validColumns(board: Connect4Board): List<Int> {
        return (0 until COLS).filter { col -> board.rows[0][col] == '.' }
    }

    fun dropDisc(board: Connect4Board, col: Int): Connect4MoveResult? {
        if (col !in 0 until COLS) return null
        val targetRow = (ROWS - 1 downTo 0).firstOrNull { r -> board.rows[r][col] == '.' } ?: return null
        val updatedRows = board.rows.mapIndexed { rIdx, line ->
            if (rIdx != targetRow) line
            else line.substring(0, col) + board.activeSide + line.substring(col + 1)
        }
        val nextSide = if (board.activeSide == 'w') 'b' else 'w'
        return Connect4MoveResult(
            nextBoard = Connect4Board(updatedRows, nextSide),
            row = targetRow,
            col = col
        )
    }

    fun evaluateOutcome(board: Connect4Board): Connect4Outcome {
        val dirs = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                val cell = board.rows[r][c]
                if (cell != 'w' && cell != 'b') continue
                for ((dr, dc) in dirs) {
                    var ok = true
                    for (step in 1..3) {
                        val nr = r + dr * step
                        val nc = c + dc * step
                        if (nr !in 0 until ROWS || nc !in 0 until COLS || board.rows[nr][nc] != cell) {
                            ok = false
                            break
                        }
                    }
                    if (ok) {
                        return if (cell == 'w') Connect4Outcome.WHITE_WINS else Connect4Outcome.BLACK_WINS
                    }
                }
            }
        }
        val boardFull = validColumns(board).isEmpty()
        return if (boardFull) Connect4Outcome.DRAW else Connect4Outcome.ONGOING
    }

    fun chooseAiColumn(board: Connect4Board): Int? {
        val cols = validColumns(board)
        if (cols.isEmpty()) return null
        val aiSide = board.activeSide
        val humanSide = if (aiSide == 'w') 'b' else 'w'

        // 1. Immediate AI win
        for (col in cols) {
            val res = dropDisc(board, col) ?: continue
            val outcome = evaluateOutcome(res.nextBoard)
            if ((aiSide == 'w' && outcome == Connect4Outcome.WHITE_WINS) ||
                (aiSide == 'b' && outcome == Connect4Outcome.BLACK_WINS)
            ) {
                return col
            }
        }

        // 2. Block immediate human win
        val humanTurnBoard = board.copy(activeSide = humanSide)
        for (col in cols) {
            val res = dropDisc(humanTurnBoard, col) ?: continue
            val outcome = evaluateOutcome(res.nextBoard)
            if ((humanSide == 'w' && outcome == Connect4Outcome.WHITE_WINS) ||
                (humanSide == 'b' && outcome == Connect4Outcome.BLACK_WINS)
            ) {
                return col
            }
        }

        // 3. Prefer center columns
        val preferenceOrder = listOf(3, 2, 4, 1, 5, 0, 6)
        return preferenceOrder.firstOrNull { it in cols } ?: cols.first()
    }
}
