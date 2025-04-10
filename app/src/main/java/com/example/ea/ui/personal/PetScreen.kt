package com.example.ea.ui.personal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.model.Pet
import com.example.ea.ui.personal.components.PetDialog
import com.example.ea.viewmodel.PetViewModel


@Composable
fun PetScreen(userId: Int, viewModel: PetViewModel = viewModel()) {
    val pets by viewModel.pets.collectAsState()
    var editingPet by remember { mutableStateOf<Pet?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        viewModel.loadPets(userId)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "添加宠物")
            }
        }
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)) {

            Text("🐾 我的宠物", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            pets.forEach { pet ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier
                        .padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("名称：${pet.name}", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { viewModel.deletePet(pet); viewModel.loadPets(userId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "删除")
                            }
                        }
                        Text("年龄：${pet.age} 岁")
                        Text("性别：${pet.gender}")
                        pet.history?.let { Text("病史：$it") }
                        pet.note?.let { Text("备注：$it") }

                        Spacer(modifier = Modifier.height(6.dp))
                        Button(onClick = { editingPet = pet }) {
                            Text("编辑信息")
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            PetDialog(
                title = "添加宠物",
                onDismiss = { showAddDialog = false },
                onConfirm = { name, age, gender, history, note ->
                    viewModel.addPet(userId, name, age, gender, history, note)
                    showAddDialog = false
                }
            )
        }

        editingPet?.let { pet ->
            PetDialog(
                title = "编辑宠物",
                initial = pet,
                onDismiss = { editingPet = null },
                onConfirm = { name, age, gender, history, note ->
                    viewModel.updatePet(pet.copy(
                        name = name, age = age, gender = gender,
                        history = history, note = note
                    ))
                    editingPet = null
                }
            )
        }
    }
}
