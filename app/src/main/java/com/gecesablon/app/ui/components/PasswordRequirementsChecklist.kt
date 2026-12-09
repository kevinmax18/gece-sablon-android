package com.gecesablon.app.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.PasswordRules
import com.gecesablon.app.ui.theme.GeceColors

/**
 * Mengubah pelanggaran [PasswordRules.Violation] menjadi teks terlokalisasi dari strings.xml.
 */
fun PasswordRules.Violation.toLocalizedString(context: Context): String {
    val resId = when (this) {
        PasswordRules.Violation.REQUIRED -> R.string.val_err_required
        PasswordRules.Violation.TOO_SHORT -> R.string.auth_error_password_min
        PasswordRules.Violation.TOO_LONG -> R.string.val_err_password_max_72
        PasswordRules.Violation.MISSING_LOWERCASE -> R.string.val_err_password_lowercase
        PasswordRules.Violation.MISSING_UPPERCASE -> R.string.val_err_password_uppercase
        PasswordRules.Violation.MISSING_DIGIT -> R.string.val_err_password_digit
        PasswordRules.Violation.MISSING_SYMBOL -> R.string.val_err_password_symbol
        PasswordRules.Violation.SAME_AS_EMAIL -> R.string.val_err_password_same_as_email
        PasswordRules.Violation.SAME_AS_OLD -> R.string.val_err_password_same_as_old
    }
    return context.getString(resId)
}

/**
 * Komponen bersama penunjuk kriteria kata sandi yang memperbarui indikator secara langsung saat pengguna mengetik.
 * Dipakai di Register, Atur Ulang Kata Sandi, Ubah Kata Sandi, Tambah Admin, dan Reset Kata Sandi Admin.
 */
@Composable
fun PasswordRequirementsChecklist(
    criteria: PasswordRules.CriteriaStatus,
    modifier: Modifier = Modifier,
    showNotSameAsEmail: Boolean = true,
    showNotSameAsOld: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.password_criteria_title),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            CriteriaRow(
                label = stringResource(R.string.password_criteria_length),
                met = criteria.lengthValid
            )
            CriteriaRow(
                label = stringResource(R.string.password_criteria_lowercase),
                met = criteria.hasLowercase
            )
            CriteriaRow(
                label = stringResource(R.string.password_criteria_uppercase),
                met = criteria.hasUppercase
            )
            CriteriaRow(
                label = stringResource(R.string.password_criteria_digit),
                met = criteria.hasDigit
            )
            CriteriaRow(
                label = stringResource(R.string.password_criteria_symbol),
                met = criteria.hasSymbol
            )
            if (showNotSameAsEmail) {
                CriteriaRow(
                    label = stringResource(R.string.password_criteria_not_email),
                    met = criteria.notSameAsEmail
                )
            }
            if (showNotSameAsOld) {
                CriteriaRow(
                    label = stringResource(R.string.password_criteria_not_old),
                    met = criteria.notSameAsOld
                )
            }
        }
    }
}

@Composable
private fun CriteriaRow(
    label: String,
    met: Boolean
) {
    val tint = if (met) GeceColors.StatusSuccessText else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (met) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = tint,
            modifier = Modifier.weight(1f),
            maxLines = 2
        )
    }
}
