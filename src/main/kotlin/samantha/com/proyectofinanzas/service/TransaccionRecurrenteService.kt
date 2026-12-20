package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.TransaccionRecurrente
import samantha.com.proyectofinanzas.repository.CategoriaRepository
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.TransaccionRecurrenteRepository
import java.math.BigDecimal

@Service
class TransaccionRecurrenteService {
    @Autowired
    lateinit var recurrenteRepository: TransaccionRecurrenteRepository

    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    @Autowired
    lateinit var categoriaRepository: CategoriaRepository

    // Sin cuentaId trae todas; con cuentaId, solo las de esa cuenta
    fun list(cuentaId: Long?): List<TransaccionRecurrente> {
        return if (cuentaId == null) recurrenteRepository.findAll()
        else recurrenteRepository.findByCuentaId(cuentaId)
    }

    fun getById(id: Long): TransaccionRecurrente {
        return recurrenteRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "La transacción recurrente no existe")
        }
    }

    fun save(recurrente: TransaccionRecurrente): TransaccionRecurrente {
        validar(recurrente)
        recurrente.id = null // una nueva no trae id
        return recurrenteRepository.save(recurrente)
    }

    // PUT: reemplaza la regla completa, pero solo si ya existía
    fun update(recurrente: TransaccionRecurrente): TransaccionRecurrente {
        val id = recurrente.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la transacción recurrente")
        getById(id)
        validar(recurrente)
        return recurrenteRepository.save(recurrente)
    }

    // PATCH: cambia solo el monto (el sueldo sube, la renta también, pero no al mismo ritmo)
    fun updateData(recurrente: TransaccionRecurrente): TransaccionRecurrente {
        val id = recurrente.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la transacción recurrente")
        val actual = getById(id)
        validarMonto(recurrente.monto)
        actual.monto = recurrente.monto
        return recurrenteRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id)
        try {
            recurrenteRepository.deleteById(id)
        } catch (ex: DataIntegrityViolationException) {
            // Si ya generó transacciones, la base no la deja ir (409)
            throw ResponseStatusException(HttpStatus.CONFLICT, "La transacción recurrente tiene datos asociados")
        }
    }

    // El portero: revisa cuenta, categoría, monto, fechas y recordatorio
    private fun validar(recurrente: TransaccionRecurrente) {
        val cuentaId = recurrente.cuentaId
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el cuentaId")
        if (!cuentaRepository.existsById(cuentaId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta no existe")
        }
        val categoriaId = recurrente.categoriaId
        if (categoriaId != null && !categoriaRepository.existsById(categoriaId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría no existe")
        }
        if (recurrente.tipo == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el tipo")
        }
        validarMonto(recurrente.monto)
        if (recurrente.frecuencia == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la frecuencia")
        }
        val inicio = recurrente.fechaInicio
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la fecha de inicio")
        val fin = recurrente.fechaFin
        if (fin != null && fin.isBefore(inicio)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de fin no puede ser anterior a la de inicio")
        }
        val recordatorio = recurrente.recordatorioDias
        if (recordatorio != null && (recordatorio < 0 || recordatorio > 30)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El recordatorio debe estar entre 0 y 30 días")
        }
    }

    private fun validarMonto(monto: BigDecimal?) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El monto debe ser mayor que cero")
        }
    }
}