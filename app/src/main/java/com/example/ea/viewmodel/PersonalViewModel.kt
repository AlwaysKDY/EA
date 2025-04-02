package com.example.ea.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PersonalViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = UserRepository(application)

    private val _loginState = MutableStateFlow<LoginState>(LoginState.LoggedOut)
    val loginState: StateFlow<LoginState> = _loginState

    fun register(username: String, password: String) {
        viewModelScope.launch {
            val success = repo.register(username, password)
            _loginState.value = if (success) {
                LoginState.Success("注册成功")
            } else {
                LoginState.Failure("用户名已存在")
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            val success = repo.login(username, password)
            _loginState.value = if (success) {
                LoginState.Success("登录成功")
            } else {
                LoginState.Failure("用户名或密码错误")
            }
        }
    }

    fun logout() {
        _loginState.value = LoginState.LoggedOut
    }
}

sealed class LoginState {
    object LoggedOut : LoginState()
    data class Success(val message: String) : LoginState()
    data class Failure(val error: String) : LoginState()
}
