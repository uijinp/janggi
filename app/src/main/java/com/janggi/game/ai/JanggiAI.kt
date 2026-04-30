package com.janggi.game.ai

import com.janggi.game.model.Board
import com.janggi.game.model.Move
import com.janggi.game.model.MoveRules
import com.janggi.game.model.Piece
import com.janggi.game.model.PieceType
import com.janggi.game.model.Position
import com.janggi.game.model.Side

/**
 * 미니맥스 + 알파베타 프루닝 기반 장기 AI
 */
class JanggiAI(var depth: Int = 2) {

    enum class Difficulty(val depth: Int, val label: String) {
        EASY(1, "초급"),
        MEDIUM(2, "중급"),
        HARD(3, "고급"),
        EXPERT(4, "최고")
    }

    fun setDifficulty(d: Difficulty) {
        depth = d.depth
    }

    /**
     * 가장 좋은 수 선택.
     * @param recentPositions 최근 동형반복 검사용 - (보드 해시 → 등장 횟수) 맵.
     *                        AI가 이미 등장한 위치로 가는 수를 회피함.
     */
    fun findBestMove(
        board: Board,
        side: Side,
        recentPositions: Map<Long, Int> = emptyMap()
    ): Move? {
        val moves = generateAllMoves(board, side)
        if (moves.isEmpty()) return null

        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Move>()

        for (move in moves) {
            val newBoard = applyMove(board, move)
            var score = -negamax(newBoard, depth - 1, Int.MIN_VALUE / 2, Int.MAX_VALUE / 2, side.opposite())

            // 동형반복 패널티: 이미 등장한 위치로 가면 점수 깎음
            // 2회째 → -800 (강한 회피)
            // 3회째(무승부 직전) → -50000 (거의 절대 회피, 단 외통 막을 길이 없을 때만)
            val newKey = newBoard.positionHash() * 31 + side.opposite().ordinal
            val occurredCount = recentPositions[newKey] ?: 0
            when {
                occurredCount >= 2 -> score -= 50000  // 3회째가 됨 → 무승부
                occurredCount == 1 -> score -= 800    // 2회째
            }

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves += move
            } else if (score == bestScore) {
                bestMoves += move
            }
        }
        return bestMoves.random()
    }

    private fun negamax(board: Board, depth: Int, alphaIn: Int, beta: Int, side: Side): Int {
        var alpha = alphaIn
        if (depth == 0) {
            return evaluate(board, side)
        }
        val moves = generateAllMoves(board, side)
        if (moves.isEmpty()) {
            // 움직일 수 없음 → 외통 또는 스테일메이트
            return if (MoveRules.isInCheck(board, side)) -100000 + (5 - depth) else 0
        }
        var maxScore = Int.MIN_VALUE
        for (move in moves) {
            val newBoard = applyMove(board, move)
            val score = -negamax(newBoard, depth - 1, -beta, -alpha, side.opposite())
            if (score > maxScore) maxScore = score
            if (maxScore > alpha) alpha = maxScore
            if (alpha >= beta) break
        }
        return maxScore
    }

    /** 모든 합법 수 생성 */
    private fun generateAllMoves(board: Board, side: Side): List<Move> {
        val result = mutableListOf<Move>()
        for ((pos, piece) in board.piecesOf(side)) {
            for (to in MoveRules.getLegalMoves(board, pos)) {
                result += Move(from = pos, to = to, movedPiece = piece, capturedPiece = board[to])
            }
        }
        // 캡처 우선 정렬 (alpha-beta 효율 향상)
        return result.sortedByDescending { it.capturedPiece?.type?.value ?: 0 }
    }

    private fun applyMove(board: Board, move: Move): Board {
        val newBoard = board.copy()
        newBoard[move.to] = move.movedPiece
        newBoard[move.from] = null
        return newBoard
    }

    /**
     * 평가함수: 양 진영 기물 가치 차이 + 약간의 위치 보너스
     */
    private fun evaluate(board: Board, side: Side): Int {
        var score = 0
        for ((pos, piece) in board.allPieces()) {
            val materialValue = when (piece.type) {
                PieceType.GENERAL  -> 10000
                PieceType.CHARIOT  -> 130
                PieceType.CANNON   -> 70
                PieceType.HORSE    -> 50
                PieceType.ELEPHANT -> 30
                PieceType.GUARD    -> 30
                PieceType.SOLDIER  -> 20
            }
            // 위치 보너스: 졸/병이 전진할수록 가치 상승
            val positional = when (piece.type) {
                PieceType.SOLDIER -> {
                    if (piece.side == Side.HAN) (9 - pos.row) else pos.row
                }
                PieceType.CHARIOT, PieceType.CANNON, PieceType.HORSE -> {
                    // 중앙에 가까울수록 약간 가산
                    val centerDist = kotlin.math.abs(pos.col - 4)
                    4 - centerDist
                }
                else -> 0
            }
            val total = materialValue + positional
            score += if (piece.side == side) total else -total
        }
        return score
    }
}
