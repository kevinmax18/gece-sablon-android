package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageUrlHelperTest {

    @Test
    fun `resolveImageUrl returns null for null or blank`() {
        assertNull(ImageUrlHelper.resolveImageUrl(null))
        assertNull(ImageUrlHelper.resolveImageUrl(""))
        assertNull(ImageUrlHelper.resolveImageUrl("   "))
    }

    @Test
    fun `resolveImageUrl preserves full http, https, content, and file URIs`() {
        assertEquals("https://example.com/a.jpg", ImageUrlHelper.resolveImageUrl("https://example.com/a.jpg"))
        assertEquals("http://10.0.2.2:8000/a.jpg", ImageUrlHelper.resolveImageUrl("http://10.0.2.2:8000/a.jpg"))
        assertEquals("content://media/external/images/1", ImageUrlHelper.resolveImageUrl("content://media/external/images/1"))
        assertEquals("file:///tmp/a.png", ImageUrlHelper.resolveImageUrl("file:///tmp/a.png"))
    }

    @Test
    fun `resolveImageUrl prepends BASE_URL and storage for relative path`() {
        val resolved = ImageUrlHelper.resolveImageUrl("products/abc.jpg")
        assertTrue(resolved != null && resolved.endsWith("/storage/products/abc.jpg"))
    }
}
