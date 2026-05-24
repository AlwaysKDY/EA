package com.example.ea.ui.device.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ea.model.Pet
import com.example.ea.ui.theme.PeachPrimary

@Composable
fun PetSelectionDialog(
    petList: List<Pet>,
    onDismiss: () -> Unit,
    onConfirm: (Pet) -> Unit
) {
    var selectedPet by remember { mutableStateOf<Pet?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("🐾 请选择宠物") },
        text = {
            Column {
                petList.forEach { pet ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { selectedPet = pet },
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🐾 ${pet.name}（${pet.gender}，${pet.age}岁）")
                        RadioButton(
                            selected = selectedPet?.id == pet.id,
                            onClick = { selectedPet = pet },
                            colors = RadioButtonDefaults.colors(selectedColor = PeachPrimary)
                        )
                    }
                }
                if (petList.isEmpty()) {
                    Text("暂无宠物，请先添加 🐱", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedPet?.let { onConfirm(it) } },
                enabled = selectedPet != null,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
            ) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = PeachPrimary)
            }
        }
    )
}
