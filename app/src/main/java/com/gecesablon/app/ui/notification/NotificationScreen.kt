package com.gecesablon.app.ui.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.NotificationMapper
import com.gecesablon.app.core.util.NotificationTarget
import com.gecesablon.app.core.util.NotificationTextKind
import com.gecesablon.app.data.model.AppNotification
import com.gecesablon.app.ui.components.AppTopBar
import com.gecesablon.app.ui.theme.GeceColors
import com.gecesablon.app.ui.theme.ShapeCard
import com.gecesablon.app.ui.components.EmptyState
import com.gecesablon.app.ui.components.ErrorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToOrder: (String) -> Unit,
    onNavigateToStock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GeceColors.Background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.notification_title),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    if (uiState.unreadCount > 0) {
                        TextButton(
                            onClick = { viewModel.markAllAsRead() },
                            enabled = !uiState.isMarkingAll
                        ) {
                            Text(
                                text = stringResource(R.string.notification_mark_all_read),
                                color = GeceColors.PrimaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadNotifications(isRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && uiState.items.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GeceColors.PrimaryInk)
                    }
                }

                uiState.errorMessage != null && uiState.items.isEmpty() -> {
                    ErrorState(
                        description = uiState.errorMessage.orEmpty(),
                        onRetry = { viewModel.loadNotifications(isRefresh = false) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                uiState.items.isEmpty() -> {
                    EmptyState(
                        title = stringResource(R.string.notification_empty_title),
                        description = stringResource(R.string.notification_empty_subtitle),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.items,
                            key = { it.id }
                        ) { item ->
                            NotificationItemCard(
                                notification = item,
                                onClick = {
                                    viewModel.markAsRead(item)
                                    val mapped = NotificationMapper.map(item)
                                    when (mapped.target) {
                                        NotificationTarget.ORDER_DETAIL -> {
                                            mapped.orderId?.let(onNavigateToOrder)
                                        }
                                        NotificationTarget.STOCK_LIST -> {
                                            onNavigateToStock()
                                        }
                                        NotificationTarget.NONE -> Unit
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    notification: AppNotification,
    onClick: () -> Unit
) {
    val mapped = NotificationMapper.map(notification)
    val title = when (mapped.kind) {
        NotificationTextKind.ORDER_STATUS -> stringResource(R.string.notification_type_order_status_title)
        NotificationTextKind.ORDER_CANCELLED -> stringResource(R.string.notification_type_order_cancelled_title)
        NotificationTextKind.ORDER_NEW -> stringResource(R.string.notification_type_order_new_title)
        NotificationTextKind.STOCK_LOW -> stringResource(R.string.notification_type_stock_low_title)
        NotificationTextKind.UNKNOWN -> stringResource(R.string.notification_type_unknown_title)
    }
    val body = when (mapped.kind) {
        NotificationTextKind.ORDER_STATUS -> stringResource(
            R.string.notification_type_order_status_body,
            mapped.orderCode,
            mapped.statusCode
        )
        NotificationTextKind.ORDER_CANCELLED -> stringResource(
            R.string.notification_type_order_cancelled_body,
            mapped.orderCode
        )
        NotificationTextKind.ORDER_NEW -> stringResource(
            R.string.notification_type_order_new_body,
            mapped.orderCode
        )
        NotificationTextKind.STOCK_LOW -> stringResource(
            R.string.notification_type_stock_low_body,
            mapped.itemName,
            mapped.stockQuantity
        )
        NotificationTextKind.UNKNOWN -> stringResource(R.string.notification_type_unknown_body)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = ShapeCard,
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isUnread) {
                GeceColors.PrimaryInk.copy(alpha = 0.06f)
            } else {
                GeceColors.Surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (notification.isUnread) {
                GeceColors.PrimaryInk.copy(alpha = 0.35f)
            } else {
                GeceColors.Border
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (notification.isUnread) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GeceColors.PrimaryInk)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (notification.isUnread) FontWeight.Bold else FontWeight.SemiBold,
                    color = GeceColors.TextMain,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GeceColors.TextMuted,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (notification.createdAt.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = notification.createdAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = GeceColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
