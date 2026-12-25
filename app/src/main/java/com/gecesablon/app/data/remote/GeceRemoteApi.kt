package com.gecesablon.app.data.remote

import com.gecesablon.app.data.remote.dto.AdminAccountDto
import com.gecesablon.app.data.remote.dto.ApiEnvelope
import com.gecesablon.app.data.remote.dto.AuthResponseDataDto
import com.gecesablon.app.data.remote.dto.CategoryColorDto
import com.gecesablon.app.data.remote.dto.CategoryColorRequestDto
import com.gecesablon.app.data.remote.dto.CategoryDto
import com.gecesablon.app.data.remote.dto.CategoryRequestDto
import com.gecesablon.app.data.remote.dto.CategorySizeDto
import com.gecesablon.app.data.remote.dto.CategorySizeRequestDto
import com.gecesablon.app.data.remote.dto.ChangePasswordRequestDto
import com.gecesablon.app.data.remote.dto.CreateAdminAccountRequestDto
import com.gecesablon.app.data.remote.dto.DeleteAccountRequestDto
import com.gecesablon.app.data.remote.dto.DeleteDeviceTokenRequestDto
import com.gecesablon.app.data.remote.dto.DeviceSessionDto
import com.gecesablon.app.data.remote.dto.FinanceSummaryDto
import com.gecesablon.app.data.remote.dto.ForgotPasswordRequestDto
import com.gecesablon.app.data.remote.dto.ForgotPasswordResponseDataDto
import com.gecesablon.app.data.remote.dto.LoginRequestDto
import com.gecesablon.app.data.remote.dto.NotificationListResponseDto
import com.gecesablon.app.data.remote.dto.OrderDto
import com.gecesablon.app.data.remote.dto.OtpChallengeDataDto
import com.gecesablon.app.data.remote.dto.PaginatedResponse
import com.gecesablon.app.data.remote.dto.PrintSizeDto
import com.gecesablon.app.data.remote.dto.PrintSizeRequestDto
import com.gecesablon.app.data.remote.dto.ProductDto
import com.gecesablon.app.data.remote.dto.ProductImageResponseDto
import com.gecesablon.app.data.remote.dto.ProductRequestDto
import com.gecesablon.app.data.remote.dto.RegisterDeviceTokenRequestDto
import com.gecesablon.app.data.remote.dto.RegisterRequestDto
import com.gecesablon.app.data.remote.dto.ReorderPrintSizesRequestDto
import com.gecesablon.app.data.remote.dto.ReorderWelcomeSlidesRequestDto
import com.gecesablon.app.data.remote.dto.ResendOtpRequestDto
import com.gecesablon.app.data.remote.dto.ResetPasswordRequestDto
import com.gecesablon.app.data.remote.dto.StockDto
import com.gecesablon.app.data.remote.dto.StockRequestDto
import com.gecesablon.app.data.remote.dto.TransactionDto
import com.gecesablon.app.data.remote.dto.TransactionRequestDto
import com.gecesablon.app.data.remote.dto.UpdateAdminAccountRequestDto
import com.gecesablon.app.data.remote.dto.UpdateOrderStatusRequestDto
import com.gecesablon.app.data.remote.dto.UpdateProductionRequestDto
import com.gecesablon.app.data.remote.dto.UpdateProfileRequestDto
import com.gecesablon.app.data.remote.dto.UpdateWelcomeSlideRequestDto
import com.gecesablon.app.data.remote.dto.UserDto
import com.gecesablon.app.data.remote.dto.VerifyEmailRequestDto
import com.gecesablon.app.data.remote.dto.WelcomeSlideDto
import com.gecesablon.app.data.remote.dto.WorkshopContactDto
import com.gecesablon.app.data.remote.dto.WorkshopContactRequestDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interface GeceRemoteApi mendefinisikan seluruh endpoint REST API backend.
 * Seluruh path Retrofit tidak diawali "/" dan selalu diawali "api/".
 */
interface GeceRemoteApi {

    // =========================================================================
    // 1. Autentikasi
    // =========================================================================

