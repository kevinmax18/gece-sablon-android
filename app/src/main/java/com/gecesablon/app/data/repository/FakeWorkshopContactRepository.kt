package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.PhoneRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.model.WorkshopContact
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/**
 * Implementasi sementara di memori untuk info kontak workshop.
 * TODO: ganti ke Retrofit setelah endpoint siap
 */
class FakeWorkshopContactRepository : WorkshopContactRepository {

    private val _contactFlow = MutableStateFlow(
        WorkshopContact(
            namaWorkshop = "GeCe Screen Printing",
            noWhatsapp = "081234567890",
            alamat = "Jl. Perintis Kemerdekaan KM. 10, Makassar",
            jamOperasional = "Senin - Sabtu, 09.00 - 17.00 WITA",
            email = "gecesablon@example.com",
            tautanPeta = null,
            instagram = "@gecesablon"
        )
    )

    override fun getContactFlow(): Flow<Resource<WorkshopContact>> {
        return _contactFlow.asStateFlow().map { Resource.Success(it) }
    }

    override suspend fun getContact(): Resource<WorkshopContact> {
        delay(200)
        return Resource.Success(_contactFlow.value)
    }

    override suspend fun updateContact(
        actor: Session,
        contact: WorkshopContact
    ): Resource<WorkshopContact> {
        delay(300)
        if (actor.role != Role.ADMIN && actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak. Hanya Admin dan Owner yang dapat mengubah info kontak.")
        }
        val normalizedPhone = PhoneRules.normalize(contact.noWhatsapp)
        PhoneRules.validate(normalizedPhone)?.let { error ->
            return Resource.Error(error)
        }
        if (contact.namaWorkshop.isBlank() || contact.alamat.isBlank() || contact.jamOperasional.isBlank()) {
            return Resource.Error("Nama workshop, alamat, dan jam operasional wajib diisi.")
        }
        val updated = contact.copy(
            namaWorkshop = contact.namaWorkshop.trim(),
            noWhatsapp = normalizedPhone,
            alamat = contact.alamat.trim(),
            jamOperasional = contact.jamOperasional.trim(),
            email = contact.email?.trim()?.takeIf { it.isNotEmpty() },
            tautanPeta = contact.tautanPeta?.trim()?.takeIf { it.isNotEmpty() },
            instagram = contact.instagram?.trim()?.takeIf { it.isNotEmpty() }
        )
        _contactFlow.value = updated
        return Resource.Success(updated)
    }
}
