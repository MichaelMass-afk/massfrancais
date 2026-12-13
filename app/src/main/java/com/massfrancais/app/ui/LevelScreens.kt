package com.massfrancais.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.massfrancais.app.game.AppViewModel

@Composable
fun LevelListScreen(vm: AppViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(
            title = "MassFrançais",
            subtitle = "Choisissez votre niveau de français"
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    SettingsRow(
                        icon = { Icon(Icons.Filled.Timer, contentDescription = null, tint = BluePrimary) },
                        label = "Mode chronométré (20 s par exercice)",
                        checked = vm.timedMode,
                        onToggle = { vm.toggleTimedMode() }
                    )
                    SettingsRow(
                        icon = { Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = BluePrimary) },
                        label = "Effets sonores",
                        checked = vm.soundEnabled,
                        onToggle = { vm.toggleSound() }
                    )
                }
            }
            itemsIndexed(vm.levels) { index, level ->
                val completed = vm.completedSteps(level.id, level.steps.size)
                Card(
                    onClick = { vm.openSteps(index) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = level.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = level.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LinearProgressIndicator(
                                progress = {
                                    if (level.steps.isEmpty()) 0f
                                    else completed.toFloat() / level.steps.size
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.padding(start = 12.dp))
                            Text(
                                text = "$completed / ${level.steps.size}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: @Composable () -> Unit,
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.padding(start = 10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

@Composable
fun StepListScreen(vm: AppViewModel, levelIndex: Int) {
    val level = vm.levels.getOrNull(levelIndex) ?: return
    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(
            title = level.name,
            subtitle = "Terminez une étape avec au moins 70 % pour débloquer la suivante",
            showBack = true,
            onBack = { vm.openLevels() }
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(level.steps) { stepIndex, step ->
                val unlocked = vm.isStepUnlocked(level.id, stepIndex)
                val best = vm.scoreFor(level.id, stepIndex)
                Card(
                    onClick = { if (unlocked) vm.startStep(levelIndex, stepIndex) },
                    enabled = unlocked,
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stepIndex + 1}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (unlocked) BluePrimary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (unlocked && best > 0) {
                                StarsRow(filledStars = vm.starsFor(best))
                            } else if (!unlocked) {
                                Text(
                                    text = "Terminé à 70 % minimum pour débloquer",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        if (unlocked && best > 0) {
                            Text(
                                text = "$best %",
                                style = MaterialTheme.typography.labelLarge,
                                color = CorrectGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

