package com.gecesablon.app.data.repository

import com.gecesablon.app.core.network.ApiErrorStringResolver
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.ApiErrorMapper
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.AppNotification
import com.gecesablon.app.data.model.NotificationFeed
import com.gecesablon.app.data.remote.GeceRemoteApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Implementasi NotificationRepository yang terhubung ke REST API Laravel.
 */
class RemoteNotificationRepository(
    private val api: GeceRemoteApi
) : NotificationRepository {

    private val _unreadCount = MutableStateFlow(0)
    override val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    override suspend fun getNotifications(): Resource<NotificationFeed> {
        return try {
            val response = api.getNotifications()
            val items = response.data
                .map { dto ->
                    AppNotification(
                        id = dto.id.content,
                        type = dto.type,
                        data = dto.data.orEmpty().mapValues { (_, value) ->
                            when (value) {
                                is JsonPrimitive -> value.content
                                else -> value.toString()
                            }
                        },
                        orderId = dto.orderId?.contentOrNull,
                        readAt = dto.readAt,
                        createdAt = dto.createdAt.orEmpty()
                    )
                }
                .sortedByDescending { it.createdAt }
            _unreadCount.value = response.unreadCount.coerceAtLeast(0)
            Resource.Success(
                NotificationFeed(
                    items = items,
                    unreadCount = _unreadCount.value
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            val mapped = ApiErrorMapper.mapThrowable(e)
            Resource.Error(ApiErrorStringResolver.resolve(mapped))
        }
    }

    override suspend fun refreshUnreadCount(): Resource<Int> {
        return when (val result = getNotifications()) {
            is Resource.Success -> Resource.Success(result.data.unreadCount)
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun markAsRead(id: String): Resource<Unit> {
        return safeApiCall { api.markNotificationAsRead(id) }
    }

    override suspend fun markAllAsRead(): Resource<Unit> {
        val result = safeApiCall { api.markAllNotificationsAsRead() }
        if (result is Resource.Success) {
            _unreadCount.value = 0
        }
        return result
    }

    override fun clear() {
        _unreadCount.value = 0
    }
}
