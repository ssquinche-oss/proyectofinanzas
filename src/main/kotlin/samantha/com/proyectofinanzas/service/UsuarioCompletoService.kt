package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.Dto.DtoCategoria
import samantha.com.proyectofinanzas.Dto.DtoUsuarioCompleto
import samantha.com.proyectofinanzas.model.Categoria
import samantha.com.proyectofinanzas.model.Usuario
import samantha.com.proyectofinanzas.repository.CategoriaRepository
import samantha.com.proyectofinanzas.repository.CuentaRepository
import samantha.com.proyectofinanzas.repository.UsuarioRepository

@Service
class UsuarioCompletoService {
    @Autowired
    lateinit var usuarioService: UsuarioService

    @Autowired
    lateinit var cuentaCompletaService: CuentaCompletaService

    @Autowired
    lateinit var categoriaService: CategoriaService

    @Autowired
    lateinit var usuarioRepository: UsuarioRepository

    @Autowired
    lateinit var cuentaRepository: CuentaRepository

    @Autowired
    lateinit var categoriaRepository: CategoriaRepository

    // Todo o nada: si una categoría falla, el usuario y sus cuentas tampoco se guardan
    @Transactional
    fun create(data: DtoUsuarioCompleto): DtoUsuarioCompleto {
        // Primero el usuario: el servicio simple ya valida correo, contraseña y correo repetido
        val usuario = Usuario()
        usuario.email = data.email
        usuario.contrasena = data.contrasena
        val guardado = usuarioService.save(usuario)

        // Luego cada cuenta con su tarjeta o préstamo, ya con el id del usuario recién creado
        data.cuentas?.forEach { cuenta ->
            cuenta.usuarioId = guardado.id
            cuentaCompletaService.create(cuenta)
        }

        // Y por último sus categorías
        data.categorias?.forEach { c ->
            val categoria = Categoria()
            categoria.usuarioId = guardado.id
            categoria.nombre = c.nombre
            categoria.tipo = c.tipo
            categoriaService.save(categoria)
        }
        return armar(guardado)
    }

    fun get(id: Long): DtoUsuarioCompleto {
        return armar(usuarioService.getById(id))
    }

    // Borra cuentas, categorías y usuario; si algo tiene movimientos o presupuestos, 409 y no se borra nada
    @Transactional
    fun remove(id: Long) {
        val usuario = usuarioService.getById(id)
        cuentaRepository.findByUsuarioId(id).forEach { cuentaCompletaService.remove(it.id!!) }
        categoriaRepository.deleteAll(categoriaRepository.findByUsuarioId(id))
        try {
            usuarioRepository.delete(usuario)
            usuarioRepository.flush() // fuerza el borrado ahora, para atrapar el error aquí
        } catch (ex: DataIntegrityViolationException) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "El usuario tiene datos asociados")
        }
    }

    // Pasa de entidades (model) a DTO
    private fun armar(usuario: Usuario): DtoUsuarioCompleto {
        val dto = DtoUsuarioCompleto()
        dto.id = usuario.id
        dto.email = usuario.email
        dto.cuentas = cuentaRepository.findByUsuarioId(usuario.id!!).map { cuentaCompletaService.get(it.id!!) }
        dto.categorias = categoriaRepository.findByUsuarioId(usuario.id!!).map { c ->
            val d = DtoCategoria()
            d.id = c.id
            d.nombre = c.nombre
            d.tipo = c.tipo
            d
        }
        return dto
    }
}