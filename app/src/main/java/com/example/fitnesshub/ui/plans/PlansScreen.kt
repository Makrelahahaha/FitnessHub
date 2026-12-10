package com.example.fitnesshub.ui.plans

import androidx.compose.foundation.clickable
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
import com.example.fitnesshub.data.local.entity.Plan
import com.example.fitnesshub.data.model.WorkoutType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlansScreen(
    uiState: PlansUiState,
    onSelectType: (WorkoutType?) -> Unit,
    onCreatePlan: (title: String, type: WorkoutType, durationWeeks: Int?, frequency: String?) -> Unit,
    onDeletePlan: (Plan) -> Unit,
    onNavigateToPlanDetails: (String) -> Unit
) {
    var newTitle by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf(WorkoutType.entries.first()) }
    var newWeeks by remember { mutableStateOf("") }
    var newFrequency by remember { mutableStateOf("") }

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
            Text(
                text = "Plans",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedType == null,
                    onClick = { onSelectType(null) },
                    label = { Text("All") }
                )
                WorkoutType.entries.forEach { type ->
                    FilterChip(
                        selected = uiState.selectedType == type,
                        onClick = { onSelectType(type) },
                        label = { Text(type.name) }
                    )
                }
            }

            if (uiState.plans.isEmpty()) {
                Text(
                    text = "No plans yet. Create one below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                uiState.plans.forEach { plan ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToPlanDetails(plan.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                val details = buildList {
                                    add(plan.type.name)
                                    plan.durationWeeks?.let { add("$it weeks") }
                                    plan.frequency?.let { add(it) }
                                }.joinToString("  •  ")
                                Text(
                                    text = details,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeletePlan(plan) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete plan"
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Create plan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("Plan title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkoutType.entries.forEach { type ->
                    FilterChip(
                        selected = newType == type,
                        onClick = { newType = type },
                        label = { Text(type.name) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newWeeks,
                    onValueChange = { newWeeks = it },
                    label = { Text("Weeks") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = newFrequency,
                    onValueChange = { newFrequency = it },
                    label = { Text("Frequency (e.g. 3x/week)") },
                    singleLine = true,
                    modifier = Modifier.weight(2f)
                )
            }

            Button(
                onClick = {
                    if (newTitle.isBlank()) return@Button
                    onCreatePlan(
                        newTitle,
                        newType,
                        newWeeks.trim().toIntOrNull(),
                        newFrequency
                    )
                    newTitle = ""
                    newWeeks = ""
                    newFrequency = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add plan")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}