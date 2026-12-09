package com.gecesablon.app.ui.auth

import androidx.annotation.StringRes
import com.gecesablon.app.core.util.ResendCooldown
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Penyimpanan sementara di memori untuk alur verifikasi email OTP dan lupa/atur ulang kata sandi.
 * DILARANG disimpan ke DataStore, SessionStore, SavedStateHandle, atau dicatat ke log.
 */
class AuthFlowHolder {

    var pendingEmail: String = ""
        private set

    var emailMasked: String = ""
        private set

    var resendAfterEpochMillis: Long = 0L
        private set

    private val _authSuccessMessageResId = MutableStateFlow<Int?>(null)
    val authSuccessMessageResId: StateFlow<Int?> = _authSuccessMessageResId.asStateFlow()

    fun startVerification(
        email: String,
        emailMasked: String,
        resendAfterSeconds: Int,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        this.pendingEmail = email.trim()
        this.emailMasked = emailMasked
        this.resendAfterEpochMillis = ResendCooldown.targetEpochMillisFromDelay(
            nowMillis = nowMillis,
            delaySeconds = resendAfterSeconds
        )
    }

    fun startPasswordReset(
        email: String,
        resendAfterSeconds: Int,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        this.pendingEmail = email.trim()
        this.emailMasked = ""
        this.resendAfterEpochMillis = ResendCooldown.targetEpochMillisFromDelay(
            nowMillis = nowMillis,
            delaySeconds = resendAfterSeconds
        )
    }

    fun updateCooldown(
        delaySeconds: Int,
        emailMasked: String? = null,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        if (!emailMasked.isNullOrBlank()) {
            this.emailMasked = emailMasked
        }
        this.resendAfterEpochMillis = ResendCooldown.targetEpochMillisFromDelay(
            nowMillis = nowMillis,
            delaySeconds = delaySeconds
        )
    }

    fun setSuccessMessage(@StringRes resId: Int) {
        _authSuccessMessageResId.value = resId
    }

    fun clearSuccessMessage() {
        _authSuccessMessageResId.value = null
    }

    fun clearSensitiveData() {
        pendingEmail = ""
        emailMasked = ""
        resendAfterEpochMillis = 0L
    }
}
