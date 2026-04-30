package com.janggi.game.viewmodel

import com.janggi.game.ai.JanggiAI
import com.janggi.game.model.GameState
import com.janggi.game.model.Move
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class GameAiCoordinator(
    initialDifficulty: JanggiAI.Difficulty = JanggiAI.Difficulty.MEDIUM
) {
    private val ai = JanggiAI(depth = initialDifficulty.depth)

    fun setDifficulty(difficulty: JanggiAI.Difficulty) {
        ai.setDifficulty(difficulty)
    }

    suspend fun findBestMove(state: GameState): Move? {
        val positionCounts = buildPositionCounts(state)
        return withContext(Dispatchers.Default) {
            ai.findBestMove(state.board, state.currentTurn, positionCounts)
        }
    }

    suspend fun findHint(state: GameState): Move? {
        val positionCounts = buildPositionCounts(state)
        return withContext(Dispatchers.Default) {
            JanggiAI(depth = 2).findBestMove(state.board, state.currentTurn, positionCounts)
        }
    }

    private fun buildPositionCounts(state: GameState): Map<Long, Int> {
        val counts = HashMap<Long, Int>()
        for (key in state.positionHistory) {
            counts[key] = (counts[key] ?: 0) + 1
        }
        return counts
    }
}
