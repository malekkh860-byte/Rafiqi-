package com.example

import com.example.games.ChessBoard
import com.example.games.ChessColor
import com.example.games.ChessCoord
import com.example.games.ChessEngine
import com.example.games.ChessOutcome
import com.example.games.Connect4Board
import com.example.games.Connect4Engine
import com.example.games.Connect4Outcome
import com.example.games.DamaBoard
import com.example.games.DamaColor
import com.example.games.DamaCoord
import com.example.games.DamaEngine
import com.example.games.DamaOutcome
import com.example.games.MancalaEngine
import com.example.games.MancalaOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamesEngineTest {

    @Test
    fun chess_initialOpeningAndFoolsMate_detectsBlackWin() {
        var board = ChessBoard.initial()
        assertEquals(ChessColor.WHITE, board.turn)

        val m1 = ChessEngine.makeMove(board, 6, 5, 5, 5)
        assertNotNull(m1)
        board = m1!!.first

        val m2 = ChessEngine.makeMove(board, 1, 4, 3, 4)
        assertNotNull(m2)
        board = m2!!.first

        val m3 = ChessEngine.makeMove(board, 6, 6, 4, 6)
        assertNotNull(m3)
        board = m3!!.first

        val m4 = ChessEngine.makeMove(board, 0, 3, 4, 7)
        assertNotNull(m4)
        board = m4!!.first

        assertTrue(ChessEngine.isKingInCheck(board, ChessColor.WHITE))
        assertEquals(ChessOutcome.BLACK_WINS, ChessEngine.evaluateOutcome(board))
        assertEquals(board.serialize(), ChessBoard.deserialize(board.serialize()).serialize())
    }

    @Test
    fun chess_whiteKnightOpening_andAiMoveSelection() {
        val board = ChessBoard.initial()
        val moves = ChessEngine.legalMovesFrom(board, 7, 1)
        assertEquals(setOf(ChessCoord(5, 0), ChessCoord(5, 2)), moves.toSet())

        val afterWhite = ChessEngine.makeMove(board, 6, 4, 4, 4)!!.first
        val aiMove = ChessEngine.chooseAiMove(afterWhite)
        assertNotNull(aiMove)
    }

    @Test
    fun dama_initialBoard_captureFlow_andAiStep() {
        val board = DamaBoard.initial()
        assertEquals(DamaColor.WHITE, board.turn)
        assertEquals(DamaOutcome.ONGOING, DamaEngine.evaluateOutcome(board))

        val targets = DamaEngine.legalTargetsFrom(board, 5, 0)
        assertTrue(DamaCoord(4, 1) in targets)

        val step = DamaEngine.applyStep(board, 5, 0, 4, 1)
        assertNotNull(step)
        assertEquals(DamaColor.BLACK, step!!.first.turn)
        assertEquals(step.first.serialize(), DamaBoard.deserialize(step.first.serialize()).serialize())

        val aiStep = DamaEngine.chooseAiStep(step.first)
        assertNotNull(aiStep)
    }

    @Test
    fun mancala_bonusTurn_serialization_andAiPit() {
        val initial = MancalaEngine.initialBoard()
        assertEquals('w', initial.activeSide)
        assertEquals(MancalaOutcome.ONGOING, MancalaEngine.evaluateOutcome(initial))

        // Pit 2 has 4 stones -> lands in P1_STORE (index 6) => bonus turn!
        val res = MancalaEngine.sowPit(initial, 2)
        assertNotNull(res)
        assertTrue(res!!.bonusTurn)
        assertEquals('w', res.nextBoard.activeSide)
        assertEquals(1, res.nextBoard.pits[MancalaEngine.P1_STORE])

        // Pit 0 leaves activeSide == 'b'
        val switchTurn = MancalaEngine.sowPit(initial, 0)!!
        assertFalse(switchTurn.bonusTurn)
        assertEquals('b', switchTurn.nextBoard.activeSide)
        assertNotNull(MancalaEngine.chooseAiPit(switchTurn.nextBoard))

        val raw = MancalaEngine.serialize(switchTurn.nextBoard)
        assertEquals(raw, MancalaEngine.serialize(MancalaEngine.deserialize(raw)))
    }

    @Test
    fun connect4_gravityDrop_horizontalWin_andAiBlock() {
        var board = Connect4Engine.initialBoard()
        for (col in 0..2) {
            board = Connect4Engine.dropDisc(board, col)!!.nextBoard // 'w'
            if (col < 2) {
                board = Connect4Engine.dropDisc(board, col)!!.nextBoard // 'b'
            }
        }
        // Now 'b' turn: 'w' threatens column 3 for immediate win -> AI ('b') should block col 3!
        assertEquals('b', board.activeSide)
        val aiBlockCol = Connect4Engine.chooseAiColumn(board)
        assertEquals(3, aiBlockCol)

        // Verify explicit 4-in-a-row win detection
        val winBoard = Connect4Board(
            rows = listOf(
                ".......",
                ".......",
                ".......",
                ".......",
                "bbb....",
                "wwww..."
            ),
            activeSide = 'b'
        )
        assertEquals(Connect4Outcome.WHITE_WINS, Connect4Engine.evaluateOutcome(winBoard))
        val encoded = Connect4Engine.serialize(winBoard)
        assertEquals(encoded, Connect4Engine.serialize(Connect4Engine.deserialize(encoded)))
    }
}
