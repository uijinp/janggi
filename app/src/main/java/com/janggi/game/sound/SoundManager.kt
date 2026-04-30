package com.janggi.game.sound

import android.content.Context
import android.media.AudioTrack
import android.media.MediaPlayer
import com.janggi.game.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * 장기 BGM/효과음 매니저.
 * 효과음은 코드 합성, BGM은 res/raw/strategy_of_stone.mp3 루프 재생.
 */
class SoundManager(private val context: Context? = null) {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val sampleRate = 22050

    var sfxEnabled = true
    var bgmEnabled = true
        set(value) {
            field = value
            if (!value) stopBgm()
        }

    // ── 효과음 ──

    /** 기물 선택 시 - 짧고 가벼운 톡 소리 */
    fun playSelect() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 880.0, durationMs = 50, volume = 0.25f)
        }
    }

    /** 선택 해제 시 */
    fun playDeselect() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 660.0, durationMs = 40, volume = 0.2f)
        }
    }

    /** 기물 이동 - 가야금 발현음 */
    fun playMove() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 392.0, durationMs = 100, volume = 0.4f)
            playPluck(frequency = 523.25, durationMs = 80, volume = 0.3f)
        }
    }

    /** 기물 잡음 - 묵직한 두 음 */
    fun playCapture() {
        if (!sfxEnabled) return
        scope.launch {
            playWoodHit(frequency = 180.0, durationMs = 150, volume = 0.55f)
            playPluck(frequency = 130.0, durationMs = 200, volume = 0.45f)
        }
    }

    /** 장군 - 경고음 */
    fun playCheck() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 880.0, durationMs = 120, volume = 0.55f)
            Thread.sleep(50)
            playPluck(frequency = 1108.73, durationMs = 120, volume = 0.55f)
            Thread.sleep(50)
            playPluck(frequency = 1318.51, durationMs = 250, volume = 0.55f)
        }
    }

    /** 외통 - 길고 강력한 종소리 */
    fun playCheckmate() {
        if (!sfxEnabled) return
        scope.launch {
            playBell(frequency = 523.25, durationMs = 800, volume = 0.6f)
        }
    }

    /** 게임 종료 - 하강 멜로디 */
    fun playGameOver() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = doubleArrayOf(523.25, 466.16, 415.30, 349.23, 293.66, 261.63)
            for (n in notes) {
                playPluck(frequency = n, durationMs = 200, volume = 0.45f)
            }
        }
    }

    /** 승리 - 상승 팡파르 */
    fun playWin() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            for (n in notes) {
                playPluck(frequency = n, durationMs = 150, volume = 0.5f)
            }
        }
    }

    /** 무르기 - 되감기 느낌 */
    fun playUndo() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 440.0, durationMs = 60, volume = 0.3f)
            playPluck(frequency = 330.0, durationMs = 60, volume = 0.3f)
            playPluck(frequency = 220.0, durationMs = 80, volume = 0.3f)
        }
    }

    /** 힌트 - 깜짝 알림 */
    fun playHint() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 698.46, durationMs = 100, volume = 0.4f)
            playPluck(frequency = 880.0, durationMs = 150, volume = 0.4f)
        }
    }

    /** 새 게임 - 시작음 */
    fun playNewGame() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 261.63, durationMs = 100, volume = 0.4f)
            playPluck(frequency = 392.0, durationMs = 100, volume = 0.4f)
            playPluck(frequency = 523.25, durationMs = 200, volume = 0.45f)
        }
    }

    /** 잘못된 동작 - 짧은 부저음 */
    fun playInvalid() {
        if (!sfxEnabled) return
        scope.launch {
            playPluck(frequency = 150.0, durationMs = 80, volume = 0.35f)
        }
    }

    // ── BGM (MediaPlayer 기반, res/raw/strategy_of_stone.mp3 루프) ──

    private var bgmPlayer: MediaPlayer? = null

    fun startBgm() {
        if (!bgmEnabled) return
        val ctx = context ?: return
        // 이미 재생 중이면 그대로 둠
        if (bgmPlayer?.isPlaying == true) return
        stopBgm()
        try {
            val mp = MediaPlayer.create(ctx, R.raw.strategy_of_stone) ?: return
            mp.isLooping = true
            mp.setVolume(0.6f, 0.6f)
            mp.setOnErrorListener { _, _, _ -> true }
            bgmPlayer = mp
            mp.start()
        } catch (_: Exception) {
            bgmPlayer = null
        }
    }

    fun stopBgm() {
        val p = bgmPlayer
        bgmPlayer = null
        if (p != null) {
            try { if (p.isPlaying) p.stop() } catch (_: Exception) {}
            try { p.release() } catch (_: Exception) {}
        }
    }

    fun pauseBgm() {
        try { bgmPlayer?.takeIf { it.isPlaying }?.pause() } catch (_: Exception) {}
    }

    fun resumeBgm() {
        if (!bgmEnabled) return
        val p = bgmPlayer
        if (p == null) {
            startBgm()
        } else {
            try { if (!p.isPlaying) p.start() } catch (_: Exception) {}
        }
    }

    fun release() {
        stopBgm()
        try { scope.cancel() } catch (_: Exception) {}
    }

    /** 다음 BGM: 트랙이 하나이므로 처음부터 다시 재생 */
    fun nextBgm() {
        if (!bgmEnabled) return
        val p = bgmPlayer
        try {
            if (p != null) {
                p.seekTo(0)
                if (!p.isPlaying) p.start()
                return
            }
        } catch (_: Exception) {}
        startBgm()
    }

    // ── SFX 합성 헬퍼 ──

    private fun playPluck(frequency: Double, durationMs: Int, volume: Float) {
        playBuffer(WaveSynth.pluck(sampleRate, frequency, durationMs, volume), durationMs)
    }

    private fun playWoodHit(frequency: Double, durationMs: Int, volume: Float) {
        playBuffer(WaveSynth.woodHit(sampleRate, frequency, durationMs, volume), durationMs)
    }

    private fun playBell(frequency: Double, durationMs: Int, volume: Float) {
        playBuffer(WaveSynth.bell(sampleRate, frequency, durationMs, volume), durationMs)
    }

    private fun playBuffer(buffer: ShortArray, durationMs: Int) {
        val track = createTrack(buffer.size) ?: return
        try {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong())
        } catch (_: Exception) {
        } finally {
            try { track.stop() } catch (_: Exception) {}
            track.release()
        }
    }

    private fun createTrack(numSamples: Int): AudioTrack? {
        return WaveSynth.createTrack(sampleRate, numSamples)
    }
}
