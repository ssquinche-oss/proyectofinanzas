package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.Usuario
import samantha.com.proyectofinanzas.repository.UsuarioRepository

@Service
class UsuarioService {
    @Autowired
    lateinit var usuarioRepository: UsuarioRepository

    @Autowired
    lateinit var passwordEncoder: PasswordEncoder

    fun list(): List<Usuario> {
        return usuarioRepository.findAll()
    }

    fun getById(id: Long): Usuario {
        return usuarioRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe")
        }
    }

    fun save(usuario: Usuario): Usuario {
        validarEmail(usuario.email)
        validarContrasena(usuario.contrasena)
        verificarEmailLibre(usuario.email!!, null)
        usuario.id = null // un usuario nuevo no trae id
        usuario.contrasenaHash = passwordEncoder.encode(usuario.contrasena) // se guarda el hash, jamás la clave
        return usuarioRepository.save(usuario)
    }

    // PUT: reemplaza correo y contraseña, pero solo si el usuario ya existía
    fun update(usuario: Usuario): Usuario {
        val id = usuario.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id del usuario")
        getById(id)
        validarEmail(usuario.email)
        validarContrasena(usuario.contrasena)
        verificarEmailLibre(usuario.email!!, id)
        usuario.contrasenaHash = passwordEncoder.encode(usuario.contrasena)
        return usuarioRepository.save(usuario)
    }

    // PATCH: cambia solo el correo y deja la contraseña como estaba
    fun updateData(usuario: Usuario): Usuario {
        val id = usuario.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id del usuario")
        val actual = getById(id)
        validarEmail(usuario.email)
        verificarEmailLibre(usuario.email!!, id)
        actual.email = usuario.email
        return usuarioRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id)
        try {
            usuarioRepository.deleteById(id)
        } catch (ex: DataIntegrityViolationException) {
            // Si el usuario todavía tiene cuentas o categorías, la base no lo deja ir (409)
            throw ResponseStatusException(HttpStatus.CONFLICT, "El usuario tiene datos asociados")
        }
    }

    // Un correo, una persona: si otro usuario ya lo tiene, responde 409
    private fun verificarEmailLibre(email: String, idActual: Long?) {
        val otro = usuarioRepository.findByEmail(email)
        if (otro != null && otro.id != idActual) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado")
        }
    }

    private fun validarEmail(email: String?) {
        if (email.isNullOrBlank() || !email.contains("@")) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo no es válido")
        }
    }

    private fun validarContrasena(contrasena: String?) {
        if (contrasena.isNullOrBlank() || contrasena.length < 6) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres")
        }
    }
}