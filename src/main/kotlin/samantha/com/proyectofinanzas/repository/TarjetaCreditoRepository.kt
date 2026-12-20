package samantha.com.proyectofinanzas.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import samantha.com.proyectofinanzas.model.TarjetaCredito

@Repository
interface TarjetaCreditoRepository : JpaRepository<TarjetaCredito, Long> {
    // Sirve para saber si una cuenta ya tiene su tarjeta
    fun findByCuentaId(cuentaId: Long): TarjetaCredito?
}