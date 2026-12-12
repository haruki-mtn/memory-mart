package jp.ac.memorymart.ui.dialogue

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import jp.ac.memorymart.data.dialogue.DialogueAnswer
import jp.ac.memorymart.data.dialogue.DialogueProvider
import jp.ac.memorymart.domain.model.Memory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object DialogueTiming {
    const val REPLY_PAUSE_MS = 600L
}

sealed interface DialogueLine {
    val id: Int

    data class Visitor(
        override val id: Int,
        val text: String,
    ) : DialogueLine

    data class Archive(
        override val id: Int,
        val text: String,
        val hasRecord: Boolean,
    ) : DialogueLine
}

data class DialogueUiState(
    val memoryTitle: String,
    val lines: List<DialogueLine> = emptyList(),
    val remainingQuestions: List<String>,
    val waiting: Boolean = false,
) {
    val finished: Boolean get() = remainingQuestions.isEmpty() && !waiting
}

class DialogueViewModel(
    private val memory: Memory,
    private val provider: DialogueProvider,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        DialogueUiState(
            memoryTitle = memory.title,
            remainingQuestions = memory.dialogue.map { it.question },
        ),
    )
    val uiState: StateFlow<DialogueUiState> = _uiState.asStateFlow()

    private var sequence = 0

    fun ask(question: String) {
        val current = _uiState.value
        if (current.waiting || question !in current.remainingQuestions) return
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    lines = state.lines + DialogueLine.Visitor(nextId(), question),
                    remainingQuestions = state.remainingQuestions.filterNot { it == question },
                    waiting = true,
                )
            }
            val answer = try {
                val started = SystemClock.elapsedRealtime()
                val result = provider.answer(memory.id, question)
                val waitMore = DialogueTiming.REPLY_PAUSE_MS - (SystemClock.elapsedRealtime() - started)
                if (waitMore > 0) delay(waitMore)
                result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                DialogueAnswer(text = "記録がありません。", hasRecord = false)
            }
            _uiState.update { state ->
                state.copy(
                    lines = state.lines + DialogueLine.Archive(
                        id = nextId(),
                        text = answer.text,
                        hasRecord = answer.hasRecord,
                    ),
                    waiting = false,
                )
            }
        }
    }

    private fun nextId(): Int {
        sequence += 1
        return sequence
    }

    companion object {
        fun factory(memory: Memory, provider: DialogueProvider): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    DialogueViewModel(memory, provider)
                }
            }
    }
}
