package com.example.ea.ui.personal

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ea.R
import com.example.ea.model.Pet
import com.example.ea.ui.personal.PetPhotoGalleryDialog
import com.example.ea.ui.personal.components.PetDialog
import com.example.ea.ui.shared.components.AvatarPicker
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.WarmSurfaceVariant
import com.example.ea.util.copyImageToInternalStorage
import com.example.ea.viewmodel.PetViewModel

private val PET_DEFAULT_ICONS = listOf(
    R.drawable.ic_cat_cute,
    R.drawable.ic_dog_cute,
    R.drawable.ic_rabbit_cute,
    R.drawable.ic_hamster_cute
)


@Composable
fun PetScreen(userId: Int, viewModel: PetViewModel = viewModel(), navController: NavController? = null) {
    val context = LocalContext.current
    val pets by viewModel.pets.collectAsState()
    var editingPet by remember { mutableStateOf<Pet?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var galleryPet by remember { mutableStateOf<Pet?>(null) }

    LaunchedEffect(userId) {
        viewModel.loadPets(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "🐾 我的宠物",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加宠物")
                Spacer(modifier = Modifier.width(4.dp))
                Text("添加")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        pets.forEach { pet ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarPicker(
                            currentAvatarUri = pet.avatarUri,
                            defaultResId = PET_DEFAULT_ICONS[pet.id.and(0x7fffffff) % PET_DEFAULT_ICONS.size],
                            size = 56.dp,
                            onImageSelected = { uri: Uri ->
                                val path = copyImageToInternalStorage(context, uri, "pet_avatars")
                                path?.let { viewModel.updatePetAvatar(pet.id, it, userId) }
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                pet.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("${pet.age}岁 · ${pet.gender}")
                        }
                        IconButton(onClick = { viewModel.deletePet(pet); viewModel.loadPets(userId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = PeachPrimary)
                        }
                    }
                    pet.history?.let { Text("病史：$it", style = MaterialTheme.typography.bodySmall) }
                    pet.note?.let { Text("备注：$it", style = MaterialTheme.typography.bodySmall) }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { editingPet = pet },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PeachPrimaryLight,
                                contentColor = PeachPrimary
                            )
                        ) { Text("编辑") }

                        OutlinedButton(
                            onClick = { galleryPet = pet },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                            Text("相册")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        PetDialog(
            title = "添加宠物 🐾",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, age, gender, history, note ->
                viewModel.addPet(userId, name, age, gender, history, note)
                showAddDialog = false
            }
        )
    }

    editingPet?.let { pet ->
        PetDialog(
            title = "编辑宠物 ✏️",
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

    galleryPet?.let { pet ->
        PetPhotoGalleryDialog(
            petId = pet.id,
            petName = pet.name,
            onDismiss = { galleryPet = null }
        )
    }
}
