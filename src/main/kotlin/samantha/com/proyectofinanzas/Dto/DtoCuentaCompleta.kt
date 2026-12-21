package samantha.com.proyectofinanzas.Dto

import samantha.com.proyectofinanzas.model.TipoCuenta
import java.math.BigDecimal
import java.time.LocalDate

// La cuenta con sus datos anidados: tarjeta si es de crédito, préstamo si es una deuda
class DtoCuentaCompleta {
    var id: Long? = null
    var usuarioId: Long? = null
    var nombre: String? = null
    var tipo: TipoCuenta? = null
    var saldoInicial: BigDecimal? = null
    var tarjeta: DtoTarjeta? = null
    var prestamo: DtoPrestamo? = null
}

class DtoTarjeta {
    var id: Long? = null
    var diaCorte: Int? = null
    var diaLimitePago: Int? = null
    var limiteCredito: BigDecimal? = null
}

class DtoPrestamo {
    var id: Long? = null
    var montoOriginal: BigDecimal? = null
    var tasaInteres: BigDecimal? = null
    var plazoMeses: Int? = null
    var fechaInicio: LocalDate? = null
}