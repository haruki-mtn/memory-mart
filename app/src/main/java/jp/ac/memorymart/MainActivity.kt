package jp.ac.memorymart

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import jp.ac.memorymart.data.AppGraph
import jp.ac.memorymart.session.SessionViewModel
import jp.ac.memorymart.ui.navigation.MemoryMartApp
import jp.ac.memorymart.ui.theme.MemoryMartTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppGraph.install(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            MemoryMartTheme {
                val session: SessionViewModel = viewModel()
                MemoryMartApp(session)
            }
        }
    }
}
