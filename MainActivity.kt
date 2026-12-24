package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.local.AppDatabase
import com.example.data.repository.ReportRepository
import com.example.ui.ReportScreen
import com.example.ui.ReportViewModel
import com.example.ui.ReportViewModelFactory
import com.example.ui.theme.HisobotJadvaliTheme

class MainActivity : ComponentActivity() {

    private val reportViewModel: ReportViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val repository = ReportRepository(db)
        ReportViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HisobotJadvaliTheme {
                ReportScreen(viewModel = reportViewModel)
            }
        }
    }
}
