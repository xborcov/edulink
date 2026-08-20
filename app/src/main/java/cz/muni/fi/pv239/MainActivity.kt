package cz.muni.fi.pv239

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.muni.fi.pv239.app.EduLinkApp
import cz.muni.fi.pv239.ui.theme.EduLinkTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduLinkTheme {
                EduLinkApp()
            }
        }
    }
}
