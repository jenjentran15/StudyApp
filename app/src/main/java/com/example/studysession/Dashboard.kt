package com.example.studysession.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studysession.data.model.StudySession
import com.example.studysession.data.model.Subject
import com.example.studysession.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardUiState(
    val subjects: List<Subject> = emptyList(),
    val recentSessions: List<StudySession> = emptyList(),
    val weeklyStudyTime: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class DashboardViewModel(
    private val repository: FirebaseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val weekStart = calendar.timeInMillis

                combine(
                    repository.getAllSubjects(),
                    repository.getAllStudySessions(),
                    repository.getTotalStudyTimeSince(weekStart)
                ) { subjects, sessions, weeklyTime ->
                    DashboardUiState(
                        subjects = subjects,
                        recentSessions = sessions.take(5),
                        weeklyStudyTime = weeklyTime,
                        isLoading = false
                    )
                }.catch { exception ->
                    _uiState.value = DashboardUiState(
                        isLoading = false,
                        error = exception.message ?: "Unknown error occurred"
                    )
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = DashboardUiState(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun refreshData() {
        _uiState.value = DashboardUiState(isLoading = true)
        loadDashboardData()
    }
}