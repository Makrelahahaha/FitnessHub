package com.example.fitnesshub.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fitnesshub.domain.ChallengeCatalog
import com.example.fitnesshub.domain.ChallengeMetric
import com.example.fitnesshub.ui.theme.NavBarIndicator
import com.example.fitnesshub.ui.theme.NavBarSelectedContent

@Composable
fun ChallengesScreen(
    uiState: ChallengesUiState,
    onNavigateBack: () -> Unit = {}
) {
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
                        contentDescription = "Back to Home"
                    )
                }
                Text(
                    text = "Challenges & Achievements",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Keep your ${uiState.streakDays}-day streak going, ${uiState.userName}!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Active Challenges (${uiState.inProgressCount} in progress)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (uiState.challenges.isEmpty()) {
                Text(
                    text = "No challenges available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                uiState.challenges.forEach { challenge ->
                    ChallengeCard(challenge = challenge)
                }
            }

            HorizontalDivider()

            Text(
                text = "Achievements (${uiState.earnedAchievementCount} of ${uiState.achievements.size} earned)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            uiState.achievements.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { achievement ->
                        AchievementCard(
                            achievement = achievement,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        // Keep the grid even when a row has a single card.
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ChallengeCard(challenge: ChallengeRow) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = iconForMetric(challenge.metric),
                    contentDescription = null,
                    tint = NavBarSelectedContent
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = NavBarIndicator,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "+${challenge.rewardXp} XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavBarSelectedContent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = challenge.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ChallengeCatalog.progressLabel(
                        metric = challenge.metric,
                        current = challenge.progressCurrent.coerceAtMost(challenge.targetValue),
                        target = challenge.targetValue
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (challenge.isCompleted) {
                        "Completed!"
                    } else {
                        "${(challenge.targetValue - challenge.progressCurrent).coerceAtLeast(0)} to go"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (challenge.isCompleted) {
                        NavBarSelectedContent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (challenge.isCompleted) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                )
            }

            val fraction = if (challenge.targetValue > 0) {
                (challenge.progressCurrent.toFloat() / challenge.targetValue)
                    .coerceIn(0f, 1f)
            } else {
                0f
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
        }
    }
}

@Composable
private fun AchievementCard(
    achievement: AchievementRow,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .alpha(if (achievement.earned) 1f else 0.6f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (achievement.earned) {
                        Icons.Outlined.EmojiEvents
                    } else {
                        Icons.Outlined.Lock
                    },
                    contentDescription = null,
                    tint = if (achievement.earned) {
                        NavBarSelectedContent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = achievement.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (achievement.earned) "Earned" else "Locked",
                style = MaterialTheme.typography.labelSmall,
                color = if (achievement.earned) {
                    NavBarSelectedContent
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun iconForMetric(metric: ChallengeMetric): ImageVector = when (metric) {
    ChallengeMetric.WORKOUTS -> Icons.Outlined.FitnessCenter
    ChallengeMetric.STREAK_DAYS -> Icons.Outlined.LocalFireDepartment
    ChallengeMetric.WATER_ML -> Icons.Outlined.WaterDrop
}