package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Resource<List<Hewan>> =
        safeApiCall { api.getAllHewan() }.map { it.data }

    suspend fun getById(id: Int): Resource<Hewan> =
        safeApiCall { api.getHewanById(id) }.map { it.data }

    suspend fun create(request: HewanRequest): Resource<Hewan> =
        safeApiCall { api.createHewan(request) }.map { it.data }

    suspend fun update(id: Int, request: HewanRequest): Resource<Hewan> =
        safeApiCall { api.updateHewan(id, request) }.map { it.data }

    suspend fun delete(id: Int): Resource<String> =
        safeApiCall { api.deleteHewan(id) }.map { it.message }
}