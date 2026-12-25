package com.scrabblepro.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scrabblepro.app.data.SharedPrefsMatchStorage
import com.scrabblepro.app.ui.ScrabbleProApp
import com.scrabblepro.app.ui.theme.ScrabbleProTheme
import com.scrabblepro.app.viewmodel.ScrabbleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )

        val storage = SharedPrefsMatchStorage(applicationContext)

        setContent {
            ScrabbleProTheme {
                val scrabbleViewModel: ScrabbleViewModel = viewModel(
                    factory = ScrabbleViewModel.factory(storage)
                )
                ScrabbleProApp(viewModel = scrabbleViewModel)
            }
        }
    }
}
