package jp.ac.memorymart.core.config

import android.content.Context
import com.google.firebase.FirebaseApp

/**
 * Firebase や、あとから足すクラウド接続が使えるかを一箇所で見る。
 * 設定ファイルが無いビルドでは、機能を出さずにサンプルだけ動かす。
 */
object CloudConfig {
    fun isFirebaseReady(context: Context): Boolean {
        return FirebaseApp.getApps(context).isNotEmpty()
    }
}
