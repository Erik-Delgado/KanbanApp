package com.delgadosoft.kanbanapp.feature.schedule

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
private val dayLabel = DateTimeFormatter.ofPattern("EEE")     // Mon, Tue…
@RequiresApi(Build.VERSION_CODES.O)
private val monthDay   = DateTimeFormatter.ofPattern("MMM d") // Sep 4

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeekScreen(onDayClick: (String) -> Unit) {
    val today = LocalDate.now()
    val next7 = (0..6).map { today.plusDays(it.toLong()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Next 7 days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(next7) { date ->
                DaySquare(
                    labelTop = date.format(dayLabel),
                    labelBottom = date.format(monthDay),
                    onClick = { onDayClick(date.toString()) } // ISO: yyyy-MM-dd
                )
            }
        }
    }
}

@Composable
private fun DaySquare(labelTop: String, labelBottom: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.size(110.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(labelTop, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            Text(labelBottom, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}