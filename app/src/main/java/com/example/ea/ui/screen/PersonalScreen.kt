package com.example.ea.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.viewmodel.LoginState
import com.example.ea.viewmodel.PersonalViewModel
import com.example.ea.ui.components.FindPasswordDialog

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
            Text("✅ 欢迎您，$loggedInUser", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { viewModel.logout() }, modifier = Modifier.fillMaxWidth()) {
                Text("注销")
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
                            viewModel.registerWithCode(username, password, code)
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
