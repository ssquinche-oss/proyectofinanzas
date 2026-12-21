package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.Dto.DtoUsuarioCompleto
import samantha.com.proyectofinanzas.service.UsuarioCompletoService

@RestController
@RequestMapping("/usuariocompleto")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class UsuarioCompletoController {
    @Autowired
    lateinit var usuarioCompletoService: UsuarioCompletoService

    // Un solo POST crea el usuario con sus cuentas y categorías
    @PostMapping
    fun create(@RequestBody data: DtoUsuarioCompleto): ResponseEntity<DtoUsuarioCompleto> {
        return ResponseEntity(usuarioCompletoService.create(data), HttpStatus.CREATED)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<DtoUsuarioCompleto> {
        return ResponseEntity(usuarioCompletoService.get(id), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        usuarioCompletoService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}