package samantha.com.proyectofinanzas.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import samantha.com.proyectofinanzas.model.TransaccionRecurrente

@Repository
interface TransaccionRecurrenteRepository : JpaRepository<TransaccionRecurrente, Long> {
    fun findByCuentaId(cuentaId: Long): List<TransaccionRecurrente>
}