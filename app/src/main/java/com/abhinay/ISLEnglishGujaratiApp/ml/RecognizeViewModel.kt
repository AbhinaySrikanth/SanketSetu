package com.abhinay.ISLEnglishGujaratiApp.ml

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class EngineStatus { Unavailable, Ready, Failed }

private const val TAG = "SanketSetu"

class RecognizeViewModel(app: Application) : AndroidViewModel(app) {
    private val policy = RecognitionPolicy()
    private val _live = MutableStateFlow(LiveFrame(Recognition.Starting))
    val live: StateFlow<LiveFrame> = _live.asStateFlow()

    /** How many frames must agree before a digit is shown. */
    val needed get() = policy.needed

    /** Non-null while the sign-it practice game is running. */
    val game = MutableStateFlow<SignItState?>(null)
    /** Called (off the main thread) when the learner signs the target digit correctly. */
    var onSolved: ((Int) -> Unit)? = null

    private fun resetPolicy() = synchronized(policy) { policy.reset() }

    fun startGame() { resetPolicy(); game.value = SignItState.start() }
    fun stopGame() { game.value = null }
    fun skip() { resetPolicy(); game.value = game.value?.skip() }

    private fun handle(f: LiveFrame) {
        _live.value = f
        val g = game.value ?: return
        val (next, solved) = g.onRecognition(f.result)
        game.value = next
        if (solved) { resetPolicy(); onSolved?.invoke(g.target) }
    }

    private var engine: HandSignEngine? = null
    private val _status = MutableStateFlow(if (HandSignEngine.isAvailable(app)) EngineStatus.Ready else EngineStatus.Unavailable)
    val status: StateFlow<EngineStatus> = _status.asStateFlow()

    /** Null when the model files are missing or failed to load. Analysis runs off the main thread. */
    fun analyzer(): HandSignAnalyzer? {
        if (_status.value != EngineStatus.Ready) return null
        val e = engine ?: runCatching { HandSignEngine.create(getApplication()) }.onFailure { Log.e(TAG, "engine init failed", it) }.getOrNull()?.also { engine = it }
        if (e == null) { _status.value = EngineStatus.Failed; return null }
        return HandSignAnalyzer(e, policy, ::handle, { Log.e(TAG, "frame analysis failed", it); _status.value = EngineStatus.Failed })
    }

    fun retry() {
        resetPolicy()
        _live.value = LiveFrame(Recognition.Starting)
        if (_status.value != EngineStatus.Failed) return
        engine?.close() // a hand tracker that has failed stays failed, so make a new one
        engine = null
        _status.value = EngineStatus.Ready
    }

    override fun onCleared() { engine?.close() }
}
