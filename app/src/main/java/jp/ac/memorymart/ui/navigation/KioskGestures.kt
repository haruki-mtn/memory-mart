package jp.ac.memorymart.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** 展示端末で、システムの戻る操作ではアプリを閉じない。 */
@Composable
fun BlockSystemBack() {
    BackHandler { }
}

/**
 * 画面のタッチで無操作タイマーを戻す。イベントは消費しない。
 */
@Composable
fun Modifier.observeIdleTouches(onTouch: () -> Unit): Modifier {
    val latest = rememberUpdatedState(onTouch)
    return pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            latest.value()
        }
    }
}
