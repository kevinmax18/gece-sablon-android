package com.gecesablon.app.ui.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gecesablon.app.GeceApp
import com.gecesablon.app.R
import com.gecesablon.app.ui.components.GecePullToRefreshBox
import com.gecesablon.app.ui.components.RefreshErrorBanner
import com.gecesablon.app.core.util.Formatter
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import com.gecesablon.app.ui.components.AdminTopBar
import com.gecesablon.app.ui.components.EmptyState
import com.gecesablon.app.ui.components.ErrorView
import com.gecesablon.app.ui.components.FilterSheetButton
import com.gecesablon.app.ui.components.FilterSheetOption
import com.gecesablon.app.ui.components.LoadingView
import com.gecesablon.app.ui.components.OrderCard
import com.gecesablon.app.ui.components.OwnerHeader
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeBadge
import com.gecesablon.app.ui.theme.ShapeControl
import androidx.compose.foundation.layout.width

/**
 * Layar Daftar Manajemen Pesanan yang digunakan bersama oleh Admin Workshop dan Owner.
 * Netral peran tanpa menyebut kata "Admin".
 */
@Composable
fun StaffOrdersScreen(
    onNavigateToDetail: (String) -> Unit = {},
    onNavigateToAccount: () -> Unit = {},
    isOwner: Boolean = false,
    notificationUnreadCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: StaffOrdersViewModel = viewModel(
        factory = StaffOrdersViewModel.factory(
            orderRepository = GeceApp.instance.container.orderRepository,
            sessionStore = GeceApp.instance.container.sessionStore
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (isOwner) {
                OwnerHeader(
                    subtitle = stringResource(R.string.nav_orders),
                    showNotificationBell = true,
                    notificationUnreadCount = notificationUnreadCount,
                    onNotificationClick = onNotificationClick,
                    onProfileClick = onNavigateToAccount
                )
            } else {
                AdminTopBar(
                    tabName = stringResource(R.string.nav_orders),
                    notificationUnreadCount = notificationUnreadCount,
                    onNotificationClick = onNotificationClick,
                    onProfileClick = onNavigateToAccount
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Kolom Pencarian
            StaffSearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Baris Chip Filter Kategori Status
            StaffFilterChips(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = viewModel::onFilterSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            // Baris Filter Tanggal & Hitungan Pesanan (Sesuai Figma 22)
            StaffDateFilterRow(
                selectedDateFilter = uiState.selectedDateFilter,
                onDateFilterSelected = viewModel::onDateFilterSelected,
                totalCount = uiState.filteredOrders.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Konten Daftar Pesanan / State Views
            GecePullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.loadOrders(isRefresh = true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    uiState.isLoading && uiState.orders.isEmpty() -> {
                        LoadingView(
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    uiState.errorMessage != null && uiState.orders.isEmpty() -> {
                        ErrorView(
                            message = uiState.errorMessage ?: stringResource(R.string.state_error_desc),
                            onRetry = { viewModel.loadOrders(isRefresh = false) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    uiState.filteredOrders.isEmpty() -> {
                        EmptyState(
                            title = stringResource(R.string.state_empty_title),
                            description = if (uiState.searchQuery.isNotBlank()) {
                                stringResource(R.string.staff_orders_empty_search)
                            } else {
                                stringResource(R.string.state_empty_desc)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (uiState.errorMessage != null) {
                                item {
                                    RefreshErrorBanner(
                                        message = uiState.errorMessage.orEmpty(),
                                        isRetrying = uiState.isRefreshing,
                                        onRetry = { viewModel.loadOrders(isRefresh = true) }
                                    )
                                }
                            }
                            items(
                                items = uiState.filteredOrders,
                                key = { it.id }
                            ) { order ->
                                val firstItem = order.items.firstOrNull()
                                val itemName = firstItem?.namaProduk ?: stringResource(R.string.order_default_custom_name)
                                val itemVariant = if (firstItem != null) {
                                    "${firstItem.warnaNama} \u2022 ${firstItem.ukuranLabel}"
                                } else {
                                    ""
                                }
                                val quantityPcs = firstItem?.jumlah ?: 1

                                OrderCard(
                                    orderCode = order.kode,
                                    date = Formatter.formatDateIndo(order.dibuatPada),
                                    status = order.status,
                                    title = order.namaPelanggan,
                                    itemName = itemName,
                                    itemVariant = itemVariant,
                                    quantityPcs = quantityPcs,
                                    footerInfo = stringResource(R.string.order_total_label, Formatter.formatRupiah(order.total)),
                                    customerName = order.namaPelanggan,
                                    onClick = { onNavigateToDetail(order.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffHeaderSection(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(ShapeBadge)
                    .background(GeceColors.Accent)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(R.string.staff_orders_badge_workshop),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = GeceColors.OnAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun StaffSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = {
            Text(
                text = stringResource(R.string.staff_orders_search_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.content_desc_clear_text),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = ShapeControl,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GeceColors.PrimaryInk,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun StaffFilterChips(
    selectedFilter: StaffOrderFilter,
    onFilterSelected: (StaffOrderFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = StaffOrderFilter.entries.map { filter ->
        FilterSheetOption(value = filter, label = stringResource(filter.labelRes))
    }
    Row(
        modifier = modifier.padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterSheetButton(
            title = stringResource(R.string.filter_sheet_order_status_title),
            options = options,
            selectedValue = selectedFilter,
            onOptionSelected = onFilterSelected
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StaffOrderFilter.entries.forEach { filter ->
                val isSelected = filter == selectedFilter
                FilterChip(
                    selected = isSelected,
                    onClick = { onFilterSelected(filter) },
                    label = {
                        Text(
                            text = stringResource(filter.labelRes),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    shape = ShapeBadge,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outline,
                        selectedBorderColor = GeceColors.PrimaryInk
                    )
                )
            }
        }
    }
}

@Composable
fun StaffDateFilterRow(
    selectedDateFilter: StaffDateFilter,
    onDateFilterSelected: (StaffDateFilter) -> Unit,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Tombol Dropdown Filter Tanggal
        Box {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = true },
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = GeceColors.PrimaryInk
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(selectedDateFilter.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = GeceColors.PrimaryInk
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = GeceColors.PrimaryInk
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                StaffDateFilter.entries.forEach { filter ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(filter.labelRes),
                                fontWeight = if (filter == selectedDateFilter) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onDateFilterSelected(filter)
                            expanded = false
                        }
                    )
                }
            }
        }

        // Teks Keterangan Jumlah Antrean
        Text(
            text = stringResource(R.string.staff_orders_count_format, totalCount),
            style = MaterialTheme.typography.bodySmall,
            color = GeceColors.TextMuted,
            fontWeight = FontWeight.Medium
        )
    }
}
