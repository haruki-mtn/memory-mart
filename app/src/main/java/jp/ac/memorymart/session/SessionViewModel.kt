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
    val returnToEntranceCount: Int = 0,
)

/** 開いた公式の記憶を保持し、展示時の無操作で入店画面への復帰を通知する。 */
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
        _uiState.update { it.copy(touchedIds = session.touchedIds()) }
    }

    fun returnToEntrance() {
        watching = false
        cancelIdle()
        session.reset()
        _uiState.update { current ->
            current.copy(
                touchedIds = emptyList(),
                returnToEntranceCount = current.returnToEntranceCount + 1,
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
