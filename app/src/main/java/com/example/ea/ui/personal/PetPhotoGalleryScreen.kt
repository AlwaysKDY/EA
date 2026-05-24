package com.example.ea.ui.personal

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoveDown
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ea.model.PetPhoto
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.WarmBackground
import com.example.ea.util.copyImageToInternalStorage
import com.example.ea.viewmodel.PetViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetPhotoGalleryScreen(
    petId: Int,
    petName: String,
    onBack: () -> Unit,
    viewModel: PetViewModel = viewModel()
) {
    val context = LocalContext.current
    val photos by viewModel.photos.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("📸 日常记录", "🏥 病情照片")
    val categories = listOf("daily", "medical")
    val selectedPhotos = remember { mutableStateListOf<Long>() }
    var isSelectMode by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            val path = copyImageToInternalStorage(context, uri, "pet_photos/$petId")
            path?.let {
                viewModel.addPhoto(petId, it, categories[selectedTab])
            }
        }
    }

    LaunchedEffect(petId, selectedTab) {
        viewModel.loadPhotos(petId, categories[selectedTab])
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$petName 的相册 📷") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmBackground),
                actions = {
                    if (isSelectMode && selectedPhotos.isNotEmpty()) {
                        // 移动到另一分类
                        IconButton(onClick = {
                            val targetCategory = if (selectedTab == 0) "medical" else "daily"
                            viewModel.movePhotos(selectedPhotos.toList(), targetCategory, petId)
                            selectedPhotos.clear()
                            isSelectMode = false
                            viewModel.loadPhotos(petId, categories[selectedTab])
                        }) {
                            Icon(Icons.Rounded.MoveDown, contentDescription = "移动", tint = PeachPrimary)
                        }
                        // 上报医生（仅病情照片）
                        if (selectedTab == 1) {
                            IconButton(onClick = {
                                // TODO: 上报医生功能
                                selectedPhotos.clear()
                                isSelectMode = false
                            }) {
                                Icon(Icons.Rounded.Send, contentDescription = "上报医生", tint = PeachPrimary)
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { galleryLauncher.launch("image/*") },
                shape = RoundedCornerShape(18.dp),
                containerColor = PeachPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加照片")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(WarmBackground)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = WarmBackground,
                contentColor = PeachPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PeachPrimary
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = index == selectedTab,
                        onClick = {
                            selectedTab = index
                            selectedPhotos.clear()
                            isSelectMode = false
                        },
                        text = { Text(title, fontWeight = if (index == selectedTab) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            if (photos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无照片，点击 + 添加 🐾", color = com.example.ea.ui.theme.TextSecondary)
                }
            } else {
                // 操作提示
                if (isSelectMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("已选 ${selectedPhotos.size} 张", color = PeachPrimary, fontWeight = FontWeight.SemiBold)
                        Button(
                            onClick = { isSelectMode = false; selectedPhotos.clear() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PeachPrimaryLight, contentColor = PeachPrimary)
                        ) { Text("取消") }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(photos) { photo ->
                        PhotoGridItem(
                            photo = photo,
                            isSelected = selectedPhotos.contains(photo.id),
                            isSelectMode = isSelectMode,
                            onClick = {
                                if (isSelectMode) {
                                    if (selectedPhotos.contains(photo.id)) {
                                        selectedPhotos.remove(photo.id)
                                    } else {
                                        selectedPhotos.add(photo.id)
                                    }
                                }
                            },
                            onLongClick = {
                                isSelectMode = true
                                selectedPhotos.add(photo.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoGridItem(
    photo: PetPhoto,
    isSelected: Boolean,
    isSelectMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) PeachPrimary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = if (isSelectMode) onClick else onLongClick)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(File(photo.uri))
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(PeachPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun PetPhotoGalleryDialog(
    petId: Int,
    petName: String,
    onDismiss: () -> Unit,
    viewModel: PetViewModel = viewModel()
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(24.dp),
            color = WarmBackground
        ) {
            PetPhotoGalleryScreen(
                petId = petId,
                petName = petName,
                onBack = onDismiss,
                viewModel = viewModel
            )
        }
    }
}
