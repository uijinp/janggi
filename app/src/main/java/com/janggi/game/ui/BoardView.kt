package com.janggi.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.janggi.game.model.GameState
import com.janggi.game.model.Move
import com.janggi.game.model.Piece
import com.janggi.game.model.Position
import com.janggi.game.model.Side
import com.janggi.game.ui.theme.JanggiColors

private const val COLS = 9
private const val ROWS = 10

@Composable
fun BoardView(
    state: GameState,
    selected: Position?,
    legalMoves: List<Position>,
    lastMove: Move?,
    hint: Pair<Position, Position>?,
    flipped: Boolean,
    onCellTap: (Position) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(9f / 10f)
            .shadow(18.dp, RoundedCornerShape(14.dp), clip = false)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        JanggiColors.BoardBgLight,
                        JanggiColors.BoardBg,
                        JanggiColors.BoardBgDark
                    )
                )
            )
            .padding(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 10f)
                .pointerInput(flipped, state) {
                    detectTapGestures { offset ->
                        val cellW = size.width / COLS
                        val cellH = size.height / ROWS
                        val col = (offset.x / cellW).toInt().coerceIn(0, COLS - 1)
                        val row = (offset.y / cellH).toInt().coerceIn(0, ROWS - 1)
                        val actual = if (flipped) Position(COLS - 1 - col, ROWS - 1 - row) else Position(col, row)
                        onCellTap(actual)
                    }
                }
        ) {
            val cellW = size.width / COLS
            val cellH = size.height / ROWS
            val cellSize = minOf(cellW, cellH)

            drawBoardSurface(cellW, cellH)

            // 격자 (선이 칸 중앙을 지나도록 설정)
            drawBoardGrid(cellW, cellH)

            // 마지막 수 강조
            lastMove?.let {
                val from = transform(it.from, flipped)
                val to = transform(it.to, flipped)
                drawCellHighlight(from, cellW, cellH, JanggiColors.LastMove)
                drawCellHighlight(to, cellW, cellH, JanggiColors.LastMove)
            }

            // 선택된 칸
            selected?.let {
                val p = transform(it, flipped)
                drawCellHighlight(p, cellW, cellH, JanggiColors.Selected.copy(alpha = 0.5f))
            }

            // 장군 표시
            if (state.isCheck) {
                state.board.findGeneral(state.currentTurn)?.let {
                    val p = transform(it, flipped)
                    drawCellHighlight(p, cellW, cellH, JanggiColors.CheckHighlight.copy(alpha = 0.5f))
                }
            }

            // 기물 그리기
            for ((pos, piece) in state.board.allPieces()) {
                val displayPos = transform(pos, flipped)
                drawPiece(displayPos, piece, cellW, cellH, cellSize)
            }

            // 이동 가능 위치
            for (m in legalMoves) {
                val p = transform(m, flipped)
                val cx = (p.col + 0.5f) * cellW
                val cy = (p.row + 0.5f) * cellH
                drawCircle(
                    color = JanggiColors.MoveDot,
                    radius = cellSize * 0.15f,
                    center = Offset(cx, cy)
                )
            }

            // 힌트
            hint?.let { (from, to) ->
                val pf = transform(from, flipped)
                val pt = transform(to, flipped)
                drawCellHighlight(pt, cellW, cellH, JanggiColors.HintMove.copy(alpha = 0.4f))
                drawHintArrow(pf, pt, cellW, cellH, cellSize)
            }
        }
    }
}

private fun transform(pos: Position, flipped: Boolean): Position =
    if (flipped) Position(COLS - 1 - pos.col, ROWS - 1 - pos.row) else pos

private fun DrawScope.drawBoardSurface(cellW: Float, cellH: Float) {
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                JanggiColors.BoardBgLight,
                JanggiColors.BoardBg,
                JanggiColors.BoardBgDark
            )
        ),
        cornerRadius = CornerRadius(cellW * 0.18f, cellW * 0.18f)
    )
    drawRoundRect(
        color = JanggiColors.BoardEdge,
        style = Stroke(width = cellW * 0.07f),
        cornerRadius = CornerRadius(cellW * 0.18f, cellW * 0.18f)
    )

    for (i in 1..18) {
        val y = size.height * i / 19f
        drawLine(
            color = JanggiColors.BoardGrain,
            start = Offset(cellW * 0.35f, y + ((i % 3) - 1) * cellH * 0.04f),
            end = Offset(size.width - cellW * 0.35f, y),
            strokeWidth = 1.1f
        )
    }
}

private fun DrawScope.drawBoardGrid(cellW: Float, cellH: Float) {
    val lineColor = JanggiColors.BoardLine
    val strokeWidth = maxOf(2f, minOf(cellW, cellH) * 0.035f)

    // 가로선 (10줄)
    for (r in 0 until ROWS) {
        val y = (r + 0.5f) * cellH
        drawLine(
            color = lineColor,
            start = Offset(0.5f * cellW, y),
            end = Offset((COLS - 0.5f) * cellW, y),
            strokeWidth = strokeWidth
        )
    }
    // 세로선 (9줄). 중앙 강 부분도 그대로 (장기는 강 없음)
    for (c in 0 until COLS) {
        val x = (c + 0.5f) * cellW
        drawLine(
            color = lineColor,
            start = Offset(x, 0.5f * cellH),
            end = Offset(x, (ROWS - 0.5f) * cellH),
            strokeWidth = strokeWidth
        )
    }
    // 궁성 X자 (초 위쪽)
    drawPalaceX(cellW, cellH, topRow = 0, bottomRow = 2)
    // 궁성 X자 (한 아래쪽)
    drawPalaceX(cellW, cellH, topRow = 7, bottomRow = 9)
}

