package samantha.com.proyectofinanzas.Dto

import com.fasterxml.jackson.annotation.JsonProperty
import samantha.com.proyectofinanzas.model.TipoCategoria

// El usuario con todo lo suyo adentro: cuentas (con tarjeta o préstamo) y categorías
class DtoUsuarioCompleto {
    var id: Long? = null
    var email: String? = null

    // Solo entra: la contraseña nunca viaja de vuelta en la respuesta
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    var contrasena: String? = null

    var cuentas: List<DtoCuentaCompleta>? = null
    var categorias: List<DtoCategoria>? = null
}

class DtoCategoria {
    var id: Long? = null
    var nombre: String? = null
    var tipo: TipoCategoria? = null
}