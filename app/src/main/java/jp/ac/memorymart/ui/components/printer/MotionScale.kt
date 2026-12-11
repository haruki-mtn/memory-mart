package jp.ac.memorymart.ui.components.printer

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** 端末のアニメーション長さが 0 のとき true。演出は出さず、最終状態にする。 */
@Composable
internal fun animationsRemoved(): Boolean {
    val resolver = LocalContext.current.contentResolver
    val scale = try {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    } catch (_: SecurityException) {
        1f
    }
    return scale == 0f
}
