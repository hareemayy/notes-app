package com.hareem.notes.navigation

sealed class Screen(val route: String) {
    object Notes : Screen("notes")
    object AddNote : Screen("add_note")
    object EditNote : Screen("edit_note/{noteId}") {
        fun createRoute(noteId: Int) = "edit_note/$noteId"
    }
    object Quiz : Screen("quiz")
}
