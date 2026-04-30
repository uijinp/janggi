package com.janggi.game.model

/**
 * 장기 기물 이동 규칙
 */
object MoveRules {

    // ── 궁성 정의 ──
    private val choPalace = (0..2).flatMap { r -> (3..5).map { c -> Position(c, r) } }.toSet()
    private val hanPalace = (7..9).flatMap { r -> (3..5).map { c -> Position(c, r) } }.toSet()

    /** 궁성 대각선 점들 (중앙 + 네 모서리) */
    private val choDiagPoints = setOf(
        Position(3, 0), Position(5, 0),
        Position(4, 1),
        Position(3, 2), Position(5, 2)
    )
    private val hanDiagPoints = setOf(
        Position(3, 7), Position(5, 7),
        Position(4, 8),
        Position(3, 9), Position(5, 9)
    )

    fun isInPalace(pos: Position, side: Side): Boolean {
        return if (side == Side.HAN) pos in hanPalace else pos in choPalace
    }

    private fun isInOwnPalace(pos: Position, side: Side) = isInPalace(pos, side)

    /** 궁성 대각선으로 연결된 두 점인지 (어느 진영의 궁성인지 자동 판단) */
    private fun isPalaceDiagonalEdge(from: Position, to: Position): Boolean {
        // 한 궁성
        if (from in hanDiagPoints && to in hanDiagPoints) {
            return isPalaceDiagonal(from, to, Position(4, 8))
        }
        // 초 궁성
        if (from in choDiagPoints && to in choDiagPoints) {
            return isPalaceDiagonal(from, to, Position(4, 1))
        }
        return false
    }

    private fun isPalaceDiagonal(from: Position, to: Position, center: Position): Boolean {
        // 중앙 ↔ 모서리 (한 칸)
        val dCol = to.col - from.col
        val dRow = to.row - from.row
        if (kotlin.math.abs(dCol) != 1 || kotlin.math.abs(dRow) != 1) return false
        // 모서리 - 중앙 - 모서리 라인 위에 있어야 함
        return (from == center) || (to == center)
    }

    /**
     * 주어진 위치의 기물이 이동 가능한 모든 위치 반환 (장군 체크 X)
     */
    fun getRawMoves(board: Board, from: Position): List<Position> {
        val piece = board[from] ?: return emptyList()
        return when (piece.type) {
            PieceType.GENERAL  -> generalMoves(board, from, piece.side)
            PieceType.GUARD    -> guardMoves(board, from, piece.side)
            PieceType.CHARIOT  -> chariotMoves(board, from, piece.side)
            PieceType.CANNON   -> cannonMoves(board, from, piece.side)
            PieceType.HORSE    -> horseMoves(board, from, piece.side)
            PieceType.ELEPHANT -> elephantMoves(board, from, piece.side)
            PieceType.SOLDIER  -> soldierMoves(board, from, piece.side)
        }
    }

    /**
     * 장군 체크 후의 합법적 이동 (자기 장이 잡히는 수 제외)
     */
    fun getLegalMoves(board: Board, from: Position): List<Position> {
        val piece = board[from] ?: return emptyList()
        return getRawMoves(board, from).filter { to ->
            val newBoard = board.copy()
            newBoard[to] = piece
            newBoard[from] = null
            !isInCheck(newBoard, piece.side)
        }
    }

    /** 해당 진영의 장이 장군당하는지 */
    fun isInCheck(board: Board, side: Side): Boolean {
        val generalPos = board.findGeneral(side) ?: return false
        // 빅장(將將 마주봄) 체크
        val opponentGeneralPos = board.findGeneral(side.opposite())
        if (opponentGeneralPos != null && generalPos.col == opponentGeneralPos.col) {
            val minR = minOf(generalPos.row, opponentGeneralPos.row)
            val maxR = maxOf(generalPos.row, opponentGeneralPos.row)
            var blocked = false
            for (r in (minR + 1) until maxR) {
                if (board[Position(generalPos.col, r)] != null) { blocked = true; break }
            }
            if (!blocked) return true  // 빅장 = 장군 상태로 처리
        }

        // 상대편 모든 기물의 raw move가 장 위치를 공격하는지
        for ((pos, p) in board.piecesOf(side.opposite())) {
            if (generalPos in getRawMoves(board, pos)) return true
        }
        return false
    }

    /** 외통 체크 */
    fun isCheckmate(board: Board, side: Side): Boolean {
        if (!isInCheck(board, side)) return false
        for ((pos, _) in board.piecesOf(side)) {
            if (getLegalMoves(board, pos).isNotEmpty()) return false
        }
        return true
    }

    /** 스테일메이트(움직일 수 없음) */
    fun hasAnyLegalMove(board: Board, side: Side): Boolean {
        for ((pos, _) in board.piecesOf(side)) {
            if (getLegalMoves(board, pos).isNotEmpty()) return true
        }
        return false
    }