private fun DrawScope.drawPalaceX(cellW: Float, cellH: Float, topRow: Int, bottomRow: Int) {
    val color = JanggiColors.PalaceLine
    val sw = maxOf(2f, minOf(cellW, cellH) * 0.03f)
    // (3, top) ↔ (5, bottom)
    drawLine(
        color = color,
        start = Offset((3 + 0.5f) * cellW, (topRow + 0.5f) * cellH),
        end = Offset((5 + 0.5f) * cellW, (bottomRow + 0.5f) * cellH),
        strokeWidth = sw
    )
    // (5, top) ↔ (3, bottom)
    drawLine(
        color = color,
        start = Offset((5 + 0.5f) * cellW, (topRow + 0.5f) * cellH),
        end = Offset((3 + 0.5f) * cellW, (bottomRow + 0.5f) * cellH),
        strokeWidth = sw
    )
}

private fun DrawScope.drawCellHighlight(pos: Position, cellW: Float, cellH: Float, color: Color) {
    val cx = (pos.col + 0.5f) * cellW
    val cy = (pos.row + 0.5f) * cellH
    val size = minOf(cellW, cellH) * 0.85f
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - size / 2, cy - size / 2),
        size = Size(size, size),
        cornerRadius = CornerRadius(size * 0.18f, size * 0.18f)
    )
}

private fun DrawScope.drawPiece(pos: Position, piece: Piece, cellW: Float, cellH: Float, cellSize: Float) {
    val cx = (pos.col + 0.5f) * cellW
    val cy = (pos.row + 0.5f) * cellH
    val radius = cellSize * 0.42f

    val borderColor = if (piece.side == Side.HAN) JanggiColors.HanColor else JanggiColors.ChoColor
    val bgColor = if (piece.side == Side.HAN) JanggiColors.HanBg else JanggiColors.ChoBg

    drawCircle(
        color = Color.Black.copy(alpha = 0.24f),
        radius = radius * 1.03f,
        center = Offset(cx + cellSize * 0.06f, cy + cellSize * 0.08f)
    )

    // 배경 원
    drawCircle(
        color = bgColor,
        radius = radius,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.42f),
        radius = radius * 0.72f,
        center = Offset(cx - radius * 0.22f, cy - radius * 0.24f)
    )
    // 테두리
    drawCircle(
        color = borderColor,
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = cellSize * 0.06f)
    )
    drawCircle(
        color = borderColor,
        radius = radius * 0.85f,
        center = Offset(cx, cy),
        style = Stroke(width = cellSize * 0.025f)
    )

    // 한자
    val text = piece.char
    val textColor = borderColor
    drawIntoCanvas {
        val paint = android.graphics.Paint().apply {
            color = textColor.toArgb()
            textSize = cellSize * 0.55f
            isAntiAlias = true
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
            setShadowLayer(cellSize * 0.035f, 0f, cellSize * 0.018f, Color.Black.copy(alpha = 0.18f).toArgb())
        }
        val fm = paint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2
        it.nativeCanvas.drawText(text, cx, baseline, paint)
    }
}

private fun DrawScope.drawHintArrow(from: Position, to: Position, cellW: Float, cellH: Float, cellSize: Float) {
    val start = Offset((from.col + 0.5f) * cellW, (from.row + 0.5f) * cellH)
    val end = Offset((to.col + 0.5f) * cellW, (to.row + 0.5f) * cellH)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val length = kotlin.math.sqrt(dx * dx + dy * dy)
    if (length <= 0.1f) return

    val ux = dx / length
    val uy = dy / length
    val trimmedStart = Offset(start.x + ux * cellSize * 0.34f, start.y + uy * cellSize * 0.34f)
    val trimmedEnd = Offset(end.x - ux * cellSize * 0.34f, end.y - uy * cellSize * 0.34f)

    drawLine(
        color = JanggiColors.HintMove.copy(alpha = 0.42f),
        start = Offset(trimmedStart.x + 2f, trimmedStart.y + 3f),
        end = Offset(trimmedEnd.x + 2f, trimmedEnd.y + 3f),
        strokeWidth = cellSize * 0.11f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = JanggiColors.HintMove,
        start = trimmedStart,
        end = trimmedEnd,
        strokeWidth = cellSize * 0.08f,
        cap = StrokeCap.Round
    )

    val headLength = cellSize * 0.28f
    val headWidth = cellSize * 0.18f
    val left = Offset(
        trimmedEnd.x - ux * headLength - uy * headWidth,
        trimmedEnd.y - uy * headLength + ux * headWidth
    )
    val right = Offset(
        trimmedEnd.x - ux * headLength + uy * headWidth,
        trimmedEnd.y - uy * headLength - ux * headWidth
    )
    val head = Path().apply {
        moveTo(trimmedEnd.x, trimmedEnd.y)
        lineTo(left.x, left.y)
        lineTo(right.x, right.y)
        close()
    }
    drawPath(head, JanggiColors.HintMove)
}

private fun Color.toArgb(): Int {
    val a = (alpha * 255).toInt()
    val r = (red * 255).toInt()
    val g = (green * 255).toInt()
    val b = (blue * 255).toInt()
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

private inline fun DrawScope.drawIntoCanvas(block: (androidx.compose.ui.graphics.Canvas) -> Unit) {
    block(drawContext.canvas)
}
