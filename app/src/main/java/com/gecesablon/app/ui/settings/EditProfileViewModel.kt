package com.gecesablon.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.AvatarFileError
import com.gecesablon.app.core.util.PhoneRules
import com.gecesablon.app.core.util.ProfileNameError
import com.gecesablon.app.core.util.ProfileRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val avatarPath: String? = null,
    val nameError: ProfileNameError? = null,
    val phoneError: String? = null,
    val isSaving: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val isDeletingAvatar: Boolean = false,
    val actionError: String? = null,
    val saveSuccess: Boolean = false,
    val avatarSuccess: Boolean = false,
    val showDeleteAvatarDialog: Boolean = false
) {
    val isBusy: Boolean
        get() = isSaving || isUploadingAvatar || isDeletingAvatar
}

class EditProfileViewModel(
    private val authRepository: AuthRepository,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = authRepository.getProfile()) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    val profile = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = null,
                            name = profile.name,
                            phone = profile.phone.orEmpty(),
                            email = profile.email.orEmpty(),
                            avatarPath = profile.avatarPath
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(
                name = value,
                nameError = null,
                actionError = null,
                saveSuccess = false
            )
        }
    }

    fun onPhoneChange(value: String) {
        _uiState.update {
            it.copy(
                phone = value,
                phoneError = null,
                actionError = null,
                saveSuccess = false
            )
        }
    }

    fun saveProfile() {
        val current = _uiState.value
        if (current.isBusy) return

        val nameErr = ProfileRules.validateName(current.name)
        val phoneErr = PhoneRules.validate(current.phone)
        if (nameErr != null || phoneErr != null) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    phoneError = phoneErr
                )
            }
            return
        }

        val trimmedName = current.name.trim()
        val normalizedPhone = PhoneRules.normalize(current.phone)

        _uiState.update { it.copy(isSaving = true, actionError = null, saveSuccess = false) }
        viewModelScope.launch {
            when (val result = authRepository.updateProfile(trimmedName, normalizedPhone)) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    sessionStore.updateUserName(result.data.name)
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            name = result.data.name,
                            phone = result.data.phone.orEmpty(),
                            avatarPath = result.data.avatarPath,
                            saveSuccess = true,
                            actionError = null
                        )
                    }
                }
                is Resource.Error -> {
                    val fName = result.fieldErrors["name"]
                    val fPhone = result.fieldErrors["phone"] ?: result.fieldErrors["no_hp"]
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            phoneError = fPhone,
                            actionError = if (fPhone != null && fName == null) null else (fName ?: result.message)
                        )
                    }
                }
            }
        }
    }

    fun uploadAvatar(bytes: ByteArray, fileName: String, mimeType: String) {
        if (_uiState.value.isBusy) return
        _uiState.update {
            it.copy(
                isUploadingAvatar = true,
                actionError = null,
                avatarSuccess = false
            )
        }
        viewModelScope.launch {
            when (val result = authRepository.uploadAvatar(bytes, fileName, mimeType)) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            avatarPath = result.data.avatarPath,
                            avatarSuccess = true,
                            actionError = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            actionError = result.message
                        )
                    }
                }
            }
        }
    }

    fun requestDeleteAvatar() {
        _uiState.update { it.copy(showDeleteAvatarDialog = true) }
    }

    fun dismissDeleteAvatarDialog() {
        _uiState.update { it.copy(showDeleteAvatarDialog = false) }
    }

    fun confirmDeleteAvatar() {
        if (_uiState.value.isBusy) return
        _uiState.update {
            it.copy(
                showDeleteAvatarDialog = false,
                isDeletingAvatar = true,
                actionError = null,
                avatarSuccess = false
            )
        }
        viewModelScope.launch {
            when (val result = authRepository.deleteAvatar()) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isDeletingAvatar = false,
                            avatarPath = null,
                            avatarSuccess = true,
                            actionError = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeletingAvatar = false,
                            actionError = result.message
                        )
                    }
                }
            }
        }
    }

    fun setClientError(message: String) {
        _uiState.update { it.copy(actionError = message) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(saveSuccess = false, avatarSuccess = false, actionError = null) }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            sessionStore: SessionStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                return EditProfileViewModel(
                    authRepository = authRepository,
                    sessionStore = sessionStore
                ) as T
            }
        }
    }
}
