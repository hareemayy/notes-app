# Notes App with Quiz - Kotlin & Jetpack Compose

A fully-functional notes application built with Kotlin and Jetpack Compose that includes:

- ✅ CRUD operations for notes
- ✅ Local persistence using Room Database
- ✅ Built-in quiz feature with predefined questions
- ✅ Light/Dark theme toggle
- ✅ Modern Material 3 UI

## Features

### Notes Management

- **Create Notes**: Add new notes with title and content
- **Read Notes**: View all your notes in a scrollable list
- **Update Notes**: Edit existing notes by tapping on them
- **Delete Notes**: Remove notes with a single tap on the delete icon
- **Persistent Storage**: All notes are saved locally using Room Database

### Quiz Feature

- 8 predefined questions covering various topics
- Multiple-choice format with 4 options per question
- Instant feedback on selected answers
- Color-coded results (green for correct, red for incorrect)
- Final score display with percentage
- Option to retry the quiz

### Theme Customization

- Toggle between Light and Dark modes
- Theme preference is saved and persists across app restarts
- Uses Material 3 dynamic theming

## Architecture

The app follows modern Android development practices:

- **MVVM Architecture**: Separation of concerns with ViewModel layer
- **Jetpack Compose**: Declarative UI framework
- **Room Database**: Local data persistence
- **Navigation Component**: Screen navigation
- **DataStore**: Theme preference storage
- **Kotlin Coroutines & Flow**: Asynchronous data handling

## Project Structure

```
app/src/main/java/com/hareem/notes/
├── data/
│   ├── Note.kt                  # Note entity
│   ├── NoteDao.kt              # Database access object
│   ├── NoteDatabase.kt         # Room database
│   ├── NoteRepository.kt       # Data repository
│   └── PreferencesManager.kt   # Theme preferences
├── navigation/
│   ├── NavGraph.kt             # Navigation setup
│   └── Screen.kt               # Screen routes
├── quiz/
│   └── QuizData.kt             # Quiz questions and data
├── ui/
│   ├── screens/
│   │   ├── AddEditNoteScreen.kt    # Add/Edit note UI
│   │   ├── NotesScreen.kt          # Notes list UI
│   │   └── QuizScreen.kt           # Quiz UI
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── viewmodel/
│   ├── NoteViewModel.kt        # Notes business logic
│   └── QuizViewModel.kt        # Quiz business logic
└── MainActivity.kt             # Entry point
```

## How to Build and Run

1. **Clone the repository** (or open the project in Android Studio)

2. **Sync Gradle**: The project will automatically download all required dependencies

3. **Build the project**:

   - Click Build > Make Project
   - Or press Ctrl+F9 (Windows/Linux) or Cmd+F9 (Mac)

4. **Run on emulator or device**:
   - Click Run > Run 'app'
   - Or press Shift+F10 (Windows/Linux) or Ctrl+R (Mac)

## Dependencies

The app uses the following key dependencies:

- **Jetpack Compose**: UI toolkit
- **Room**: 2.6.1 - Local database
- **Navigation Compose**: 2.8.5 - Navigation
- **ViewModel Compose**: 2.10.0 - State management
- **DataStore Preferences**: 1.1.1 - Preference storage
- **Material 3**: Latest - UI components

## Usage Guide

### Managing Notes

1. **Add a Note**:

   - Tap the floating '+' button on the main screen
   - Enter a title and content
   - Tap the checkmark to save

2. **Edit a Note**:

   - Tap on any note in the list
   - Modify the title or content
   - Tap the checkmark to save changes

3. **Delete a Note**:
   - Tap the red trash icon on any note card

### Taking the Quiz

1. Tap the "Quiz" button in the top app bar
2. Read each question and select an answer
3. Tap "Check Answer" to see if you're correct
4. Tap "Next" to move to the next question
5. View your final score when complete
6. Tap "Try Again" to retake the quiz or "Back to Notes" to return

### Changing Theme

- Tap the theme toggle icon (sun/moon) in the top app bar
- The theme will switch immediately and the preference is saved

## Quiz Questions

The app includes 8 questions covering:

- Geography
- Technology & Programming
- General Knowledge
- History
- Science

Questions are shuffled each time you start a new quiz session.

## Technical Highlights

- **Type-safe Navigation**: Using sealed classes for routes
- **State Management**: StateFlow and Compose State
- **Reactive UI**: Automatic updates when data changes
- **Lifecycle Aware**: Proper handling of configuration changes
- **Material Design**: Follows Material 3 guidelines
- **Edge-to-Edge**: Modern full-screen experience

## Future Enhancements

Potential improvements:

- Search functionality for notes
- Categories/tags for notes
- Export/import notes
- More quiz categories
- Custom quiz creation
- Note sharing

## License

This project is created for educational purposes.
