package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.Dto.DtoCalendario
import samantha.com.proyectofinanzas.Dto.DtoDia
import samantha.com.proyectofinanzas.Dto.DtoDisponible
import samantha.com.proyectofinanzas.Dto.DtoResumenCategoria
import samantha.com.proyectofinanzas.model.*
import samantha.com.proyectofinanzas.repository.CategoriaRepository
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.PresupuestoRepository
import samantha.com.proyectofinanzas.repository.TransaccionRepository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// Datos calculados: no se guardan en ninguna tabla
@Service
class FinanzasService {
    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    @Autowired
    lateinit var transaccionRepository: TransaccionRepository

    @Autowired
    lateinit var categoriaRepository: CategoriaRepository

    @Autowired
    lateinit var presupuestoRepository: PresupuestoRepository

    // "Dinero" es lo que se puede gastar ya: tarjetas y préstamos son deudas y no cuentan
    private val tiposDinero = setOf(TipoCuenta.EFECTIVO, TipoCuenta.DEBITO, TipoCuenta.AHORRO)

    // Saldo proyectado día por día, con lo registrado y lo programado
    fun calendario(usuarioId: Long, desde: LocalDate, hasta: LocalDate): DtoCalendario {
        if (hasta.isBefore(desde) || ChronoUnit.DAYS.between(desde, hasta) > 366) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El rango debe ser de 1 día a 1 año")
        }
        val cuentas = cuentaRepository.findByUsuarioId(usuarioId)
        val dinero = cuentas.filter { it.tipo in tiposDinero }
        val ids = dinero.map { it.id!! }.toSet()
        val todas = movimientos(cuentas)

        var saldo = saldoInicial(dinero) + todas.filter { it.fecha!!.isBefore(desde) }.sumOf { efecto(it, ids) }

        val calendario = DtoCalendario()
        calendario.saldoAlInicio = saldo
        val porFecha = todas.groupBy { it.fecha!! }
        calendario.dias = generateSequence(desde) { it.plusDays(1) }
            .takeWhile { !it.isAfter(hasta) }
            .map { fecha ->
                val delDia = porFecha[fecha].orEmpty()
                val efectos = delDia.map { efecto(it, ids) }
                saldo += efectos.sumOf { it }
                val dia = DtoDia()
                dia.fecha = fecha
                dia.ingresos = efectos.filter { it.signum() > 0 }.sumOf { it }
                dia.salidas = efectos.filter { it.signum() < 0 }.sumOf { it.negate() }
                dia.saldo = saldo
                dia.negativo = saldo.signum() < 0
                dia.movimientos = delDia
                dia
            }
            .toList()
        return calendario
    }

    // Disponible = dinero actual menos los pagos programados hasta la fecha elegida (incluye atrasados).
    // Los ingresos programados no se suman: todavía no llegan
    fun disponible(usuarioId: Long, hoy: LocalDate = LocalDate.now(), hasta: LocalDate? = null): DtoDisponible {
        val cuentas = cuentaRepository.findByUsuarioId(usuarioId)
        val dinero = cuentas.filter { it.tipo in tiposDinero }
        val ids = dinero.map { it.id!! }.toSet()
        val todas = movimientos(cuentas)
        // Si no se elige fecha, hasta fin de mes
        val limite = hasta ?: hoy.withDayOfMonth(hoy.lengthOfMonth())

        val actual = saldoInicial(dinero) +
                todas.filter { it.estado == EstadoTransaccion.REGISTRADA }.sumOf { efecto(it, ids) }
        val comprometido = todas
            .filter { it.estado == EstadoTransaccion.PROGRAMADA && !it.fecha!!.isAfter(limite) }
            .map { efecto(it, ids) }
            .filter { it.signum() < 0 }
            .sumOf { it.negate() }

        val dto = DtoDisponible()
        dto.saldoActual = actual
        dto.comprometido = comprometido
        dto.disponible = actual - comprometido
        dto.hasta = limite
        return dto
    }

    // Por cada categoría de gasto: límite, gastado y restante del mes
    fun resumenPresupuesto(usuarioId: Long, mes: LocalDate): List<DtoResumenCategoria> {
        val inicio = mes.withDayOfMonth(1)
        val fin = mes.withDayOfMonth(mes.lengthOfMonth())
        val gastos = movimientos(cuentaRepository.findByUsuarioId(usuarioId)).filter {
            it.estado == EstadoTransaccion.REGISTRADA &&
                    (it.tipo == TipoTransaccion.GASTO || it.tipo == TipoTransaccion.PAGO) &&
                    !it.fecha!!.isBefore(inicio) && !it.fecha!!.isAfter(fin)
        }
        return categoriaRepository.findByUsuarioId(usuarioId)
            .filter { it.tipo == TipoCategoria.GASTO }
            .mapNotNull { categoria ->
                val limite = presupuestoRepository.findByCategoriaIdAndMes(categoria.id!!, inicio)?.limite
                val gastado = gastos.filter { it.categoriaId == categoria.id }.sumOf { it.monto!! }
                if (limite == null && gastado.signum() == 0) return@mapNotNull null
                val dto = DtoResumenCategoria()
                dto.categoriaId = categoria.id
                dto.categoria = categoria.nombre
                dto.limite = limite
                dto.gastado = gastado
                dto.restante = limite?.subtract(gastado)
                dto.excedido = limite != null && gastado > limite
                dto
            }
    }

    private fun movimientos(cuentas: List<Cuenta>): List<Transaccion> {
        return transaccionRepository.findByCuentaIdIn(cuentas.map { it.id!! })
    }

    private fun saldoInicial(cuentas: List<Cuenta>): BigDecimal {
        return cuentas.sumOf { it.saldoInicial ?: BigDecimal.ZERO }
    }

    // Cuánto sube o baja el dinero con un movimiento. Entre dos cuentas de dinero se anula solo
    private fun efecto(t: Transaccion, ids: Set<Long>): BigDecimal {
        val monto = t.monto!!
        var total = BigDecimal.ZERO
        if (t.cuentaId in ids) {
            total += if (t.tipo == TipoTransaccion.INGRESO) monto else monto.negate()
        }
        if (t.cuentaDestinoId in ids) {
            total += monto
        }
        return total
    }
}