package com.example.ea.viewmodel

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.repository.UserRepository
import com.example.ea.repository.UserRepository.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PersonalViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = UserRepository(application)

    private val _loginState = MutableStateFlow<LoginState>(LoginState.LoggedOut)
    val loginState: StateFlow<LoginState> = _loginState

    val sentCode = MutableStateFlow("")
    val emailInput = MutableStateFlow("")

    private val _loggedInUser = MutableStateFlow<String?>(null)
    val loggedInUser: StateFlow<String?> = _loggedInUser

    fun sendCodeToEmail() {
        val code = (100000..999999).random().toString()
        sentCode.value = code
        println("✉️ 模拟发送验证码到邮箱：${emailInput.value}，验证码是 $code")
//        viewModelScope.launch {
//            val success = EmailSender.sendCode(emailInput.value, code)
//            if (!success) {
//                _loginState.value = LoginState.Failure("发送验证码失败，请检查网络或邮箱")
//            }
//        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun registerWithCode(username: String, password: String, inputCode: String) {
        viewModelScope.launch {
            if (inputCode != sentCode.value) {
                _loginState.value = LoginState.Failure("验证码错误")
                return@launch
            }

            val success = repo.register(username, password, emailInput.value)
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
            when (val result = repo.login(username, password)) {
                is LoginResult.Success -> {
                    _loginState.value = LoginState.Success("登录成功")
                    _loggedInUser.value = username
                }
                is LoginResult.UserNotFound -> _loginState.value = LoginState.Failure("用户不存在")
                is LoginResult.WrongPassword -> _loginState.value = LoginState.Failure("密码错误")
            }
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

    fun logout() {
        _loginState.value = LoginState.LoggedOut
        _loggedInUser.value = null
    }
}

sealed class LoginState {
    object LoggedOut : LoginState()
    data class Success(val message: String) : LoginState()
    data class Failure(val error: String) : LoginState()
}
