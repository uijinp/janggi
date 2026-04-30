package com.janggi.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.janggi.game.model.Piece
import com.janggi.game.model.Side
import com.janggi.game.ui.theme.JanggiColors

@Composable
fun PlayerBar(
    side: Side,
    label: String,
    isCurrent: Boolean,
    captured: List<Piece>,
    thinking: Boolean
) {
    val color = if (side == Side.HAN) JanggiColors.HanColor else JanggiColors.ChoColor
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isCurrent) 10.dp else 2.dp, RoundedCornerShape(10.dp), clip = false)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        JanggiColors.PanelBg,
                        if (isCurrent) color.copy(alpha = 0.38f) else JanggiColors.PanelBg
                    )
                )
            )
            .border(
                width = if (isCurrent) 2.dp else 1.dp,
                color = if (isCurrent) JanggiColors.TurnGlow else JanggiColors.PanelStroke,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.82f), color))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (side == Side.HAN) "漢" else "楚",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            color = JanggiColors.TextOnDark,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        if (thinking) {
            Spacer(Modifier.width(6.dp))
            Text("생각 중", color = JanggiColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        } else if (isCurrent) {
            Spacer(Modifier.width(6.dp))
            Text(
                "차례",
                color = Color.Black,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(JanggiColors.TurnGlow)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Spacer(Modifier.weight(1f))
        if (captured.isNotEmpty()) {
            Text(
                text = "잡음: ",
                color = JanggiColors.TextMuted,
                fontSize = 11.sp
            )
            Text(
                text = captured.joinToString("") { it.korean },
                color = JanggiColors.TextOnDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
