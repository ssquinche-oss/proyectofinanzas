package samantha.com.proyectofinanzas.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "tarjeta_credito")
class TarjetaCredito {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    // La cuenta a la que pertenece esta tarjeta (una cuenta, una tarjeta)
    @Column(name = "cuenta_id")
    var cuentaId: Long? = null

    // Día del mes en que el banco corta la cuenta
    @Column(name = "dia_corte")
    var diaCorte: Int? = null

    // Día del mes en que hay que pagar para no sufrir intereses
    @Column(name = "dia_limite_pago")
    var diaLimitePago: Int? = null

    // Cuánto te presta el banco antes de ponerse serio (opcional)
    @Column(name = "limite_credito")
    var limiteCredito: BigDecimal? = null
}