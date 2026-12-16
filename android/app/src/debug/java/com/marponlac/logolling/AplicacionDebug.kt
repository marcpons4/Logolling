package com.marponlac.logolling

import android.app.Application
import android.widget.Toast
import com.marponlac.logolling.data.remote.SesionLogolling
import kotlinx.coroutines.*
import java.io.File

/** Permite probar con un JWT real mediante run-as mientras se integra el login. Solo se compila en debug. */
class AplicacionDebug : Application() {
    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val token = withContext(Dispatchers.IO) {
                    val archivo = File(noBackupFilesDir, "sesion.jwt")
                    if (!archivo.isFile) return@withContext null
                    try {
                        archivo.readText().trim()
                    } finally {
                        check(archivo.delete())
                    }
                }
                if (token != null) SesionLogolling.conectar(token)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast.makeText(this@AplicacionDebug, "No se pudo validar la sesión de pruebas", Toast.LENGTH_LONG).show()
            }
        }
    }
}
