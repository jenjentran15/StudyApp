package com.example.studysession

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.studysession.data.repository.FirebaseRepository
import com.example.studysession.ui.navigation.StudyNavGraph
//import com.example.studysession.ui.navigation.StudyNavGraph
import com.example.studysession.ui.theme.StudySessionTheme

class MainActivity : ComponentActivity() {
    private lateinit var repository: FirebaseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = FirebaseRepository()

        setContent {
            StudySessionTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    StudyNavGraph(
                        navController = navController,
                        repository = repository
                    )
                }
            }
        }
    }
}