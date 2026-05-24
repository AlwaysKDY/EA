package com.example.ea.ui.personal

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ea.R
import com.example.ea.model.User
import com.example.ea.ui.personal.components.FindPasswordDialog
import com.example.ea.ui.shared.components.AvatarPicker
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.TextSecondary
import com.example.ea.ui.theme.WarmBackground
import com.example.ea.ui.theme.WarmSurfaceVariant
import com.example.ea.util.copyImageToInternalStorage
import com.example.ea.viewmodel.LoginState
import com.example.ea.viewmodel.PersonalViewModel
import java.io.File

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PersonalScreen(
    viewModel: PersonalViewModel = viewModel(),
    navController: androidx.navigation.NavController? = null
) {
    val focusManager = LocalFocusManager.current
    val loginState by viewModel.loginState.collectAsState()
    val loggedInUser by viewModel.loggedInUser.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var isRegistering by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    when {
        // ── 已登录且用户信息已加载 ──────────────────────────────────────
        loggedInUser != null && currentUser != null -> {
            val user = currentUser!!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmBackground)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(14.dp))

                    // ── 顶部标题栏 + 右上角头像 ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.ic_cat_cute),
                                contentDescription = null,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "我的宠物",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // 右上角头像按钮
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { showProfileDialog = true }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(PeachPrimaryLight),
                                contentAlignment = Alignment.Center
                            ) {
                                val context = LocalContext.current
                                val avatarFile = user.avatarUri?.let { File(it) }
                                if (avatarFile != null && avatarFile.exists()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(avatarFile)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "头像",
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.ic_cat_cute),
                                        contentDescription = null,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Text(
                                user.username,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    PetScreen(userId = user.id, navController = navController)
                }
            }

            // 个人信息弹窗
            if (showProfileDialog) {
                ProfileDialog(
                    user = user,
                    viewModel = viewModel,
                    onDismiss = { showProfileDialog = false }
                )
            }
        }

        // ── 已登录但用户信息加载中 ──────────────────────────────────────
        loggedInUser != null && currentUser == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmBackground),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PeachPrimary)
            }
        }

        // ── 未登录：登录/注册表单 ──────────────────────────────────────
        else -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmBackground)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_cat_cute),
                            contentDescription = null,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "我的空间",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    AnimatedVisibility(visible = true) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_dog_cute),
                                        contentDescription = null,
                                        modifier = Modifier.size(80.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "登录/注册",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = username,
                                    onValueChange = { username = it },
                                    label = { Text("用户名") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    trailingIcon = {
                                        if (username.isNotEmpty()) {
                                            IconButton(onClick = { username = "" }) {
                                                Icon(Icons.Default.Clear, contentDescription = null)
                                            }
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text("密码") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        Row {
                                            if (password.isNotEmpty()) {
                                                IconButton(onClick = { password = "" }) {
                                                    Icon(Icons.Default.Clear, contentDescription = null)
                                                }
                                            }
                                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                Icon(
                                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = null
                                                )
                                            }
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { isRegistering = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PeachPrimaryLight,
                                            contentColor = PeachPrimary
                                        )
                                    ) { Text("注册", fontWeight = FontWeight.Bold) }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Button(
                                        onClick = {
                                            viewModel.login(username, password)
                                            isRegistering = false
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
                                    ) { Text("登录", fontWeight = FontWeight.Bold) }
                                }

                                if (isRegistering) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    var selectedRole by remember { mutableStateOf("user") }

                                    Text("注册角色", style = MaterialTheme.typography.labelLarge)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = selectedRole == "user",
                                            onClick = { selectedRole = "user" },
                                            colors = RadioButtonDefaults.colors(selectedColor = PeachPrimary)
                                        )
                                        Text("🐾 宠物主人", modifier = Modifier.padding(end = 16.dp))
                                        RadioButton(
                                            selected = selectedRole == "doctor",
                                            onClick = { selectedRole = "doctor" },
                                            colors = RadioButtonDefaults.colors(selectedColor = PeachPrimary)
                                        )
                                        Text("🩺 医生")
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it; viewModel.emailInput.value = it },
                                        label = { Text("邮箱") },
                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = code,
                                            onValueChange = { code = it },
                                            label = { Text("验证码") },
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.weight(2f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        val isSending by viewModel.isSendingCode.collectAsState()
                                        val canResend by viewModel.canResend.collectAsState()
                                        val cooldownSeconds by viewModel.resendCooldown.collectAsState()
                                        Button(
                                            onClick = { viewModel.sendCodeToEmail() },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary),
                                            enabled = canResend && !isSending
                                        ) {
                                            when {
                                                isSending -> Text("发送中...", fontSize = 12.sp)
                                                !canResend -> Text("${cooldownSeconds}s", fontSize = 12.sp)
                                                else -> Text("发送", fontSize = 12.sp)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            viewModel.registerWithCode(username, password, code, selectedRole)
                                            isRegistering = false
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
                                    ) { Text("确认注册 🐾") }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                TextButton(
                                    onClick = { showRecoveryDialog = true },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) { Text("忘记密码？", color = PeachPrimary) }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (val state = loginState) {
                        is LoginState.Success -> Text("✅ ${state.message}", color = MaterialTheme.colorScheme.primary)
                        is LoginState.Failure -> Text("❌ ${state.error}", color = MaterialTheme.colorScheme.error)
                        is LoginState.LoggedOut -> {}
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        FindPasswordDialog(
            username = username,
            onDismiss = { showRecoveryDialog = false },
            onReset = { inputUsername, inputEmail, newPass, inputCode ->
                viewModel.resetPasswordWithCode(inputUsername, inputEmail, newPass, inputCode)
                showRecoveryDialog = false
            },
            onSendCode = { _, inputEmail ->
                viewModel.emailInput.value = inputEmail
                viewModel.sendCodeToEmail()
            },
            canResend = viewModel.canResend.collectAsState(),
            isSending = viewModel.isSendingCode.collectAsState(),
            cooldownSeconds = viewModel.resendCooldown.collectAsState()
        )
    }
}

private val USER_DEFAULT_ICONS = listOf(
    R.drawable.ic_cat_cute,
    R.drawable.ic_dog_cute,
    R.drawable.ic_rabbit_cute,
    R.drawable.ic_hamster_cute
)

// ── 个人信息弹窗 ──────────────────────────────────────────────────────────────
@Composable
private fun ProfileDialog(
    user: User,
    viewModel: PersonalViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = PeachPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("个人信息", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 头像选择器（可修改）
                AvatarPicker(
                    currentAvatarUri = user.avatarUri,
                    defaultResId = USER_DEFAULT_ICONS[user.id.and(0x7fffffff) % USER_DEFAULT_ICONS.size],
                    size = 90.dp,
                    onImageSelected = { uri ->
                        val path = copyImageToInternalStorage(context, uri, "avatars")
                        path?.let { viewModel.updateUserAvatar(it) }
                    }
                )

                // 点击提示文字
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = PeachPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "点击头像修改",
                        style = MaterialTheme.typography.labelSmall,
                        color = PeachPrimary
                    )
                }

                // 用户信息卡片
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBackground)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👤", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                user.username,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (user.role == "doctor") "🩺" else "🐾", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (user.role == "doctor") "医生" else "宠物主人",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // 退出登录
                Button(
                    onClick = { viewModel.logout(); onDismiss() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("退出登录")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭", color = PeachPrimary)
            }
        }
    )
}
