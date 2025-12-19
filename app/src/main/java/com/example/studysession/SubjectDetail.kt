package com.example.studysession.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studysession.data.model.StudySession
import com.example.studysession.data.model.Subject
import com.example.studysession.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SubjectDetailUiState(
    val subject: Subject? = null,
    val sessions: List<StudySession> = emptyList(),
    val totalStudyTime: Int = 0,
    val averageRating: Float = 0f,
    val isLoading: Boolean = true,
    val error: String? = null
)

class SubjectDetailViewModel(
    private val repository: FirebaseRepository,
    private val subjectId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubjectDetailUiState())
    val uiState: StateFlow<SubjectDetailUiState> = _uiState.asStateFlow()

    init {
        loadSubjectDetails()
    }

    private fun loadSubjectDetails() {
        viewModelScope.launch {
            try {
                combine(
                    repository.getSubjectById(subjectId),
                    repository.getSessionsBySubject(subjectId),
                    repository.getTotalStudyTimeForSubject(subjectId)
                ) { subject, sessions, totalTime ->
                    val avgRating = if (sessions.isNotEmpty()) {
                        sessions.map { it.rating }.average().toFloat()
                    } else {
                        0f
                    }

                    SubjectDetailUiState(
                        subject = subject,
                        sessions = sessions,
                        totalStudyTime = totalTime,
                        averageRating = avgRating,
                        isLoading = false
                    )
                }.catch { exception ->
                    _uiState.value = SubjectDetailUiState(
                        isLoading = false,
                        error = exception.message ?: "Unknown error occurred"
                    )
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = SubjectDetailUiState(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun deleteSession(session: StudySession) {
        viewModelScope.launch {
            try {
                repository.deleteSession(session)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to delete session: ${e.message}"
                )
            }
        }
    }

    fun refreshData() {
        loadSubjectDetails()
    }
}