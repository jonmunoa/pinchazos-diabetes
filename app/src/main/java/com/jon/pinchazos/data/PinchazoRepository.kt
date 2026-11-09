package com.jon.pinchazos.data

import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.ZoneId
import com.jon.pinchazos.textos.T

/** Lo que ha traído restaurar una copia de seguridad. */
data class ResultadoRestauracion(val insulinas: Int, val pinchazos: Int, val duplicados: Int)

class PinchazoRepository(
    private val dao: PinchazoDao,
    private val insulinaDao: InsulinaDao,
    /** Ejecuta el bloque en una transacción de la base de datos (en los tests, tal cual). */
    private val enTransaccion: suspend (suspend () -> Unit) -> Unit = { it() },
    private val zona: () -> ZoneId = { ZoneId.systemDefault() },
) {
    /** Del más reciente al más antiguo. */
    val pinchazos: Flow<List<Pinchazo>> = dao.observarTodos()

    /** Todas, también las archivadas, en orden de alta. */
    val insulinas: Flow<List<Insulina>> = insulinaDao.observarTodas()

    suspend fun registrar(dosis: Double, insulina: Insulina, timestamp: Long): Pinchazo {
        val pinchazo = Pinchazo(timestamp = timestamp, dosis = insulina.ajustar(dosis), insulina = insulina.nombre)
        return pinchazo.copy(id = dao.insertar(pinchazo))
    }

    suspend fun actualizar(pinchazo: Pinchazo) {
        val insulina = insulinaDao.todas().firstOrNull { it.nombre == pinchazo.insulina }
        dao.actualizar(pinchazo.copy(dosis = insulina?.ajustar(pinchazo.dosis) ?: pinchazo.dosis))
    }

    suspend fun borrar(pinchazo: Pinchazo) = dao.borrar(pinchazo)

    /** Vuelve a insertar un pinchazo borrado, con su mismo id (para "Deshacer"). */
    suspend fun restaurar(pinchazo: Pinchazo) {
        dao.insertar(pinchazo)
    }

    /**
     * Da de alta ([Insulina.id] 0) o cambia una insulina. Si cambia de nombre, sus pinchazos se
     * llevan el nuevo. Devuelve el error a enseñar, o null si se ha guardado.
     */
    suspend fun guardarInsulina(insulina: Insulina): String? {
        val nombre = insulina.nombre.trim()
        if (nombre.isEmpty()) return T.errorPonleNombre
        if (insulina.maximo <= 0) return T.errorPonDosisMaxima
        val todas = insulinaDao.todas()
        if (todas.any { it.id != insulina.id && it.nombre.equals(nombre, ignoreCase = true) }) {
            return T.errorInsulinaRepetida
        }
        val limpia = insulina.copy(nombre = nombre)
        val anterior = todas.firstOrNull { it.id == insulina.id }
        if (anterior == null) {
            insulinaDao.insertar(limpia.copy(id = 0))
        } else {
            enTransaccion {
                insulinaDao.actualizar(limpia)
                if (anterior.nombre != nombre) dao.renombrarInsulina(anterior.nombre, nombre)
            }
        }
        return null
    }

    suspend fun tienePinchazos(insulina: Insulina): Boolean = dao.contarDeInsulina(insulina.nombre) > 0

    /** Borra la insulina y todos sus pinchazos. */
    suspend fun borrarInsulina(insulina: Insulina) = enTransaccion {
        dao.borrarDeInsulina(insulina.nombre)
        insulinaDao.borrar(insulina)
    }

    /** Todo lo guardado (insulinas y pinchazos) en un archivo JSON. */
    suspend fun exportarCopia(creada: Instant = Instant.now()): String =
        CopiaSeguridad.escribir(CopiaSeguridad.Contenido(insulinaDao.todas(), dao.todos()), creada)

    /**
     * Añade lo que falte de la copia: las insulinas que no existan (se mantiene la configuración de las
     * que ya están) y los pinchazos que no estén ya guardados (mismo minuto, insulina y dosis), así
     * restaurar dos veces, o sobre datos que ya se tienen, no duplica ni borra nada.
     *
     * @throws IllegalArgumentException si el archivo no es una copia válida.
     */
    suspend fun restaurarCopia(texto: String): ResultadoRestauracion {
        val copia = CopiaSeguridad.leer(texto)
        var insulinasNuevas = 0
        var pinchazosNuevos = 0
        var duplicados = 0
        enTransaccion {
            val conocidas = insulinaDao.todas().associateByTo(mutableMapOf()) { it.nombre.lowercase() }
            suspend fun asegurar(nombre: String, plantilla: Insulina?) {
                if (nombre.lowercase() in conocidas) return
                val nueva = plantilla?.copy(id = 0) ?: Insulina(nombre = nombre, tipo = TipoInsulina.deNombre(nombre))
                insulinaDao.insertar(nueva)
                conocidas[nombre.lowercase()] = nueva
                insulinasNuevas++
            }
            copia.insulinas.forEach { asegurar(it.nombre, it) }

            val existentes = dao.todos().mapTo(mutableSetOf()) { clave(it) }
            val nuevos = mutableListOf<Pinchazo>()
            copia.pinchazos.forEach { p ->
                // Si ya hay una insulina con ese nombre (aunque cambie alguna mayúscula), el pinchazo es suya.
                val nombre = conocidas[p.insulina.lowercase()]?.nombre ?: p.insulina
                val propio = p.copy(insulina = nombre)
                if (existentes.add(clave(propio))) {
                    asegurar(nombre, null)
                    nuevos += propio
                } else {
                    duplicados++
                }
            }
            if (nuevos.isNotEmpty()) dao.insertarTodos(nuevos)
            pinchazosNuevos = nuevos.size
        }
        return ResultadoRestauracion(insulinasNuevas, pinchazosNuevos, duplicados)
    }

    private fun clave(p: Pinchazo) = Triple(p.timestamp / 60_000, p.insulina, p.dosis)
}
