package com.yousful.eachdrop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yousful.eachdrop.ui.navigation.NavGraph
import com.yousful.eachdrop.ui.theme.EachDropTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EachDropTheme {
                NavGraph()
            }
        }
    }
}
