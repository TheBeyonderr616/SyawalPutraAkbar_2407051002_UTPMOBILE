package com.tugas.syawalputraakbar_2407051002_utpmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
data class PetTask(
    val id: Int,
    val title: String,
    val description: String,
    val iconRes: Int,
    var status: String = "Not Done"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFFFBE6)
                ) {
                    PetCareApp()
                }
            }
        }
    }
}

@Composable
fun PetCareApp() {
    val tasks = remember {
        mutableStateListOf(
            PetTask(1, "Feed Pet", "Give healthy food", R.drawable.pet_food),
            PetTask(2, "Walk Pet", "A 30-minute walk in the park helps keep your pet fit and happy.", R.drawable.pet_walking),
            PetTask(3, "Bath Pet", "Keep them clean and fresh", R.drawable.pet_bath),
            PetTask(4, "Vaccination", "Checkup & Shots for health", R.drawable.pet_vaccine)
        )
    }

    var selectedTask by remember { mutableStateOf<PetTask?>(null) }
    var isBuffering by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        if (isBuffering) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFE8D9FF))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Memproses data...")
            }
        } else if (selectedTask == null) {
            Column {
                HeaderSection()
                LazyColumn(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(tasks) { task ->
                        TaskItemCard(task = task, onClick = {
                            scope.launch {
                                isBuffering = true
                                delay(1500)
                                isBuffering = false
                                selectedTask = task
                            }
                        })
                    }
                }
            }
        } else {
            DetailPetScreen(
                task = selectedTask!!,
                onBack = { selectedTask = null }
            )
        }
    }
}

@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(Color(0xFFE8D9FF)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Pet Care Reminder",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333)
        )
    }
}

@Composable
fun TaskItemCard(task: PetTask, onClick: () -> Unit) {
    val isDone = task.status == "Done"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) Color(0xFFE8D9FF) else Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = task.iconRes),
                contentDescription = null,
                modifier = Modifier.size(50.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = task.description, color = Color.Gray, fontSize = 14.sp, maxLines = 1)
            }
            Icon(
                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isDone) Color(0xFFFFB347) else Color.LightGray
            )
        }
    }
}

@Composable
fun DetailPetScreen(task: PetTask, onBack: () -> Unit) {
    var statusText by remember { mutableStateOf(task.status) }
    val isDone = statusText == "Done"

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text("Task Detail", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        },
        bottomBar = {
            Button(
                onClick = {
                    statusText = if (isDone) "Not Done" else "Done"
                    task.status = statusText
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB347)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isDone) "Mark as Not Done" else "Mark as Done", fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFFFFBE6)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Card(
                modifier = Modifier.size(180.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8D9FF))
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = task.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(120.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(task.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

            Surface(
                color = Color(0xFFE8D9FF),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Text(
                    text = "Status: $statusText",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6200EE)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = task.description,
                modifier = Modifier.padding(horizontal = 40.dp),
                textAlign = TextAlign.Center,
                color = Color.DarkGray,
                lineHeight = 22.sp
            )
        }
    }
}