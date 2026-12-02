package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageUploadRulesTest {

    @Test
    fun testAllowedImageTypesPass() {
        assertNull(ImageUploadRules.validate("image/jpeg", 1024L))
        assertNull(ImageUploadRules.validate("image/jpg", 1024L))
        assertNull(ImageUploadRules.validate("image/png", 1024L))
        assertNull(ImageUploadRules.validate("image/webp", 1024L))
    }

    @Test
    fun testInvalidMimeTypeFails() {
        assertEquals(ImageValidationError.INVALID_TYPE, ImageUploadRules.validate("image/gif", 1024L))
        assertEquals(ImageValidationError.INVALID_TYPE, ImageUploadRules.validate("application/pdf", 1024L))
    }

    @Test
    fun testSizeBoundaries() {
        assertEquals(
            ImageValidationError.EMPTY_FILE,
            ImageUploadRules.validate("image/png", 0L)
        )
        assertNull(
            ImageUploadRules.validate("image/png", ImageUploadRules.MAX_FILE_SIZE_BYTES)
        )
        assertEquals(
            ImageValidationError.FILE_TOO_LARGE,
            ImageUploadRules.validate("image/png", ImageUploadRules.MAX_FILE_SIZE_BYTES + 1L)
        )
    }
}
