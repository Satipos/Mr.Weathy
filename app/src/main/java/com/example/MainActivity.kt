package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.ui.DashboardScreen
import com.example.ui.WeahtyViewModel
import com.example.ui.WeahtyViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Build Room DB v1
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "mr_weahty_game_db_v1"
        )
        .fallbackToDestructiveMigration()
        .build()

        setContent {
            MyApplicationTheme {
                val viewModel: WeahtyViewModel = viewModel(
                    factory = WeahtyViewModelFactory(
                        application = application,
                        gameDao = db.gameDao()
                    )
                )
                DashboardScreen(viewModel = viewModel)
            }
        }
    }
}
