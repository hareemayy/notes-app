# Technical Implementation Guide

## Table of Contents

1. [Project Setup](#project-setup)
2. [Notes CRUD with Room Database](#notes-crud-with-room-database)
3. [Quiz Feature](#quiz-feature)
4. [Light/Dark Mode Toggle](#lightdark-mode-toggle)

---

## Project Setup

### 1. Add Dependencies

**File: `gradle/libs.versions.toml`**

```toml
[versions]
room = "2.6.1"
lifecycleViewmodelCompose = "2.10.0"
navigationCompose = "2.8.5"
datastore = "1.1.1"

[libraries]
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
```

**File: `app/build.gradle.kts`**

```kotlin
plugins {
    id("com.google.devtools.ksp") version "2.0.21-1.0.28"
}

dependencies {
    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // ViewModel and Navigation
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    // DataStore
    implementation(libs.androidx.datastore.preferences)
}
```

---

## Notes CRUD with Room Database

### Step 1: Create Entity

**File: `data/Note.kt`**

```kotlin
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
```

**Key Points:**

- `@Entity` marks this as a Room database table
- `@PrimaryKey(autoGenerate = true)` auto-generates unique IDs
- `timestamp` automatically captures creation time

### Step 2: Create DAO (Data Access Object)

**File: `data/NoteDao.kt`**

```kotlin
@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)
}
```

**Key Points:**

- `Flow<List<Note>>` provides reactive updates
- `suspend` functions for async operations
- `OnConflictStrategy.REPLACE` handles duplicates

### Step 3: Create Database

**File: `data/NoteDatabase.kt`**

```kotlin
@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: NoteDatabase? = null

        fun getDatabase(context: Context): NoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoteDatabase::class.java,
                    "note_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

**Key Points:**

- Singleton pattern prevents multiple instances
- `@Volatile` ensures visibility across threads
- `synchronized` block for thread safety

### Step 4: Create Repository

**File: `data/NoteRepository.kt`**

```kotlin
class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun insert(note: Note) = noteDao.insertNote(note)
    suspend fun update(note: Note) = noteDao.updateNote(note)
    suspend fun delete(note: Note) = noteDao.deleteNote(note)
}
```

**Key Points:**

- Abstracts data source from ViewModel
- Exposes clean API for data operations

### Step 5: Create ViewModel

**File: `viewmodel/NoteViewModel.kt`**

```kotlin
class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository
    private val _allNotes = MutableStateFlow<List<Note>>(emptyList())
    val allNotes: StateFlow<List<Note>> = _allNotes.asStateFlow()

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)

        viewModelScope.launch {
            repository.allNotes.collect { notes ->
                _allNotes.value = notes
            }
        }
    }

    fun insert(note: Note) = viewModelScope.launch { repository.insert(note) }
    fun update(note: Note) = viewModelScope.launch { repository.update(note) }
    fun delete(note: Note) = viewModelScope.launch { repository.delete(note) }
}
```

**Key Points:**

- `AndroidViewModel` provides application context
- `StateFlow` for UI state management
- `viewModelScope` auto-cancels on ViewModel clear

### Step 6: Create UI Screens

**File: `ui/screens/NotesScreen.kt`**

```kotlin
@Composable
fun NotesScreen(
    notes: List<Note>,
    onAddNote: () -> Unit,
    onNoteClick: (Note) -> Unit,
    onDeleteNote: (Note) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("My Notes") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNote) {
                Icon(Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues)
        ) {
            items(notes, key = { it.id }) { note ->
                NoteItem(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onDelete = { onDeleteNote(note) }
                )
            }
        }
    }
}
```

**File: `ui/screens/AddEditNoteScreen.kt`**

```kotlin
@Composable
fun AddEditNoteScreen(
    note: Note? = null,
    onSave: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (note == null) "Add Note" else "Edit Note") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onSave(title, content) },
                        enabled = title.isNotBlank() && content.isNotBlank()
                    ) {
                        Icon(Icons.Default.Check, "Save")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") }
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") }
            )
        }
    }
}
```

**Key Points:**

- `remember` preserves state across recompositions
- `mutableStateOf` creates reactive state
- `key = { it.id }` optimizes LazyColumn performance

---

## Quiz Feature

### Step 1: Define Quiz Data Model

**File: `quiz/QuizData.kt`**

```kotlin
data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

