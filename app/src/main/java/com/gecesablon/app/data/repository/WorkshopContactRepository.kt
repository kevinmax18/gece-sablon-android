package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.model.WorkshopContact
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak repository untuk informasi kontak workshop.
 * Tanpa dependensi tipe Android agar mudah diganti implementasi Retrofit.
 */
interface WorkshopContactRepository {
    fun getContactFlow(): Flow<Resource<WorkshopContact>>
    suspend fun getContact(): Resource<WorkshopContact>
    suspend fun updateContact(actor: Session, contact: WorkshopContact): Resource<WorkshopContact>
}
