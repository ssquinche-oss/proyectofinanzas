package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.Prestamo
import samantha.com.proyectofinanzas.model.TipoCuenta
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.PrestamoRepository
import java.math.BigDecimal

@Service
class PrestamoService {
    @Autowired
    lateinit var prestamoRepository: PrestamoRepository

    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    // Sin cuentaId trae todos; con cuentaId, el préstamo de esa cuenta
    fun list(cuentaId: Long?): List<Prestamo> {
        if (cuentaId == null) return prestamoRepository.findAll()
        val prestamo = prestamoRepository.findByCuentaId(cuentaId)
        return if (prestamo == null) emptyList() else listOf(prestamo)
    }

    fun getById(id: Long): Prestamo {
        return prestamoRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "El préstamo no existe")
        }
    }

    fun save(prestamo: Prestamo): Prestamo {
        validar(prestamo)
        verificarCuentaLibre(prestamo, null)
        prestamo.id = null // un préstamo nuevo no trae id
        return prestamoRepository.save(prestamo)
    }

    // PUT: reemplaza el préstamo completo, pero solo si ya existía
    fun update(prestamo: Prestamo): Prestamo {
        val id = prestamo.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id del préstamo")
        getById(id)
        validar(prestamo)
        verificarCuentaLibre(prestamo, id)
        return prestamoRepository.save(prestamo)
    }

    // PATCH: cambia solo la tasa de interés (renegociar siempre vale la pena)
    fun updateData(prestamo: Prestamo): Prestamo {
        val id = prestamo.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id del préstamo")
        val actual = getById(id)
        validarTasa(prestamo.tasaInteres)
        actual.tasaInteres = prestamo.tasaInteres
        return prestamoRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id)
        prestamoRepository.deleteById(id)
    }

    // El portero: cuenta de tipo préstamo, montos positivos y fecha presente
    private fun validar(prestamo: Prestamo) {
        val cuentaId = prestamo.cuentaId
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el cuentaId")
        val cuenta = cuentaRepository.findById(cuentaId).orElseThrow {
            ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta no existe")
        }
        if (cuenta.tipo != TipoCuenta.PRESTAMO) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta no es de tipo PRESTAMO")
        }
        val monto = prestamo.montoOriginal
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El monto original debe ser mayor que cero")
        }
        validarTasa(prestamo.tasaInteres)
        val plazo = prestamo.plazoMeses
        if (plazo == null || plazo < 1) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El plazo debe ser de al menos 1 mes")
        }
        if (prestamo.fechaInicio == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la fecha de inicio")
        }
    }

    // La tasa va de 0 a 100 %: más que eso ya no es préstamo, es otra cosa
    private fun validarTasa(tasa: BigDecimal?) {
        if (tasa == null || tasa.compareTo(BigDecimal.ZERO) < 0 || tasa.compareTo(BigDecimal(100)) > 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La tasa de interés debe estar entre 0 y 100")
        }
    }

    // Una cuenta, un préstamo: si ya tiene otro, responde 409
    private fun verificarCuentaLibre(prestamo: Prestamo, idActual: Long?) {
        val otro = prestamoRepository.findByCuentaId(prestamo.cuentaId!!)
        if (otro != null && otro.id != idActual) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Esa cuenta ya tiene un préstamo")
        }
    }
}