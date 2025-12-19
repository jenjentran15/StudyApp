package com.example.studysession.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studysession.data.model.Subject
import com.example.studysession.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SubjectWithStats(
    val subject: Subject,
    val totalStudyTime: Int
)

data class SubjectListUiState(
    val subjects: List<SubjectWithStats> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class SubjectListViewModel(
    private val repository: FirebaseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubjectListUiState())
    val uiState: StateFlow<SubjectListUiState> = _uiState.asStateFlow()

    init {
        loadSubjects()
    }

    private fun loadSubjects() {
        viewModelScope.launch {
            try {
                repository.getAllSubjects()
                    .map { subjects ->
                        subjects.map { subject ->
                            val totalTime = repository.getTotalStudyTimeForSubject(subject.id)
                                .firstOrNull() ?: 0
                            SubjectWithStats(subject, totalTime)
                        }
                    }
                    .catch { exception ->
                        _uiState.value = SubjectListUiState(
                            isLoading = false,
                            error = exception.message ?: "Unknown error occurred"
                        )
                    }
                    .collect { subjectsWithStats ->
                        _uiState.value = SubjectListUiState(
                            subjects = subjectsWithStats,
                            isLoading = false
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = SubjectListUiState(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            try {
                repository.deleteSubject(subject)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to delete subject: ${e.message}"
                )
            }
        }
    }

    fun refreshData() {
        loadSubjects()
    }
}