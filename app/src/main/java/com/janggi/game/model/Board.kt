package com.janggi.game.model

/**
 * 장기판. 9 columns x 10 rows
 */
class Board {
    // [row][col]
    private val cells: Array<Array<Piece?>> = Array(10) { arrayOfNulls(9) }

    operator fun get(pos: Position): Piece? =
        if (pos.isValid()) cells[pos.row][pos.col] else null

    operator fun set(pos: Position, piece: Piece?) {
        if (pos.isValid()) cells[pos.row][pos.col] = piece
    }

    fun copy(): Board {
        val b = Board()
        for (r in 0..9) for (c in 0..8) b.cells[r][c] = cells[r][c]
        return b
    }

    /** 모든 (위치, 기물) 쌍 */
    fun allPieces(): List<Pair<Position, Piece>> {
        val list = mutableListOf<Pair<Position, Piece>>()
        for (r in 0..9) for (c in 0..8) {
            cells[r][c]?.let { list += Position(c, r) to it }
        }
        return list
    }

    /** 특정 진영의 기물 위치 */
    fun piecesOf(side: Side): List<Pair<Position, Piece>> =
        allPieces().filter { it.second.side == side }

    /** 장(將/帥)의 위치 */
    fun findGeneral(side: Side): Position? =
        allPieces().firstOrNull { it.second.type == PieceType.GENERAL && it.second.side == side }?.first

    /**
     * 현재 보드 상태의 해시값. 동형반복(同形反復) 검사용.
     * 두 보드가 정확히 같은 기물 배치면 같은 해시값을 가짐.
     */
    fun positionHash(): Long {
        var h = 1469598103934665603L  // FNV offset basis
        for (r in 0..9) for (c in 0..8) {
            val p = cells[r][c]
            val v = if (p == null) 0L
            else (p.type.ordinal.toLong() * 2 + p.side.ordinal + 1)
            h = (h xor v) * 1099511628211L  // FNV prime
        }
        return h
    }

    companion object {
        /** 표준 마상마상 초기 배치 */
        fun initialBoard(): Board {
            val b = Board()
            // CHO (위쪽, row 0~)
            b[Position(0, 0)] = Piece(PieceType.CHARIOT, Side.CHO)
            b[Position(1, 0)] = Piece(PieceType.HORSE, Side.CHO)
            b[Position(2, 0)] = Piece(PieceType.ELEPHANT, Side.CHO)
            b[Position(3, 0)] = Piece(PieceType.GUARD, Side.CHO)
            b[Position(5, 0)] = Piece(PieceType.GUARD, Side.CHO)
            b[Position(6, 0)] = Piece(PieceType.ELEPHANT, Side.CHO)
            b[Position(7, 0)] = Piece(PieceType.HORSE, Side.CHO)
            b[Position(8, 0)] = Piece(PieceType.CHARIOT, Side.CHO)
            b[Position(4, 1)] = Piece(PieceType.GENERAL, Side.CHO)
            b[Position(1, 2)] = Piece(PieceType.CANNON, Side.CHO)
            b[Position(7, 2)] = Piece(PieceType.CANNON, Side.CHO)
            for (c in 0..8 step 2) b[Position(c, 3)] = Piece(PieceType.SOLDIER, Side.CHO)

            // HAN (아래쪽, row 9~)
            b[Position(0, 9)] = Piece(PieceType.CHARIOT, Side.HAN)
            b[Position(1, 9)] = Piece(PieceType.HORSE, Side.HAN)
            b[Position(2, 9)] = Piece(PieceType.ELEPHANT, Side.HAN)
            b[Position(3, 9)] = Piece(PieceType.GUARD, Side.HAN)
            b[Position(5, 9)] = Piece(PieceType.GUARD, Side.HAN)
            b[Position(6, 9)] = Piece(PieceType.ELEPHANT, Side.HAN)
            b[Position(7, 9)] = Piece(PieceType.HORSE, Side.HAN)
            b[Position(8, 9)] = Piece(PieceType.CHARIOT, Side.HAN)
            b[Position(4, 8)] = Piece(PieceType.GENERAL, Side.HAN)
            b[Position(1, 7)] = Piece(PieceType.CANNON, Side.HAN)
            b[Position(7, 7)] = Piece(PieceType.CANNON, Side.HAN)
            for (c in 0..8 step 2) b[Position(c, 6)] = Piece(PieceType.SOLDIER, Side.HAN)

            return b
        }
    }
}
