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
@Table(name = "transaccion_recurrente")
class TransaccionRecurrente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    // La cuenta donde se carga o se abona cada vez
    @Column(name = "cuenta_id")
    var cuentaId: Long? = null

    // Opcional: no todo movimiento merece una categoría
    @Column(name = "categoria_id")
    var categoriaId: Long? = null

    @Enumerated(EnumType.STRING)
    var tipo: TipoTransaccion? = null

    var monto: BigDecimal? = null

    // SEMANAL, QUINCENAL o MENSUAL
    @Enumerated(EnumType.STRING)
    var frecuencia: Frecuencia? = null

    // Desde cuándo empieza a repetirse
    @Column(name = "fecha_inicio")
    var fechaInicio: LocalDate? = null

    // Hasta cuándo se repite; vacío significa "para siempre" (como las suscripciones que olvidas cancelar)
    @Column(name = "fecha_fin")
    var fechaFin: LocalDate? = null

    // Cuántos días antes avisar del pago (opcional)
    @Column(name = "recordatorio_dias")
    var recordatorioDias: Int? = null
}