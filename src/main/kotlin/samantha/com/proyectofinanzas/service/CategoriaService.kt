package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.Categoria
import samantha.com.proyectofinanzas.repository.CategoriaRepository
import samantha.com.proyectofinanzas.repository.UsuarioRepository

@Service
class CategoriaService {
    @Autowired
    lateinit var categoriaRepository: CategoriaRepository

    @Autowired
    lateinit var usuarioRepository: UsuarioRepository

    // Sin usuarioId trae todas; con usuarioId, solo las de esa persona
    fun list(usuarioId: Long?): List<Categoria> {
        return if (usuarioId == null) categoriaRepository.findAll()
        else categoriaRepository.findByUsuarioId(usuarioId)
    }

    fun getById(id: Long): Categoria {
        return categoriaRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "La categoría no existe")
        }
    }

    fun save(categoria: Categoria): Categoria {
        validar(categoria)
        categoria.id = null // una categoría nueva no trae id
        return categoriaRepository.save(categoria)
    }

    // PUT: reemplaza la categoría completa, pero solo si ya existía
    fun update(categoria: Categoria): Categoria {
        val id = categoria.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la categoría")
        getById(id)
        validar(categoria)
        return categoriaRepository.save(categoria)
    }

    // PATCH: cambia solo el nombre
    fun updateData(categoria: Categoria): Categoria {
        val id = categoria.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la categoría")
        val actual = getById(id)
        if (categoria.nombre.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no puede estar vacío")
        }
        actual.nombre = categoria.nombre
        return categoriaRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id)
        try {
            categoriaRepository.deleteById(id)
        } catch (ex: DataIntegrityViolationException) {
            // Si ya tiene presupuestos o transacciones, la base no la deja ir (409)
            throw ResponseStatusException(HttpStatus.CONFLICT, "La categoría tiene datos asociados")
        }
    }

    // El portero: revisa que lleguen todos los datos y que el usuario exista
    private fun validar(categoria: Categoria) {
        val usuarioId = categoria.usuarioId
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el usuarioId")
        if (!usuarioRepository.existsById(usuarioId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no existe")
        }
        if (categoria.nombre.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no puede estar vacío")
        }
        if (categoria.tipo == null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el tipo de categoría")
        }
    }
}