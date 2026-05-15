package com.rohit.shaalevikas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.rohit.shaalevikas.ui.theme.MyApplicationTheme

data class Need(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val costEstimate: Int = 0,
    val amountPledged: Int = 0,
    val status: String = "active",
    val beforePhotoUrl: String? = null,
    val afterPhotoUrl: String? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val auth = FirebaseAuth.getInstance()
    var screen by remember { mutableStateOf("splash") }
    var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }
    var selectedNeed by remember { mutableStateOf<Need?>(null) }

    when (screen) {
        "splash" -> SplashScreen(onFinished = { screen = "dashboard" })
        "login" -> LoginScreen(
            onLoginSuccess = { isLoggedIn = true; screen = "admin" },
            onBack = { screen = "dashboard" }
        )
        "admin" -> {
            if (isLoggedIn) AdminScreen(onBack = { screen = "dashboard" })
            else screen = "login"
        }
        "halloffame" -> HallOfFameScreen(onBack = { screen = "dashboard" })
        "impact" -> selectedNeed?.let {
            ImpactPhotoScreen(need = it, onBack = { screen = "dashboard" })
        }
        else -> NeedsDashboard(
            onAdminClick = { if (isLoggedIn) screen = "admin" else screen = "login" },
            onHallOfFameClick = { screen = "halloffame" },
            onImpactClick = { need -> selectedNeed = need; screen = "impact" },
            isLoggedIn = isLoggedIn,
            onLogout = { auth.signOut(); isLoggedIn = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeedsDashboard(
    onAdminClick: () -> Unit,
    onHallOfFameClick: () -> Unit,
    onImpactClick: (Need) -> Unit,
    isLoggedIn: Boolean,
    onLogout: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    var needs by remember { mutableStateOf<List<Need>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        db.collection("needs")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                needs = snapshot.documents.map { doc ->
                    Need(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        costEstimate = (doc.getLong("costEstimate") ?: 0L).toInt(),
                        amountPledged = (doc.getLong("amountPledged") ?: 0L).toInt(),
                        status = doc.getString("status") ?: "active",
                        beforePhotoUrl = doc.getString("beforePhotoUrl"),
                        afterPhotoUrl = doc.getString("afterPhotoUrl")
                    )
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Shaale-Vikas", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Govt. Higher Primary School, Anekal",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onHallOfFameClick) {
                        Text("Fame", color = Color.White)
                    }
                    if (isLoggedIn) {
                        TextButton(onClick = onLogout) {
                            Text("Logout", color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                    TextButton(onClick = onAdminClick) {
                        Text("Admin", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1D9E75),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF1D9E75))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    StatsRow(
                        active = needs.count { it.status != "fulfilled" },
                        fulfilled = needs.count { it.status == "fulfilled" },
                        donors = 12
                    )
                }
                items(needs) { need ->
                    NeedCard(need = need, db = db, onImpactClick = onImpactClick)
                }
            }
        }
    }
}

@Composable
fun StatsRow(active: Int, fulfilled: Int, donors: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard("Active", active.toString(), Modifier.weight(1f))
        StatCard("Donors", donors.toString(), Modifier.weight(1f))
        StatCard("Fulfilled", fulfilled.toString(), Modifier.weight(1f))
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE1F5EE))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F6E56))
            Text(label, fontSize = 11.sp, color = Color(0xFF0F6E56))
        }
    }
}

@Composable
fun NeedCard(need: Need, db: FirebaseFirestore, onImpactClick: (Need) -> Unit) {
    val progress = if (need.costEstimate > 0)
        need.amountPledged.toFloat() / need.costEstimate.toFloat()
    else 0f

    var pledged by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    val progressColor = when (need.status) {
        "urgent"    -> Color(0xFFD85A30)
        "fulfilled" -> Color(0xFF639922)
        else        -> Color(0xFF1D9E75)
    }
    val badgeColor = when (need.status) {
        "urgent"    -> Color(0xFFFAECE7)
        "fulfilled" -> Color(0xFFEAF3DE)
        else        -> Color(0xFFE1F5EE)
    }
    val badgeTextColor = when (need.status) {
        "urgent"    -> Color(0xFF993C1D)
        "fulfilled" -> Color(0xFF3B6D11)
        else        -> Color(0xFF0F6E56)
    }
    val badgeText = when (need.status) {
        "urgent"    -> "Urgent"
        "fulfilled" -> "Fulfilled"
        else        -> "Active"
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirm Pledge") },
            text = { Text("Do you want to pledge support for \"${need.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    db.collection("pledges").add(hashMapOf(
                        "needId" to need.id,
                        "donorName" to "Anonymous Donor",
                        "amount" to 500,
                        "timestamp" to com.google.firebase.Timestamp.now()
                    ))
                    db.collection("needs").document(need.id)
                        .update("amountPledged", need.amountPledged + 500)
                    pledged = true
                    showDialog = false
                }) { Text("Yes, Pledge!", color = Color(0xFF1D9E75)) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    need.title, fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = badgeColor, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        badgeText, fontSize = 11.sp, color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                need.description, fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Rs. ${need.amountPledged} raised", fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    "${(progress * 100).toInt()}%", fontSize = 12.sp,
                    fontWeight = FontWeight.Medium, color = progressColor
                )
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = progressColor,
                trackColor = Color(0xFFE0E0E0)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    if (need.status == "fulfilled") onImpactClick(need)
                    else showDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (pledged) Color(0xFF639922) else progressColor
                )
            ) {
                Text(when {
                    need.status == "fulfilled" -> "View Impact Photos"
                    pledged -> "Pledged!"
                    else -> "Pledge Support"
                })
            }
        }
    }
}