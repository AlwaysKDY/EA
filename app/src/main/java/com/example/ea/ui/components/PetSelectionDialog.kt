package com.example.ea.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ea.model.Pet

@Composable
fun PetSelectionDialog(
    petList: List<Pet>,
    onDismiss: () -> Unit,
    onConfirm: (Pet) -> Unit
) {
    var selectedPet by remember { mutableStateOf<Pet?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("请选择要绑定的宠物") },
        text = {
            Column {
                petList.forEach { pet ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedPet = pet },
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🐾 ${pet.name}（${pet.gender}，${pet.age}岁）")
                        RadioButton(
                            selected = selectedPet?.id == pet.id,
                            onClick = { selectedPet = pet }
                        )
                    }
                }
                if (petList.isEmpty()) {
                    Text("暂无宠物，请先添加", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedPet?.let { onConfirm(it) }
                },
                enabled = selectedPet != null
            ) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
