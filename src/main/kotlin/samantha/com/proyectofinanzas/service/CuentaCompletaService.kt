package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.Dto.DtoCuentaCompleta
import samantha.com.proyectofinanzas.Dto.DtoPrestamo
import samantha.com.proyectofinanzas.Dto.DtoTarjeta
import samantha.com.proyectofinanzas.model.Cuenta
import samantha.com.proyectofinanzas.model.Prestamo
import samantha.com.proyectofinanzas.model.TarjetaCredito
import samantha.com.proyectofinanzas.model.TipoCuenta
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.PrestamoRepository
import samantha.com.proyectofinanzas.repository.TarjetaCreditoRepository
import samantha.com.proyectofinanzas.repository.UsuarioRepository

@Service
class CuentaCompletaService {
    // Reutilizamos los servicios simples: así las validaciones de cada tabla no se escriben dos veces
    @Autowired
    lateinit var cuentaService: CuentaService

    @Autowired
    lateinit var tarjetaService: TarjetaCreditoService

    @Autowired
    lateinit var prestamoService: PrestamoService

    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    @Autowired
    lateinit var tarjetaRepository: TarjetaCreditoRepository

    @Autowired
    lateinit var prestamoRepository: PrestamoRepository

    @Autowired
    lateinit var usuarioRepository: UsuarioRepository

    // @Transactional: si la tarjeta falla, la cuenta tampoco se guarda (todo o nada)
    @Transactional
    fun create(data: DtoCuentaCompleta): DtoCuentaCompleta {
        val usuarioId = data.usuarioId
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el usuarioId")
        if (!usuarioRepository.existsById(usuarioId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no existe")
        }

        // Cada tipo de cuenta lleva sus datos: tarjeta con tarjeta, préstamo con préstamo, el resto con nada
        when (data.tipo) {
            TipoCuenta.TARJETA_CREDITO -> {
                if (data.tarjeta == null) {
                    throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan los datos de la tarjeta")
                }
                if (data.prestamo != null) {
                    throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Una tarjeta no lleva datos de préstamo")
                }
            }
            TipoCuenta.PRESTAMO -> {
                if (data.prestamo == null) {
                    throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan los datos del préstamo")
                }
                if (data.tarjeta != null) {
                    throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Un préstamo no lleva datos de tarjeta")
                }
            }
            else -> {
                if (data.tarjeta != null || data.prestamo != null) {
                    throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Este tipo de cuenta no lleva tarjeta ni préstamo")
                }
            }
        }

        // Primero la cuenta
        val cuenta = Cuenta()
        cuenta.usuarioId = usuarioId
        cuenta.nombre = data.nombre
        cuenta.tipo = data.tipo
        cuenta.saldoInicial = data.saldoInicial
        val guardada = cuentaService.save(cuenta)

        // Luego su tarjeta o su préstamo, ya con el id de la cuenta recién creada
        data.tarjeta?.let { t ->
            val tarjeta = TarjetaCredito()
            tarjeta.cuentaId = guardada.id
            tarjeta.diaCorte = t.diaCorte
            tarjeta.diaLimitePago = t.diaLimitePago
            tarjeta.limiteCredito = t.limiteCredito
            tarjetaService.save(tarjeta)
        }
        data.prestamo?.let { p ->
            val prestamo = Prestamo()
            prestamo.cuentaId = guardada.id
            prestamo.montoOriginal = p.montoOriginal
            prestamo.tasaInteres = p.tasaInteres
            prestamo.plazoMeses = p.plazoMeses
            prestamo.fechaInicio = p.fechaInicio
            prestamoService.save(prestamo)
        }
        return armar(guardada)
    }

    // Lee la cuenta y la devuelve con su tarjeta o préstamo adentro
    fun get(id: Long): DtoCuentaCompleta {
        return armar(cuentaService.getById(id))
    }

    // Borra la tarjeta o el préstamo y luego la cuenta; si la cuenta ya tiene transacciones, 409 y no se borra nada
    @Transactional
    fun remove(id: Long) {
        val cuenta = cuentaService.getById(id)
        tarjetaRepository.findByCuentaId(id)?.let { tarjetaRepository.delete(it) }
        prestamoRepository.findByCuentaId(id)?.let { prestamoRepository.delete(it) }
        try {
            cuentaRepository.delete(cuenta)
            cuentaRepository.flush() // fuerza el borrado ahora, para atrapar el error aquí
        } catch (ex: DataIntegrityViolationException) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "La cuenta tiene datos asociados")
        }
    }

    // Arma la respuesta: pasa de entidades (model) a DTO
    private fun armar(cuenta: Cuenta): DtoCuentaCompleta {
        val dto = DtoCuentaCompleta()
        dto.id = cuenta.id
        dto.usuarioId = cuenta.usuarioId
        dto.nombre = cuenta.nombre
        dto.tipo = cuenta.tipo
        dto.saldoInicial = cuenta.saldoInicial

        tarjetaRepository.findByCuentaId(cuenta.id!!)?.let { t ->
            val d = DtoTarjeta()
            d.id = t.id
            d.diaCorte = t.diaCorte
            d.diaLimitePago = t.diaLimitePago
            d.limiteCredito = t.limiteCredito
            dto.tarjeta = d
        }
        prestamoRepository.findByCuentaId(cuenta.id!!)?.let { p ->
            val d = DtoPrestamo()
            d.id = p.id
            d.montoOriginal = p.montoOriginal
            d.tasaInteres = p.tasaInteres
            d.plazoMeses = p.plazoMeses
            d.fechaInicio = p.fechaInicio
            dto.prestamo = d
        }
        return dto
    }
}