    // ── 장(將/帥) ──
    private fun generalMoves(board: Board, from: Position, side: Side): List<Position> {
        val moves = mutableListOf<Position>()
        // 직선 한 칸
        val orthDirs = listOf(Pair(0, 1), Pair(0, -1), Pair(1, 0), Pair(-1, 0))
        for ((dc, dr) in orthDirs) {
            val to = Position(from.col + dc, from.row + dr)
            if (!to.isValid()) continue
            if (!isInOwnPalace(to, side)) continue
            val occupant = board[to]
            if (occupant == null || occupant.side != side) moves += to
        }
        // 궁성 대각선 한 칸
        val diagDirs = listOf(Pair(1, 1), Pair(1, -1), Pair(-1, 1), Pair(-1, -1))
        for ((dc, dr) in diagDirs) {
            val to = Position(from.col + dc, from.row + dr)
            if (!to.isValid()) continue
            if (!isInOwnPalace(to, side)) continue
            if (!isPalaceDiagonalEdge(from, to)) continue
            val occupant = board[to]
            if (occupant == null || occupant.side != side) moves += to
        }
        return moves
    }

    // ── 사(士) ──
    private fun guardMoves(board: Board, from: Position, side: Side): List<Position> {
        // 장과 동일 (궁성 안 한 칸 + 궁성 대각선)
        return generalMoves(board, from, side)
    }

    // ── 차(車) ──
    private fun chariotMoves(board: Board, from: Position, side: Side): List<Position> {
        val moves = mutableListOf<Position>()
        val dirs = listOf(Pair(0, 1), Pair(0, -1), Pair(1, 0), Pair(-1, 0))
        for ((dc, dr) in dirs) {
            var c = from.col + dc
            var r = from.row + dr
            while (Position(c, r).isValid()) {
                val target = Position(c, r)
                val occupant = board[target]
                if (occupant == null) {
                    moves += target
                } else {
                    if (occupant.side != side) moves += target
                    break
                }
                c += dc; r += dr
            }
        }
        // 궁성 대각선 슬라이딩
        if (from in choDiagPoints || from in hanDiagPoints) {
            val palaceDiagPoints = if (from in choDiagPoints) choDiagPoints else hanDiagPoints
            val palaceCenter = if (from in choDiagPoints) Position(4, 1) else Position(4, 8)
            // 모서리 → 중앙 → 반대 모서리
            if (from != palaceCenter) {
                // 모서리에서 중앙으로
                val centerOcc = board[palaceCenter]
                if (centerOcc == null) {
                    moves += palaceCenter
                    // 중앙을 거쳐 반대편 모서리까지
                    val oppCorner = Position(8 - from.col, if (from in choDiagPoints) 2 - from.row else 16 - from.row)
                    if (oppCorner in palaceDiagPoints) {
                        val occ = board[oppCorner]
                        if (occ == null || occ.side != side) moves += oppCorner
                    }
                } else if (centerOcc.side != side) {
                    moves += palaceCenter
                }
            } else {
                // 중앙에서 네 모서리로
                for (corner in palaceDiagPoints) {
                    if (corner == palaceCenter) continue
                    val occ = board[corner]
                    if (occ == null || occ.side != side) moves += corner
                }
            }
        }
        return moves.distinct()
    }

    // ── 포(包) ──
    private fun cannonMoves(board: Board, from: Position, side: Side): List<Position> {
        val moves = mutableListOf<Position>()
        val dirs = listOf(Pair(0, 1), Pair(0, -1), Pair(1, 0), Pair(-1, 0))
        for ((dc, dr) in dirs) {
            var c = from.col + dc
            var r = from.row + dr
            var screenFound = false
            while (Position(c, r).isValid()) {
                val target = Position(c, r)
                val occupant = board[target]
                if (!screenFound) {
                    if (occupant != null) {
                        // 다른 포는 다리(스크린)로 사용 불가
                        if (occupant.type == PieceType.CANNON) break
                        screenFound = true
                    }
                } else {
                    if (occupant == null) {
                        moves += target
                    } else {
                        // 포는 포를 잡을 수 없음
                        if (occupant.type != PieceType.CANNON && occupant.side != side) {
                            moves += target
                        }
                        break
                    }
                }
                c += dc; r += dr
            }
        }
        // 궁성 대각선은 중앙의 비포(非包)를 다리로 삼아 반대편 모서리로만 이동 가능
        val palaceCenter = when {
            from in choDiagPoints -> Position(4, 1)
            from in hanDiagPoints -> Position(4, 8)
            else -> null
        }
        if (palaceCenter != null && from != palaceCenter) {
            val centerOcc = board[palaceCenter]
            if (centerOcc != null && centerOcc.type != PieceType.CANNON) {
                val oppositeCorner = when (from) {
                    Position(3, 0) -> Position(5, 2)
                    Position(5, 0) -> Position(3, 2)
                    Position(3, 2) -> Position(5, 0)
                    Position(5, 2) -> Position(3, 0)
                    Position(3, 7) -> Position(5, 9)
                    Position(5, 7) -> Position(3, 9)
                    Position(3, 9) -> Position(5, 7)
                    Position(5, 9) -> Position(3, 7)
                    else -> null
                }
                if (oppositeCorner != null) {
                    val occupant = board[oppositeCorner]
                    if (occupant == null || (occupant.side != side && occupant.type != PieceType.CANNON)) {
                        moves += oppositeCorner
                    }
                }
            }
        }
        return moves
    }

