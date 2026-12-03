package com.example.flutterapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flutterapp.data.models.CallItemDto
import com.example.flutterapp.data.models.ListDetailsDto
import com.example.flutterapp.data.models.ListSummaryDto
import com.example.flutterapp.data.models.UserDto
import com.example.flutterapp.data.repository.CalleyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val selectedLanguage: String = "English",
    val currentUser: UserDto? = null,
    val mobileNumber: String = "",
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val currentList: ListSummaryDto? = null,
    val listDetails: ListDetailsDto? = null,
    val selectedFilter: String = "ALL", // ALL, PENDING, CALLED, RESCHEDULED
    val searchQuery: String = "",
    val selectedCallItem: CallItemDto? = null,
    val showFeedbackDialog: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showDrawer: Boolean = false
)

class MainViewModel(
    private val repository: CalleyRepository = CalleyRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        // Load default mock list data
        loadUserData()
    }

    fun selectLanguage(lang: String) {
        _uiState.update { it.copy(selectedLanguage = lang) }
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.login(email, pass)
            result.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = res.user ?: UserDto(username = email.substringBefore("@"), email = email),
                        infoMessage = res.message
                    )
                }
                loadUserData()
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "Login failed"
                    )
                }
            }
        }
    }

    fun register(username: String, email: String, pass: String, phone: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, mobileNumber = phone) }
            val result = repository.register(username, email, pass)
            result.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        infoMessage = res.message ?: "OTP sent to your WhatsApp number"
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "Registration failed"
                    )
                }
            }
        }
    }

    fun sendOtp(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.sendOtp(email)
            result.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        infoMessage = res.message ?: "OTP sent to $email"
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "Failed to send OTP"
                    )
                }
            }
        }
    }

    fun verifyOtp(email: String, otp: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.verifyOtp(email, otp)
            result.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        infoMessage = res.message ?: "OTP Verified successfully"
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "OTP Verification failed"
                    )
                }
            }
        }
    }

    fun loadUserData() {
        val userId = _uiState.value.currentUser?.id?.ifEmpty { "68626f9497757cb741f449b0" } ?: "68626f9497757cb741f449b0"
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val listRes = repository.getList(userId)
            listRes.onSuccess { list ->
                _uiState.update { it.copy(currentList = list) }
                val detailsRes = repository.getListDetails(list.id ?: "68626fb697757cb741f449b9")
                detailsRes.onSuccess { details ->
                    _uiState.update { it.copy(listDetails = details, isLoading = false) }
                }
            }
        }
    }

    fun setFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCallItem(item: CallItemDto) {
        _uiState.update { it.copy(selectedCallItem = item, showFeedbackDialog = true) }
    }

    fun dismissFeedbackDialog() {
        _uiState.update { it.copy(showFeedbackDialog = false, selectedCallItem = null) }
    }

    fun toggleSettingsSheet(show: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = show) }
    }

    fun toggleDrawer(show: Boolean) {
        _uiState.update { it.copy(showDrawer = show) }
    }

    fun updateLeadFeedback(item: CallItemDto, newStatus: String, feedback: String, duration: Int) {
        val currentDetails = _uiState.value.listDetails ?: return
        val updatedCalls = currentDetails.calls.map { call ->
            if (call.phone == item.phone && call.firstName == item.firstName) {
                call.copy(
                    status = newStatus,
                    feedback = feedback,
                    duration = duration,
                    calledAt = "Just now"
                )
            } else {
                call
            }
        }

        val newCalledCount = updatedCalls.count { it.status.equals("called", ignoreCase = true) }
        val newPendingCount = updatedCalls.count { it.status.equals("pending", ignoreCase = true) }
        val newRescheduledCount = updatedCalls.count { it.status.equals("rescheduled", ignoreCase = true) }

        _uiState.update {
            it.copy(
                listDetails = currentDetails.copy(
                    calls = updatedCalls,
                    called = newCalledCount,
                    pending = newPendingCount,
                    rescheduled = newRescheduledCount
                ),
                showFeedbackDialog = false,
                selectedCallItem = null,
                infoMessage = "Lead outcome saved!"
            )
        }
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun logout() {
        _uiState.update { UiState() }
    }
}
