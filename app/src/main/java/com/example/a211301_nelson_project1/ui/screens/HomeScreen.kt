package com.example.a211301_nelson_project1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a211301_nelson_project1.WorkoutViewModel
import com.example.a211301_nelson_project1.ui.theme.A211301_Nelson_Project1Theme

@Composable
fun HomeScreen(viewModel: WorkoutViewModel) {
    val scrollState = rememberScrollState()
    
    val quotes = listOf(
        "The only bad workout is the one that didn't happen.",
        "Success starts with self-discipline.",
        "Your health is an investment, not an expense.",
        "Consistency is more important than perfection.",
        "The hard part isn't getting your body in shape. The hard part is getting your mind in shape.",
        "Action is the foundational key to all success.",
        "Don't stop when you're tired. Stop when you're done.",
        "Motivation is what gets you started. Habit is what keeps you going."
    )
    
    var currentQuoteIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // 1. WELCOME SECTION
        Column {
            Text(
                "Hello,",
                fontSize = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                viewModel.userName,
                fontSize = 35.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 2. MOTIVATION CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "\"${quotes[currentQuoteIndex]}\"",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = {
                        currentQuoteIndex = (quotes.indices).filter { it != currentQuoteIndex }.random()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Shuffle Quote")
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // 3. QUICK TIPS SECTION
        Text(
            "DAILY HEALTH TIPS",
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(20.dp))

        HealthTipItem("Drink at least 3 liters of water today.", Icons.Default.LocalDrink)
        HealthTipItem("Try to get at least 8 hours of quality sleep.", Icons.Default.Bedtime)
        HealthTipItem("Keep moving! Take the stairs whenever possible.", Icons.AutoMirrored.Filled.DirectionsRun)
        HealthTipItem("Eat more whole foods and less processed sugar.", Icons.Default.Restaurant)

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun HealthTipItem(tip: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                tip,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val viewModel = WorkoutViewModel()
    A211301_Nelson_Project1Theme {
        HomeScreen(viewModel = viewModel)
    }
}