    // ── 마(馬) ──
    private fun horseMoves(board: Board, from: Position, side: Side): List<Position> {
        val moves = mutableListOf<Position>()
        // (멱 위치, 도착 위치들)
        val patterns = listOf(
            Triple(Pair(0, -1), Pair(-1, -2), Pair(1, -2)),  // 위
            Triple(Pair(1, 0), Pair(2, -1), Pair(2, 1)),     // 오른쪽
            Triple(Pair(0, 1), Pair(-1, 2), Pair(1, 2)),     // 아래
            Triple(Pair(-1, 0), Pair(-2, -1), Pair(-2, 1))   // 왼쪽
        )
        for ((block, t1, t2) in patterns) {
            val blockPos = Position(from.col + block.first, from.row + block.second)
            if (!blockPos.isValid() || board[blockPos] != null) continue
            for (t in listOf(t1, t2)) {
                val target = Position(from.col + t.first, from.row + t.second)
                if (!target.isValid()) continue
                val occupant = board[target]
                if (occupant == null || occupant.side != side) moves += target
            }
        }
        return moves
    }

    // ── 상(象) ──
    private fun elephantMoves(board: Board, from: Position, side: Side): List<Position> {
        val moves = mutableListOf<Position>()
        // (orth 한 칸, diag1, diag2) — 모든 중간 점이 비어있어야 함
        val patterns = listOf(
            Triple(Pair(0, -1), Pair(-1, -2), Pair(-2, -3)),
            Triple(Pair(0, -1), Pair(1, -2), Pair(2, -3)),
            Triple(Pair(1, 0), Pair(2, -1), Pair(3, -2)),
            Triple(Pair(1, 0), Pair(2, 1), Pair(3, 2)),
            Triple(Pair(0, 1), Pair(-1, 2), Pair(-2, 3)),
            Triple(Pair(0, 1), Pair(1, 2), Pair(2, 3)),
            Triple(Pair(-1, 0), Pair(-2, -1), Pair(-3, -2)),
            Triple(Pair(-1, 0), Pair(-2, 1), Pair(-3, 2))
        )
        for ((p1, p2, p3) in patterns) {
            val pos1 = Position(from.col + p1.first, from.row + p1.second)
            val pos2 = Position(from.col + p2.first, from.row + p2.second)
            val pos3 = Position(from.col + p3.first, from.row + p3.second)
            if (!pos1.isValid() || !pos2.isValid() || !pos3.isValid()) continue
            if (board[pos1] != null) continue
            if (board[pos2] != null) continue
            val occupant = board[pos3]
            if (occupant == null || occupant.side != side) moves += pos3
        }
        return moves
    }

    // ── 졸/병 ──
    private fun soldierMoves(board: Board, from: Position, side: Side): List<Position> {
        val moves = mutableListOf<Position>()
        val forward = if (side == Side.HAN) -1 else 1  // HAN은 위로(row 감소)
        val candidates = mutableListOf(
            Position(from.col, from.row + forward),
            Position(from.col - 1, from.row),
            Position(from.col + 1, from.row)
        )
        // 적 궁성 안에서 대각 전진
        val enemyDiagPoints = if (side == Side.HAN) choDiagPoints else hanDiagPoints
        val enemyCenter = if (side == Side.HAN) Position(4, 1) else Position(4, 8)
        if (from in enemyDiagPoints) {
            if (from == enemyCenter) {
                // 중앙에서 전방 모서리로 (HAN은 위쪽 row 0 또는 0의 0/2 → 사실 여기서 enemyCenter는 (4,1), forward면 row 0으로 가는 모서리)
                val frontCorners = if (side == Side.HAN)
                    listOf(Position(3, 0), Position(5, 0))
                else
                    listOf(Position(3, 9), Position(5, 9))
                candidates += frontCorners
            } else {
                // 후방 모서리에서 중앙으로 (전방으로 가는 대각선만)
                val backCorners = if (side == Side.HAN)
                    listOf(Position(3, 2), Position(5, 2))
                else
                    listOf(Position(3, 7), Position(5, 7))
                if (from in backCorners) candidates += enemyCenter
            }
        }
        for (target in candidates) {
            if (!target.isValid()) continue
            val occupant = board[target]
            if (occupant == null || occupant.side != side) moves += target
        }
        return moves
    }
}