    /**
     * Login pengguna dengan kredensial email/no HP (key: "login") dan password.
     */
    @POST("api/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): ApiEnvelope<AuthResponseDataDto>

    /**
     * Registrasi akun pelanggan baru (menghasilkan tantangan verifikasi OTP tanpa token).
     */
    @POST("api/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): ApiEnvelope<OtpChallengeDataDto>

    /**
     * Verifikasi alamat email dengan kode OTP 6 digit.
     */
    @POST("api/email/verify")
    suspend fun verifyEmail(
        @Body request: VerifyEmailRequestDto
    ): ApiEnvelope<Unit>

    /**
     * Kirim ulang kode OTP verifikasi email.
     */
    @POST("api/email/resend")
    suspend fun resendEmailVerification(
        @Body request: ResendOtpRequestDto
    ): ApiEnvelope<OtpChallengeDataDto>

    /**
     * Meminta kode OTP reset kata sandi untuk email terdaftar.
     */
    @POST("api/password/forgot")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequestDto
    ): ApiEnvelope<ForgotPasswordResponseDataDto>

    /**
     * Mengatur ulang kata sandi menggunakan kode OTP 6 digit.
     */
    @POST("api/password/reset")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequestDto
    ): ApiEnvelope<Unit>

    /**
     * Mengambil profil akun pengguna yang sedang login.
     */
    @GET("api/me")
    suspend fun getMe(): ApiEnvelope<UserDto>

    /**
     * Memperbarui nama dan no HP pengguna yang sedang login.
     */
    @PUT("api/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequestDto
    ): ApiEnvelope<UserDto>

    /**
     * Mengunggah foto profil pengguna yang sedang login (multipart field "image").
     */
    @Multipart
    @POST("api/profile/avatar")
    suspend fun uploadAvatar(
        @Part image: MultipartBody.Part
    ): ApiEnvelope<UserDto>

    /**
     * Menghapus foto profil pengguna yang sedang login.
     */
    @DELETE("api/profile/avatar")
    suspend fun deleteAvatar(): ApiEnvelope<Unit>

    /**
     * Mengubah kata sandi akun pengguna yang sedang login.
     */
    @POST("api/password/change")
    suspend fun changePassword(
        @Body request: ChangePasswordRequestDto
    ): ApiEnvelope<Unit>

    /**
     * Logout untuk membatalkan token sesi saat ini di server.
     */
    @POST("api/logout")
    suspend fun logout(): ApiEnvelope<Unit>

    /**
     * Mengambil daftar sesi/perangkat yang sedang masuk untuk akun saat ini.
     */
    @GET("api/sessions")
    suspend fun getSessions(): ApiEnvelope<List<DeviceSessionDto>>

    /**
     * Mencabut satu sesi/perangkat berdasarkan ID.
     */
    @DELETE("api/sessions/{id}")
    suspend fun revokeSession(
        @Path("id") id: String
    ): ApiEnvelope<Unit>

    /**
     * Mencabut seluruh sesi/perangkat lain selain perangkat saat ini.
     */
    @DELETE("api/sessions")
    suspend fun revokeOtherSessions(): ApiEnvelope<Unit>

    /**
     * Menghapus akun pelanggan sendiri (wajib konfirmasi kata sandi).
     */
    @HTTP(method = "DELETE", path = "api/me", hasBody = true)
    suspend fun deleteMyAccount(
        @Body request: DeleteAccountRequestDto
    ): ApiEnvelope<Unit>

    // =========================================================================
    // 2. Produk & Katalog
    // =========================================================================

    /**
     * Mengambil daftar produk aktif untuk katalog publik dengan filter opsional.
     */
    @GET("api/products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: String? = null
    ): ApiEnvelope<List<ProductDto>>

    /**
     * Mengambil detail produk berdasarkan ID produk.
     */
    @GET("api/products/{id}")
    suspend fun getProductById(
        @Path("id") id: String
    ): ApiEnvelope<ProductDto>

    /**
     * Mengambil seluruh produk (termasuk nonaktif) untuk Admin dan Owner.
     */
    @GET("api/staff/products")
    suspend fun getStaffProducts(): ApiEnvelope<List<ProductDto>>

    /**
     * Menambahkan produk baru oleh Admin atau Owner.
     */
    @POST("api/staff/products")
    suspend fun createProduct(
        @Body request: ProductRequestDto
    ): ApiEnvelope<ProductDto>

