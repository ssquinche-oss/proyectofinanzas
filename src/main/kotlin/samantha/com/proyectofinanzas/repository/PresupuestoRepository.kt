package samantha.com.proyectofinanzas.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import samantha.com.proyectofinanzas.model.Presupuesto
import java.time.LocalDate

@Repository
interface PresupuestoRepository : JpaRepository<Presupuesto, Long> {
    fun findByCategoriaId(categoriaId: Long): List<Presupuesto>

    // Sirve para saber si esa categoría ya tiene límite ese mes
    fun findByCategoriaIdAndMes(categoriaId: Long, mes: LocalDate): Presupuesto?
}