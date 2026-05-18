package com.rohit.shaalevikas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.rohit.shaalevikas.ui.theme.MyApplicationTheme

// ── Indian Flag Color Palette ──────────────────────────────
val Saffron        = Color(0xFFFF9933)
val SaffronLight   = Color(0xFFFFF3E0)
val SaffronDark    = Color(0xFFE65100)
val FlagGreen      = Color(0xFF138808)
val FlagGreenLight = Color(0xFFE8F5E9)
val FlagGreenDark  = Color(0xFF0A5C05)
val NavyBlue       = Color(0xFF000080)
val NavyLight      = Color(0xFFE8EAF6)
val PureWhite      = Color(0xFFFFFFFF)
val OffWhite       = Color(0xFFF9F9F9)
val CardBg         = Color(0xFFFFFFFF)
val TextDark       = Color(0xFF1A1A2E)
val TextMuted      = Color(0xFF6B7280)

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
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Saffron
                ) {
                    AppRoot()
                }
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
            onLoginSuccess = { isLoggedIn = true; screen = "dashboard" },
            onBack = { screen = "dashboard" }
        )
        "admin" -> {
            if (isLoggedIn) AdminScreen(onBack = { screen = "dashboard" })
            else screen = "login"
        }
        "impact" -> selectedNeed?.let {
            ImpactPhotoScreen(need = it, onBack = { screen = "dashboard" })
        }
        else -> MainScaffold(
            onImpactClick = { need -> selectedNeed = need; screen = "impact" },
            onAdminClick = { screen = "admin" },
            isLoggedIn = isLoggedIn,
            onLogout = { auth.signOut(); isLoggedIn = false },
            onLoginScreenOpen = { screen = "login" }
        )
    }
}

@Composable
fun MainScaffold(
    onImpactClick: (Need) -> Unit,
    onAdminClick: () -> Unit,
    isLoggedIn: Boolean,
    onLogout: () -> Unit,
    onLoginScreenOpen: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        containerColor = OffWhite,
        bottomBar = {
            NavigationBar(
                containerColor = PureWhite,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(Icons.Default.Home, contentDescription = "Home",
                            tint = if (selectedTab == 0) Saffron else TextMuted)
                    },
                    label = {
                        Text("Home",
                            color = if (selectedTab == 0) Saffron else TextMuted,
                            fontSize = 11.sp)
                    },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = SaffronLight)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(Icons.Default.Star, contentDescription = "Hall of Fame",
                            tint = if (selectedTab == 1) Saffron else TextMuted)
                    },
                    label = {
                        Text("Hall of Fame",
                            color = if (selectedTab == 1) Saffron else TextMuted,
                            fontSize = 11.sp)
                    },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = SaffronLight)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(Icons.Default.Settings, contentDescription = "Settings",
                            tint = if (selectedTab == 2) Saffron else TextMuted)
                    },
                    label = {
                        Text("Settings",
                            color = if (selectedTab == 2) Saffron else TextMuted,
                            fontSize = 11.sp)
                    },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = SaffronLight)
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> NeedsDashboard(
                    onImpactClick = onImpactClick,
                    isLoggedIn = isLoggedIn,
                    onLogout = onLogout,
                    onAdminClick = onAdminClick
                )
                1 -> HallOfFameScreen(onBack = { selectedTab = 0 })
                2 -> SettingsScreen(
                    isLoggedIn = isLoggedIn,
                    onLogin = onLoginScreenOpen,
                    onLogout = onLogout,
                    onAdminClick = onAdminClick
                )
            }
        }
    }
}

@Composable
fun NeedsDashboard(
    onImpactClick: (Need) -> Unit,
    isLoggedIn: Boolean,
    onLogout: () -> Unit,
    onAdminClick: () -> Unit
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = listOf(Saffron, FlagGreen)))
                .padding(top = 32.dp, bottom = 20.dp, start = 20.dp, end = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("🏫 Shaale-Vikas", fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold, color = PureWhite)
                        Text("ಶಾಲೆ - ವಿಕಾಸ  •  Anekal", fontSize = 13.sp,
                            color = PureWhite.copy(alpha = 0.85f))
                    }
                    if (isLoggedIn) {
                        TextButton(onClick = onAdminClick) {
                            Text("Admin ›", color = PureWhite,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeaderStatCard("Active",
                        needs.count { it.status != "fulfilled" }.toString(),
                        Modifier.weight(1f))
                    HeaderStatCard("Fulfilled",
                        needs.count { it.status == "fulfilled" }.toString(),
                        Modifier.weight(1f))
                    HeaderStatCard("Total Raised",
                        "₹${needs.sumOf { it.amountPledged }}",
                        Modifier.weight(1f))
                }
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Saffron)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    Text("Active Needs", fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Support your school community",
                        fontSize = 12.sp, color = TextMuted)
                    Spacer(Modifier.height(4.dp))
                }
                items(needs) { need ->
                    NeedCard(need = need, db = db, onImpactClick = onImpactClick)
                }
            }
        }
    }
}

@Composable
fun HeaderStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PureWhite)
            Text(label, fontSize = 10.sp, color = PureWhite.copy(alpha = 0.85f))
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

    val barColor = when (need.status) {
        "urgent"    -> SaffronDark
        "fulfilled" -> FlagGreen
        else        -> NavyBlue
    }
    val badgeColor = when (need.status) {
        "urgent"    -> SaffronLight
        "fulfilled" -> FlagGreenLight
        else        -> NavyLight
    }
    val badgeTextColor = when (need.status) {
        "urgent"    -> SaffronDark
        "fulfilled" -> FlagGreenDark
        else        -> NavyBlue
    }
    val badgeText = when (need.status) {
        "urgent"    -> "🚨 Urgent"
        "fulfilled" -> "✅ Fulfilled"
        else        -> "📌 Active"
    }
    val buttonColor = when {
        need.status == "fulfilled" -> FlagGreen
        pledged                    -> FlagGreen
        need.status == "urgent"    -> Saffron
        else                       -> NavyBlue
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirm Pledge", fontWeight = FontWeight.Bold) },
            text = { Text("Pledge support for \"${need.title}\"?") },
            confirmButton = {
                Button(
                    onClick = {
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
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FlagGreen)
                ) { Text("Yes, Pledge! 🙏", color = PureWhite) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(colors = listOf(Saffron, PureWhite, FlagGreen))
                    )
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(need.title, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = TextDark, modifier = Modifier.weight(1f))
                Surface(color = badgeColor, shape = RoundedCornerShape(20.dp)) {
                    Text(badgeText, fontSize = 11.sp, color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(need.description, fontSize = 13.sp, color = TextMuted)
            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("₹${need.amountPledged} raised", fontSize = 12.sp, color = TextMuted)
                Text("${(progress * 100).toInt()}% of ₹${need.costEstimate}",
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = barColor)
            }

            Spacer(Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = barColor,
                trackColor = Color(0xFFE5E7EB)
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (need.status == "fulfilled") onImpactClick(need)
                    else showDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Text(
                    when {
                        need.status == "fulfilled" -> "📸 View Impact Photos"
                        pledged                    -> "🙏 Pledged!"
                        else                       -> "💛 Pledge Support"
                    },
                    color = PureWhite, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}