package com.hareem.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.hareem.notes.data.PreferencesManager
import com.hareem.notes.navigation.NavGraph
import com.hareem.notes.ui.theme.NotesAppKotlinTheme
import com.hareem.notes.viewmodel.NoteViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val preferencesManager = PreferencesManager(applicationContext)
        
        setContent {
            val isDarkTheme by preferencesManager.isDarkTheme.collectAsState(initial = false)
            val scope = rememberCoroutineScope()
            
            NotesAppKotlinTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val noteViewModel: NoteViewModel = viewModel()
                    
                    NavGraph(
                        navController = navController,
                        noteViewModel = noteViewModel,
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = {
                            scope.launch {
                                preferencesManager.setDarkTheme(!isDarkTheme)
                            }
                        }
                    )
                }
            }
        }
    }
}
