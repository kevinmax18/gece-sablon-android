package com.gecesablon.app.core.util

/**
 * Mode tampilan layar berbasis ketersediaan data dan status error (fungsi murni untuk JUnit).
 */
enum class LoadDisplayMode {
    LOADING_FULL,
    FULL_ERROR,
    CONTENT_WITH_BANNER,
    CONTENT_ONLY
}

object LoadDisplayRules {

    /**
     * Memutuskan apakah layar harus menampilkan loading penuh, error penuh,
     * data lama + banner error, atau data normal (termasuk angka 0 sungguhan dari server).
     */
    fun resolveDisplayMode(
        isLoading: Boolean,
        hasData: Boolean,
        errorMessage: String?
    ): LoadDisplayMode {
        return when {
            isLoading && !hasData -> LoadDisplayMode.LOADING_FULL
            errorMessage != null && !hasData -> LoadDisplayMode.FULL_ERROR
            errorMessage != null && hasData -> LoadDisplayMode.CONTENT_WITH_BANNER
            else -> LoadDisplayMode.CONTENT_ONLY
        }
    }
}
