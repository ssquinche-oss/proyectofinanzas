package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.TarjetaCredito
import samantha.com.proyectofinanzas.model.TipoCuenta
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.TarjetaCreditoRepository
import java.math.BigDecimal

@Service
class TarjetaCreditoService {
    @Autowired
    lateinit var tarjetaCreditoRepository: TarjetaCreditoRepository

    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    // Sin cuentaId trae todas; con cuentaId, la tarjeta de esa cuenta
    fun list(cuentaId: Long?): List<TarjetaCredito> {
        if (cuentaId == null) return tarjetaCreditoRepository.findAll()
        val tarjeta = tarjetaCreditoRepository.findByCuentaId(cuentaId)
        return if (tarjeta == null) emptyList() else listOf(tarjeta)
    }

    fun getById(id: Long): TarjetaCredito {
        return tarjetaCreditoRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "La tarjeta no existe")
        }
    }

    fun save(tarjeta: TarjetaCredito): TarjetaCredito {
        validar(tarjeta)
        verificarCuentaLibre(tarjeta, null)
        tarjeta.id = null // una tarjeta nueva no trae id
        return tarjetaCreditoRepository.save(tarjeta)
    }

    // PUT: reemplaza la tarjeta completa, pero solo si ya existía
    fun update(tarjeta: TarjetaCredito): TarjetaCredito {
        val id = tarjeta.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la tarjeta")
        getById(id)
        validar(tarjeta)
        verificarCuentaLibre(tarjeta, id)
        return tarjetaCreditoRepository.save(tarjeta)
    }

    // PATCH: cambia solo el límite de crédito (el banco a veces es generoso)
    fun updateData(tarjeta: TarjetaCredito): TarjetaCredito {
        val id = tarjeta.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la tarjeta")
        val actual = getById(id)
        validarLimite(tarjeta.limiteCredito)
        actual.limiteCredito = tarjeta.limiteCredito
        return tarjetaCreditoRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id)
        tarjetaCreditoRepository.deleteById(id)
    }

    // El portero: la cuenta debe existir y ser de tarjeta, y los días deben existir en el calendario
    private fun validar(tarjeta: TarjetaCredito) {
        val cuentaId = tarjeta.cuentaId
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el cuentaId")
        val cuenta = cuentaRepository.findById(cuentaId).orElseThrow {
            ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta no existe")
        }
        if (cuenta.tipo != TipoCuenta.TARJETA_CREDITO) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta no es de tipo TARJETA_CREDITO")
        }
        validarDia(tarjeta.diaCorte, "El día de corte")
        validarDia(tarjeta.diaLimitePago, "El día límite de pago")
        validarLimite(tarjeta.limiteCredito)
    }

    private fun validarDia(dia: Int?, nombre: String) {
        if (dia == null || dia < 1 || dia > 31) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "$nombre debe estar entre 1 y 31")
        }
    }

    // El límite es opcional, pero si viene debe ser positivo
    private fun validarLimite(limite: BigDecimal?) {
        if (limite != null && limite.compareTo(BigDecimal.ZERO) <= 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El límite de crédito debe ser mayor que cero")
        }
    }

    // Una cuenta, una tarjeta: si ya tiene otra, responde 409
    private fun verificarCuentaLibre(tarjeta: TarjetaCredito, idActual: Long?) {
        val otra = tarjetaCreditoRepository.findByCuentaId(tarjeta.cuentaId!!)
        if (otra != null && otra.id != idActual) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Esa cuenta ya tiene una tarjeta")
        }
    }
}