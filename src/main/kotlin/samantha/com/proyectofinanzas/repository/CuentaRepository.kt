package samantha.com.proyectofinanzas.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import samantha.com.proyectofinanzas.model.Cuenta

@Repository
interface CuentaRepository : JpaRepository<Cuenta, Long> {
    // Spring arma la consulta solo con leer el nombre del método
    fun findByUsuarioId(usuarioId: Long): List<Cuenta>
}