package com.hareem.notes.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hareem.notes.data.Note
import com.hareem.notes.ui.screens.AddEditNoteScreen
import com.hareem.notes.ui.screens.NotesScreen
import com.hareem.notes.ui.screens.QuizScreen
import com.hareem.notes.viewmodel.NoteViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    noteViewModel: NoteViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    val notes by noteViewModel.allNotes.collectAsState()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Notes.route
    ) {
        composable(Screen.Notes.route) {
            NotesScreen(
                notes = notes,
                onAddNote = {
                    navController.navigate(Screen.AddNote.route)
                },
                onNoteClick = { note ->
                    navController.navigate(Screen.EditNote.createRoute(note.id))
                },
                onDeleteNote = { note ->
                    noteViewModel.delete(note)
                },
                onQuizClick = {
                    navController.navigate(Screen.Quiz.route)
                },
                onThemeToggle = onThemeToggle,
                isDarkTheme = isDarkTheme
            )
        }
        
        composable(Screen.AddNote.route) {
            AddEditNoteScreen(
                onSave = { title, content ->
                    noteViewModel.insert(Note(title = title, content = content))
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.EditNote.route,
            arguments = listOf(navArgument("noteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getInt("noteId") ?: return@composable
            val note = notes.find { it.id == noteId }
            
            note?.let {
                AddEditNoteScreen(
                    note = it,
                    onSave = { title, content ->
                        noteViewModel.update(it.copy(title = title, content = content))
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
        
        composable(Screen.Quiz.route) {
            QuizScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
