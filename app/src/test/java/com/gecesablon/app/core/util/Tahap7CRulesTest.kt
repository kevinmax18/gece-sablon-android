package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.WorkshopContact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Tahap7CRulesTest {

    @Test
    fun `PhoneRules toInternationalFormat converts local 08xx to 628xx`() {
        assertEquals("6281234567890", PhoneRules.toInternationalFormat("081234567890"))
        assertEquals("6281234567890", PhoneRules.toInternationalFormat("+62 812-3456-7890"))
        assertEquals("6281234567890", PhoneRules.toInternationalFormat("6281234567890"))
    }

    @Test
    fun `ImageValidationRules accepts jpg png webp up to 10MB and rejects others`() {
        assertNull(ImageValidationRules.validate("image/jpeg", 5 * 1024 * 1024L))
        assertNull(ImageValidationRules.validate("image/png", 10 * 1024 * 1024L))
        assertNull(ImageValidationRules.validate("image/webp", 1024L))

        assertNotNull(ImageValidationRules.validate("image/gif", 1024L))
        assertNotNull(ImageValidationRules.validate("application/pdf", 1024L))
        assertNotNull(ImageValidationRules.validate("image/jpeg", 10 * 1024 * 1024L + 1))
    }

    @Test
    fun `WelcomeSlideRules enforces max 6 active slides and max 60 char title`() {
        assertTrue(WelcomeSlideRules.canActivateMore(0))
        assertTrue(WelcomeSlideRules.canActivateMore(5))
        assertFalse(WelcomeSlideRules.canActivateMore(6))

        assertTrue(WelcomeSlideRules.isValidTitle(null))
        assertTrue(WelcomeSlideRules.isValidTitle("a".repeat(60)))
        assertFalse(WelcomeSlideRules.isValidTitle("a".repeat(61)))
    }

    @Test
    fun `WorkshopContactRules validates required fields, phone, email, and URL`() {
        val valid = WorkshopContact(
            namaWorkshop = "GeCe Screen Printing",
            noWhatsapp = "081234567890",
            alamat = "Jl. Contoh No. 1",
            jamOperasional = "Senin - Sabtu, 09.00 - 17.00",
            email = "test@example.com",
            tautanPeta = "https://maps.google.com/?q=1,2",
            instagram = "@gecesablon"
        )
        assertNull(WorkshopContactRules.validate(valid))
        assertNull(WorkshopContactRules.validate(valid.copy(email = null, tautanPeta = null, instagram = null)))

        assertNotNull(WorkshopContactRules.validate(valid.copy(namaWorkshop = "")))
        assertNotNull(WorkshopContactRules.validate(valid.copy(noWhatsapp = "123")))
        assertNotNull(WorkshopContactRules.validate(valid.copy(email = "invalid-email")))
        assertNotNull(WorkshopContactRules.validate(valid.copy(tautanPeta = "ftp://example.com")))
    }

    @Test
    fun `ImageRatioRules detects welcome slide ratio deviation over 15 percent`() {
        assertFalse(ImageRatioRules.isWelcomeRatioDeviating(1600, 900))
        assertFalse(ImageRatioRules.isWelcomeRatioDeviating(1920, 1080))
        // 4:3 = 1.333 vs 16:9 = 1.777 -> ~25% deviation -> true
        assertTrue(ImageRatioRules.isWelcomeRatioDeviating(1200, 900))
        // 1:1 = 1.0 vs 16:9 = 1.777 -> ~43.7% deviation -> true
        assertTrue(ImageRatioRules.isWelcomeRatioDeviating(1000, 1000))
        // invalid dimensions -> false
        assertFalse(ImageRatioRules.isWelcomeRatioDeviating(0, 900))
    }
}
