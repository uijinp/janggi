package com.janggi.game.model

/**
 * 장기 게임 상태. immutable이 아닌 mutable 스냅샷.
 */
data class GameState(
    val board: Board,
    val currentTurn: Side,
    val history: List<Move>,
    val capturedByHan: List<Piece>,
    val capturedByCho: List<Piece>,
    val isCheck: Boolean,
    val isCheckmate: Boolean,
    val winner: Side?,
    /** 동형반복 검사용 - 각 수 직후의 (보드 해시, 다음 두는 쪽) 키 */
    val positionHistory: List<Long> = emptyList(),
    /** 무승부 여부 */
    val isDraw: Boolean = false,
    /** 무승부 사유 */
    val drawReason: DrawReason? = null
) {
    enum class DrawReason {
        REPETITION,
        STALEMATE
    }

    companion object {
        fun initial(): GameState {
            val board = Board.initialBoard()
            val initialKey = positionKey(board, Side.HAN)
            return GameState(
                board = board,
                currentTurn = Side.HAN,
                history = emptyList(),
                capturedByHan = emptyList(),
                capturedByCho = emptyList(),
                isCheck = false,
                isCheckmate = false,
                winner = null,
                positionHistory = listOf(initialKey),
                isDraw = false,
                drawReason = null
            )
        }

        /** 보드 + 다음 두는 쪽을 합쳐 하나의 키로 (동일 위치라도 차례가 다르면 다른 위치로 취급) */
        private fun positionKey(board: Board, turn: Side): Long {
            return board.positionHash() * 31 + turn.ordinal
        }
    }

    /** 한 수 두기. 합법성 검증은 호출자가 함. */
    fun apply(move: Move): GameState {
        val newBoard = board.copy()
        val captured = newBoard[move.to]
        newBoard[move.to] = move.movedPiece
        newBoard[move.from] = null

        val newHan = if (captured != null && move.movedPiece.side == Side.HAN)
            capturedByHan + captured else capturedByHan
        val newCho = if (captured != null && move.movedPiece.side == Side.CHO)
            capturedByCho + captured else capturedByCho

        val nextTurn = currentTurn.opposite()
        val check = MoveRules.isInCheck(newBoard, nextTurn)
        val mate = check && MoveRules.isCheckmate(newBoard, nextTurn)
        // 장이 잡혔는지(이론상 발생하지 않지만)도 승리 처리
        val opponentGeneralCaptured = captured?.type == PieceType.GENERAL

        // 동형반복 체크: 새 위치 키 추가
        val newKey = positionKey(newBoard, nextTurn)
        val newHistory = positionHistory + newKey
        val occurrences = newHistory.count { it == newKey }

        // 3회 동형반복 → 무승부
        // (한국 장기 정통 룰: 장군 부르며 동형반복은 부르는 쪽 패. 단순화하여 무승부 처리)
        val repetitionDraw = occurrences >= 3 && !mate && !opponentGeneralCaptured
        val stalemateDraw = !check && !mate && !opponentGeneralCaptured &&
            !MoveRules.hasAnyLegalMove(newBoard, nextTurn)
        val drawReason = when {
            repetitionDraw -> DrawReason.REPETITION
            stalemateDraw -> DrawReason.STALEMATE
            else -> null
        }

        val winSide = when {
            opponentGeneralCaptured -> move.movedPiece.side
            mate -> currentTurn
            else -> null
        }

        return copy(
            board = newBoard,
            currentTurn = nextTurn,
            history = history + move.copy(capturedPiece = captured),
            capturedByHan = newHan,
            capturedByCho = newCho,
            isCheck = check,
            isCheckmate = mate,
            winner = winSide,
            positionHistory = newHistory,
            isDraw = drawReason != null,
            drawReason = drawReason
        )
    }

    /** 게임이 끝났는지 (승부 또는 무승부) */
    val isOver: Boolean get() = winner != null || isDraw
}
