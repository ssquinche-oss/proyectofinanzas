package samantha.com.proyectofinanzas.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "transaccion")
class Transaccion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    // La cuenta de donde sale (o a donde entra) el dinero
    @Column(name = "cuenta_id")
    var cuentaId: Long? = null

    // Solo para transferencias y pagos de tarjeta o préstamo: a dónde llega el dinero
    @Column(name = "cuenta_destino_id")
    var cuentaDestinoId: Long? = null

    // Opcional: no todo movimiento merece una categoría
    @Column(name = "categoria_id")
    var categoriaId: Long? = null

    // Si nació de una regla recurrente, aquí queda el rastro
    @Column(name = "recurrente_id")
    var recurrenteId: Long? = null

    @Enumerated(EnumType.STRING)
    var tipo: TipoTransaccion? = null

    // PROGRAMADA = todavía no pasa; REGISTRADA = ya pasó (y ya dolió)
    @Enumerated(EnumType.STRING)
    var estado: EstadoTransaccion? = null

    var monto: BigDecimal? = null

    var fecha: LocalDate? = null

    var nota: String? = null
}