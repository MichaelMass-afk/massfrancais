package com.massfrancais.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.massfrancais.app.data.Exercise
import com.massfrancais.app.game.AppViewModel
import kotlinx.coroutines.delay

private const val EXERCISE_TIME_MS = 20_000L

@Composable
fun PlayScreen(vm: AppViewModel) {
    val exercises = vm.playExercises
    val index = vm.playIndex
    if (index >= exercises.size) return
    val exercise = exercises[index]

    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(
            title = "Étape ${vm.playStepIndex + 1}",
            subtitle = "Exercice ${index + 1} sur ${exercises.size}",
            showBack = true,
            onBack = { vm.backToSteps() }
        )
        LinearProgressIndicator(
            progress = { index.toFloat() / exercises.size },
            modifier = Modifier.fillMaxWidth()
        )
        when (exercise) {
            is Exercise.Choice -> ChoiceExercise(vm, exercise)
            is Exercise.Match -> MatchExercise(vm, exercise)
        }
    }
}

@Composable
private fun ChoiceExercise(vm: AppViewModel, exercise: Exercise.Choice) {
    var selected by remember(exercise) { mutableStateOf<Int?>(null) }
    var checked by remember(exercise) { mutableStateOf(false) }
    var timedOut by remember(exercise) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ExerciseTimer(vm, exercise, checked) {
            timedOut = true
            checked = true
            vm.registerAnswer(false)
            SoundPlayer.playWrong()
        }
        Text(
            text = exercise.prompt,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        exercise.options.forEachIndexed { optionIndex, option ->
            val isAnswer = optionIndex == exercise.answerIndex
            val containerColor = when {
                !checked -> if (selected == optionIndex) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
                isAnswer -> CorrectGreen.copy(alpha = 0.15f)
                selected == optionIndex -> WrongRed.copy(alpha = 0.15f)
                else -> MaterialTheme.colorScheme.surface
            }
            Card(
                onClick = { if (!checked) selected = optionIndex },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = containerColor)
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        if (checked) {
            val correct = !timedOut && selected == exercise.answerIndex
            Text(
                text = when {
                    timedOut -> "Temps écoulé !"
                    correct -> "Bravo, c'est correct !"
                    else -> "Ce n'est pas la bonne réponse."
                },
                color = if (correct) CorrectGreen else WrongRed,
                style = MaterialTheme.typography.titleSmall
            )
            exercise.explanation?.let {
                Text(text = it, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = { vm.nextExercise() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continuer")
            }
        } else {
            Button(
                onClick = {
                    checked = true
                    val correct = selected == exercise.answerIndex
                    vm.registerAnswer(correct)
                    if (correct) SoundPlayer.playCorrect() else SoundPlayer.playWrong()
                },
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Vérifier")
            }
        }
    }
}

@Composable
private fun MatchExercise(vm: AppViewModel, exercise: Exercise.Match) {
    val rightOrder = remember(exercise) { exercise.pairs.indices.shuffled() }
    var selectedLeft by remember(exercise) { mutableStateOf<Int?>(null) }
    var matched by remember(exercise) { mutableStateOf(setOf<Int>()) }
    var errors by remember(exercise) { mutableIntStateOf(0) }
    var checked by remember(exercise) { mutableStateOf(false) }
    var timedOut by remember(exercise) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ExerciseTimer(vm, exercise, checked) {
            timedOut = true
            checked = true
            vm.registerAnswer(false)
            SoundPlayer.playWrong()
        }
        Text(
            text = exercise.prompt,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Row(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercise.pairs.forEachIndexed { leftIndex, pair ->
                    MatchCell(
                        label = pair.left,
                        selected = selectedLeft == leftIndex,
                        done = leftIndex in matched,
                        enabled = !checked && leftIndex !in matched,
                        onClick = { selectedLeft = leftIndex }
                    )
                }
            }
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rightOrder.forEach { rightIndex ->
                    MatchCell(
                        label = exercise.pairs[rightIndex].right,
                        selected = false,
                        done = rightIndex in matched,
                        enabled = !checked && rightIndex !in matched,
                        onClick = {
                            val left = selectedLeft
                            if (left != null) {
                                selectedLeft = null
                                if (left == rightIndex) {
                                    val newMatched = matched + left
                                    matched = newMatched
                                    if (newMatched.size == exercise.pairs.size) {
                                        checked = true
                                        vm.registerAnswer(errors == 0)
                                        if (errors == 0) SoundPlayer.playCorrect() else SoundPlayer.playWrong()
                                    }
                                } else {
                                    errors++
                                }
                            }
                        }
                    )
                }
            }
        }
        if (errors > 0 && !checked) {
            Text(
                text = "Erreurs : $errors",
                color = WrongRed,
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (checked) {
            Text(
                text = when {
                    timedOut -> "Temps écoulé !"
                    errors == 0 -> "Parfait, toutes les associations sont correctes !"
                    else -> "Associations terminées avec $errors erreur(s)."
                },
                color = if (!timedOut && errors == 0) CorrectGreen else WrongRed,
                style = MaterialTheme.typography.titleSmall
            )
            Button(
                onClick = { vm.nextExercise() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continuer")
            }
        }
    }
}

@Composable
private fun ExerciseTimer(
    vm: AppViewModel,
    exercise: Exercise,
    checked: Boolean,
    onTimeout: () -> Unit
) {
    if (!vm.timedMode) return
    var timeLeftMs by remember(exercise) { mutableLongStateOf(EXERCISE_TIME_MS) }

    LaunchedEffect(exercise, checked) {
        if (checked) return@LaunchedEffect
        while (timeLeftMs > 0) {
            delay(100)
            timeLeftMs -= 100
        }
        if (!checked) onTimeout()
    }

    val fraction = (timeLeftMs.toFloat() / EXERCISE_TIME_MS).coerceIn(0f, 1f)
    val urgent = fraction < 0.25f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Timer,
            contentDescription = null,
            tint = if (urgent) WrongRed else BluePrimary
        )
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        LinearProgressIndicator(
            progress = { fraction },
            color = if (urgent) WrongRed else BluePrimary,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.padding(horizontal = 6.dp))
        Text(
            text = "${(timeLeftMs + 999) / 1000} s",
            style = MaterialTheme.typography.labelLarge,
            color = if (urgent) WrongRed else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MatchCell(
    label: String,
    selected: Boolean,
    done: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val containerColor = when {
        done -> CorrectGreen.copy(alpha = 0.15f)
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (done) CorrectGreen else Color.Unspecified
        )
    }
}
