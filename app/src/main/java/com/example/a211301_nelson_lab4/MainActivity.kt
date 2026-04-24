package com.example.a211301_nelson_lab4

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a211301_nelson_lab4.ui.theme.A211301_Nelson_Lab4Theme
import java.util.Locale


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A211301_Nelson_Lab4Theme(dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

//////////////////////////////////////////////////////////////
// NAVIGATION ROUTES
//////////////////////////////////////////////////////////////

sealed class Screen(val route: String) {
    object WorkoutList : Screen("workout_list")
    object WorkoutDetail : Screen("workout_detail/{workoutIndex}") {
        fun createRoute(index: Int) = "workout_detail/$index"
    }
    object Summary : Screen("summary")
}

//////////////////////////////////////////////////////////////
// MAIN SCREEN WITH NAVIGATION
//////////////////////////////////////////////////////////////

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
                    if (selectedMenu == 0) {
                        WorkoutScreen(
                            workouts = viewModel.workouts,
                            onWorkoutClick = { index ->
                                navController.navigate(
                                    Screen.WorkoutDetail.createRoute(index)
                                )
                            }
                        )
                    } else {
                        val tabNames = listOf(
                            "Workout", "Activity", "Nutrition", "Profile", "Home"
                        )
                        SimpleScreen(title = tabNames[selectedMenu])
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

//////////////////////////////////////////////////////////////
// WORKOUT LIST SCREEN
//////////////////////////////////////////////////////////////

@Composable
fun WorkoutScreen(
    workouts: List<WorkoutData>,
    onWorkoutClick: (Int) -> Unit
) {
    var expandedIndex by remember { mutableIntStateOf(-1) }

    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.height(50.dp))
        HeaderSection()
        Spacer(modifier = Modifier.height(20.dp))

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            workouts.forEachIndexed { index, workout ->
                WorkoutItem(
                    number = index + 1,
                    title = workout.title,
                    imageRes = workout.image,
                    isExpanded = expandedIndex == index,
                    onExpand = {
                        expandedIndex = if (expandedIndex == index) -1 else index
                    },
                    onStartClick = { onWorkoutClick(index) }
                )
            }
        }
    }
}

//////////////////////////////////////////////////////////////
// HEADER
//////////////////////////////////////////////////////////////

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

//////////////////////////////////////////////////////////////
// WORKOUT ITEM
//////////////////////////////////////////////////////////////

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
                        String.format("%02d", number),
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

//////////////////////////////////////////////////////////////
// WORKOUT DETAIL SCREEN
//////////////////////////////////////////////////////////////

