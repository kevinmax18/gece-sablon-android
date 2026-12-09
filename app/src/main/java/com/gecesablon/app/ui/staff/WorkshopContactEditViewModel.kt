package com.gecesablon.app.ui.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.PhoneRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.WorkshopContact
import com.gecesablon.app.data.repository.WorkshopContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkshopContactEditUiState(
    val namaWorkshop: String = "",
    val noWhatsapp: String = "",
    val alamat: String = "",
    val jamOperasional: String = "",
    val email: String = "",
    val tautanPeta: String = "",
    val instagram: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val loadError: String? = null,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val namaError: String? = null,
    val whatsappError: String? = null,
    val alamatError: String? = null,
    val jamError: String? = null,
    val emailError: String? = null,
    val tautanPetaError: String? = null,
    val instagramError: String? = null
)

class WorkshopContactEditViewModel(
    private val repository: WorkshopContactRepository,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkshopContactEditUiState())
    val uiState: StateFlow<WorkshopContactEditUiState> = _uiState.asStateFlow()

    init {
        loadContact()
    }

    fun loadContact() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            when (val res = repository.getContact()) {
                is Resource.Success -> {
                    val c = res.data
                    _uiState.update {
                        it.copy(
                            namaWorkshop = c.namaWorkshop,
                            noWhatsapp = c.noWhatsapp,
                            alamat = c.alamat,
                            jamOperasional = c.jamOperasional,
                            email = c.email.orEmpty(),
                            tautanPeta = c.tautanPeta.orEmpty(),
                            instagram = c.instagram.orEmpty(),
                            isLoading = false,
                            loadError = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, loadError = res.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onNamaChanged(v: String) = _uiState.update { it.copy(namaWorkshop = v, namaError = null) }
    fun onWhatsappChanged(v: String) = _uiState.update { it.copy(noWhatsapp = v, whatsappError = null) }
    fun onAlamatChanged(v: String) = _uiState.update { it.copy(alamat = v, alamatError = null) }
    fun onJamChanged(v: String) = _uiState.update { it.copy(jamOperasional = v, jamError = null) }
    fun onEmailChanged(v: String) = _uiState.update { it.copy(email = v, emailError = null) }
    fun onTautanPetaChanged(v: String) = _uiState.update { it.copy(tautanPeta = v, tautanPetaError = null) }
    fun onInstagramChanged(v: String) = _uiState.update { it.copy(instagram = v, instagramError = null) }
    fun clearMessages() = _uiState.update { it.copy(errorMessage = null, isSuccess = false) }

    fun save(onSuccess: (() -> Unit)? = null) {
        val state = _uiState.value
        val nama = state.namaWorkshop.trim()
        val normalizedWa = PhoneRules.normalize(state.noWhatsapp)
        val alamat = state.alamat.trim()
        val jam = state.jamOperasional.trim()

        var hasError = false
        var namaErr: String? = null
        var waErr: String? = null
        var alamatErr: String? = null
        var jamErr: String? = null

        if (nama.isBlank()) {
            namaErr = "Nama workshop wajib diisi."
            hasError = true
        }
        val waValidation = PhoneRules.validate(normalizedWa)
        if (waValidation != null) {
            waErr = waValidation
            hasError = true
        }
        if (alamat.isBlank()) {
            alamatErr = "Alamat workshop wajib diisi."
            hasError = true
        }
        if (jam.isBlank()) {
            jamErr = "Jam operasional wajib diisi."
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    namaError = namaErr,
                    whatsappError = waErr,
                    alamatError = alamatErr,
                    jamError = jamErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, isSuccess = false) }
            val session = sessionStore.session.firstOrNull()
            if (session == null || (session.role != Role.ADMIN && session.role != Role.OWNER)) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = "Akses ditolak.")
                }
                return@launch
            }
            val contact = WorkshopContact(
                namaWorkshop = nama,
                noWhatsapp = normalizedWa,
                alamat = alamat,
                jamOperasional = jam,
                email = state.email.trim().takeIf { it.isNotEmpty() },
                tautanPeta = state.tautanPeta.trim().takeIf { it.isNotEmpty() },
                instagram = state.instagram.trim().takeIf { it.isNotEmpty() }
            )
            when (val res = repository.updateContact(session, contact)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                    onSuccess?.invoke()
                }
                is Resource.Error -> {
                    val fNama = res.fieldErrors["nama_workshop"]
                    val fWa = res.fieldErrors["no_whatsapp"]
                    val fAlamat = res.fieldErrors["alamat"]
                    val fJam = res.fieldErrors["jam_operasional"]
                    val fEmail = res.fieldErrors["email"]
                    val fMaps = res.fieldErrors["tautan_peta"]
                    val fIg = res.fieldErrors["instagram"]
                    val hasFieldErr = listOf(fNama, fWa, fAlamat, fJam, fEmail, fMaps, fIg).any { it != null }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            namaError = fNama,
                            whatsappError = fWa,
                            alamatError = fAlamat,
                            jamError = fJam,
                            emailError = fEmail,
                            tautanPetaError = fMaps,
                            instagramError = fIg,
                            errorMessage = if (hasFieldErr) null else res.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    companion object {
        fun factory(
            repository: WorkshopContactRepository,
            sessionStore: SessionStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WorkshopContactEditViewModel(repository, sessionStore) as T
            }
        }
    }
}
