package samantha.com.proyectofinanzas.Dto

import samantha.com.proyectofinanzas.model.Transaccion
import java.math.BigDecimal
import java.time.LocalDate

class DtoCalendario {
    var saldoAlInicio: BigDecimal? = null // saldo antes del primer día
    var dias: List<DtoDia>? = null
}

class DtoDia {
    var fecha: LocalDate? = null
    var ingresos: BigDecimal? = null
    var salidas: BigDecimal? = null
    var saldo: BigDecimal? = null // saldo proyectado al cerrar el día
    var negativo: Boolean = false // la alerta de saldo negativo
    var movimientos: List<Transaccion>? = null
}

class DtoDisponible {
    var saldoActual: BigDecimal? = null
    var comprometido: BigDecimal? = null
    var disponible: BigDecimal? = null
    var hasta: LocalDate? = null
}

class DtoResumenCategoria {
    var categoriaId: Long? = null
    var categoria: String? = null
    var limite: BigDecimal? = null // null = sin presupuesto ese mes
    var gastado: BigDecimal? = null
    var restante: BigDecimal? = null
    var excedido: Boolean = false
}