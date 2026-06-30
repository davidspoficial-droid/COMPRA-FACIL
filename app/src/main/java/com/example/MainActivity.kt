package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ShoppingDatabase
import com.example.data.ShoppingRepository
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.MarketGlowTheme
import com.example.viewmodel.ShoppingViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable premium modern full edge-to-edge layout
        enableEdgeToEdge()

        // Local SQLite Room database setup
        val database = ShoppingDatabase.getDatabase(applicationContext)
        val repository = ShoppingRepository(database.shoppingDao())
        
        // Instantiate the single-source-of-truth ShoppingViewModel
        val viewModel: ShoppingViewModel by viewModels {
            ShoppingViewModel.Factory(repository)
        }

        setContent {
            val themePreset by viewModel.currentTheme.collectAsStateWithLifecycle()
            MarketGlowTheme(preset = themePreset) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = com.example.ui.theme.ObsidianBackground
                ) {
                    MainAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}
