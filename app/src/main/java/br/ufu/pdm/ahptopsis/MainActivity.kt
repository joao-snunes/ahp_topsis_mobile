package br.ufu.pdm.ahptopsis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.ufu.pdm.ahptopsis.ui.navigation.AhpTopsisNavHost
import br.ufu.pdm.ahptopsis.ui.theme.AHPTOPSISTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AHPTOPSISTheme {
                AhpTopsisNavHost()
            }
        }
    }
}
