package com.janggi.game.model

/**
 * 장기 기물 종류
 */
enum class PieceType(val value: Int) {
    GENERAL(10000), // 장(將/帥) - 漢/楚
    GUARD(3),       // 사(士)
    CHARIOT(13),    // 차(車)
    CANNON(7),      // 포(包)
    HORSE(5),       // 마(馬)
    ELEPHANT(3),    // 상(象)
    SOLDIER(2)      // 졸(卒) / 병(兵)
}

/**
 * 진영. HAN = 한(漢, 아래쪽), CHO = 초(楚, 위쪽)
 */
enum class Side {
    HAN, CHO;

    fun opposite(): Side = if (this == HAN) CHO else HAN
}

data class Piece(val type: PieceType, val side: Side) {
    /** 기물 표기용 한자 */
    val char: String
        get() = when (type) {
            PieceType.GENERAL  -> if (side == Side.HAN) "漢" else "楚"
            PieceType.GUARD    -> "士"
            PieceType.CHARIOT  -> "車"
            PieceType.CANNON   -> "包"
            PieceType.HORSE    -> "馬"
            PieceType.ELEPHANT -> "象"
            PieceType.SOLDIER  -> if (side == Side.HAN) "兵" else "卒"
        }

    /** 한글 표기 */
    val korean: String
        get() = when (type) {
            PieceType.GENERAL  -> if (side == Side.HAN) "한" else "초"
            PieceType.GUARD    -> "사"
            PieceType.CHARIOT  -> "차"
            PieceType.CANNON   -> "포"
            PieceType.HORSE    -> "마"
            PieceType.ELEPHANT -> "상"
            PieceType.SOLDIER  -> if (side == Side.HAN) "병" else "졸"
        }
}

/**
 * 장기판 좌표. col=0..8 (가로 9칸), row=0..9 (세로 10칸)
 * row=0이 위쪽(楚), row=9가 아래쪽(漢)
 */
data class Position(val col: Int, val row: Int) {
    fun isValid(): Boolean = col in 0..8 && row in 0..9
}

data class Move(
    val from: Position,
    val to: Position,
    val movedPiece: Piece,
    val capturedPiece: Piece? = null
)
