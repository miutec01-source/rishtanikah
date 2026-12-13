package com.rishtanikah.app.ui.dashboard

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rishtanikah.app.ui.theme.GreenPrimary
import com.rishtanikah.app.ui.theme.GreenSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAddProfile: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToMatching: () -> Unit,
    onNavigateToPending: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val stats by viewModel.stats.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadStats()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("رشتہ نکاح", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "لاگ آؤٹ")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF6F8F6))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "خوش آمدید!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("کل رشتے", "${stats["total"] ?: 0}", Modifier.weight(1f))
                    StatCard("منظور شدہ", "${stats["approved"] ?: 0}", Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("لڑکے", "${stats["male"] ?: 0}", Modifier.weight(1f))
                    StatCard("لڑکیاں", "${stats["female"] ?: 0}", Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("آج کی رجسٹریشن", "${stats["today"] ?: 0}", Modifier.weight(1f))
                    StatCard("زیرِ التوا", "${stats["pending"] ?: 0}", Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "اہم سہولیات",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            HomeButton("➕ نیا رشتہ شامل کریں", onClick = onNavigateToAddProfile)
            HomeButton("📋 ڈیجیٹل رجسٹر", onClick = onNavigateToRegister)
            HomeButton("💍 مناسب رشتے تلاش کریں", onClick = onNavigateToRegister) 
            HomeButton("⏳ زیرِ منظوری درخواستیں", onClick = onNavigateToPending)
            
            // نیا بٹن: رجسٹریشن لنک شیئر کرنے کے لیے
            HomeButton("🔗 رجسٹریشن لنک شیئر کریں", onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "السلام علیکم! رشتہ نکاح کے لیے رجسٹریشن فارم یہاں بھریں:\nhttps://your-github-username.github.io/your-repo-name")
                }
                context.startActivity(Intent.createChooser(shareIntent, "فارم شیئر کریں"))
            })

            HomeButton("📜 رابطہ کی تاریخ", onClick = onNavigateToHistory)
        }
    }
}

@Composable
fun StatCard(
    heading: String,
    number: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(heading, color = Color.Gray, fontSize = 14.sp)
            Text(
                number,
                color = GreenPrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun HomeButton(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = GreenSecondary
        )
    ) {
        Text(
            text = title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(19.dp),
            color = GreenPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
