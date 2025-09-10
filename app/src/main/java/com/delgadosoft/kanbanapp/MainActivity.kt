package com.delgadosoft.kanbanapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.time.LocalDate
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.delgadosoft.kanbanapp.ui.theme.KanbanAppTheme
import com.delgadosoft.kanbanapp.feature.schedule.WeekScreen
import com.delgadosoft.kanbanapp.feature.schedule.DayScreen

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {
                AppNav()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNav(){
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "week"){
        composable("week"){
            WeekScreen(
                onDayClick = { dateStr -> nav.navigate("day/$dateStr") }
            )
        }
        composable("day/{date}"){ backStackEntry ->
            val date = backStackEntry.arguments?.getString("date") ?: LocalDate.now().toString()
            DayScreen(dateIso = date)
        }
    }
}