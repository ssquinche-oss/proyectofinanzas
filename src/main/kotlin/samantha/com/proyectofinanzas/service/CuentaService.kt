package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.Cuenta
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.UsuarioRepository
import org.springframework.dao.DataIntegrityViolationException
import java.math.BigDecimal

@Service
class CuentaService {
    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    @Autowired
    lateinit var usuarioRepository: UsuarioRepository

    // Sin usuarioId trae todas las cuentas; con usuarioId, solo las de esa persona
    fun list(usuarioId: Long?): List<Cuenta> {
        return if (usuarioId == null) cuentaRepository.findAll()
        else cuentaRepository.findByUsuarioId(usuarioId)
    }

    // Si no existe responde 404, como mi saldo a fin de mes
    fun getById(id: Long): Cuenta {
        return cuentaRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "La cuenta no existe")
        }
    }

    fun save(cuenta: Cuenta): Cuenta {
        validar(cuenta)
        cuenta.id = null // una cuenta nueva no trae id: nace aquí
        cuenta.saldoInicial = cuenta.saldoInicial ?: BigDecimal.ZERO
        return cuentaRepository.save(cuenta)
    }

    // PUT: reemplaza la cuenta completa, pero solo si ya existía
    fun update(cuenta: Cuenta): Cuenta {
        val id = cuenta.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la cuenta")
        getById(id)
        validar(cuenta)
        cuenta.saldoInicial = cuenta.saldoInicial ?: BigDecimal.ZERO
        return cuentaRepository.save(cuenta)
    }

    // PATCH: cambia solo el nombre y deja lo demás como estaba
    fun updateData(cuenta: Cuenta): Cuenta {
        val id = cuenta.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la cuenta")
        val actual = getById(id)
        if (cuenta.nombre.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no puede estar vacío")
        }
        actual.nombre = cuenta.nombre
        return cuentaRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id) // si no existe, ya lanzó el 404 y no borra nada
        try {
            cuentaRepository.deleteById(id)
        } catch (ex: DataIntegrityViolationException) {
            // Si ya tiene transacciones, tarjeta o préstamo, la base no la deja ir (409)
            throw ResponseStatusException(HttpStatus.CONFLICT, "La cuenta tiene datos asociados")
        }
    }

    // El portero: si falta algo importante, la cuenta no entra (400)
    private fun validar(cuenta: Cuenta) {
        if (cuenta.usuarioId == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el usuarioId")
        }
        if (!usuarioRepository.existsById(cuenta.usuarioId!!)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no existe")
        }
        if (cuenta.nombre.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no puede estar vacío")
        }
        if (cuenta.tipo == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el tipo de cuenta")
        }
    }
}