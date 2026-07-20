package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.NotesRepository
import com.example.ui.notes.NotesApp
import com.example.ui.notes.NotesViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create scope for background database callbacks
        val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        // Instantiate database & repository singletons
        val database = AppDatabase.getDatabase(applicationContext, dbScope)
        val repository = NotesRepository(applicationContext, database)

        // Build ViewModel using custom Provider Factory
        val viewModelFactory = NotesViewModel.Factory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[NotesViewModel::class.java]

        setContent {
            NotesApp(viewModel = viewModel)
        }
    }
}
