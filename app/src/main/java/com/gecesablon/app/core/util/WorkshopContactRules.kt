package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.WorkshopContact

/**
 * Aturan validasi murni untuk informasi kontak workshop.
 */
object WorkshopContactRules {
    const val MAX_NAME_LENGTH = 100
    const val MAX_ADDRESS_LENGTH = 255
    const val MAX_HOURS_LENGTH = 100
    const val MAX_INSTAGRAM_LENGTH = 60

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validate(contact: WorkshopContact): String? {
        val name = contact.namaWorkshop.trim()
        if (name.isEmpty()) return "Nama workshop wajib diisi."
        if (name.length > MAX_NAME_LENGTH) return "Nama workshop maksimal $MAX_NAME_LENGTH karakter."

        val phoneErr = PhoneRules.validate(contact.noWhatsapp)
        if (phoneErr != null) return phoneErr

        val address = contact.alamat.trim()
        if (address.isEmpty()) return "Alamat workshop wajib diisi."
        if (address.length > MAX_ADDRESS_LENGTH) return "Alamat maksimal $MAX_ADDRESS_LENGTH karakter."

        val hours = contact.jamOperasional.trim()
        if (hours.isEmpty()) return "Jam operasional wajib diisi."
        if (hours.length > MAX_HOURS_LENGTH) return "Jam operasional maksimal $MAX_HOURS_LENGTH karakter."

        val email = contact.email?.trim()
        if (!email.isNullOrEmpty() && !EMAIL_REGEX.matches(email)) {
            return "Format email tidak valid."
        }

        val maps = contact.tautanPeta?.trim()
        if (!maps.isNullOrEmpty() && !maps.startsWith("http://") && !maps.startsWith("https://")) {
            return "Tautan peta harus diawali http:// atau https://."
        }

        val ig = contact.instagram?.trim()
        if (!ig.isNullOrEmpty() && ig.length > MAX_INSTAGRAM_LENGTH) {
            return "Instagram maksimal $MAX_INSTAGRAM_LENGTH karakter."
        }

        return null
    }
}
