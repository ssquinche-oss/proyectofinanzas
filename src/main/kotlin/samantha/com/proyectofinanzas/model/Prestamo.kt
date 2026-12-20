package samantha.com.proyectofinanzas.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "prestamo")
class Prestamo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    // La cuenta que representa la deuda (una cuenta, un préstamo)
    @Column(name = "cuenta_id")
    var cuentaId: Long? = null

    // Lo que te prestaron al inicio, antes de que empiecen los intereses
    @Column(name = "monto_original")
    var montoOriginal: BigDecimal? = null

    // Porcentaje anual: 11.5 significa 11,5 %
    @Column(name = "tasa_interes")
    var tasaInteres: BigDecimal? = null

    // En cuántos meses se paga todo
    @Column(name = "plazo_meses")
    var plazoMeses: Int? = null

    // El día en que firmaste y no había vuelta atrás
    @Column(name = "fecha_inicio")
    var fechaInicio: LocalDate? = null
}