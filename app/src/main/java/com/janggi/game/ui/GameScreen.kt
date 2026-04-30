package com.janggi.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.janggi.game.model.GameState
import com.janggi.game.model.Side
import com.janggi.game.ui.theme.JanggiColors
import com.janggi.game.viewmodel.GameViewModel

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsState()
    val selected by viewModel.selected.collectAsState()
    val legalMoves by viewModel.legalMoves.collectAsState()
    val lastMove by viewModel.lastMove.collectAsState()
    val hint by viewModel.hint.collectAsState()
    val aiThinking by viewModel.aiThinking.collectAsState()
    val mode by viewModel.mode.collectAsState()
    val humanSide by viewModel.humanSide.collectAsState()
    val difficulty by viewModel.difficulty.collectAsState()
    val bgmEnabled by viewModel.bgmEnabled.collectAsState()
    val sfxEnabled by viewModel.sfxEnabled.collectAsState()
    val ttsEnabled by viewModel.ttsEnabled.collectAsState()
    val stats by viewModel.stats.collectAsState()

    // 사용자 진영이 한(아래)이면 보드 그대로, 초(위)면 뒤집음
    val flipped = humanSide == Side.CHO
    val topSide = if (flipped) Side.HAN else Side.CHO
    val bottomSide = if (flipped) Side.CHO else Side.HAN
    val statusText = when {
        state.isDraw -> drawStatusText(state)
        state.winner != null ->
            "${if (state.winner == Side.HAN) "한(漢)" else "초(楚)"} 승리!"
        state.isCheckmate -> "외통수!"
        state.isCheck -> "장군!"
        aiThinking -> "AI 생각 중…"
        else -> ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        JanggiColors.BackgroundTop,
                        JanggiColors.Background,
                        JanggiColors.BackgroundBottom
                    )
                )
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            val useSideBySide = maxWidth >= 480.dp && maxWidth >= maxHeight * 0.85f
            if (useSideBySide) {
                val horizontalPadding = 32.dp
                val columnGap = 16.dp
                val minControlsWidth = when {
                    maxWidth < 560.dp -> 220.dp
                    maxWidth < 700.dp -> 260.dp
                    else -> 300.dp
                }
                val availableContentWidth = maxWidth - horizontalPadding - columnGap
                val boardColumnWidth = minOf(
                    maxWidth * 0.54f,
                    (maxHeight - 112.dp) * 0.9f,
                    availableContentWidth - minControlsWidth
                ).coerceAtLeast(if (maxWidth < 560.dp) 190.dp else 220.dp)
                val controlsWidth = availableContentWidth - boardColumnWidth
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.width(boardColumnWidth),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlayerBar(
                            side = topSide,
                            label = when (mode) {
                                GameViewModel.Mode.VS_AI -> "AI (${difficulty.label})"
                                GameViewModel.Mode.LOCAL_PVP ->
                                    if (topSide == Side.HAN) "플레이어 2 · 한(漢)" else "플레이어 2 · 초(楚)"
                            },
                            isCurrent = state.currentTurn == topSide,
                            captured = if (topSide == Side.HAN) state.capturedByHan else state.capturedByCho,
                            thinking = aiThinking && mode == GameViewModel.Mode.VS_AI && state.currentTurn != humanSide
                        )

                        Spacer(Modifier.height(6.dp))

                        BoardView(
                            state = state,
                            selected = selected,
                            legalMoves = legalMoves,
                            lastMove = lastMove,
                            hint = hint,
                            flipped = flipped,
                            onCellTap = viewModel::onCellTap
                        )

                        Spacer(Modifier.height(6.dp))

                        PlayerBar(
                            side = bottomSide,
                            label = when (mode) {
                                GameViewModel.Mode.VS_AI -> "나"
                                GameViewModel.Mode.LOCAL_PVP ->
                                    if (bottomSide == Side.HAN) "플레이어 1 · 한(漢)" else "플레이어 1 · 초(楚)"
                            },
                            isCurrent = state.currentTurn == bottomSide,
                            captured = if (bottomSide == Side.HAN) state.capturedByHan else state.capturedByCho,
                            thinking = false
                        )
                    }

                    Column(
                        modifier = Modifier
                            .width(controlsWidth.coerceAtLeast(minControlsWidth))
                            .widthIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        GameHeader(
                            bgmEnabled = bgmEnabled,
                            sfxEnabled = sfxEnabled,
                            ttsEnabled = ttsEnabled,
                            onToggleBgm = viewModel::toggleBgm,
                            onNextBgm = viewModel::nextBgm,
                            onToggleSfx = viewModel::toggleSfx,
                            onToggleTts = viewModel::toggleTts
                        )

                        Spacer(Modifier.height(12.dp))

                        if (statusText.isNotEmpty()) {
                            StatusBadge(
                                text = statusText,
                                urgent = state.isCheck || state.winner != null || state.isDraw
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        ControlPanel(
                            difficulty = difficulty,
                            mode = mode,
                            stats = stats,
                            onNewGame = { viewModel.newGame(humanSide = humanSide, mode = mode) },
                            onSwitchSide = { viewModel.newGame(humanSide = humanSide.opposite(), mode = mode) },
                            onUndo = viewModel::undo,
                            onHint = viewModel::showHint,
                            onResign = viewModel::resign,
                            onDifficulty = viewModel::setDifficulty,
                            onMode = { newMode -> viewModel.setMode(newMode); viewModel.newGame(humanSide = humanSide, mode = newMode) },
                            onResetStats = viewModel::resetStats
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 36.dp, bottom = 12.dp, start = 8.dp, end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GameHeader(
                        bgmEnabled = bgmEnabled,
                        sfxEnabled = sfxEnabled,
                        ttsEnabled = ttsEnabled,
                        onToggleBgm = viewModel::toggleBgm,
                        onNextBgm = viewModel::nextBgm,
                        onToggleSfx = viewModel::toggleSfx,
                        onToggleTts = viewModel::toggleTts
                    )

                    Spacer(Modifier.height(8.dp))

                    PlayerBar(
                        side = topSide,
                        label = when (mode) {
                            GameViewModel.Mode.VS_AI -> "AI (${difficulty.label})"
                            GameViewModel.Mode.LOCAL_PVP ->
                                if (topSide == Side.HAN) "플레이어 2 · 한(漢)" else "플레이어 2 · 초(楚)"
                        },
                        isCurrent = state.currentTurn == topSide,
                        captured = if (topSide == Side.HAN) state.capturedByHan else state.capturedByCho,
                        thinking = aiThinking && mode == GameViewModel.Mode.VS_AI && state.currentTurn != humanSide
                    )

                    Spacer(Modifier.height(6.dp))

                    BoardView(
                        state = state,
                        selected = selected,
                        legalMoves = legalMoves,
                        lastMove = lastMove,
                        hint = hint,
                        flipped = flipped,
                        onCellTap = viewModel::onCellTap
                    )

                    Spacer(Modifier.height(6.dp))

                    PlayerBar(
                        side = bottomSide,
                        label = when (mode) {
                            GameViewModel.Mode.VS_AI -> "나"
                            GameViewModel.Mode.LOCAL_PVP ->
                                if (bottomSide == Side.HAN) "플레이어 1 · 한(漢)" else "플레이어 1 · 초(楚)"
                        },
                        isCurrent = state.currentTurn == bottomSide,
                        captured = if (bottomSide == Side.HAN) state.capturedByHan else state.capturedByCho,
                        thinking = false
                    )

                    Spacer(Modifier.height(8.dp))

                    if (statusText.isNotEmpty()) {
                        StatusBadge(
                            text = statusText,
                            urgent = state.isCheck || state.winner != null || state.isDraw
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    ControlPanel(
                        difficulty = difficulty,
                        mode = mode,
                        stats = stats,
                        onNewGame = { viewModel.newGame(humanSide = humanSide, mode = mode) },
                        onSwitchSide = { viewModel.newGame(humanSide = humanSide.opposite(), mode = mode) },
                        onUndo = viewModel::undo,
                        onHint = viewModel::showHint,
                        onResign = viewModel::resign,
                        onDifficulty = viewModel::setDifficulty,
                        onMode = { newMode -> viewModel.setMode(newMode); viewModel.newGame(humanSide = humanSide, mode = newMode) },
                        onResetStats = viewModel::resetStats
                    )
                }
            }
        }

        // 게임 종료 오버레이
        if (state.winner != null || state.isDraw) {
            GameOverOverlay(
                state = state,
                onNewGame = { viewModel.newGame(humanSide = humanSide, mode = mode) }
            )
        }
    }
}

@Composable
private fun StatusBadge(text: String, urgent: Boolean) {
    Text(
        text = text,
        color = if (urgent) Color(0xFFFFD0C7) else JanggiColors.TextOnDark,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (urgent) {
                    JanggiColors.CheckHighlight.copy(alpha = 0.26f)
                } else {
                    JanggiColors.PanelBg
                }
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

internal fun drawStatusText(state: GameState): String = when (state.drawReason) {
    GameState.DrawReason.REPETITION -> "무승부 (동형반복)"
    GameState.DrawReason.STALEMATE -> "무승부 (합법수 없음)"
    null -> "무승부"
}

internal fun drawReasonText(state: GameState): String = when (state.drawReason) {
    GameState.DrawReason.REPETITION -> "동형반복"
    GameState.DrawReason.STALEMATE -> "합법수 없음"
    null -> ""
}
