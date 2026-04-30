package com.janggi.game.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.janggi.game.ai.JanggiAI
import com.janggi.game.model.GameState
import com.janggi.game.model.Move
import com.janggi.game.model.MoveRules
import com.janggi.game.model.Position
import com.janggi.game.model.Side
import com.janggi.game.sound.SoundManager
import com.janggi.game.sound.TtsManager
import com.janggi.game.stats.StatsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 장기 게임 ViewModel.
 *
 * 모드:
 *  - VS_AI: 사용자 vs AI
 *  - LOCAL_PVP: 같은 기기에서 두 명이 번갈아 둠 (로컬 2인 대전)
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    enum class Mode { VS_AI, LOCAL_PVP }

    private val _state = MutableStateFlow(GameState.initial())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _selected = MutableStateFlow<Position?>(null)
    val selected: StateFlow<Position?> = _selected.asStateFlow()

    private val _legalMoves = MutableStateFlow<List<Position>>(emptyList())
    val legalMoves: StateFlow<List<Position>> = _legalMoves.asStateFlow()

    private val _hint = MutableStateFlow<Pair<Position, Position>?>(null)
    val hint: StateFlow<Pair<Position, Position>?> = _hint.asStateFlow()

    private val _aiThinking = MutableStateFlow(false)
    val aiThinking: StateFlow<Boolean> = _aiThinking.asStateFlow()

    private val _mode = MutableStateFlow(Mode.VS_AI)
    val mode: StateFlow<Mode> = _mode.asStateFlow()

    private val _humanSide = MutableStateFlow(Side.HAN)
    val humanSide: StateFlow<Side> = _humanSide.asStateFlow()

    private val _difficulty = MutableStateFlow(JanggiAI.Difficulty.MEDIUM)
    val difficulty: StateFlow<JanggiAI.Difficulty> = _difficulty.asStateFlow()

    private val _lastMove = MutableStateFlow<Move?>(null)
    val lastMove: StateFlow<Move?> = _lastMove.asStateFlow()

    private val audioFeedback = GameAudioFeedback(
        soundManager = SoundManager(application),
        ttsManager = TtsManager(application),
        isTtsEnabled = { _ttsEnabled.value }
    )
    val soundManager: SoundManager = audioFeedback.soundManager
    val ttsManager: TtsManager = audioFeedback.ttsManager
    private val aiCoordinator = GameAiCoordinator()
    private val statsTracker = GameStatsTracker(StatsManager(application))

    private val _stats = MutableStateFlow(statsTracker.statsFor(JanggiAI.Difficulty.MEDIUM))
    val stats: StateFlow<StatsManager.Record> = _stats.asStateFlow()

    private val historyStack = ArrayDeque<GameState>()
    private var thinkingJob: Job? = null

    private val _bgmEnabled = MutableStateFlow(true)
    val bgmEnabled: StateFlow<Boolean> = _bgmEnabled.asStateFlow()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val _ttsEnabled = MutableStateFlow(true)
    val ttsEnabled: StateFlow<Boolean> = _ttsEnabled.asStateFlow()

    private fun cancelThinking() {
        thinkingJob?.cancel()
        thinkingJob = null
        _aiThinking.value = false
    }

    fun newGame(humanSide: Side = Side.HAN, mode: Mode = Mode.VS_AI) {
        cancelThinking()
        historyStack.clear()
        _state.value = GameState.initial()
        _selected.value = null
        _legalMoves.value = emptyList()
        _hint.value = null
        _humanSide.value = humanSide
        _mode.value = mode
        _lastMove.value = null
        statsTracker.startNewGame()
        audioFeedback.onNewGame()
        // 사용자가 초(CHO)면 AI(한)이 먼저
        if (mode == Mode.VS_AI && humanSide == Side.CHO) {
            triggerAi()
        }
        // BGM 시작
        if (_bgmEnabled.value) {
            soundManager.startBgm()
        }
    }

    /** 전적 리셋 */
    fun resetStats() {
        statsTracker.reset()
        _stats.value = statsTracker.statsFor(_difficulty.value)
    }

    fun toggleTts() {
        val newValue = !_ttsEnabled.value
        _ttsEnabled.value = newValue
        ttsManager.enabled = newValue
        if (!newValue) ttsManager.stop()
    }

    /** 다음 BGM 곡으로 전환 */
    fun nextBgm() {
        if (!_bgmEnabled.value) return
        soundManager.nextBgm()
    }

    fun toggleBgm() {
        val newValue = !_bgmEnabled.value
        _bgmEnabled.value = newValue
        soundManager.bgmEnabled = newValue
        if (newValue) {
            soundManager.startBgm()
        } else {
            soundManager.stopBgm()
        }
    }

    fun toggleSfx() {
        val newValue = !_sfxEnabled.value
        _sfxEnabled.value = newValue
        soundManager.sfxEnabled = newValue
    }

    fun setDifficulty(d: JanggiAI.Difficulty) {
        _difficulty.value = d
        aiCoordinator.setDifficulty(d)
        _stats.value = statsTracker.statsFor(d)
    }

    fun setMode(mode: Mode) {
        _mode.value = mode
    }

    /** 사용자가 칸을 탭함 */
    fun onCellTap(pos: Position) {
        val s = _state.value
        if (s.isOver) return
        if (_aiThinking.value) return

        // 분석 모드가 아니고 내 턴이 아니면 무시
        if (_mode.value == Mode.VS_AI && s.currentTurn != _humanSide.value) return

        val current = _selected.value
        val piece = s.board[pos]

        if (current == null) {
            // 새 선택
            if (piece != null && piece.side == s.currentTurn) {
                _selected.value = pos
                _legalMoves.value = MoveRules.getLegalMoves(s.board, pos)
                audioFeedback.onSelect()
            } else if (piece != null) {
                // 상대 기물 선택 시도
                audioFeedback.onInvalid()
            }
            return
        }

        // 같은 칸 다시 누름 → 선택 해제
        if (current == pos) {
            _selected.value = null
            _legalMoves.value = emptyList()
            audioFeedback.onDeselect()
            return
        }

        // 자기 다른 기물 → 새 선택
        if (piece != null && piece.side == s.currentTurn) {
            _selected.value = pos
            _legalMoves.value = MoveRules.getLegalMoves(s.board, pos)
            audioFeedback.onSelect()
            return
        }

        // 이동 시도
        if (pos in _legalMoves.value) {
            val movingPiece = s.board[current] ?: return
            val move = Move(from = current, to = pos, movedPiece = movingPiece, capturedPiece = s.board[pos])
            performMove(move)
        } else {
            // 이동 불가 위치
            audioFeedback.onInvalid()
        }
    }

    private fun performMove(move: Move) {
        historyStack.addLast(_state.value)
        _state.value = _state.value.apply(move)
        _selected.value = null
        _legalMoves.value = emptyList()
        _hint.value = null
        _lastMove.value = move

        audioFeedback.onMove(move, _state.value)
        recordStatsIfNeeded()

        // AI 차례면 AI 호출
        if (_mode.value == Mode.VS_AI && !_state.value.isOver && _state.value.currentTurn != _humanSide.value) {
            triggerAi()
        }
    }

    private fun recordStatsIfNeeded() {
        statsTracker.recordIfNeeded(
            mode = _mode.value,
            state = _state.value,
            difficulty = _difficulty.value,
            humanSide = _humanSide.value
        )?.let { _stats.value = it }
    }

    private fun triggerAi() {
        cancelThinking()
        _aiThinking.value = true
        val expectedState = _state.value
        val job = viewModelScope.launch {
            val best = aiCoordinator.findBestMove(expectedState)
            if (!isActive || _state.value !== expectedState) return@launch
            if (best != null) {
                historyStack.addLast(_state.value)
                _state.value = _state.value.apply(best)
                _lastMove.value = best
                audioFeedback.onMove(best, _state.value)
                recordStatsIfNeeded()
            }
        }
        thinkingJob = job
        job.invokeOnCompletion {
            if (thinkingJob === job) {
                thinkingJob = null
                _aiThinking.value = false
            }
        }
    }

    /** 무르기. VS_AI 모드면 두 수(사람+AI) 되돌림 */
    fun undo() {
        if (_aiThinking.value) return
        if (historyStack.isEmpty()) return
        cancelThinking()
        if (_mode.value == Mode.VS_AI) {
            // 두 수 되돌림 (가능하면)
            _state.value = historyStack.removeLast()
            if (historyStack.isNotEmpty() && _state.value.currentTurn != _humanSide.value) {
                _state.value = historyStack.removeLast()
            }
        } else {
            _state.value = historyStack.removeLast()
        }
        _selected.value = null
        _legalMoves.value = emptyList()
        _hint.value = null
        _lastMove.value = _state.value.history.lastOrNull()
        audioFeedback.onUndo()
    }

    /** 힌트: AI가 추천하는 수 */
    fun showHint() {
        if (_aiThinking.value) return
        val s = _state.value
        if (s.isOver) return
        cancelThinking()
        _aiThinking.value = true
        val expectedState = _state.value
        val job = viewModelScope.launch {
            val best = aiCoordinator.findHint(s)
            if (!isActive || _state.value !== expectedState) return@launch
            if (best != null) {
                _hint.value = best.from to best.to
                _selected.value = best.from
                _legalMoves.value = MoveRules.getLegalMoves(s.board, best.from)
                audioFeedback.onHint()
            }
        }
        thinkingJob = job
        job.invokeOnCompletion {
            if (thinkingJob === job) {
                thinkingJob = null
                _aiThinking.value = false
            }
        }
    }

    fun clearHint() {
        _hint.value = null
    }

    /** 항복 */
    fun resign() {
        val s = _state.value
        if (s.isOver) return
        cancelThinking()
        val winner = s.currentTurn.opposite()
        _state.value = s.copy(winner = winner)
        audioFeedback.onResign(winner)
        recordStatsIfNeeded()
    }

    init {
        aiCoordinator.setDifficulty(JanggiAI.Difficulty.MEDIUM)
        soundManager.startBgm()
    }

    override fun onCleared() {
        super.onCleared()
        cancelThinking()
        soundManager.release()
        ttsManager.release()
    }
}
