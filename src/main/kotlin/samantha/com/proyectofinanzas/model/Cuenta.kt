package samantha.com.proyectofinanzas.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "cuenta")
class Cuenta {
    // El id lo inventa PostgreSQL, nosotros solo lo recibimos
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false)
    var id: Long? = null

    @Column(name = "usuario_id")
    var usuarioId: Long? = null

    var nombre: String? = null

    // Se guarda como texto (DEBITO), no como número, para que nadie adivine qué es el 3
    @Enumerated(EnumType.STRING)
    var tipo: TipoCuenta? = null

    // BigDecimal porque con Double el dinero termina perdiendo centavos
    @Column(name = "saldo_inicial")
    var saldoInicial: BigDecimal? = null
}