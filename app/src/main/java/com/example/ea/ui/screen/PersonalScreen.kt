package com.example.ea.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.ui.components.FindPasswordDialog
import com.example.ea.viewmodel.LoginState
import com.example.ea.viewmodel.PersonalViewModel
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PersonalScreen(viewModel: PersonalViewModel = viewModel()) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val loginState by viewModel.loginState.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var isRegistering by remember { mutableStateOf(false) }

    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success || loginState is LoginState.Failure) {
            isRegistering = false
            email = ""
            code = ""
            viewModel.emailInput.value = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("个人中心", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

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
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { isRegistering = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("注册")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    isRegistering = false
                    email = ""
                    code = ""
                    viewModel.emailInput.value = ""
                    viewModel.login(username, password)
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
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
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
                Button(
                    onClick = { viewModel.sendCodeToEmail() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("发送")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.registerWithCode(username, password, code) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("确认注册")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { showRecoveryDialog = true }) {
            Text("找回密码")
        }

        when (val state = loginState) {
            is LoginState.Success -> Text(
                "✅ ${state.message}",
                color = MaterialTheme.colorScheme.primary
            )

            is LoginState.Failure -> Text(
                "❌ ${state.error}",
                color = MaterialTheme.colorScheme.error
            )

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
            }
        )
    }
}
