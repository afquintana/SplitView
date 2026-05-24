package com.afquintana.splitview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.afquintana.splitview.presentation.SplitViewApp
import com.afquintana.splitview.presentation.theme.SplitViewTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitViewTheme {
                SplitViewApp()
            }
        }
    }
}