object QuizData {
    val questions = listOf(
        QuizQuestion(
            question = "What is the capital of France?",
            options = listOf("London", "Berlin", "Paris", "Madrid"),
            correctAnswerIndex = 2
        ),
        // Add more questions...
    )
}
```

**Key Points:**

- Simple data class for questions
- `object` creates singleton for quiz data
- `correctAnswerIndex` stores answer position

### Step 2: Create Quiz State

**File: `viewmodel/QuizViewModel.kt`**

```kotlin
data class QuizState(
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val selectedAnswerIndex: Int? = null,
    val isAnswerChecked: Boolean = false,
    val isQuizComplete: Boolean = false
)

class QuizViewModel : ViewModel() {
    private val questions = QuizData.questions.shuffled()
    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()

    fun getCurrentQuestion() = questions[_quizState.value.currentQuestionIndex]
    fun getTotalQuestions() = questions.size

    fun selectAnswer(answerIndex: Int) {
        if (!_quizState.value.isAnswerChecked) {
            _quizState.value = _quizState.value.copy(selectedAnswerIndex = answerIndex)
        }
    }

    fun checkAnswer() {
        val state = _quizState.value
        if (state.selectedAnswerIndex != null && !state.isAnswerChecked) {
            val isCorrect = state.selectedAnswerIndex == getCurrentQuestion().correctAnswerIndex
            _quizState.value = state.copy(
                isAnswerChecked = true,
                score = if (isCorrect) state.score + 1 else state.score
            )
        }
    }

    fun nextQuestion() {
        val state = _quizState.value
        if (state.currentQuestionIndex < questions.size - 1) {
            _quizState.value = QuizState(
                currentQuestionIndex = state.currentQuestionIndex + 1,
                score = state.score
            )
        } else {
            _quizState.value = state.copy(isQuizComplete = true)
        }
    }

    fun resetQuiz() {
        _quizState.value = QuizState()
    }
}
```

**Key Points:**

- State holds all quiz progress
- `shuffled()` randomizes questions
- Immutable state updates with `copy()`

### Step 3: Create Quiz UI

**File: `ui/screens/QuizScreen.kt`**

```kotlin
@Composable
fun QuizScreen(onBack: () -> Unit, viewModel: QuizViewModel = viewModel()) {
    val quizState by viewModel.quizState.collectAsState()

    if (quizState.isQuizComplete) {
        QuizResultScreen(
            score = quizState.score,
            totalQuestions = viewModel.getTotalQuestions(),
            onRetry = { viewModel.resetQuiz() },
            onBack = onBack
        )
    } else {
        QuizQuestionScreen(viewModel, quizState)
    }
}

@Composable
fun QuizQuestionScreen(viewModel: QuizViewModel, quizState: QuizState) {
    val currentQuestion = viewModel.getCurrentQuestion()

    Column {
        // Progress indicator
        LinearProgressIndicator(
            progress = { (quizState.currentQuestionIndex + 1).toFloat() / viewModel.getTotalQuestions() }
        )

        // Question
        Text(text = currentQuestion.question)

        // Options
        currentQuestion.options.forEachIndexed { index, option ->
            OptionButton(
                text = option,
                isSelected = quizState.selectedAnswerIndex == index,
                isCorrect = index == currentQuestion.correctAnswerIndex,
                showResult = quizState.isAnswerChecked,
                onClick = { viewModel.selectAnswer(index) }
            )
        }

        // Action button
        Button(
            onClick = {
                if (quizState.isAnswerChecked) {
                    viewModel.nextQuestion()
                } else {
                    viewModel.checkAnswer()
                }
            },
            enabled = quizState.selectedAnswerIndex != null
        ) {
            Text(if (quizState.isAnswerChecked) "Next" else "Check Answer")
        }
    }
}