    /**
     * Memperbarui informasi produk oleh Admin atau Owner.
     */
    @PUT("api/staff/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: String,
        @Body request: ProductRequestDto
    ): ApiEnvelope<ProductDto>

    /**
     * Menghapus produk oleh Owner.
     */
    @DELETE("api/owner/products/{id}")
    suspend fun deleteProduct(
        @Path("id") id: String
    ): ApiEnvelope<Unit>

    // =========================================================================
    // 3. Pesanan (Order)
    // =========================================================================

    /**
     * Mengambil daftar pesanan berpaginasi (pelanggan: miliknya, admin/owner: semua).
     */
    @GET("api/orders")
    suspend fun getOrders(
        @Query("page") page: Int = 1,
        @Query("status") status: String? = null
    ): ApiEnvelope<PaginatedResponse<OrderDto>>

    /**
     * Mengambil detail pesanan berdasarkan ID.
     */
    @GET("api/orders/{id}")
    suspend fun getOrderById(
        @Path("id") id: String
    ): ApiEnvelope<OrderDto>

    /**
     * Membuat pesanan (customer / manual walk-in) via Multipart/form-data.
     */
    @Multipart
    @POST("api/orders")
    suspend fun createOrder(
        @Part("product_id") productId: RequestBody,
        @Part("color_id") colorId: RequestBody,
        @Part("size_id") sizeId: RequestBody,
        @Part("print_size_id") printSizeId: RequestBody? = null,
        @Part("material_id") materialId: RequestBody? = null,
        @Part("quantity") quantity: RequestBody,
        @Part("notes") notes: RequestBody? = null,
        @Part design: MultipartBody.Part? = null,
        @Part("customer_name") customerName: RequestBody? = null,
        @Part("customer_phone") customerPhone: RequestBody? = null
    ): ApiEnvelope<OrderDto>

    /**
     * Membatalkan pesanan (hanya bisa jika status DITERIMA).
     */
    @POST("api/orders/{id}/cancel")
    suspend fun cancelOrder(
        @Path("id") id: String
    ): ApiEnvelope<OrderDto>

    /**
     * Memperbarui status pesanan oleh staf workshop (Admin / Owner).
     */
    @PUT("api/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: String,
        @Body request: UpdateOrderStatusRequestDto
    ): ApiEnvelope<OrderDto>

    /**
     * Memperbarui tahapan produksi dan flag kesiapan oleh staf workshop.
     */
    @PUT("api/orders/{id}/production")
    suspend fun updateOrderProduction(
        @Path("id") id: String,
        @Body request: UpdateProductionRequestDto
    ): ApiEnvelope<OrderDto>

    // =========================================================================
    // 4. Inventaris Stok
    // =========================================================================

    /**
     * Mengambil seluruh daftar inventaris stok.
     */
    @GET("api/stock")
    suspend fun getStock(): ApiEnvelope<List<StockDto>>

    /**
     * Menambahkan item stok baru.
     */
    @POST("api/stock")
    suspend fun createStock(
        @Body request: StockRequestDto
    ): ApiEnvelope<StockDto>

    /**
     * Memperbarui data item stok.
     */
    @PUT("api/stock/{id}")
    suspend fun updateStock(
        @Path("id") id: Int,
        @Body request: StockRequestDto
    ): ApiEnvelope<StockDto>

    /**
     * Menghapus item stok dari sistem persediaan.
     */
    @DELETE("api/stock/{id}")
    suspend fun deleteStock(
        @Path("id") id: Int
    ): ApiEnvelope<Unit>

    // =========================================================================
    // 5. Keuangan (Owner)
    // =========================================================================

    /**
     * Mengambil daftar transaksi keuangan berpaginasi dengan filter opsional.
     */
    @GET("api/finance/transactions")
    suspend fun getTransactions(
        @Query("page") page: Int = 1,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("type") type: String? = null
    ): ApiEnvelope<PaginatedResponse<TransactionDto>>

    /**
     * Mengambil ringkasan keuangan laba/rugi per periode dari server.
     */
    @GET("api/finance/summary")
    suspend fun getFinanceSummary(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): ApiEnvelope<FinanceSummaryDto>

