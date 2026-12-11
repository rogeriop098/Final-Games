package com.example.fittrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fittrack.data.FitTrackRepository
import com.example.fittrack.data.local.FitTrackDatabase
import com.example.fittrack.navigation.AppNavigation
import com.example.fittrack.viewmodel.TreinoViewModel
import com.example.fittrack.viewmodel.TreinoViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = FitTrackDatabase.getInstance(applicationContext)
        val repository = FitTrackRepository(database, applicationContext)
        val factory = TreinoViewModelFactory(repository)

        setContent {
            val viewModel: TreinoViewModel = viewModel(
                factory = factory
            )

            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                AppNavigation(viewModel = viewModel)
            }
        }
    }

}