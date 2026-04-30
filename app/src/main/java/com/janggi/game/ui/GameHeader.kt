package com.janggi.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.janggi.game.ui.theme.JanggiColors

@Composable
fun GameHeader(
    bgmEnabled: Boolean,
    sfxEnabled: Boolean,
    ttsEnabled: Boolean,
    onToggleBgm: () -> Unit,
    onNextBgm: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleTts: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(40.dp))
        Spacer(Modifier.weight(1f))
        Text(
            text = "장기 將棋",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = JanggiColors.TextOnDark,
            letterSpacing = 4.sp
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SoundToggle(
                text = if (bgmEnabled) "♪" else "♪̸",
                enabled = bgmEnabled,
                onClick = onToggleBgm
            )
            SoundToggle(
                text = "⇨",
                enabled = bgmEnabled,
                onClick = onNextBgm
            )
            SoundToggle(
                text = if (sfxEnabled) "♬" else "♬̸",
                enabled = sfxEnabled,
                onClick = onToggleSfx
            )
            SoundToggle(
                text = "聲",
                enabled = ttsEnabled,
                onClick = onToggleTts
            )
        }
    }
}

@Composable
private fun SoundToggle(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(34.dp),
        shape = CircleShape,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) JanggiColors.ButtonBg else JanggiColors.PalaceLine
        )
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            color = if (enabled) JanggiColors.TextOnDark else JanggiColors.TextOnDark.copy(alpha = 0.4f),
            fontWeight = FontWeight.Bold
        )
    }
}