@Composable
fun OptionButton(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    showResult: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        !showResult && isSelected -> MaterialTheme.colorScheme.primaryContainer
        showResult && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
        showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface
    }

    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = backgroundColor),
        enabled = !showResult
    ) {
        Text(text)
    }
}
```

**Key Points:**

- Conditional rendering for quiz states
- Color feedback for answers (green/red)
- Progress tracking with LinearProgressIndicator
- Disabled buttons after answer check

---

## Light/Dark Mode Toggle

### Step 1: Create Preferences Manager

**File: `data/PreferencesManager.kt`**

```kotlin
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {
    companion object {
        private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DARK_THEME_KEY] ?: false
        }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_THEME_KEY] = isDark
        }
    }
}
```

**Key Points:**

- DataStore for persistent preferences
- `Flow` for reactive theme changes
- Default to light theme if not set

### Step 2: Update Theme

**File: `ui/theme/Theme.kt`**

```kotlin
@Composable
fun NotesAppKotlinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

**Key Points:**

- `darkTheme` parameter controls theme
- Dynamic colors on Android 12+
- Fallback to static color schemes

### Step 3: Implement Theme Toggle in UI

**File: `ui/screens/NotesScreen.kt`**

```kotlin
@Composable
fun NotesScreen(
    // ... other parameters
    onThemeToggle: () -> Unit,
    isDarkTheme: Boolean
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Notes") },
                actions = {
                    IconButton(onClick = onThemeToggle) {
                        Icon(
                            imageVector = if (isDarkTheme) {
                                Icons.Filled.Brightness7  // Sun icon for dark mode
                            } else {
                                Icons.Filled.Brightness4  // Moon icon for light mode
                            },
                            contentDescription = if (isDarkTheme)
                                "Switch to light mode"
                            else
                                "Switch to dark mode"
                        )
                    }
                }
            )
        }
    ) { /* ... */ }
}
```

### Step 4: Connect in MainActivity

**File: `MainActivity.kt`**

```kotlin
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
```

**Key Points:**

- `collectAsState(initial = false)` collects Flow as Compose state
- `rememberCoroutineScope()` for launching coroutines
- Theme updates trigger recomposition
- Preference persists across app restarts

---

## Navigation Setup

**File: `navigation/Screen.kt`**

```kotlin
sealed class Screen(val route: String) {
    object Notes : Screen("notes")
    object AddNote : Screen("add_note")
    object EditNote : Screen("edit_note/{noteId}") {
        fun createRoute(noteId: Int) = "edit_note/$noteId"
    }
    object Quiz : Screen("quiz")
}
```

**File: `navigation/NavGraph.kt`**

```kotlin
@Composable
fun NavGraph(
    navController: NavHostController,
    noteViewModel: NoteViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    val notes by noteViewModel.allNotes.collectAsState()

    NavHost(navController = navController, startDestination = Screen.Notes.route) {
        composable(Screen.Notes.route) {
            NotesScreen(
                notes = notes,
                onAddNote = { navController.navigate(Screen.AddNote.route) },
                onNoteClick = { note -> navController.navigate(Screen.EditNote.createRoute(note.id)) },
                onDeleteNote = { noteViewModel.delete(it) },
                onQuizClick = { navController.navigate(Screen.Quiz.route) },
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
                onBack = { navController.popBackStack() }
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
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Quiz.route) {
            QuizScreen(onBack = { navController.popBackStack() })
        }
    }
}
```

**Key Points:**

- Sealed classes for type-safe routes
- `navArgument` for passing data
- `popBackStack()` for back navigation
- Shared ViewModel across navigation

---

## Best Practices Summary

### Room Database

- Always use `suspend` for write operations
- Use `Flow` for reactive reads
- Implement Repository pattern
- Use singleton for database instance

### State Management

- `StateFlow` for ViewModel state
- `collectAsState()` to observe in Composable
- Immutable state updates with `copy()`
- `viewModelScope` for coroutines

### Compose UI

- Hoist state to ViewModel
- Use `remember` for UI state
- `key` parameter in `items()` for performance
- Conditional rendering for different states

### DataStore

- Use for simple key-value preferences
- Emit `Flow` for reactive updates
- Always provide default values
- Coroutines for write operations

### Navigation

- Type-safe routes with sealed classes
- Share ViewModels when needed
- Handle back stack properly
- Pass minimal data through navigation
