package com.example.lemacdatalab.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

// corta si no hay red
class ConexionInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!hayConexion(context)) throw IOException("Sin conexión a internet")
        return chain.proceed(chain.request())
    }
}

// agrega el token bearer
class TokenInterceptor(private val token: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val actual = token() ?: return chain.proceed(chain.request())
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $actual")
            .build()
        return chain.proceed(request)
    }
}

fun hayConexion(context: Context): Boolean {
    val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
    val capacidades = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
