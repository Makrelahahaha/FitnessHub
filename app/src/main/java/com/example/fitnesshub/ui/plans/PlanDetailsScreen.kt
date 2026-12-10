package com.example.fitnesshub.ui.plans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fitnesshub.data.local.entity.Workout

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanDetailsScreen(
    uiState: PlanDetailsUiState,
    onAddWorkout: (title: String, durationMin: Int?, calories: Int?) -> Unit,
    onDeleteWorkout: (Workout) -> Unit,
    onAssignExercise: (workoutId: String, exerciseId: String, sets: Int, reps: Int, restSeconds: Int) -> Unit,
    onNavigateBack: () -> Unit = {}
) {
    var workoutTitle by remember { mutableStateOf("") }
    var workoutDuration by remember { mutableStateOf("") }
    var workoutCalories by remember { mutableStateOf("") }

    var assigningForWorkoutId by remember { mutableStateOf<String?>(null) }
    var selectedExerciseId by remember { mutableStateOf<String?>(null) }
    var setsText by remember { mutableStateOf("3") }
    var repsText by remember { mutableStateOf("10") }
    var restText by remember { mutableStateOf("60") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = uiState.plan?.title ?: "Plan Details",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (uiState.isMissing) {
                Text(
                    text = "Plan not found.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                uiState.plan?.let { plan ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Type: ${plan.type.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            plan.durationWeeks?.let {
                                Text(
                                    text = "Duration: $it weeks",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            plan.frequency?.let {
                                Text(
                                    text = "Frequency: $it",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Workouts in plan (${uiState.workouts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (uiState.workouts.isEmpty()) {
                    Text(
                        text = "No workouts assigned to this plan yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    uiState.workouts.forEach { item ->
                        val workout = item.workout
                        val isAssigningHere = assigningForWorkoutId == workout.id

                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = workout.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        val meta = buildList {
                                            workout.estimatedDuration?.let { add("$it min") }
                                            workout.estimatedCalories?.let { add("~$it kcal") }
                                        }.joinToString("  •  ")
                                        if (meta.isNotEmpty()) {
                                            Text(
                                                text = meta,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteWorkout(workout) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete workout"
                                        )
                                    }
                                }

                                if (item.exercises.isEmpty()) {
                                    Text(
                                        text = "No exercises in this workout.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    item.exercises.forEach { exItem ->
                                        val ex = exItem.exercise
                                        val entry = exItem.entry
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
                                        ) {
                                            Text(
                                                text = "• ${ex.name}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${entry.sets} sets × ${entry.reps} reps" +
                                                        "  •  Rest: ${entry.restTimeSeconds}s" +
                                                        "  •  ${ex.bodyPart.name} (${ex.equipment.name})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (isAssigningHere) {
                                            assigningForWorkoutId = null
                                        } else {
                                            assigningForWorkoutId = workout.id
                                            val defaultEx = uiState.availableExercises.firstOrNull()
                                            selectedExerciseId = defaultEx?.id
                                            setsText = (defaultEx?.defaultSets ?: 3).toString()
                                            repsText = (defaultEx?.defaultReps ?: 10).toString()
                                            restText = "60"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (isAssigningHere) "Cancel" else "+ Assign exercise")
                                }

                                if (isAssigningHere && uiState.availableExercises.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        uiState.availableExercises.forEach { ex ->
                                            FilterChip(
                                                selected = selectedExerciseId == ex.id,
                                                onClick = {
                                                    selectedExerciseId = ex.id
                                                    setsText = ex.defaultSets.toString()
                                                    repsText = ex.defaultReps.toString()
                                                },
                                                label = { Text(ex.name) }
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = setsText,
                                            onValueChange = { setsText = it },
                                            label = { Text("Sets") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = repsText,
                                            onValueChange = { repsText = it },
                                            label = { Text("Reps") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = restText,
                                            onValueChange = { restText = it },
                                            label = { Text("Rest (s)") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            val exId = selectedExerciseId ?: return@Button
                                            val sets = setsText.trim().toIntOrNull() ?: return@Button
                                            val reps = repsText.trim().toIntOrNull() ?: return@Button
                                            val rest = restText.trim().toIntOrNull() ?: 60
                                            onAssignExercise(workout.id, exId, sets, reps, rest)
                                            assigningForWorkoutId = null
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Save exercise")
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Add workout to plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = workoutTitle,
                    onValueChange = { workoutTitle = it },
                    label = { Text("Workout title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = workoutDuration,
                        onValueChange = { workoutDuration = it },
                        label = { Text("Duration (min)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = workoutCalories,
                        onValueChange = { workoutCalories = it },
                        label = { Text("Est. kcal") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = {
                        if (workoutTitle.isBlank()) return@Button
                        onAddWorkout(
                            workoutTitle,
                            workoutDuration.trim().toIntOrNull(),
                            workoutCalories.trim().toIntOrNull()
                        )
                        workoutTitle = ""
                        workoutDuration = ""
                        workoutCalories = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add workout")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}