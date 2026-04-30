package com.janggi.game.stats

import android.content.Context
import android.content.SharedPreferences
import com.janggi.game.ai.JanggiAI

/**
 * VS_AI 모드 누적 통계 (SharedPreferences 기반).
 * 키 스킴: "{difficulty}_{win|loss|draw}"  (difficulty는 Difficulty.name)
 */
class StatsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    enum class Result { WIN, LOSS, DRAW }

    data class Record(val wins: Int, val losses: Int, val draws: Int) {
        val total: Int get() = wins + losses + draws
        val winRate: Float get() = if (total == 0) 0f else wins.toFloat() / total
    }

    fun record(difficulty: JanggiAI.Difficulty, result: Result) {
        val key = "${difficulty.name}_${result.name}"
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply()
    }

    fun get(difficulty: JanggiAI.Difficulty): Record = Record(
        wins = prefs.getInt("${difficulty.name}_${Result.WIN.name}", 0),
        losses = prefs.getInt("${difficulty.name}_${Result.LOSS.name}", 0),
        draws = prefs.getInt("${difficulty.name}_${Result.DRAW.name}", 0)
    )

    fun reset() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "janggi_stats"
    }
}
