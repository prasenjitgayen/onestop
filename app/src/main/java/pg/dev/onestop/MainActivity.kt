package pg.dev.onestop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pg.dev.onestop.core.ui.navigation.OneStopApp
import pg.dev.onestop.core.ui.theme.OneStopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OneStopApplication
        setContent {
            OneStopTheme {
                OneStopApp(
                    api = app.api,
                    sessionManager = app.sessionManager
                )
            }
        }
    }
}
