package samantha.com.proyectofinanzas.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import samantha.com.proyectofinanzas.model.Transaccion

@Repository
interface TransaccionRepository : JpaRepository<Transaccion, Long> {
    fun findByCuentaId(cuentaId: Long): List<Transaccion>

    // Los movimientos de varias cuentas (todas las de un usuario)
    fun findByCuentaIdIn(cuentaIds: Collection<Long>): List<Transaccion>

    // Sirve para no generar dos veces la misma fecha de una regla recurrente
    fun findByRecurrenteId(recurrenteId: Long): List<Transaccion>
}