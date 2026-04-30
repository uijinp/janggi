package com.janggi.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.janggi.game.model.GameState
import com.janggi.game.model.Side
import com.janggi.game.ui.theme.JanggiColors

@Composable
fun GameOverOverlay(
    state: GameState,
    onNewGame: () -> Unit
) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(JanggiColors.PanelBg)
                .border(2.dp, JanggiColors.TextOnDark, RoundedCornerShape(16.dp))
                .padding(32.dp)
        ) {
            Text(
                text = when {
                    state.isDraw -> "무승부"
                    state.winner == Side.HAN -> "한(漢) 승리"
                    else -> "초(楚) 승리"
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = JanggiColors.TextOnDark
            )
            if (state.isDraw) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = drawReasonText(state),
                    fontSize = 14.sp,
                    color = JanggiColors.TextOnDark.copy(alpha = 0.7f)
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onNewGame,
                colors = ButtonDefaults.buttonColors(containerColor = JanggiColors.ButtonBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("새 게임", color = JanggiColors.TextOnDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}
