package com.example.ea.ui.shared.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ea.R
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import java.io.File

/**
 * 头像选择器组件 - 支持相册选择和相机拍照
 */
@Composable
fun AvatarPicker(
    currentAvatarUri: String?,
    defaultResId: Int = R.drawable.ic_cat_cute,
    size: Dp = 80.dp,
    onImageSelected: (Uri) -> Unit
) {
    val context = LocalContext.current
    var showPicker by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { onImageSelected(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            val file = File(context.filesDir, "avatars/camera_${System.currentTimeMillis()}.jpg")
            file.parentFile?.mkdirs()
            file.outputStream().use { out ->
                it.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
            }
            onImageSelected(Uri.fromFile(file))
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(PeachPrimaryLight)
            .clickable { showPicker = true },
        contentAlignment = Alignment.Center
    ) {
        if (currentAvatarUri != null && File(currentAvatarUri).exists()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(currentAvatarUri))
                    .crossfade(true)
                    .build(),
                contentDescription = "头像",
                modifier = Modifier.size(size).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = defaultResId),
                contentDescription = "默认头像",
                modifier = Modifier.size(size * 0.7f)
            )
        }

        // 相机图标
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(size * 0.3f)
                .clip(CircleShape)
                .background(PeachPrimary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.CameraAlt,
                contentDescription = "更换头像",
                tint = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.size(size * 0.18f)
            )
        }
    }

    if (showPicker) {
        ImagePickerDialog(
            onDismiss = { showPicker = false },
            onGallery = {
                showPicker = false
                galleryLauncher.launch("image/*")
            },
            onCamera = {
                showPicker = false
                cameraLauncher.launch(null)
            }
        )
    }
}
