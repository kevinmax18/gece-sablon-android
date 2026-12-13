package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileRulesTest {

    @Test
    fun validateName_emptyOrBlank_returnsEmpty() {
        assertEquals(ProfileNameError.EMPTY, ProfileRules.validateName(""))
        assertEquals(ProfileNameError.EMPTY, ProfileRules.validateName("   "))
    }

    @Test
    fun validateName_tooShort_returnsTooShort() {
        assertEquals(ProfileNameError.TOO_SHORT, ProfileRules.validateName("A"))
        assertEquals(ProfileNameError.TOO_SHORT, ProfileRules.validateName(" A "))
    }

    @Test
    fun validateName_validBoundary_returnsNull() {
        assertNull(ProfileRules.validateName("Ab"))
        assertNull(ProfileRules.validateName("A".repeat(100)))
    }

    @Test
    fun validateName_tooLong_returnsTooLong() {
        assertEquals(ProfileNameError.TOO_LONG, ProfileRules.validateName("A".repeat(101)))
    }

    @Test
    fun validateAvatarFile_allowedMimeTypesAndSize_returnsNull() {
        assertNull(ProfileRules.validateAvatarFile("image/jpeg", 1024L))
        assertNull(ProfileRules.validateAvatarFile("image/jpg", 1024L))
        assertNull(ProfileRules.validateAvatarFile("image/png", 1024L))
        assertNull(ProfileRules.validateAvatarFile("image/webp", ProfileRules.MAX_AVATAR_BYTES))
    }

    @Test
    fun validateAvatarFile_invalidMimeType_returnsInvalidType() {
        assertEquals(AvatarFileError.INVALID_TYPE, ProfileRules.validateAvatarFile("image/gif", 1024L))
        assertEquals(AvatarFileError.INVALID_TYPE, ProfileRules.validateAvatarFile("application/pdf", 1024L))
        assertEquals(AvatarFileError.INVALID_TYPE, ProfileRules.validateAvatarFile(null, 1024L))
    }

    @Test
    fun validateAvatarFile_invalidSize_returnsTooLarge() {
        assertEquals(AvatarFileError.TOO_LARGE, ProfileRules.validateAvatarFile("image/jpeg", 0L))
        assertEquals(
            AvatarFileError.TOO_LARGE,
            ProfileRules.validateAvatarFile("image/png", ProfileRules.MAX_AVATAR_BYTES + 1L)
        )
    }

    @Test
    fun buildAvatarUrl_formatsCorrectly() {
        assertEquals(
            "https://example.com/storage/avatars/1.jpg",
            ProfileRules.buildAvatarUrl("https://example.com/", "/avatars/1.jpg")
        )
        assertNull(ProfileRules.buildAvatarUrl("https://example.com/", null))
        assertNull(ProfileRules.buildAvatarUrl("https://example.com/", "   "))
    }
}
