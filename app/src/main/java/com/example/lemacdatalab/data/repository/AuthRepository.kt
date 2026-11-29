package com.example.lemacdatalab.data.repository

import com.example.lemacdatalab.data.dao.UsuarioDao
import com.example.lemacdatalab.data.remote.ApiService
import com.example.lemacdatalab.data.remote.LoginRequestDto
import com.example.lemacdatalab.model.Usuario
import retrofit2.HttpException
import java.io.IOException

sealed interface ResultadoLogin {
    data class Exito(val usuario: Usuario, val token: String) : ResultadoLogin
    data class NoRegistrado(val mensaje: String) : ResultadoLogin
    data class SinConexion(val mensaje: String, val usuarioLocal: Usuario?) : ResultadoLogin
}

class AuthRepository(
    private val api: ApiService,
    private val usuarioDao: UsuarioDao
) {

    // login remoto con cache
    suspend fun login(identificador: String): ResultadoLogin = try {
        val respuesta = api.login(LoginRequestDto(identificador))
        val usuario = respuesta.aUsuario()
        usuarioDao.guardar(usuario)
        ResultadoLogin.Exito(usuario, respuesta.token)
    } catch (e: HttpException) {
        if (e.code() == 401 || e.code() == 404) {
            ResultadoLogin.NoRegistrado("ID no registrado en el sistema")
        } else {
            ResultadoLogin.SinConexion(
                "El servidor no respondió (error ${e.code()})",
                usuarioDao.buscarPorIdentificador(identificador)
            )
        }
    } catch (e: IOException) {
        ResultadoLogin.SinConexion(
            "Sin conexión con el servidor",
            usuarioDao.buscarPorIdentificador(identificador)
        )
    }

    suspend fun obtenerPerfil(idUsuario: Int): Usuario {
        val usuario = api.obtenerPerfil(idUsuario = idUsuario).aUsuario()
        usuarioDao.guardar(usuario)
        return usuario
    }
}
