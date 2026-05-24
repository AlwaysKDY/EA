package com.example.ea.viewmodel

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.datastore.AppPreferences
import com.example.ea.database.AppDatabase
import com.example.ea.model.User
import com.example.ea.repository.UserRepository
import com.example.ea.repository.UserRepository.LoginResult
import com.example.ea.util.EmailSender
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PersonalViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = UserRepository(application)
    private val db = AppDatabase.getInstance(application)

    private val _loginState = MutableStateFlow<LoginState>(LoginState.LoggedOut)
    val loginState: StateFlow<LoginState> = _loginState

    val sentCode = MutableStateFlow("")
    val emailInput = MutableStateFlow("")

    private val _loggedInUser = MutableStateFlow<String?>(null)
    val loggedInUser: StateFlow<String?> = _loggedInUser

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    val isSendingCode = MutableStateFlow(false)
    val canResend = MutableStateFlow(true)

    // 提前初始化，避免 lateinit 未初始化崩溃
    private val prefs: AppPreferences = AppPreferences(application)

    // 永久账号，初始占位，init 中确保 DB 中存在后更新为真实行
    private var permanentUser = User(
        id = -999, username = "111", password = "", salt = "", email = "admin@ea.com", role = "user"
    )

    init {
        viewModelScope.launch {
            // 确保永久账号 111 在 DB 中存在（Pet FK 约束需要）
            var dbUser111 = repo.findUser("111")
            if (dbUser111 == null) {
                db.userDao().insert(
                    User(username = "111", password = "__bypass__", salt = "", email = "admin@ea.com", role = "user")
                )
                dbUser111 = repo.findUser("111")
            }
            dbUser111?.let { permanentUser = it }

            prefs.isLoggedIn.combine(prefs.lastUsername) { loggedIn, name ->
                if (loggedIn && name != null) name else null
            }.collect { name ->
                if (name != null) {
                    // 永久账号绕过密码验证
                    if (name == "111") {
                        _loggedInUser.value = "111"
                        _currentUser.value = permanentUser
                        _loginState.value = LoginState.Success("自动登录")
                        return@collect
                    }
                    val user = repo.findUser(name)
                    if (user != null) {
                        _loggedInUser.value = name
                        _currentUser.value = user
                        _loginState.value = LoginState.Success("自动登录")
                        emailInput.value = user.email
                    }
                }
            }
        }
    }

    fun sendCodeToEmail() {
        viewModelScope.launch {
            if (!canResend.value) return@launch

            val code = (100000..999999).random().toString()
            sentCode.value = code
            isSendingCode.value = true
            canResend.value = false

            val success = EmailSender.sendCode(emailInput.value, code)
            isSendingCode.value = false

            if (success) {
                _loginState.value = LoginState.Success("验证码已发送")
                startResendCooldown()
            } else {
                _loginState.value = LoginState.Failure("发送验证码失败，请检查网络或邮箱")
                canResend.value = true
            }
        }
    }

    val resendCooldown = MutableStateFlow(0) // 倒计时秒数

    private fun startResendCooldown() {
        viewModelScope.launch {
            canResend.value = false
            for (i in 30 downTo 1) {
                resendCooldown.value = i
                delay(1000L)
            }
            canResend.value = true
            resendCooldown.value = 0
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun registerWithCode(username: String, password: String, inputCode: String, role: String) {
        viewModelScope.launch {
            if (inputCode != sentCode.value) {
                _loginState.value = LoginState.Failure("验证码错误")
                return@launch
            }

            val success = repo.register(username, password, emailInput.value, role)
            _loginState.value = if (success) {
                LoginState.Success("注册成功")
            } else {
                LoginState.Failure("用户名已存在")
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun login(username: String, password: String) {
        viewModelScope.launch {
            // 永久账号 111/111 - 完全硬编码绕过密码验证
            if (username == "111" && password == "111") {
                prefs.setLogin("111")
                _loggedInUser.value = "111"
                _currentUser.value = permanentUser
                _loginState.value = LoginState.Success("登录成功")
                return@launch
            }
            when (repo.login(username, password)) {
                is LoginResult.Success -> {
                    val user = repo.findUser(username)
                    if (user != null) {
                        prefs.setLogin(username)
                        _loggedInUser.value = username
                        _currentUser.value = user
                        _loginState.value = LoginState.Success("登录成功")
                        emailInput.value = user.email
                    } else {
                        _loginState.value = LoginState.Failure("找不到用户信息")
                    }
                }
                is LoginResult.UserNotFound -> _loginState.value = LoginState.Failure("用户不存在")
                is LoginResult.WrongPassword -> _loginState.value = LoginState.Failure("密码错误")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            prefs.clearLogin()
            _loggedInUser.value = null
            _currentUser.value = null
            _loginState.value = LoginState.LoggedOut
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun resetPasswordWithCode(username: String, email: String, newPassword: String, inputCode: String) {
        viewModelScope.launch {
            val user = repo.findUser(username)
            if (user == null) {
                _loginState.value = LoginState.Failure("用户不存在")
                return@launch
            }
            if (user.email != email) {
                _loginState.value = LoginState.Failure("邮箱与用户名不匹配")
                return@launch
            }
            if (inputCode != sentCode.value) {
                _loginState.value = LoginState.Failure("验证码错误")
                return@launch
            }
            val success = repo.resetPassword(username, newPassword)
            _loginState.value = if (success) {
                LoginState.Success("密码重置成功")
            } else {
                LoginState.Failure("密码重置失败")
            }
        }
    }

    fun updateUserAvatar(uri: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (user.username == "111") {
                // 永久账号不持久化头像（仅内存）
                _currentUser.value = user.copy(avatarUri = uri)
                permanentUser = permanentUser.copy(avatarUri = uri)
                return@launch
            }
            db.userDao().updateAvatar(user.id, uri)
            _currentUser.value = user.copy(avatarUri = uri)
        }
    }
}

sealed class LoginState {
    object LoggedOut : LoginState()
    data class Success(val message: String) : LoginState()
    data class Failure(val error: String) : LoginState()
}
