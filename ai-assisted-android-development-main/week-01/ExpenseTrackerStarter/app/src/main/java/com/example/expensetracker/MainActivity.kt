package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import com.example.expensetracker.data.DiaryPreferences
import com.example.expensetracker.data.SharedPreferencesMemoryRepository
import com.example.expensetracker.ui.diary.DiaryApp
import com.example.expensetracker.ui.diary.DiaryListViewModel
import com.example.expensetracker.ui.diary.MemoryFormViewModel

class MainActivity : ComponentActivity() {

    private val repository by lazy { SharedPreferencesMemoryRepository(applicationContext) }
    private val preferences by lazy { DiaryPreferences(applicationContext) }
    private val listViewModel by viewModels<DiaryListViewModel> {
        DiaryListViewModel.factory(repository, preferences)
    }
    private val formViewModel by viewModels<MemoryFormViewModel> {
        MemoryFormViewModel.factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val list = listViewModel
        val form = formViewModel
        val systemBars = WindowCompat.getInsetsController(window, window.decorView)
        setContent {
            DiaryApp(list, form) { darkTheme ->
                systemBars.isAppearanceLightStatusBars = !darkTheme
                systemBars.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
}
