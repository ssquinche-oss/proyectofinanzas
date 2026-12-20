package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.Usuario
import samantha.com.proyectofinanzas.service.UsuarioService

@RestController
@RequestMapping("/usuario")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class UsuarioController {
    @Autowired
    lateinit var usuarioService: UsuarioService

    @GetMapping
    fun list(): List<Usuario> {
        return usuarioService.list()
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Usuario> {
        return ResponseEntity(usuarioService.getById(id), HttpStatus.OK)
    }

    @PostMapping
    fun save(@RequestBody usuario: Usuario): ResponseEntity<Usuario> {
        return ResponseEntity(usuarioService.save(usuario), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody usuario: Usuario): ResponseEntity<Usuario> {
        return ResponseEntity(usuarioService.update(usuario), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody usuario: Usuario): ResponseEntity<Usuario> {
        return ResponseEntity(usuarioService.updateData(usuario), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        usuarioService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}