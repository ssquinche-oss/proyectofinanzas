package samantha.com.proyectofinanzas.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import samantha.com.proyectofinanzas.model.Categoria

@Repository
interface CategoriaRepository : JpaRepository<Categoria, Long> {
    fun findByUsuarioId(usuarioId: Long): List<Categoria>
}