package com.example.a211301_nelson_project1.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.a211301_nelson_project1.WorkoutViewModel
import com.example.a211301_nelson_project1.navigation.Screen
import com.example.a211301_nelson_project1.ui.components.BottomMenu
import com.example.a211301_nelson_project1.ui.components.SimpleScreen
import com.example.a211301_nelson_project1.ui.screens.*
import com.example.a211301_nelson_project1.ui.theme.A211301_Nelson_Project1Theme
import java.util.Locale

@Composable
fun MainScreen(viewModel: WorkoutViewModel = viewModel()) {
    val navController = rememberNavController()
    var selectedMenu by remember { mutableIntStateOf(0) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show bottom nav only on main list screen
    val showBottomNav = currentRoute == null || currentRoute == Screen.WorkoutList.route

    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = Screen.WorkoutList.route
            ) {
                // SCREEN 1: Workout List
                composable(Screen.WorkoutList.route) {
                    when (selectedMenu) {
                        0 -> WorkoutScreen(
                            workouts = viewModel.workouts,
                            onWorkoutClick = { index ->
                                navController.navigate(
                                    Screen.WorkoutDetail.createRoute(index)
                                )
                            }
                        )
                        1 -> DailyScreen(viewModel = viewModel)
                        2 -> NutritionScreen(viewModel = viewModel)
                        3 -> ProfileScreen(viewModel = viewModel)
                        4 -> HomeScreen(viewModel = viewModel)
                        else -> SimpleScreen(title = "Unknown")
                    }
                }

                // SCREEN 2: Workout Detail
                composable(
                    route = Screen.WorkoutDetail.route,
                    arguments = listOf(
                        navArgument("workoutIndex") {
                            type = NavType.IntType
                        }
                    )
                ) { backStackEntry ->
                    val index = backStackEntry.arguments?.getInt("workoutIndex") ?: 0
                    val workout = viewModel.workouts[index]

                    WorkoutDetailScreen(
                        workout = workout,
                        previousSets = viewModel.getSetsForWorkout(index),
                        onBack = { navController.popBackStack() },
                        onDone = { sets ->
                            viewModel.saveWorkout(index, sets)
                            navController.navigate(Screen.Summary.route)
                        }
                    )
                }

                // SCREEN 3: Summary
                composable(Screen.Summary.route) {
                    val workoutTitle = if (viewModel.lastFinishedIndex >= 0) {
                        viewModel.workouts[viewModel.lastFinishedIndex].title
                    } else ""

                    SummaryScreen(
                        workoutTitle = workoutTitle,
                        sets = viewModel.lastFinishedSets,
                        onBackHome = {
                            navController.navigate(Screen.WorkoutList.route) {
                                popUpTo(Screen.WorkoutList.route) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        // Bottom Navigation
        if (showBottomNav) {
            BottomMenu(selectedMenu) { selectedMenu = it }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MainScreen()
        }
    }
}

@Composable
fun HeaderSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            "One Day One Workout",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp
        )
        Text(
            "WORKOUTS",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun WorkoutItem(
    number: Int,
    title: String,
    imageRes: Int,
    isExpanded: Boolean,
    onExpand: () -> Unit,
    onStartClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isExpanded) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable { onExpand() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        String.format(Locale.getDefault(), "%02d", number),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "100 mins • Advanced",
                        fontSize = 12.sp
                    )
                }

                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (isExpanded)
                        MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Button(
                    onClick = onStartClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .height(45.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Start Workout",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
