package com.example.lemacdatalab

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.lemacdatalab.data.SesionUsuario
import com.example.lemacdatalab.data.seguridad.AlmacenSeguro
import com.example.lemacdatalab.native.RecordatorioDiario

class LemacApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AlmacenSeguro.iniciar(this)
        RecordatorioDiario.programar(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(CierrePorSegundoPlano)
    }
}

// vigila el segundo plano
object CierrePorSegundoPlano : DefaultLifecycleObserver {

    override fun onStop(owner: LifecycleOwner) {
        SesionUsuario.marcarSegundoPlano(SystemClock.elapsedRealtime())
    }

    override fun onStart(owner: LifecycleOwner) {
        SesionUsuario.volverPrimerPlano(SystemClock.elapsedRealtime())
    }
}
