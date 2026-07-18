package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.theme.MyApplicationTheme
import com.example.mathduel.logic.MathDuelViewModel
import com.example.mathduel.ui.MathDuelApp

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: MathDuelViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        Surface(modifier = Modifier.fillMaxSize()) {
          MathDuelApp(viewModel = viewModel)
        }
      }
    }
  }
}

