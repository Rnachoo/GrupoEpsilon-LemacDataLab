package com.example.lemacdatalab.data.repository

import com.example.lemacdatalab.data.dao.CatalogoDao
import com.example.lemacdatalab.data.remote.ApiService
import com.example.lemacdatalab.data.remote.aCatalogos
import com.example.lemacdatalab.model.CatalogoCache
import com.example.lemacdatalab.domain.Catalogos
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

class CatalogosRepository(
    private val api: ApiService,
    private val dao: CatalogoDao,
    private val gson: Gson = Gson()
) {

    // api primero, cache si falla
    suspend fun obtener(): Catalogos = try {
        val catalogos = api.obtenerCatalogos().aCatalogos()
        dao.guardar(CatalogoCache(CLAVE, gson.toJson(catalogos), System.currentTimeMillis()))
        catalogos
    } catch (e: IOException) {
        desdeCache() ?: throw e
    } catch (e: HttpException) {
        desdeCache() ?: throw e
    }

    suspend fun desdeCache(): Catalogos? =
        dao.obtener(CLAVE)?.let { gson.fromJson(it.json, Catalogos::class.java) }

    companion object {
        const val CLAVE = "catalogos"
    }
}
