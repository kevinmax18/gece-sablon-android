package com.gecesablon.app.ui.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.components.OwnerHeader
import com.gecesablon.app.ui.theme.GeceColors

/**
 * Layar ubah info kontak workshop bersama untuk Admin dan Owner.
 */
@Composable
fun WorkshopContactEditScreen(
    viewModel: WorkshopContactEditViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMsg = stringResource(R.string.workshop_contact_saved)

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            snackbarHostState.showSnackbar(savedMsg)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GeceColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            OwnerHeader(
                title = stringResource(R.string.workshop_contact_edit_title),
                subtitle = stringResource(R.string.workshop_contact_edit_subtitle),
                showBack = true,
                onBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    message = stringResource(R.string.state_loading)
                )
            }
            uiState.loadError != null -> {
                ErrorState(
                    title = stringResource(R.string.state_error_title),
                    description = uiState.loadError ?: stringResource(R.string.state_error_desc),
                    onRetry = { viewModel.loadContact() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.namaWorkshop,
                        onValueChange = viewModel::onNamaChanged,
                        label = { Text(stringResource(R.string.workshop_contact_name_label)) },
                        isError = uiState.namaError != null,
                        supportingText = uiState.namaError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.noWhatsapp,
                        onValueChange = { viewModel.onWhatsappChanged(com.gecesablon.app.ui.components.PhoneInputFilter.filter(it)) },
                        label = { Text(stringResource(R.string.workshop_contact_whatsapp_label)) },
                        isError = uiState.whatsappError != null,
                        supportingText = uiState.whatsappError?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.alamat,
                        onValueChange = viewModel::onAlamatChanged,
                        label = { Text(stringResource(R.string.workshop_contact_address_label)) },
                        isError = uiState.alamatError != null,
                        supportingText = uiState.alamatError?.let { { Text(it) } },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.jamOperasional,
                        onValueChange = viewModel::onJamChanged,
                        label = { Text(stringResource(R.string.workshop_contact_hours_label)) },
                        isError = uiState.jamError != null,
                        supportingText = uiState.jamError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = viewModel::onEmailChanged,
                        label = { Text(stringResource(R.string.workshop_contact_email_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.tautanPeta,
                        onValueChange = viewModel::onTautanPetaChanged,
                        label = { Text(stringResource(R.string.workshop_contact_maps_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.instagram,
                        onValueChange = viewModel::onInstagramChanged,
                        label = { Text(stringResource(R.string.workshop_contact_instagram_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { viewModel.save() },
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
        }
    }
}
