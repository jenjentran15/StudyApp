package com.example.studysession.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studysession.data.model.Subject
import com.example.studysession.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubjectScreen(
    repository: FirebaseRepository,
    onNavigateBack: () -> Unit,
    onSubjectAdded: () -> Unit
) {
    val viewModel: AddSubjectViewModel = viewModel(
        factory = AddSubjectViewModelFactory(repository)
    )

    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#6200EE") }
    var description by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            onSubjectAdded()
        }
    }

    // error message
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Subject") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = if (it.isBlank()) "Subject name is required" else null
                },
                label = { Text("Subject Name *") },
                placeholder = { Text("ex: Mobile Development") },
                isError = nameError != null,
                supportingText = {
                    if (nameError != null) {
                        Text(
                            text = nameError!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // color
            Text(
                text = "Choose Color",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            ColorPickerGrid(
                selectedColor = selectedColor,
                onColorSelected = { selectedColor = it }
            )

            // description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (Optional)") },
                placeholder = { Text("ex: CPSC 411 Android Development") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                minLines = 2
            )

            // semester
            OutlinedTextField(
                value = semester,
                onValueChange = { semester = it },
                label = { Text("Semester ") },
                placeholder = { Text("Fall 2025") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // save Button
            Button(
                onClick = {

                    if (name.isBlank()) {
                        nameError = "Subject name is required"
                        return@Button
                    }

                    val subject = Subject(
                        name = name.trim(),
                        color = selectedColor,
                        description = description.trim(),
                        semester = semester.trim()
                    )

                    scope.launch {
                        viewModel.addSubject(subject)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Subject", style = MaterialTheme.typography.titleMedium)
                }
            }

            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text("Cancel")
            }
        }
    }
}

@Composable
private fun ColorPickerGrid(
    selectedColor: String,
    onColorSelected: (String) -> Unit
) {
    val colors = listOf(
        "#6200EE" to "Purple",
        "#FF6B6B" to "Red",
        "#4ECDC4" to "Teal",
        "#45B7D1" to "Blue",
        "#FFA07A" to "Orange",
        "#98D8C8" to "Mint",
        "#F7DC6F" to "Yellow",
        "#BB8FCE" to "Lavender"
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.height(120.dp)
    ) {
        items(colors) { (colorHex, colorName) ->
            ColorOption(
                colorHex = colorHex,
                colorName = colorName,
                isSelected = colorHex == selectedColor,
                onClick = { onColorSelected(colorHex) }
            )
        }
    }
}

@Composable
private fun ColorOption(
    colorHex: String,
    colorName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color(android.graphics.Color.parseColor(colorHex)))
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSubjectScreen(
    repository: FirebaseRepository,
    subjectId: String,
    onNavigateBack: () -> Unit,
    onSubjectUpdated: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Subject") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Edit Subject Screen", style = MaterialTheme.typography.headlineMedium)
                Text("Subject ID: $subjectId")
                Text("TODO: Load and edit subject data")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudySessionScreen(
    repository: FirebaseRepository,
    preSelectedSubjectId: String? = null,
    onNavigateBack: () -> Unit,
    onSessionAdded: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Study Session") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Add Study Session Screen", style = MaterialTheme.typography.headlineMedium)
                preSelectedSubjectId?.let { Text("Pre-selected: $it") }
                Text("TODO: Implement form for logging study sessions")
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStudySessionScreen(
    repository: FirebaseRepository,
    subjectId: String,
    sessionId: String,
    onNavigateBack: () -> Unit,
    onSessionUpdated: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Study Session") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Edit Study Session Screen", style = MaterialTheme.typography.headlineMedium)
                Text("Session ID: $sessionId")
                Text("TODO: Load and edit session data")
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    repository: FirebaseRepository,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Statistics Screen", style = MaterialTheme.typography.headlineMedium)
                Text("TODO: Implement charts and analytics")
            }
        }
    }
}

class AddSubjectViewModel(
    private val repository: FirebaseRepository
) : androidx.lifecycle.ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    suspend fun addSubject(subject: Subject) {
        _isLoading.value = true
        _errorMessage.value = null

        try {
            repository.insertSubject(subject)
            _successMessage.value = "Subject added successfully!"
        } catch (e: Exception) {
            _errorMessage.value = "Failed to add subject: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
class AddSubjectViewModelFactory(
    private val repository: FirebaseRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddSubjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddSubjectViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}