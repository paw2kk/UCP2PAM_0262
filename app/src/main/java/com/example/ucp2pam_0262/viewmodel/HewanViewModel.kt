package com.example.ucp2pam_0262.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0262.R
import com.example.ucp2pam_0262.model.local.TokenManager
import com.example.ucp2pam_0262.model.remote.RetrofitClient
import com.example.ucp2pam_0262.model.repository.HewanRepository
import com.example.ucp2pam_0262.model.repository.UnauthorizedException
import com.example.ucp2pam_0262.model.Hewan
import com.example.ucp2pam_0262.model.HewanRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StatusFilter(@StringRes val labelRes: Int, val value: String?) {
    SEMUA(R.string.filter_semua, null),
    TERSEDIA(R.string.status_tersedia, "tersedia"),
    TERJUAL(R.string.status_terjual, "terjual")
}

data class HewanUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val hewanList: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val statusFilter: StatusFilter = StatusFilter.SEMUA,
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null,
    val sessionExpired: Boolean = false
) {
    val filteredHewan: List<Hewan>
        get() = hewanList.filter { item ->
            val matchesQuery = searchQuery.isBlank() ||
                item.nama.contains(searchQuery, ignoreCase = true) ||
                item.jenis.contains(searchQuery, ignoreCase = true)
            val matchesStatus = statusFilter.value == null ||
                item.status.equals(statusFilter.value, ignoreCase = true)
            matchesQuery && matchesStatus
        }

    val totalCount: Int get() = hewanList.size
    val availableCount: Int get() = hewanList.count { it.status.equals("tersedia", ignoreCase = true) }
    val soldCount: Int get() = hewanList.count { it.status.equals("terjual", ignoreCase = true) }
}

class HewanViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val tokenManager = TokenManager(appContext)
    private val repository = HewanRepository(
        context = appContext,
        apiService = RetrofitClient.getApiService(appContext)
    )

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun fetchAllHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAllHewan()
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(isLoading = false, hewanList = list, errorMessage = null)
                    }
                }
                .onFailure { err ->
                    handleFailure(err, isSubmitting = false)
                }
        }
    }

    fun fetchHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getHewanById(id)
                .onSuccess { hewan ->
                    _uiState.update {
                        it.copy(isLoading = false, selectedHewan = hewan, errorMessage = null)
                    }
                }
                .onFailure { err ->
                    handleFailure(err, isSubmitting = false)
                }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        hargaText: String,
        tanggalLahir: String,
        status: String
    ) {
        val validated = validateHewanInput(nama, jenis, hargaText, tanggalLahir) ?: return
        val (cleanNama, cleanJenis, hargaInt, cleanTanggal) = validated

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccessMessage = null) }
            val request = HewanRequest(
                nama = cleanNama,
                jenis = cleanJenis,
                tanggalLahir = cleanTanggal,
                harga = hargaInt,
                status = status
            )
            repository.createHewan(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            actionSuccessMessage = appContext.getString(R.string.msg_hewan_created)
                        )
                    }
                    fetchAllHewan()
                }
                .onFailure { err ->
                    handleFailure(err, isSubmitting = true)
                }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        hargaText: String,
        tanggalLahir: String,
        status: String
    ) {
        val validated = validateHewanInput(nama, jenis, hargaText, tanggalLahir) ?: return
        val (cleanNama, cleanJenis, hargaInt, cleanTanggal) = validated

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccessMessage = null) }
            val request = HewanRequest(
                nama = cleanNama,
                jenis = cleanJenis,
                tanggalLahir = cleanTanggal,
                harga = hargaInt,
                status = status
            )
            repository.updateHewan(id, request)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = updated,
                            actionSuccessMessage = appContext.getString(R.string.msg_hewan_updated)
                        )
                    }
                    fetchAllHewan()
                }
                .onFailure { err ->
                    handleFailure(err, isSubmitting = true)
                }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccessMessage = null) }
            repository.deleteHewan(id)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = null,
                            actionSuccessMessage = msg
                        )
                    }
                    fetchAllHewan()
                }
                .onFailure { err ->
                    handleFailure(err, isSubmitting = true)
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onStatusFilterChange(filter: StatusFilter) {
        _uiState.update { it.copy(statusFilter = filter) }
    }

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    fun clearTransientMessages() {
        _uiState.update {
            it.copy(errorMessage = null, actionSuccessMessage = null, sessionExpired = false)
        }
    }

    private data class ValidatedHewanInput(
        val nama: String,
        val jenis: String,
        val harga: Int,
        val tanggalLahir: String?
    )

    private fun validateHewanInput(
        nama: String,
        jenis: String,
        hargaText: String,
        tanggalLahir: String
    ): ValidatedHewanInput? {
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanTanggal = tanggalLahir.trim().ifEmpty { null }
        val hargaInt = hargaText.trim().toIntOrNull()

        if (cleanNama.isEmpty()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_nama_empty)) }
            return null
        }
        if (cleanJenis.isEmpty()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_jenis_empty)) }
            return null
        }
        if (hargaInt == null || hargaInt <= 0) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_harga_invalid)) }
            return null
        }
        if (cleanTanggal != null && !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(cleanTanggal)) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_tanggal_invalid)) }
            return null
        }
        return ValidatedHewanInput(cleanNama, cleanJenis, hargaInt, cleanTanggal)
    }

    private fun handleFailure(err: Throwable, isSubmitting: Boolean) {
        if (err is UnauthorizedException) {
            tokenManager.clearSession()
            _uiState.update {
                it.copy(
                    isLoading = if (isSubmitting) it.isLoading else false,
                    isSubmitting = if (isSubmitting) false else it.isSubmitting,
                    errorMessage = err.message ?: appContext.getString(R.string.err_session_expired),
                    sessionExpired = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isLoading = if (isSubmitting) it.isLoading else false,
                    isSubmitting = if (isSubmitting) false else it.isSubmitting,
                    errorMessage = err.message ?: appContext.getString(R.string.err_generic)
                )
            }
        }
    }
}
