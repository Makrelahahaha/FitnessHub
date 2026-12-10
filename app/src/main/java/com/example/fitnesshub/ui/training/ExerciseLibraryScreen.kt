package com.example.fitnesshub.ui.training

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.fitnesshub.data.model.BodyPart
import com.example.fitnesshub.data.model.Equipment

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseLibraryScreen(
    uiState: ExerciseLibraryUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectBodyPart: (BodyPart?) -> Unit,
    onSelectEquipment: (Equipment?) -> Unit,
    onAddExercise: (name: String, bodyPart: BodyPart, equipment: Equipment, sets: Int, reps: Int) -> Unit,
    onNavigateBack: () -> Unit = {}
) {
    var nameInput by remember { mutableStateOf("") }
    var newBodyPart by remember { mutableStateOf(BodyPart.entries.first()) }
    var newEquipment by remember { mutableStateOf(Equipment.entries.first()) }
    var setsInput by remember { mutableStateOf("3") }
    var repsInput by remember { mutableStateOf("10") }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    text = "Exercise Library",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Search exercises") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedBodyPart == null,
                    onClick = { onSelectBodyPart(null) },
                    label = { Text("All parts") }
                )
                BodyPart.entries.forEach { part ->
                    FilterChip(
                        selected = uiState.selectedBodyPart == part,
                        onClick = { onSelectBodyPart(part) },
                        label = { Text(part.name) }
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedEquipment == null,
                    onClick = { onSelectEquipment(null) },
                    label = { Text("All equipment") }
                )
                Equipment.entries.forEach { eq ->
                    FilterChip(
                        selected = uiState.selectedEquipment == eq,
                        onClick = { onSelectEquipment(eq) },
                        label = { Text(eq.name) }
                    )
                }
            }

            uiState.exercises.forEach { exercise ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${exercise.bodyPart.name}  •  ${exercise.equipment.name}" +
                                    "  •  Default: ${exercise.defaultSets}×${exercise.defaultReps}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Add custom exercise",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Exercise name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BodyPart.entries.forEach { part ->
                    FilterChip(
                        selected = newBodyPart == part,
                        onClick = { newBodyPart = part },
                        label = { Text(part.name) }
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Equipment.entries.forEach { eq ->
                    FilterChip(
                        selected = newEquipment == eq,
                        onClick = { newEquipment = eq },
                        label = { Text(eq.name) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = setsInput,
                    onValueChange = { setsInput = it },
                    label = { Text("Sets") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = repsInput,
                    onValueChange = { repsInput = it },
                    label = { Text("Reps") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    if (nameInput.isBlank()) return@Button
                    val sets = setsInput.trim().toIntOrNull() ?: 3
                    val reps = repsInput.trim().toIntOrNull() ?: 10
                    onAddExercise(nameInput, newBodyPart, newEquipment, sets, reps)
                    nameInput = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save exercise")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}