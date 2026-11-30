package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BaghlanDatabase
import com.example.data.BaghlanRepository
import com.example.data.UserPreferencesRepository
import com.example.ui.BaghlanPayApp
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.BaghlanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = BaghlanDatabase.getInstance(applicationContext)
        val prefsRepo = UserPreferencesRepository(applicationContext)
        val repository = BaghlanRepository(db.baghlanDao(), prefsRepo)

        setContent {
            val viewModel: BaghlanViewModel = viewModel(
                factory = BaghlanViewModel.Factory(repository)
            )
            val adminViewModel: AdminViewModel = viewModel(
                factory = AdminViewModel.Factory(db.baghlanDao())
            )
            BaghlanPayApp(
                viewModel = viewModel,
                adminViewModel = adminViewModel
            )
        }
    }
}