    /**
     * Mencatat transaksi keuangan manual baru.
     */
    @POST("api/finance/transactions")
    suspend fun createTransaction(
        @Body request: TransactionRequestDto
    ): ApiEnvelope<TransactionDto>

    /**
     * Memperbarui transaksi keuangan manual yang sudah ada.
     */
    @PUT("api/finance/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Int,
        @Body request: TransactionRequestDto
    ): ApiEnvelope<TransactionDto>

    /**
     * Menghapus transaksi keuangan manual.
     */
    @DELETE("api/finance/transactions/{id}")
    suspend fun deleteTransaction(
        @Path("id") id: Int
    ): ApiEnvelope<Unit>

    // =========================================================================
    // 6. Kelola Akun Admin (Owner)
    // =========================================================================

    /**
     * Mengambil daftar seluruh staf admin.
     */
    @GET("api/owner/admins")
    suspend fun getAdminAccounts(): ApiEnvelope<List<AdminAccountDto>>

    /**
     * Menambahkan akun staf admin baru.
     */
    @POST("api/owner/admins")
    suspend fun createAdminAccount(
        @Body request: CreateAdminAccountRequestDto
    ): ApiEnvelope<AdminAccountDto>

    /**
     * Memperbarui informasi akun admin (nama, no HP, password, status aktif).
     */
    @PUT("api/owner/admins/{id}")
    suspend fun updateAdminAccount(
        @Path("id") id: Int,
        @Body request: UpdateAdminAccountRequestDto
    ): ApiEnvelope<AdminAccountDto>

    /**
     * Menghapus akun admin.
     */
    @DELETE("api/owner/admins/{id}")
    suspend fun deleteAdminAccount(
        @Path("id") id: Int
    ): ApiEnvelope<Unit>

    // =========================================================================
    // 7. Kategori Produk, Gambar Produk, Kontak Workshop, & Slide Welcome (Tahap 7C)
    // =========================================================================

    @GET("api/categories")
    suspend fun getCategories(
        @Query("active_only") activeOnly: Boolean? = null
    ): ApiEnvelope<List<CategoryDto>>

    @GET("api/categories/{id}")
    suspend fun getCategoryById(
        @Path("id") id: String
    ): ApiEnvelope<CategoryDto>

    @POST("api/owner/categories")
    suspend fun createCategory(
        @Body request: CategoryRequestDto
    ): ApiEnvelope<CategoryDto>

    @PUT("api/owner/categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: String,
        @Body request: CategoryRequestDto
    ): ApiEnvelope<CategoryDto>

    @DELETE("api/owner/categories/{id}")
    suspend fun deleteCategory(
        @Path("id") id: String
    ): ApiEnvelope<Unit>

    @POST("api/owner/categories/{id}/colors")
    suspend fun createCategoryColor(
        @Path("id") categoryId: String,
        @Body request: CategoryColorRequestDto
    ): ApiEnvelope<CategoryColorDto>

    @PUT("api/owner/categories/{id}/colors/{colorId}")
    suspend fun updateCategoryColor(
        @Path("id") categoryId: String,
        @Path("colorId") colorId: String,
        @Body request: CategoryColorRequestDto
    ): ApiEnvelope<CategoryColorDto>

    @DELETE("api/owner/categories/{id}/colors/{colorId}")
    suspend fun deleteCategoryColor(
        @Path("id") categoryId: String,
        @Path("colorId") colorId: String
    ): ApiEnvelope<Unit>

    @POST("api/owner/categories/{id}/sizes")
    suspend fun createCategorySize(
        @Path("id") categoryId: String,
        @Body request: CategorySizeRequestDto
    ): ApiEnvelope<CategorySizeDto>

    @PUT("api/owner/categories/{id}/sizes/{sizeId}")
    suspend fun updateCategorySize(
        @Path("id") categoryId: String,
        @Path("sizeId") sizeId: String,
        @Body request: CategorySizeRequestDto
    ): ApiEnvelope<CategorySizeDto>

    @DELETE("api/owner/categories/{id}/sizes/{sizeId}")
    suspend fun deleteCategorySize(
        @Path("id") categoryId: String,
        @Path("sizeId") sizeId: String
    ): ApiEnvelope<Unit>

