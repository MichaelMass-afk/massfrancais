package com.massfrancais.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.massfrancais.app.data.ContentRepository
import com.massfrancais.app.game.AppViewModel

@Composable
fun ResultScreen(vm: AppViewModel, levelIndex: Int, stepIndex: Int, score: Int) {
    val stars = vm.starsFor(score)
    val passed = score >= ContentRepository.PASS_SCORE
    val hasNextStep = stepIndex + 1 < vm.levels.getOrNull(levelIndex)?.steps?.size ?: false

    LaunchedEffect(passed) {
        if (passed) SoundPlayer.playWin()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (passed) "Étape réussie !" else "Étape non validée",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (passed) CorrectGreen else WrongRed
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "$score %",
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = if (passed) CorrectGreen else WrongRed
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            repeat(3) { index ->
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = if (index < stars) GoldStar else MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = when {
                score >= 95 -> "Excellent ! Vous maîtrisez parfaitement cette étape."
                score >= 80 -> "Très bien ! Encore un petit effort pour le sans-faute."
                passed -> "C'est validé ! Continuez comme ça."
                else -> "Il faut au moins 70 % pour valider l'étape. Réessayez !"
            },
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { vm.retryStep() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Rejouer l'étape")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = { vm.backToSteps() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (passed && hasNextStep) "Étape suivante"
                else "Retour aux étapes"
            )
        }
    }
}
