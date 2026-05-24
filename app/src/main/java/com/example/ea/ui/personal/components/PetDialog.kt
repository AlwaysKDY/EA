package com.example.ea.ui.personal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ea.model.Pet
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.WarmBackground
import com.example.ea.ui.theme.WarmSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetDialog(
    title: String,
    initial: Pet? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String, String?, String?) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var age by remember { mutableStateOf(initial?.age?.toString() ?: "") }
    var gender by remember { mutableStateOf(initial?.gender ?: "公") }
    var expanded by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(initial?.history ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    val isFormValid = name.isNotBlank() && age.toIntOrNull() != null

    val warmFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PeachPrimary,
        unfocusedBorderColor = PeachPrimaryLight,
        cursorColor = PeachPrimary,
        focusedLabelColor = PeachPrimary,
        unfocusedLabelColor = PeachPrimary.copy(alpha = 0.7f),
        focusedLeadingIconColor = PeachPrimary,
        unfocusedLeadingIconColor = PeachPrimary.copy(alpha = 0.7f)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = WarmBackground,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🐾", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 名称
                    WarmOutlinedField(
                        value = name,
                        onValueChange = { name = it },
                        label = "宠物名称 *",
                        icon = Icons.Default.Pets,
                        isError = name.isBlank(),
                        colors = warmFieldColors
                    )

                    // 年龄
                    WarmOutlinedField(
                        value = age,
                        onValueChange = { age = it },
                        label = "年龄（岁）*",
                        icon = Icons.Default.Cake,
                        isError = age.toIntOrNull() == null && age.isNotEmpty(),
                        keyboardType = KeyboardType.Number,
                        colors = warmFieldColors
                    )

                    // 性别下拉
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = if (gender == "公") "公 🐕" else "母 🐈",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("性别 *") },
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            shape = RoundedCornerShape(16.dp),
                            colors = warmFieldColors,
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            listOf("公" to "公 🐕", "母" to "母 🐈").forEach { (value, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = { gender = value; expanded = false }
                                )
                            }
                        }
                    }

                    // 病史（可选）
                    WarmOutlinedField(
                        value = history,
                        onValueChange = { history = it },
                        label = "病史（可选）",
                        icon = Icons.Default.Notes,
                        colors = warmFieldColors
                    )

                    // 备注（可选）
                    WarmOutlinedField(
                        value = note,
                        onValueChange = { note = it },
                        label = "备注（可选）",
                        icon = Icons.Default.Notes,
                        colors = warmFieldColors
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ageInt = age.toIntOrNull() ?: 0
                    onConfirm(name, ageInt, gender, history.ifEmpty { null }, note.ifEmpty { null })
                },
                enabled = isFormValid,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
            ) {
                Text("确认 ✓", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("取消", color = PeachPrimary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WarmOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    colors: androidx.compose.material3.TextFieldColors
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
        isError = isError,
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = colors,
        modifier = Modifier.fillMaxWidth()
    )
}
