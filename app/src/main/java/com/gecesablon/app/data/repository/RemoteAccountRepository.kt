package com.gecesablon.app.data.repository

import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.network.safeApiCallUnit
import com.gecesablon.app.core.util.DataRefreshManager
import com.gecesablon.app.core.util.DataSourceKey
import com.gecesablon.app.core.util.PasswordRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.AdminAccount
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.CreateAdminAccountRequestDto
import com.gecesablon.app.data.remote.dto.UpdateAdminAccountRequestDto
import com.gecesablon.app.data.remote.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Implementasi AccountRepository yang terhubung ke REST API Laravel GeCe Sablon.
 * Hanya dapat diakses oleh Owner untuk mengelola staf admin.
 */
class RemoteAccountRepository(
    private val api: GeceRemoteApi,
    private val dataRefreshManager: DataRefreshManager = DataRefreshManager()
) : AccountRepository {

    override fun daftarAdmin(actor: Session): Flow<Resource<List<AdminAccount>>> = flow {
        emit(Resource.Loading)
        if (actor.role != Role.OWNER) {
            emit(Resource.Error("Akses ditolak: Hanya Owner yang dapat mengelola akun admin."))
            return@flow
        }
        val result = safeApiCall { api.getAdminAccounts() }
        when (result) {
            is Resource.Success -> emit(Resource.Success(result.data.map { it.toDomain() }))
            is Resource.Error -> emit(Resource.Error(result.message, result.fieldErrors))
            is Resource.Loading -> emit(Resource.Loading)
        }
    }

    override suspend fun getAdminById(accountId: String, actor: Session): Resource<AdminAccount> {
        if (actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak: Hanya Owner yang dapat melihat detail akun admin.")
        }
        val listResult = safeApiCall { api.getAdminAccounts() }
        return when (listResult) {
            is Resource.Success -> {
                val found = listResult.data.find { it.id.toString() == accountId }
                if (found != null) {
                    Resource.Success(found.toDomain())
                } else {
                    Resource.Error("Akun staf admin dengan ID $accountId tidak ditemukan.")
                }
            }
            is Resource.Error -> Resource.Error(listResult.message, listResult.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun tambahAdmin(
        actor: Session,
        name: String,
        email: String,
        phone: String,
        initialPassword: String
    ): Resource<AdminAccount> {
        if (actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak: Hanya Owner yang dapat menambahkan akun admin.")
        }
        PasswordRules.validasiPassword(initialPassword, email)?.let {
            return Resource.Error(it)
        }
        val req = CreateAdminAccountRequestDto(
            name = name,
            email = email,
            phone = phone,
            password = initialPassword
        )
        val result = safeApiCall { api.createAdminAccount(req) }
        return when (result) {
            is Resource.Success -> {
                dataRefreshManager.markStale(DataSourceKey.ADMINS)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun ubahNama(
        actor: Session,
        accountId: String,
        newName: String
    ): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak: Hanya Owner yang dapat mengubah nama admin.")
        }
        val intId = accountId.toIntOrNull()
            ?: return Resource.Error("ID akun tidak valid: $accountId")

        val req = UpdateAdminAccountRequestDto(name = newName)
        val result = safeApiCallUnit { api.updateAdminAccount(intId, req) }
        if (result is Resource.Success) {
            dataRefreshManager.markStale(DataSourceKey.ADMINS)
        }
        return result
    }

    override suspend fun setAktif(
        actor: Session,
        accountId: String,
        isActive: Boolean
    ): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak: Hanya Owner yang dapat mengubah status akun admin.")
        }
        val intId = accountId.toIntOrNull()
            ?: return Resource.Error("ID akun tidak valid: $accountId")

        val req = UpdateAdminAccountRequestDto(isActive = isActive)
        val result = safeApiCallUnit { api.updateAdminAccount(intId, req) }
        if (result is Resource.Success) {
            dataRefreshManager.markStale(DataSourceKey.ADMINS)
        }
        return result
    }

    override suspend fun aturUlangPassword(
        actor: Session,
        accountId: String,
        newPassword: String
    ): Resource<Unit> {
        if (actor.role != Role.OWNER) {
            return Resource.Error("Akses ditolak: Hanya Owner yang dapat mengatur ulang password.")
        }
        PasswordRules.validasiPassword(newPassword)?.let {
            return Resource.Error(it)
        }
        val intId = accountId.toIntOrNull()
            ?: return Resource.Error("ID akun tidak valid: $accountId")

        val req = UpdateAdminAccountRequestDto(password = newPassword)
        val result = safeApiCallUnit { api.updateAdminAccount(intId, req) }
        if (result is Resource.Success) {
            dataRefreshManager.markStale(DataSourceKey.ADMINS)
        }
        return result
    }
}
