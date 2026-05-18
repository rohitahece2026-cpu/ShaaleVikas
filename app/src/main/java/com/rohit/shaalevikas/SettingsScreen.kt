package com.rohit.shaalevikas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SettingsScreen(
    isLoggedIn: Boolean,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onAdminClick: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val userEmail = auth.currentUser?.email ?: ""
    var showTerms by remember { mutableStateOf(false) }
    var showBankDetails by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Header ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NavyBlue, Color(0xFF1A1A6E))
                        )
                    )
                    .padding(top = 48.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Brush.radialGradient(listOf(Saffron, SaffronDark)),
                                CircleShape
                            )
                            .border(3.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isLoggedIn) "HM" else "👤",
                            fontSize = if (isLoggedIn) 22.sp else 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        if (isLoggedIn) "Headmaster" else "Alumni / Donor",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    if (isLoggedIn && userEmail.isNotEmpty()) {
                        Text(
                            userEmail,
                            fontSize = 12.sp,
                            color = PureWhite.copy(alpha = 0.7f)
                        )
                    }
                    Text(
                        if (isLoggedIn) "Admin Access Enabled ✓" else "Logged in as Guest",
                        fontSize = 12.sp,
                        color = if (isLoggedIn) Color(0xFF90EE90)
                        else PureWhite.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Account Section ──
            SettingsSectionHeader("Account")

            if (isLoggedIn) {
                SettingsCard {
                    SettingsRow(
                        icon = Icons.Default.Settings,
                        iconBg = Color(0xFF0F6E56),
                        title = "Admin Panel",
                        subtitle = "Manage school needs",
                        onClick = onAdminClick
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .background(Color(0xFFF0F0F0))
                    )
                    SettingsRow(
                        icon = Icons.Default.Close,
                        iconBg = Color(0xFFD85A30),
                        title = "Logout",
                        subtitle = "Sign out of headmaster account",
                        onClick = onLogout,
                        textColor = Color(0xFFD85A30)
                    )
                }
            } else {
                SettingsCard {
                    SettingsRow(
                        icon = Icons.Default.Person,
                        iconBg = NavyBlue,
                        title = "Headmaster Login",
                        subtitle = "Sign in to manage school needs",
                        onClick = onLogin
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Donate Section ──
            SettingsSectionHeader("Support the School")

            SettingsCard {
                SettingsRow(
                    icon = Icons.Default.Person,
                    iconBg = FlagGreen,
                    title = "Bank Details & QR Code",
                    subtitle = "View account details to donate",
                    onClick = { showBankDetails = !showBankDetails }
                )

                if (showBankDetails) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FlagGreenLight)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Bank Transfer Details",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = FlagGreenDark
                        )

                        BankDetailRow("Account Name", "Govt. Higher Primary School, Anekal")
                        BankDetailRow("Account Number", "1234 5678 9012 3456")
                        BankDetailRow("IFSC Code", "SBIN0012345")
                        BankDetailRow("Bank", "State Bank of India")
                        BankDetailRow("Branch", "Anekal, Karnataka")

                        Spacer(Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.5.dp)
                                .background(FlagGreen.copy(alpha = 0.3f))
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Scan to Pay (UPI)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FlagGreenDark
                        )

                        Spacer(Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .align(Alignment.CenterHorizontally)
                                .background(PureWhite, RoundedCornerShape(12.dp))
                                .border(2.dp, FlagGreen, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                QRCodePlaceholder()
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "shaalevikas@sbi",
                                    fontSize = 11.sp,
                                    color = TextDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            "UPI ID: shaalevikas@sbi",
                            fontSize = 13.sp,
                            color = FlagGreenDark,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(4.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = FlagGreen.copy(alpha = 0.15f)
                            )
                        ) {
                            Text(
                                "⚠️ Pledges in the app are simulated. Use the above bank details or UPI for real donations.",
                                fontSize = 11.sp,
                                color = FlagGreenDark,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(Color(0xFFF0F0F0))
                )

                SettingsRow(
                    icon = Icons.Default.Share,
                    iconBg = Saffron,
                    title = "Share App",
                    subtitle = "Invite alumni to support the school",
                    onClick = { }
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── Legal Section ──
            SettingsSectionHeader("Legal")

            SettingsCard {
                SettingsRow(
                    icon = Icons.Default.Info,
                    iconBg = NavyBlue,
                    title = "Terms & Conditions",
                    subtitle = "Read our terms of use",
                    onClick = { showTerms = !showTerms }
                )

                if (showTerms) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NavyLight)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Terms & Conditions",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                        TermsSection(
                            "1. Purpose",
                            "Shaale-Vikas is a community transparency platform connecting rural school needs with alumni donors. All listed needs are verified by the school Headmaster."
                        )
                        TermsSection(
                            "2. Pledges",
                            "Pledges made through this app are simulated commitments. Actual donations must be made via bank transfer or UPI using the details provided. The app does not process real payments."
                        )
                        TermsSection(
                            "3. Data Privacy",
                            "Donor names shared in the Hall of Fame are voluntarily submitted. Personal data is stored securely in Firebase and is not shared with third parties."
                        )
                        TermsSection(
                            "4. Admin Responsibility",
                            "The Headmaster is responsible for the accuracy of all listed needs, cost estimates, and impact photos uploaded to the platform."
                        )
                        TermsSection(
                            "5. Disclaimer",
                            "Shaale-Vikas does not guarantee the completion of any listed need. The platform facilitates community engagement and is not liable for fund misuse."
                        )
                        TermsSection(
                            "6. Contact",
                            "For queries, contact: shaalevikas@gmail.com"
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(Color(0xFFF0F0F0))
                )

                SettingsRow(
                    icon = Icons.Default.Lock,
                    iconBg = Color(0xFF6B7280),
                    title = "Privacy Policy",
                    subtitle = "How we handle your data",
                    onClick = { }
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── About Section ──
            SettingsSectionHeader("About")

            SettingsCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("🏫", fontSize = 32.sp)
                    Text(
                        "Shaale-Vikas",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text("ಶಾಲೆ - ವಿಕಾಸ", fontSize = 13.sp, color = TextMuted)
                    Text("Version 1.0.0", fontSize = 12.sp, color = TextMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Built with ❤️ for rural education in Karnataka",
                        fontSize = 12.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Helper Composables ─────────────────────────────────────

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextMuted,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    textColor: Color = TextDark
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            Text(subtitle, fontSize = 12.sp, color = TextMuted)
        }
        TextButton(onClick = onClick) {
            Text("›", fontSize = 20.sp, color = TextMuted)
        }
    }
}

@Composable
fun BankDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = TextMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = FlagGreenDark,
            modifier = Modifier.weight(1.5f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun TermsSection(title: String, content: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue
        )
        Text(content, fontSize = 12.sp, color = TextDark, lineHeight = 18.sp)
    }
}

@Composable
fun QRCodePlaceholder() {
    val darkColor = NavyBlue
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(7) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(7) { col ->
                    val isDark = when {
                        (row < 3 && col < 3) -> true
                        (row < 3 && col > 3) -> col % 2 == 0
                        (row > 3 && col < 3) -> row % 2 == 0
                        (row == 3 || col == 3) -> (row + col) % 2 == 0
                        else -> (row * col) % 3 == 0
                    }
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(
                                if (isDark) darkColor else PureWhite,
                                RoundedCornerShape(1.dp)
                            )
                    )
                }
            }
        }
    }
}