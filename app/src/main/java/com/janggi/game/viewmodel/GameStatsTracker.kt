package com.janggi.game.viewmodel

import com.janggi.game.ai.JanggiAI
import com.janggi.game.model.GameState
import com.janggi.game.model.Side
import com.janggi.game.stats.StatsManager

internal class GameStatsTracker(
    private val statsManager: StatsManager
) {
    private var recordedThisGame = false

    fun statsFor(difficulty: JanggiAI.Difficulty): StatsManager.Record =
        statsManager.get(difficulty)

    fun reset() {
        statsManager.reset()
    }

    fun startNewGame() {
        recordedThisGame = false
    }

    fun recordIfNeeded(
        mode: GameViewModel.Mode,
        state: GameState,
        difficulty: JanggiAI.Difficulty,
        humanSide: Side
    ): StatsManager.Record? {
        if (recordedThisGame) return null
        if (mode != GameViewModel.Mode.VS_AI || !state.isOver) return null
        val result = when {
            state.isDraw -> StatsManager.Result.DRAW
            state.winner == humanSide -> StatsManager.Result.WIN
            else -> StatsManager.Result.LOSS
        }
        statsManager.record(difficulty, result)
        recordedThisGame = true
        return statsManager.get(difficulty)
    }
}
