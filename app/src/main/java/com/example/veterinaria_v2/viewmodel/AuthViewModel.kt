package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.AuthState
import com.example.veterinaria_v2.model.Usuario
import com.example.veterinaria_v2.model.RolUsuario
import com.example.veterinaria_v2.repository.UsuarioRepository
import com.example.veterinaria_v2.repository.impl.UsuarioRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar la autenticación
 * Siguiendo Single Responsibility Principle (SRP): Solo maneja la lógica de autenticación
 */
class AuthViewModel(
    private val usuarioRepository: UsuarioRepository = UsuarioRepositoryImpl.getInstance()
) : ViewModel() {

    // Estados de autenticación
    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Estados de UI para login
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    // Estados para registro
    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    // Estados para errores de validación
    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _nombreError = MutableStateFlow<String?>(null)
    val nombreError: StateFlow<String?> = _nombreError.asStateFlow()

    // Estado para mensaje de éxito (recuperación de contraseña)
    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    // Usuario actual
    private val _currentUser = MutableStateFlow<Usuario?>(null)
    val currentUser: StateFlow<Usuario?> = _currentUser.asStateFlow()

    init {
        checkAuthState()
    }

    /**
     * Verifica el estado de autenticación al iniciar
     */
    private fun checkAuthState() {
        viewModelScope.launch {
            val user = usuarioRepository.getCurrentUser()
            if (user != null) {
                _currentUser.value = user
                _authState.value = AuthState.Authenticated(user)
            } else {
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    /**
     * Actualiza el email
     */
    fun onEmailChange(value: String) {
        _email.value = value
        _emailError.value = null
    }

    /**
     * Actualiza la contraseña
     */
    fun onPasswordChange(value: String) {
        _password.value = value
        _passwordError.value = null
    }

    /**
     * Actualiza el nombre
     */
    fun onNombreChange(value: String) {
        _nombre.value = value
        _nombreError.value = null
    }

    /**
     * Actualiza la confirmación de contraseña
     */
    fun onConfirmPasswordChange(value: String) {
        _confirmPassword.value = value
    }

    /**
     * Alterna la visibilidad de la contraseña
     */
    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    /**
     * Realiza el inicio de sesión
     */
    fun login() {
        // Validar campos
        if (!validateLoginFields()) return

        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val result = usuarioRepository.login(_email.value.trim(), _password.value)

            result.fold(
                onSuccess = { usuario ->
                    _currentUser.value = usuario
                    _authState.value = AuthState.Authenticated(usuario)
                    clearFields()
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(
                        error.message ?: "Error desconocido al iniciar sesión"
                    )
                }
            )
        }
    }

    /**
     * Registra un nuevo usuario
     */
    fun register() {
        // Validar campos
        if (!validateRegisterFields()) return

        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val nuevoUsuario = Usuario(
                email = _email.value.trim(),
                password = _password.value,
                nombre = _nombre.value.trim(),
                rol = RolUsuario.DUENO // Por defecto, los nuevos usuarios son dueños
            )

            val result = usuarioRepository.register(nuevoUsuario)

            result.fold(
                onSuccess = { usuario ->
                    _currentUser.value = usuario
                    _authState.value = AuthState.Authenticated(usuario)
                    clearFields()
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(
                        error.message ?: "Error desconocido al registrar"
                    )
                }
            )
        }
    }

    /**
     * Solicita el restablecimiento de contraseña
     */
    fun requestPasswordReset() {
        if (_email.value.isBlank()) {
            _emailError.value = "Ingresa tu email para recuperar la contraseña"
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val result = usuarioRepository.resetPassword(_email.value.trim())

            result.fold(
                onSuccess = {
                    _successMessage.value = "Se ha enviado un enlace de recuperación a tu email"
                    _authState.value = AuthState.Unauthenticated
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(
                        error.message ?: "Error al enviar email de recuperación"
                    )
                }
            )
        }
    }

    /**
     * Cierra la sesión del usuario
     */
    fun logout() {
        viewModelScope.launch {
            usuarioRepository.logout()
            _currentUser.value = null
            _authState.value = AuthState.Unauthenticated
            clearFields()
        }
    }

    /**
     * Limpia el mensaje de error
     */
    fun clearError() {
        _authState.value = when (val current = _authState.value) {
            is AuthState.Error -> AuthState.Unauthenticated
            else -> current
        }
    }

    /**
     * Limpia el mensaje de éxito
     */
    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    /**
     * Valida los campos de login
     */
    private fun validateLoginFields(): Boolean {
        var isValid = true

        if (_email.value.isBlank()) {
            _emailError.value = "El email es requerido"
            isValid = false
        } else if (!_email.value.contains("@")) {
            _emailError.value = "Ingresa un email válido"
            isValid = false
        }

        if (_password.value.isBlank()) {
            _passwordError.value = "La contraseña es requerida"
            isValid = false
        } else if (_password.value.length < 6) {
            _passwordError.value = "La contraseña debe tener al menos 6 caracteres"
            isValid = false
        }

        return isValid
    }

    /**
     * Valida los campos de registro
     */
    private fun validateRegisterFields(): Boolean {
        var isValid = validateLoginFields()

        if (_nombre.value.isBlank()) {
            _nombreError.value = "El nombre es requerido"
            isValid = false
        }

        if (_password.value != _confirmPassword.value) {
            _passwordError.value = "Las contraseñas no coinciden"
            isValid = false
        }

        return isValid
    }

    /**
     * Limpia todos los campos
     */
    private fun clearFields() {
        _email.value = ""
        _password.value = ""
        _nombre.value = ""
        _confirmPassword.value = ""
        _emailError.value = null
        _passwordError.value = null
        _nombreError.value = null
    }
}

