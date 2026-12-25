package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors

@Composable
fun SavingsGoalDialog(
    currentTitle: String,
    currentTargetBdt: Double,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf(currentTitle) }
    var target by remember { mutableStateOf(currentTargetBdt.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = { Text(strings.savingsGoal, color = colors.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal name (e.g. Cox's Bazar Trip)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Target amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = target.toDoubleOrNull()
                    if (title.isNotBlank() && value != null && value >= 100.0) {
                        onSave(title, value)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = colors.muted)
            }
        }
    )
}
