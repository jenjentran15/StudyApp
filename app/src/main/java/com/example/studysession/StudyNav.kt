package com.example.studysession.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.studysession.data.repository.FirebaseRepository
import com.example.studysession.ui.screens.DashboardScreen
import com.example.studysession.ui.screens.SubjectListScreen
import com.example.studysession.ui.screens.SubjectDetailScreen
import com.example.studysession.AddSubjectScreen
import com.example.studysession.EditSubjectScreen
import com.example.studysession.AddStudySessionScreen
import com.example.studysession.StatisticsScreen
import com.example.studysession.ui.screens.EditStudySessionScreen

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object SubjectList : Screen("subject_list")
    object SubjectDetail : Screen("subject_detail/{subjectId}") {
        fun createRoute(subjectId: String) = "subject_detail/$subjectId"
    }
    object AddSubject : Screen("add_subject")
    object EditSubject : Screen("edit_subject/{subjectId}") {
        fun createRoute(subjectId: String) = "edit_subject/$subjectId"
    }
    object AddStudySession : Screen("add_study_session?subjectId={subjectId}") {
        fun createRoute(subjectId: String? = null) =
            if (subjectId != null) "add_study_session?subjectId=$subjectId"
            else "add_study_session"
    }
    object EditStudySession : Screen("edit_study_session/{subjectId}/{sessionId}") {
        fun createRoute(subjectId: String, sessionId: String) = "edit_study_session/$subjectId/$sessionId"
    }
    object Statistics : Screen("statistics")
}

@Composable
fun StudyNavGraph(
    navController: NavHostController,
    repository: FirebaseRepository
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        // DASHBOARD SCREEN (Complete)
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                repository = repository,
                onNavigateToSubjects = {
                    navController.navigate(Screen.SubjectList.route)
                },
                onNavigateToSubjectDetail = { subjectId ->
                    navController.navigate(Screen.SubjectDetail.createRoute(subjectId))
                },
                onNavigateToStatistics = {
                    navController.navigate(Screen.Statistics.route)
                }
            )
        }
        composable(Screen.SubjectList.route) {
            SubjectListScreen(
                repository = repository,
                onNavigateToSubjectDetail = { subjectId ->
                    navController.navigate(Screen.SubjectDetail.createRoute(subjectId))
                },
                onNavigateToAddSubject = {
                    navController.navigate(Screen.AddSubject.route)
                },
                onNavigateToEditSubject = { subjectId ->
                    navController.navigate(Screen.EditSubject.createRoute(subjectId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = Screen.SubjectDetail.route,
            arguments = listOf(
                navArgument("subjectId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            SubjectDetailScreen(
                repository = repository,
                subjectId = subjectId,
                onNavigateToAddSession = {
                    navController.navigate(Screen.AddStudySession.createRoute(subjectId))
                },
                onNavigateToEditSubject = {
                    navController.navigate(Screen.EditSubject.createRoute(subjectId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.AddSubject.route) {
            AddSubjectScreen(
                repository = repository,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSubjectAdded = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = Screen.EditSubject.route,
            arguments = listOf(
                navArgument("subjectId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            EditSubjectScreen(
                repository = repository,
                subjectId = subjectId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSubjectUpdated = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = Screen.AddStudySession.route,
            arguments = listOf(
                navArgument("subjectId") {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId")

            AddStudySessionScreen(
                repository = repository,
                preSelectedSubjectId = if (subjectId.isNullOrEmpty()) null else subjectId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSessionAdded = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = Screen.EditStudySession.route,
            arguments = listOf(
                navArgument("subjectId") { type = NavType.StringType },
                navArgument("sessionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            EditStudySessionScreen(
                repository = repository,
                subjectId = subjectId,
                sessionId = sessionId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSessionUpdated = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Statistics.route) {
            StatisticsScreen(
                repository = repository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}