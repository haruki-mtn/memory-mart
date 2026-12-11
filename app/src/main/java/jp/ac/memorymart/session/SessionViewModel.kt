package jp.ac.memorymart.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import jp.ac.memorymart.BuildConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionUiState(
    val touchedIds: List<String> = emptyList(),
    val draft: String = "",
    val returnToEntranceCount: Int = 0,
    val focusMemoryId: String? = null,
)

/**
 * 触れた記憶と、預ける文章をプロセスのメモリだけで持つ。
 * SavedStateHandle には入れない。プロセスが終われば捨てる。
 * ログイン状態はここには入れない。入店画面へ戻っても、ログインは残る。
 * 入力文を Logcat に出さないこと。
 */
class SessionViewModel(
    private val exhibitionMode: Boolean,
) : ViewModel() {
    constructor() : this(BuildConfig.EXHIBITION_MODE)
    private val session = VisitorSession()
    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private var watching = false
    private var idleJob: Job? = null

    fun setWatching(enabled: Boolean) {
        watching = enabled
        if (enabled && SessionPolicy.idleResetEnabled(exhibitionMode)) {
            restartIdle()
        } else {
            cancelIdle()
        }
    }

    fun onUserInteraction() {
        if (watching && SessionPolicy.idleResetEnabled(exhibitionMode)) restartIdle()
    }

    fun touch(id: String) {
        session.touch(id)
        publish()
    }

    fun updateDraft(text: String) {
        session.updateDraft(text)
        publish()
        onUserInteraction()
    }

    fun focusMemory(id: String) {
        _uiState.update { it.copy(focusMemoryId = id) }
    }

    fun clearFocus() {
        _uiState.update { it.copy(focusMemoryId = null) }
    }

    fun returnToEntrance() {
        watching = false
        cancelIdle()
        session.reset()
        _uiState.update { current ->
            current.copy(
                touchedIds = emptyList(),
                draft = "",
                focusMemoryId = null,
                returnToEntranceCount = current.returnToEntranceCount + 1,
            )
        }
    }

    private fun publish() {
        _uiState.update { current ->
            current.copy(
                touchedIds = session.touchedIds(),
                draft = session.draft,
            )
        }
    }

    private fun restartIdle() {
        cancelIdle()
        idleJob = viewModelScope.launch {
            delay(SessionPolicy.IDLE_TIMEOUT_MS)
            returnToEntrance()
        }
    }

    private fun cancelIdle() {
        idleJob?.cancel()
        idleJob = null
    }
}
