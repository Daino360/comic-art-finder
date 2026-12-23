package io.github.daino360.comicart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.daino360.comicart.ui.search.SearchScreen
import io.github.daino360.comicart.ui.theme.ComicArtTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComicArtTheme {
                SearchScreen()
            }
        }
    }
}
