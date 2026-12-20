package samantha.com.proyectofinanzas.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "categoria")
class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    @Column(name = "usuario_id")
    var usuarioId: Long? = null

    var nombre: String? = null

    // INGRESO o GASTO, guardado como texto
    @Enumerated(EnumType.STRING)
    var tipo: TipoCategoria? = null
}