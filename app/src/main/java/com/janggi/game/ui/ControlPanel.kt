package com.janggi.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.janggi.game.ai.JanggiAI
import com.janggi.game.stats.StatsManager
import com.janggi.game.ui.theme.JanggiColors
import com.janggi.game.viewmodel.GameViewModel

@Composable
fun ControlPanel(
    difficulty: JanggiAI.Difficulty,
    mode: GameViewModel.Mode,
    stats: StatsManager.Record,
    onNewGame: () -> Unit,
    onSwitchSide: () -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onResign: () -> Unit,
    onDifficulty: (JanggiAI.Difficulty) -> Unit,
    onMode: (GameViewModel.Mode) -> Unit,
    onResetStats: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(12.dp), clip = false)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(JanggiColors.PanelBg.copy(alpha = 0.98f), JanggiColors.PanelBg)
                )
            )
            .border(1.dp, JanggiColors.PanelStroke, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ActionButton("새 게임", onNewGame, Modifier.weight(1.25f), selected = true)
            ActionButton("무르기", onUndo, Modifier.weight(1f))
            ActionButton("힌트", onHint, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionButton("진영 바꾸기", onSwitchSide, Modifier.weight(1f))
            ActionButton("항복", onResign, Modifier.weight(1f), danger = true)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "난이도",
                color = JanggiColors.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp)
            )
            JanggiAI.Difficulty.entries.forEach { level ->
                ToggleButton(
                    text = level.label,
                    selected = difficulty == level,
                    onClick = { onDifficulty(level) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "모드",
                color = JanggiColors.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp)
            )
            ToggleButton(
                text = "AI 대전",
                selected = mode == GameViewModel.Mode.VS_AI,
                onClick = { onMode(GameViewModel.Mode.VS_AI) },
                modifier = Modifier.weight(1f)
            )
            ToggleButton(
                text = "2인 대전",
                selected = mode == GameViewModel.Mode.LOCAL_PVP,
                onClick = { onMode(GameViewModel.Mode.LOCAL_PVP) },
                modifier = Modifier.weight(1f)
            )
        }
        if (mode == GameViewModel.Mode.VS_AI) {
            StatsRow(
                difficultyLabel = difficulty.label,
                stats = stats,
                onResetStats = onResetStats
            )
        }
    }
}

@Composable
private fun StatsRow(
    difficultyLabel: String,
    stats: StatsManager.Record,
    onResetStats: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "전적",
            color = JanggiColors.TextMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp)
        )
        val winRatePct = (stats.winRate * 100).toInt()
        val summary = if (stats.total == 0) {
            "$difficultyLabel · 기록 없음"
        } else {
            "$difficultyLabel · ${stats.wins}승 ${stats.losses}패 ${stats.draws}무 (승률 ${winRatePct}%)"
        }
        Text(
            text = summary,
            color = JanggiColors.TextOnDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onResetStats,
            modifier = Modifier.height(28.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = JanggiColors.ButtonBg),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
        ) {
            Text("초기화", fontSize = 10.sp, color = JanggiColors.TextOnDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    danger: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                danger -> JanggiColors.ButtonDanger
                selected -> JanggiColors.ButtonBgPressed
                else -> JanggiColors.ButtonBg
            }
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = if (selected) Color.Black else JanggiColors.TextOnDark,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ToggleButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(32.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) JanggiColors.ButtonBgPressed else JanggiColors.ButtonBg
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = if (selected) Color.Black else JanggiColors.TextOnDark,
            fontWeight = FontWeight.Bold
        )
    }
}
