package com.example.fitnesshub.ui.calories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.fitnesshub.data.local.entity.WaterLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val ML_PER_FL_OZ = 29.5735

@Composable
fun WaterTrackerScreen(
    uiState: WaterTrackerUiState,
    onAddWater: (Int) -> Unit,
    onDeleteLog: (WaterLog) -> Unit,
    onNavigateBack: () -> Unit = {}
) {
    var customAmountText by remember { mutableStateOf("") }
    val isImperial = uiState.unitsSystem == "imperial"
    val progress = if (uiState.waterGoal > 0) {
        (uiState.totalAmount.toFloat() / uiState.waterGoal.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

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
                    text = "Water Tracker",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatWaterSummary(
                            amountMl = uiState.totalAmount,
                            goalMl = uiState.waterGoal,
                            isImperial = isImperial
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                    Text(
                        text = "${(progress * 100).roundToInt()}% of daily goal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Quick add",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(150, 250, 500).forEach { ml ->
                    OutlinedButton(
                        onClick = { onAddWater(ml) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(formatSingleWaterAmount(ml, isImperial))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customAmountText,
                    onValueChange = { customAmountText = it },
                    label = { Text(if (isImperial) "Amount (fl oz)" else "Amount (ml)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val parsed = customAmountText.trim().replace(',', '.').toDoubleOrNull()
                            ?: return@Button
                        if (parsed <= 0.0) return@Button
                        val ml = if (isImperial) {
                            (parsed * ML_PER_FL_OZ).roundToInt()
                        } else {
                            parsed.roundToInt()
                        }
                        if (ml > 0) {
                            onAddWater(ml)
                            customAmountText = ""
                        }
                    }
                ) {
                    Text("Add")
                }
            }

            HorizontalDivider()

            Text(
                text = "Today's intake (${uiState.logs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (uiState.logs.isEmpty()) {
                Text(
                    text = "No water logged today.",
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
                                text = formatSingleWaterAmount(log.amount, isImperial),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = formatLoggedTime(log.loggedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteLog(log) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete entry"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun formatSingleWaterAmount(amountMl: Int, isImperial: Boolean): String =
    if (isImperial) {
        val flOz = (amountMl / ML_PER_FL_OZ * 10.0).roundToInt() / 10.0
        "$flOz fl oz"
    } else {
        "$amountMl ml"
    }

private fun formatWaterSummary(amountMl: Int, goalMl: Int, isImperial: Boolean): String =
    if (isImperial) {
        val currentOz = (amountMl / ML_PER_FL_OZ * 10.0).roundToInt() / 10.0
        val goalOz = (goalMl / ML_PER_FL_OZ * 10.0).roundToInt() / 10.0
        "$currentOz / $goalOz fl oz"
    } else {
        "$amountMl / $goalMl ml"
    }

private fun formatLoggedTime(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(Date(timestampMillis))
}