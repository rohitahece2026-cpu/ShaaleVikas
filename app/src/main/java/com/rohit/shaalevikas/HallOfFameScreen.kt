package com.rohit.shaalevikas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

data class Donor(
    val name: String = "",
    val totalAmount: Int = 0,
    val pledgeCount: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HallOfFameScreen(onBack: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    var donors by remember { mutableStateOf<List<Donor>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var totalRaised by remember { mutableStateOf(0) }

    // Load pledges and group by donor name
    LaunchedEffect(Unit) {
        db.collection("pledges")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val grouped = snapshot.documents
                        .groupBy { it.getString("donorName") ?: "Anonymous" }
                        .map { (name, docs) ->
                            Donor(
                                name = name,
                                totalAmount = docs.sumOf {
                                    (it.getLong("amount") ?: 0L).toInt()
                                },
                                pledgeCount = docs.size
                            )
                        }
                        .sortedByDescending { it.totalAmount }
                    donors = grouped
                    totalRaised = grouped.sumOf { it.totalAmount }
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Hall of Fame", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Our generous supporters", fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f))
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("< Back", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF534AB7),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->

        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF534AB7))
            }
        } else if (donors.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No donors yet", fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.height(8.dp))
                    Text("Be the first to pledge support!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // Total raised banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEEEDFE))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Total Raised", fontSize = 13.sp, color = Color(0xFF534AB7))
                            Text(
                                "Rs. $totalRaised",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3C3489)
                            )
                            Text(
                                "${donors.size} donors · ${donors.sumOf { it.pledgeCount }} pledges",
                                fontSize = 12.sp,
                                color = Color(0xFF534AB7)
                            )
                        }
                    }
                }

                // Section header
                item {
                    Text(
                        "Top Supporters",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                // Donor list
                itemsIndexed(donors) { index, donor ->
                    DonorCard(donor = donor, rank = index + 1)
                }
            }
        }
    }
}

@Composable
fun DonorCard(donor: Donor, rank: Int) {
    val (rankBg, rankText) = when (rank) {
        1 -> Pair(Color(0xFFFAEEDA), Color(0xFF854F0B))  // gold
        2 -> Pair(Color(0xFFF1EFE8), Color(0xFF5F5E5A))  // silver
        3 -> Pair(Color(0xFFFAECE7), Color(0xFF993C1D))  // bronze
        else -> Pair(Color(0xFFEEEDFE), Color(0xFF534AB7))
    }

    val rankLabel = when (rank) {
        1 -> "1st"
        2 -> "2nd"
        3 -> "3rd"
        else -> "#$rank"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank badge
            Surface(
                shape = CircleShape,
                color = rankBg,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(rankLabel, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, color = rankText)
                }
            }

            Spacer(Modifier.width(12.dp))

            // Donor info
            Column(modifier = Modifier.weight(1f)) {
                Text(donor.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "${donor.pledgeCount} pledge${if (donor.pledgeCount > 1) "s" else ""}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            // Amount
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "Rs. ${donor.totalAmount}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D9E75)
                )
                Text("contributed", fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            }
        }
    }
}

