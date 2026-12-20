package samantha.com.proyectofinanzas.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Transient

@Entity
@Table(name = "usuario")
class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    var email: String? = null

    // Lo que se guarda en la base: el hash. @JsonIgnore evita que salga en las respuestas
    @Column(name = "contrasena_hash")
    @JsonIgnore
    var contrasenaHash: String? = null

    // Lo que llega en el JSON: la contraseña real. No se guarda (@Transient) y solo entra, nunca sale
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    var contrasena: String? = null
}