package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian aturan izin aktor pada pengelolaan produk (Tahap 13A):
 * - ADMIN dan OWNER dapat melihat, menambah, mengubah, mengaktifkan/menonaktifkan produk.
 * - Hanya OWNER yang dapat menghapus produk; ADMIN dan CUSTOMER ditolak.
 * - CUSTOMER ditolak untuk semua operasi kelola produk.
 */
class StaffProductPermissionTest {

    private val ownerSession = Session(userId = "u-owner", nama = "Owner", role = Role.OWNER, token = "tok-o")
    private val adminSession = Session(userId = "u-admin", nama = "Admin", role = Role.ADMIN, token = "tok-a")
    private val customerSession = Session(userId = "u-cust", nama = "Customer", role = Role.CUSTOMER, token = "tok-c")

    @Test
    fun `customer tidak boleh mengakses semuaProduk`() = runBlocking {
        val repo = FakeProductRepository()
        val result = repo.semuaProduk(customerSession)
        assertTrue(result is Resource.Error)
    }

    @Test
    fun `admin tidak boleh menghapus produk`() = runBlocking {
        val repo = FakeProductRepository()
        val listRes = repo.getProducts()
        val firstId = (listRes as Resource.Success).data.first().id

        val deleteRes = repo.hapus(adminSession, firstId)
        assertTrue(deleteRes is Resource.Error)
    }

    @Test
    fun `owner boleh menghapus produk`() = runBlocking {
        val repo = FakeProductRepository()
        val listRes = repo.getProducts()
        val firstId = (listRes as Resource.Success).data.first().id

        val deleteRes = repo.hapus(ownerSession, firstId)
        assertTrue(deleteRes is Resource.Success)
    }
}