    @Multipart
    @POST("api/staff/products/{id}/image")
    suspend fun uploadProductImage(
        @Path("id") id: String,
        @Part image: MultipartBody.Part
    ): ApiEnvelope<ProductImageResponseDto>

    @DELETE("api/staff/products/{id}/image")
    suspend fun deleteProductImage(
        @Path("id") id: String
    ): ApiEnvelope<Unit>

    @GET("api/workshop-contact")
    suspend fun getWorkshopContact(): ApiEnvelope<WorkshopContactDto>

    @PUT("api/staff/workshop-contact")
    suspend fun updateWorkshopContact(
        @Body request: WorkshopContactRequestDto
    ): ApiEnvelope<WorkshopContactDto>

    @GET("api/welcome-slides")
    suspend fun getActiveWelcomeSlides(): ApiEnvelope<List<WelcomeSlideDto>>

    @GET("api/staff/welcome-slides")
    suspend fun getStaffWelcomeSlides(): ApiEnvelope<List<WelcomeSlideDto>>

    @Multipart
    @POST("api/staff/welcome-slides")
    suspend fun createWelcomeSlide(
        @Part image: MultipartBody.Part,
        @Part("judul") judul: RequestBody? = null,
        @Part("aktif") aktif: RequestBody
    ): ApiEnvelope<WelcomeSlideDto>

    @PUT("api/staff/welcome-slides/{id}")
    suspend fun updateWelcomeSlide(
        @Path("id") id: String,
        @Body request: UpdateWelcomeSlideRequestDto
    ): ApiEnvelope<WelcomeSlideDto>

    @PUT("api/staff/welcome-slides/reorder")
    suspend fun reorderWelcomeSlides(
        @Body request: ReorderWelcomeSlidesRequestDto
    ): ApiEnvelope<List<WelcomeSlideDto>>

    @DELETE("api/staff/welcome-slides/{id}")
    suspend fun deleteWelcomeSlide(
        @Path("id") id: String
    ): ApiEnvelope<Unit>

    // =========================================================================
    // Notifikasi Dalam Aplikasi (Tahap 14)
    // =========================================================================

    @GET("api/notifications")
    suspend fun getNotifications(): NotificationListResponseDto

    @POST("api/notifications/{id}/read")
    suspend fun markNotificationAsRead(
        @Path("id") id: String
    ): ApiEnvelope<Unit>

    @POST("api/notifications/read-all")
    suspend fun markAllNotificationsAsRead(): ApiEnvelope<Unit>

    // =========================================================================
    // Push Notifikasi FCM — Token Perangkat (Tahap 16)
    // =========================================================================

    @POST("api/device-tokens")
    suspend fun registerDeviceToken(
        @Body request: RegisterDeviceTokenRequestDto
    ): ApiEnvelope<Unit>

    @HTTP(method = "DELETE", path = "api/device-tokens", hasBody = true)
    suspend fun deleteDeviceToken(
        @Body request: DeleteDeviceTokenRequestDto
    ): ApiEnvelope<Unit>

    // =========================================================================
    // Ukuran Sablon (Gelombang 2)
    // =========================================================================

    @GET("api/print-sizes")
    suspend fun getPrintSizes(): ApiEnvelope<List<PrintSizeDto>>

    @GET("api/owner/print-sizes")
    suspend fun getOwnerPrintSizes(): ApiEnvelope<List<PrintSizeDto>>

    @POST("api/owner/print-sizes")
    suspend fun createPrintSize(
        @Body request: PrintSizeRequestDto
    ): ApiEnvelope<PrintSizeDto>

    @PUT("api/owner/print-sizes/reorder")
    suspend fun reorderPrintSizes(
        @Body request: ReorderPrintSizesRequestDto
    ): ApiEnvelope<List<PrintSizeDto>>

    @PUT("api/owner/print-sizes/{id}")
    suspend fun updatePrintSize(
        @Path("id") id: String,
        @Body request: PrintSizeRequestDto
    ): ApiEnvelope<PrintSizeDto>

    @DELETE("api/owner/print-sizes/{id}")
    suspend fun deletePrintSize(
        @Path("id") id: String
    ): ApiEnvelope<Unit>
}
