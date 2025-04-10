package com.example.ea.ui.personal

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.ui.personal.components.FindPasswordDialog
import com.example.ea.viewmodel.LoginState
import com.example.ea.viewmodel.PersonalViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PersonalScreen(viewModel: PersonalViewModel = viewModel()) {
    val context = LocalFocusManager.current
    val loginState by viewModel.loginState.collectAsState()
    val loggedInUser by viewModel.loggedInUser.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var isRegistering by remember { mutableStateOf(false) }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text("个人中心", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        if (loggedInUser != null) {
            val currentUser by viewModel.currentUser.collectAsState()

            currentUser?.let { user ->
                Column {
                    Text("✅ 欢迎您，${user.username}", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("👤 角色: ${user.role}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("注销")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    PetScreen(userId = user.id)
                }
            } ?: run {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }

        AnimatedVisibility(visible = loggedInUser == null) {
            Column {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("用户名") },
                    singleLine = true,
                    trailingIcon = {
                        if (username.isNotEmpty()) {
                            IconButton(onClick = { username = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "清除用户名")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("密码") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row {
                            if (password.isNotEmpty()) {
                                IconButton(onClick = { password = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "清除密码")
                                }
                            }
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "切换密码可见性"
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { context.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            isRegistering = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("注册")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            viewModel.login(username, password)
                            isRegistering = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("登录")
                    }
                }

                if (isRegistering) {
                    Spacer(modifier = Modifier.height(16.dp))

                    var selectedRole by remember { mutableStateOf("user") } // 默认是普通用户

                    Text("注册角色", style = MaterialTheme.typography.labelLarge)
                    Row {
                        RadioButton(
                            selected = selectedRole == "user",
                            onClick = { selectedRole = "user" }
                        )
                        Text("用户", modifier = Modifier.padding(end = 16.dp))

                        RadioButton(
                            selected = selectedRole == "doctor",
                            onClick = { selectedRole = "doctor" }
                        )
                        Text("医生")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            viewModel.emailInput.value = it
                        },
                        label = { Text("邮箱") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            label = { Text("验证码") },
                            modifier = Modifier.weight(2f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val isSending by viewModel.isSendingCode.collectAsState()
                        val canResend by viewModel.canResend.collectAsState()
                        val cooldownSeconds by viewModel.resendCooldown.collectAsState()
                        Button(
                            onClick = { viewModel.sendCodeToEmail() },
                            modifier = Modifier.weight(1f),
                            enabled = canResend && !isSending
                        ) {
                            when {
                                isSending -> Text("发送中...")
                                !canResend -> Text("(${cooldownSeconds}s)后再试")
                                else -> Text("发送")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.registerWithCode(username, password, code, selectedRole)
                            isRegistering = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("确认注册")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = { showRecoveryDialog = true }) {
                    Text("找回密码")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (val state = loginState) {
            is LoginState.Success -> Text("✅ ${state.message}", color = MaterialTheme.colorScheme.primary)
            is LoginState.Failure -> Text("❌ ${state.error}", color = MaterialTheme.colorScheme.error)
            is LoginState.LoggedOut -> Text("未登录")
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
            onSendCode = { inputUsername, inputEmail ->
                viewModel.emailInput.value = inputEmail
                viewModel.sendCodeToEmail()
            },
            canResend = viewModel.canResend.collectAsState(),
            isSending = viewModel.isSendingCode.collectAsState(),
            cooldownSeconds = viewModel.resendCooldown.collectAsState()
        )
    }
}
