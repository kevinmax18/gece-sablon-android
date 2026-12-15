package com.gecesablon.app.ui.customer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gecesablon.app.R
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.gecesablon.app.core.util.PhoneRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.core.util.WhatsAppIntent
import com.gecesablon.app.data.repository.RemoteWorkshopContactRepository
import com.gecesablon.app.data.repository.WorkshopContactRepository
import com.gecesablon.app.ui.components.AppTopBar
import com.gecesablon.app.ui.components.ErrorState
import com.gecesablon.app.ui.components.GecePullToRefreshBox
import com.gecesablon.app.ui.components.LoadingState
import com.gecesablon.app.ui.components.RefreshErrorBanner
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeBadge
import com.gecesablon.app.ui.theme.ShapeCard
import com.gecesablon.app.ui.theme.ShapeControl
import androidx.compose.runtime.setValue

/**
 * Layar Kontak Workshop Pelanggan:
 * Menampilkan nama workshop, alamat dan jam buka sementara dari strings.xml,
 * serta tombol aksi membuka WhatsApp via WhatsAppIntent.
 */
@Composable
fun ContactScreen(
    modifier: Modifier = Modifier,
    workshopContactRepository: WorkshopContactRepository? = null,
    showNotificationBell: Boolean = false,
    notificationUnreadCount: Int = 0,
    onNotificationClick: () -> Unit = {}
) {
    val contactFlow = androidx.compose.runtime.remember(workshopContactRepository) {
        workshopContactRepository?.getContactFlow()
            ?: kotlinx.coroutines.flow.flowOf(Resource.Loading)
    }
    val contactResource by contactFlow.collectAsState(initial = Resource.Loading)
    var isRefreshing by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(contactResource) {
        if (contactResource !is Resource.Loading) {
            isRefreshing = false
        }
    }
    var lastLoadedContact by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<com.gecesablon.app.data.model.WorkshopContact?>(null)
    }
    if (contactResource is Resource.Success) {
        lastLoadedContact = (contactResource as Resource.Success).data
    }
    val effectiveResource = if (lastLoadedContact != null && contactResource !is Resource.Success) {
        Resource.Success(lastLoadedContact!!)
    } else {
        contactResource
    }
    val refreshError = if (lastLoadedContact != null && contactResource is Resource.Error) {
        (contactResource as Resource.Error).message
    } else {
        null
    }
    val contact = (effectiveResource as? Resource.Success)?.data
    val whatsappNumber = contact?.let { PhoneRules.toInternationalFormat(it.noWhatsapp) } ?: ""
    val context = LocalContext.current
    val consultationMessage = stringResource(R.string.whatsapp_msg_consultation)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GeceColors.Background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_contact),
                actions = {
                    if (showNotificationBell) {
                        com.gecesablon.app.ui.components.NotificationBellButton(
                            unreadCount = notificationUnreadCount,
                            onClick = onNotificationClick
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                }
            )
        }
    ) { innerPadding ->
        GecePullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                (workshopContactRepository as? RemoteWorkshopContactRepository)?.refresh()
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val res = effectiveResource) {
                is Resource.Loading -> {
                    LoadingState(
                        modifier = Modifier.fillMaxSize(),
                        message = stringResource(R.string.state_loading)
                    )
                }
                is Resource.Error -> {
                    ErrorState(
                        title = stringResource(R.string.state_error_title),
                        description = res.message,
                        onRetry = { (workshopContactRepository as? RemoteWorkshopContactRepository)?.refresh() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is Resource.Success -> {
                    val loadedContact = res.data
                    val waInternational = PhoneRules.toInternationalFormat(loadedContact.noWhatsapp)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        if (refreshError != null) {
                            RefreshErrorBanner(
                                message = refreshError,
                                isRetrying = isRefreshing,
                                onRetry = {
                                    isRefreshing = true
                                    (workshopContactRepository as? RemoteWorkshopContactRepository)?.refresh()
                                }
                            )
                        }
                    // Kartu Profil Workshop
                    Card(
                        shape = ShapeCard,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GeceColors.Accent)
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.logo_gece),
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(ShapeBadge)
                                            .background(GeceColors.HighlightContainer)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.contact_studio_pill),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = GeceColors.HighlightAccent
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = loadedContact.namaWorkshop,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(20.dp))

                            // 1. Alamat Workshop
                            ContactRow(
                                icon = Icons.Default.LocationOn,
                                label = stringResource(R.string.contact_workshop_address_label),
                                value = loadedContact.alamat
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // 2. Jam Operasional
                            ContactRow(
                                icon = Icons.Default.AccessTime,
                                label = stringResource(R.string.contact_workshop_hours_label),
                                value = loadedContact.jamOperasional
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // 3. Nomor WhatsApp
                            ContactRow(
                                icon = Icons.Default.Phone,
                                label = stringResource(R.string.workshop_contact_whatsapp_label),
                                value = loadedContact.noWhatsapp
                            )

                            loadedContact.email?.takeIf { it.isNotBlank() }?.let { email ->
                                Spacer(modifier = Modifier.height(16.dp))
                                ContactRow(
                                    icon = Icons.Default.Email,
                                    label = stringResource(R.string.contact_email_label),
                                    value = email
                                )
                            }

                            loadedContact.tautanPeta?.takeIf { it.isNotBlank() }?.let { maps ->
                                Spacer(modifier = Modifier.height(16.dp))
                                ContactRow(
                                    icon = Icons.Default.Map,
                                    label = stringResource(R.string.contact_maps_label),
                                    value = maps
                                )
                            }

                            loadedContact.instagram?.takeIf { it.isNotBlank() }?.let { ig ->
                                Spacer(modifier = Modifier.height(16.dp))
                                ContactRow(
                                    icon = Icons.Default.AlternateEmail,
                                    label = stringResource(R.string.contact_instagram_label),
                                    value = ig
                                )
                            }
                        }
                    }

                    // Tombol WhatsApp Utama
                    Button(
                        onClick = {
                            WhatsAppIntent.openChat(
                                context = context,
                                phoneNumber = waInternational,
                                message = consultationMessage
                            )
                        },
                        enabled = waInternational.isNotBlank(),
                        shape = ShapeControl,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.contact_whatsapp_btn),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ContactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(ShapeControl)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