@Composable
fun WorkoutDetailScreen(
    workout: WorkoutData,
    previousSets: List<ExerciseSet>?,
    onBack: () -> Unit,
    onDone: (List<ExerciseSet>) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var sets by remember {
        mutableStateOf(
            previousSets ?: List(3) { index ->
                ExerciseSet(setNumber = index + 1)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
        ) {

            // Image Section
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = workout.image),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentScale = ContentScale.Crop
                )

                // Back Button
                Box(
                    modifier = Modifier
                        .padding(start = 16.dp, top = 40.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x55000000))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                )
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            workout.title.uppercase(Locale.getDefault()),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "${sets.size} games | 3 sets",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp
                        )
                        Text(
                            "Rest time: 90 seconds",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FitnessCenter,
                            null,
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Table Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "No.",
                        modifier = Modifier.width(40.dp),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Games",
                        modifier = Modifier.weight(1f),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "KG",
                        modifier = Modifier.weight(1f),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "REPS",
                        modifier = Modifier.weight(1f),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Box(modifier = Modifier.width(40.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Set Rows
                sets.forEachIndexed { index, set ->
                    SetRow(
                        set = set,
                        onPreviousChange = { newPrevious ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(previous = newPrevious)
                            sets = newSets
                        },
                        onWeightChange = { newWeight ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(weight = newWeight)
                            sets = newSets
                        },
                        onRepsChange = { newReps ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(reps = newReps)
                            sets = newSets
                        },
                        onCompletedChange = { completed ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(completed = completed)
                            sets = newSets
                        }
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Add Set Button
                Button(
                    onClick = {
                        sets = sets + ExerciseSet(setNumber = sets.size + 1)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "+ Add Games",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Delete Last Set Button
                Button(
                    onClick = {
                        if (sets.size > 1) {
                            sets = sets.dropLast(1)
                            Toast.makeText(
                                context,
                                "Last set deleted",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Cannot delete the last set!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4A1A1A)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        null,
                        tint = Color(0xFFFF6B6B),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Delete Last Games",
                        color = Color(0xFFFF6B6B),
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // FINISH WORKOUT BUTTON
        Button(
            onClick = {
                val completedSets = sets.filter { it.completed }
                if (completedSets.isEmpty()) {
                    Toast.makeText(
                        context,
                        "Please complete at least one set!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    onDone(sets)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                Icons.Default.Check,
                null,
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "FINISH WORKOUT",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

//////////////////////////////////////////////////////////////
// SET ROW
//////////////////////////////////////////////////////////////

@Composable
fun SetRow(
    set: ExerciseSet,
    onPreviousChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onCompletedChange: (Boolean) -> Unit
) {
    val backgroundColor =
        if (set.completed) Color(0xFF1A3326) else Color.Transparent

    val previousOptions = listOf(
        "Overhead Press", "Lateral Raises", "Rope Crunches",
        "Leg Raises", "Chest Press", "Cable Flyses", "Pull Down",
        "Cable Row", "Spider Curl", "Hammer Curl", "Leg Press",
        "Leg Curl", "Push Down", "Weighted Dips"
    )

    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            "${set.setNumber}",
            modifier = Modifier.width(40.dp),
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        // PREVIOUS - Dropdown
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable { expanded = true }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = set.previous,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                previousOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onPreviousChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }

        // Weight
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            EditableValue(
                value = set.weight,
                onValueChange = onWeightChange
            )
        }

        // Reps
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            EditableValue(
                value = set.reps,
                onValueChange = onRepsChange
            )
        }

        // Completed
        IconButton(
            onClick = { onCompletedChange(!set.completed) },
            modifier = Modifier
                .width(40.dp)
                .size(28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (set.completed) Color(0xFF00E676)
                    else MaterialTheme.colorScheme.surfaceContainer
                )
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = if (set.completed) Color.Black else Color.Gray,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

//////////////////////////////////////////////////////////////
// EDITABLE VALUE
//////////////////////////////////////////////////////////////

@Composable
fun EditableValue(value: String, onValueChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = {
            if (it.all { char -> char.isDigit() } && it.length <= 3) {
                onValueChange(it)
            }
        },
        textStyle = androidx.compose.ui.text.TextStyle(
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        ),
        modifier = Modifier
            .width(50.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 4.dp),
        singleLine = true
    )
}

//////////////////////////////////////////////////////////////
// SUMMARY SCREEN (NEW FOR LAB 4)
//////////////////////////////////////////////////////////////

@Composable
fun SummaryScreen(
    workoutTitle: String,
    sets: List<ExerciseSet>,
    onBackHome: () -> Unit
) {
    val completedSets = sets.filter { it.completed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        // Trophy Icon
        Icon(
            Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "WORKOUT COMPLETE!",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            workoutTitle.uppercase(Locale.getDefault()),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatCard("Total Sets", "${sets.size}")
            StatCard("Completed", "${completedSets.size}")
            StatCard("Skipped", "${sets.size - completedSets.size}")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Completed Sets Detail Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Completed Sets",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (completedSets.isEmpty()) {
                    Text(
                        "No sets completed.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                } else {
                    completedSets.forEach { set ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Set ${set.setNumber}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "${set.previous} • ${set.weight}kg × ${set.reps} reps",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        }
                        if (set != completedSets.last()) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Back to Workouts Button
        Button(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                Icons.Default.Home,
                null,
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "BACK TO WORKOUTS",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

//////////////////////////////////////////////////////////////
// STAT CARD (HELPER FOR SUMMARY)
//////////////////////////////////////////////////////////////

@Composable
fun StatCard(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                label,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

//////////////////////////////////////////////////////////////
// SIMPLE SCREEN (PLACEHOLDER)
//////////////////////////////////////////////////////////////

@Composable
fun SimpleScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp
        )
    }
}

//////////////////////////////////////////////////////////////
// BOTTOM NAV
//////////////////////////////////////////////////////////////

data class NavItem(val icon: ImageVector, val label: String)

@Composable
fun BottomMenu(selected: Int, onSelected: (Int) -> Unit) {

    val navItems = listOf(
        NavItem(Icons.Default.FitnessCenter, "Workout"),
        NavItem(Icons.Default.DirectionsWalk, "Activity"),
        NavItem(Icons.Default.Restaurant, "Nutrition"),
        NavItem(Icons.Default.Person, "Profile"),
        NavItem(Icons.Default.Home, "Home")
    )

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            navItems.forEachIndexed { index, item ->
                IconButton(onClick = { onSelected(index) }) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected == index)
                            MaterialTheme.colorScheme.primary else Color.Gray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

//////////////////////////////////////////////////////////////
// PREVIEWS
//////////////////////////////////////////////////////////////

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    A211301_Nelson_Lab4Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MainScreen()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SummaryScreenPreview() {
    val sampleSets = listOf(
        ExerciseSet(1, "Chest Press", "50", "10", true),
        ExerciseSet(2, "Cable Row", "40", "12", true),
        ExerciseSet(3, "Spider Curl", "15", "8", false)
    )
    A211301_Nelson_Lab4Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            SummaryScreen(
                workoutTitle = "Strength Test",
                sets = sampleSets,
                onBackHome = {}
            )
        }
    }
}
