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
@Table(name = "presupuesto")
class Presupuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    @Column(name = "categoria_id")
    var categoriaId: Long? = null

    // Siempre el día 1 del mes: "diciembre 2026" se guarda como 2026-12-01
    var mes: LocalDate? = null

    // Cuánto me permito gastar en esa categoría ese mes (mi fuerza de voluntad, en dólares)
    var limite: BigDecimal? = null
}