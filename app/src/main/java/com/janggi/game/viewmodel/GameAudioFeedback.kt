package com.janggi.game.viewmodel

import com.janggi.game.model.GameState
import com.janggi.game.model.Move
import com.janggi.game.model.Side
import com.janggi.game.sound.SoundManager
import com.janggi.game.sound.TtsManager

internal class GameAudioFeedback(
    val soundManager: SoundManager,
    val ttsManager: TtsManager,
    private val isTtsEnabled: () -> Boolean
) {
    fun onNewGame() = soundManager.playNewGame()

    fun onSelect() = soundManager.playSelect()

    fun onDeselect() = soundManager.playDeselect()

    fun onInvalid() = soundManager.playInvalid()

    fun onUndo() = soundManager.playUndo()

    fun onHint() = soundManager.playHint()

    fun onResign(winner: Side) {
        soundManager.stopBgm()
        if (isTtsEnabled()) {
            ttsManager.speakWin(winner == Side.HAN)
        } else {
            soundManager.playGameOver()
        }
    }

    fun onMove(move: Move, newState: GameState) {
        when {
            newState.isDraw -> {
                soundManager.stopBgm()
                if (isTtsEnabled()) ttsManager.speak("무승부", "draw")
                else soundManager.playGameOver()
            }
            newState.winner != null -> {
                soundManager.stopBgm()
                if (isTtsEnabled()) {
                    ttsManager.speakWin(newState.winner == Side.HAN)
                } else {
                    if (newState.isCheckmate) soundManager.playCheckmate()
                    else soundManager.playGameOver()
                }
            }
            newState.isCheckmate -> {
                if (isTtsEnabled()) ttsManager.speakCheckmate()
                else soundManager.playCheckmate()
            }
            newState.isCheck -> {
                if (isTtsEnabled()) ttsManager.speakCheck()
                else soundManager.playCheck()
            }
            move.capturedPiece != null -> soundManager.playCapture()
            else -> soundManager.playMove()
        }
    }
}
