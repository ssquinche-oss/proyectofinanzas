package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.EstadoTransaccion
import samantha.com.proyectofinanzas.model.Frecuencia
import samantha.com.proyectofinanzas.model.TipoCategoria
import samantha.com.proyectofinanzas.model.TipoTransaccion
import samantha.com.proyectofinanzas.model.Transaccion
import samantha.com.proyectofinanzas.repository.CategoriaRepository
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.TransaccionRecurrenteRepository
import samantha.com.proyectofinanzas.repository.TransaccionRepository
import java.math.BigDecimal
import java.time.LocalDate

@Service
class TransaccionService {
    @Autowired
    lateinit var transaccionRepository: TransaccionRepository

    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    @Autowired
    lateinit var categoriaRepository: CategoriaRepository

    @Autowired
    lateinit var recurrenteRepository: TransaccionRecurrenteRepository

    // El historial: filtra por cuenta, estado y rango de fechas; lo más reciente primero
    fun list(cuentaId: Long?, estado: EstadoTransaccion?, desde: LocalDate?, hasta: LocalDate?, categoriaId: Long?): List<Transaccion> {
        val base = if (cuentaId == null) transaccionRepository.findAll()
        else transaccionRepository.findByCuentaId(cuentaId)
        return base
            .filter { estado == null || it.estado == estado }
            .filter { categoriaId == null || it.categoriaId == categoriaId }
            .filter { desde == null || !it.fecha!!.isBefore(desde) }
            .filter { hasta == null || !it.fecha!!.isAfter(hasta) }
            .sortedByDescending { it.fecha }
    }

    fun getById(id: Long): Transaccion {
        return transaccionRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "La transacción no existe")
        }
    }

    fun save(transaccion: Transaccion): Transaccion {
        validar(transaccion)
        transaccion.id = null // una transacción nueva no trae id
        return transaccionRepository.save(transaccion)
    }

    // PUT: reemplaza la transacción completa, pero solo si ya existía
    fun update(transaccion: Transaccion): Transaccion {
        val id = transaccion.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la transacción")
        getById(id)
        validar(transaccion)
        return transaccionRepository.save(transaccion)
    }

    // PATCH: cambia solo el estado (el pago programado ya ocurrió: de PROGRAMADA a REGISTRADA)
    fun updateData(transaccion: Transaccion): Transaccion {
        val id = transaccion.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la transacción")
        val actual = getById(id)
        val estado = transaccion.estado
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el estado")
        actual.estado = estado
        return transaccionRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id)
        transaccionRepository.deleteById(id)
    }

    // La fábrica de pagos futuros: convierte una regla recurrente en transacciones PROGRAMADAS
    fun generar(recurrenteId: Long, hasta: LocalDate): List<Transaccion> {
        val regla = recurrenteRepository.findById(recurrenteId).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "La transacción recurrente no existe")
        }
        val inicio = regla.fechaInicio!!
        val frecuencia = regla.frecuencia!!
        val fechaFin = regla.fechaFin
        // Nunca pasa de la fecha de fin de la regla, si la tiene
        val limite = if (fechaFin != null && fechaFin.isBefore(hasta)) fechaFin else hasta

        // Las fechas que ya existen no se repiten: llamar dos veces no duplica nada
        val existentes = transaccionRepository.findByRecurrenteId(recurrenteId).map { it.fecha }.toSet()

        val nuevas = mutableListOf<Transaccion>()
        var n = 0L
        var fecha = inicio
        while (!fecha.isAfter(limite)) {
            if (n > 500) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El rango es demasiado grande")
            }
            if (fecha !in existentes) {
                val t = Transaccion()
                t.cuentaId = regla.cuentaId
                t.categoriaId = regla.categoriaId
                t.recurrenteId = regla.id
                t.tipo = regla.tipo
                t.estado = EstadoTransaccion.PROGRAMADA
                t.monto = regla.monto
                t.fecha = fecha
                nuevas.add(t)
            }
            n++
            fecha = siguienteFecha(inicio, frecuencia, n)
        }
        return transaccionRepository.saveAll(nuevas)
    }

    // Se calcula desde el inicio y no desde la fecha anterior, para que el 31 no se corra para siempre
    private fun siguienteFecha(inicio: LocalDate, frecuencia: Frecuencia, n: Long): LocalDate {
        return when (frecuencia) {
            Frecuencia.SEMANAL -> inicio.plusWeeks(n)
            Frecuencia.QUINCENAL -> inicio.plusDays(15 * n)
            Frecuencia.MENSUAL -> inicio.plusMonths(n)
        }
    }

    // El portero: cuentas, destino, categoría, recurrente, monto y fecha
    private fun validar(transaccion: Transaccion) {
        val cuentaId = transaccion.cuentaId
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el cuentaId")
        if (!cuentaRepository.existsById(cuentaId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta no existe")
        }
        val tipo = transaccion.tipo
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el tipo")
        if (transaccion.estado == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el estado")
        }
        val monto = transaccion.monto
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El monto debe ser mayor que cero")
        }
        if (transaccion.fecha == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la fecha")
        }

        // Cuenta destino: obligatoria en transferencias, prohibida en ingresos y gastos, opcional en pagos
        val destino = transaccion.cuentaDestinoId
        when (tipo) {
            TipoTransaccion.TRANSFERENCIA -> {
                if (destino == null) {
                    throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Una transferencia necesita cuenta destino")
                }
            }
            TipoTransaccion.INGRESO, TipoTransaccion.GASTO -> {
                if (destino != null) {
                    throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo transferencias y pagos llevan cuenta destino")
                }
            }
            TipoTransaccion.PAGO -> {}
        }
        if (destino != null) {
            if (destino == cuentaId) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta destino debe ser distinta de la de origen")
            }
            if (!cuentaRepository.existsById(destino)) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta destino no existe")
            }
        }

        // Categoría: opcional, pero un ingreso usa categoría de ingreso y un gasto, de gasto
        val categoriaId = transaccion.categoriaId
        if (categoriaId != null) {
            val categoria = categoriaRepository.findById(categoriaId).orElseThrow {
                ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría no existe")
            }
            if (tipo == TipoTransaccion.INGRESO && categoria.tipo != TipoCategoria.INGRESO) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Un ingreso necesita una categoría de ingreso")
            }
            if ((tipo == TipoTransaccion.GASTO || tipo == TipoTransaccion.PAGO) && categoria.tipo != TipoCategoria.GASTO) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Un gasto o pago necesita una categoría de gasto")
            }
        }

        val recurrenteId = transaccion.recurrenteId
        if (recurrenteId != null && !recurrenteRepository.existsById(recurrenteId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La transacción recurrente no existe")
        }
    }
}