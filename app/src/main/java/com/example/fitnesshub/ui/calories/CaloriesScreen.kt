package com.example.fitnesshub.ui.calories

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.example.fitnesshub.data.local.entity.CalorieLog
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaloriesScreen(
    uiState: CaloriesUiState,
    onAddMeal: (mealName: String, calories: Int, protein: Double?, carbs: Double?, fat: Double?) -> Unit,
    onDeleteLog: (CalorieLog) -> Unit,
    onNavigateToWaterTracker: () -> Unit
) {
    var customName by remember { mutableStateOf("") }
    var customCalories by remember { mutableStateOf("") }
    var customProtein by remember { mutableStateOf("") }
    var customCarbs by remember { mutableStateOf("") }
    var customFat by remember { mutableStateOf("") }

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
                Text(
                    text = "Calories",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = onNavigateToWaterTracker) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text("Water Tracker")
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${uiState.totalCalories} / ${uiState.calorieGoal} kcal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Protein: ${uiState.protein.roundToInt()} g  •  " +
                                "Carbs: ${uiState.carbs.roundToInt()} g  •  " +
                                "Fat: ${uiState.fat.roundToInt()} g",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Quick add meal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealPresets.items.forEach { preset ->
                    AssistChip(
                        onClick = {
                            onAddMeal(
                                preset.name,
                                preset.calories,
                                preset.protein,
                                preset.carbs,
                                preset.fat
                            )
                        },
                        label = { Text("${preset.name} (${preset.calories} kcal)") }
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = "Custom meal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                label = { Text("Meal name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customCalories,
                    onValueChange = { customCalories = it },
                    label = { Text("kcal") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customProtein,
                    onValueChange = { customProtein = it },
                    label = { Text("P (g)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customCarbs,
                    onValueChange = { customCarbs = it },
                    label = { Text("C (g)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customFat,
                    onValueChange = { customFat = it },
                    label = { Text("F (g)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    val kcal = customCalories.trim().toIntOrNull() ?: return@Button
                    if (kcal <= 0) return@Button
                    onAddMeal(
                        customName.trim().ifEmpty { "Meal" },
                        kcal,
                        customProtein.trim().replace(',', '.').toDoubleOrNull(),
                        customCarbs.trim().replace(',', '.').toDoubleOrNull(),
                        customFat.trim().replace(',', '.').toDoubleOrNull()
                    )
                    customName = ""
                    customCalories = ""
                    customProtein = ""
                    customCarbs = ""
                    customFat = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add meal")
            }

            HorizontalDivider()

            Text(
                text = "Today's meals (${uiState.logs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (uiState.logs.isEmpty()) {
                Text(
                    text = "No meals logged today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                uiState.logs.forEach { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.mealName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${log.calories} kcal" +
                                        "  •  P: ${(log.protein ?: 0.0).roundToInt()}g" +
                                        "  C: ${(log.carbs ?: 0.0).roundToInt()}g" +
                                        "  F: ${(log.fat ?: 0.0).roundToInt()}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteLog(log) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete meal"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}