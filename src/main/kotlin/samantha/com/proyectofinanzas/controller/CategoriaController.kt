package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.Categoria
import samantha.com.proyectofinanzas.service.CategoriaService

@RestController
@RequestMapping("/categoria")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class CategoriaController {
    @Autowired
    lateinit var categoriaService: CategoriaService

    // GET /categoria  o  GET /categoria?usuarioId=1
    @GetMapping
    fun list(@RequestParam(required = false) usuarioId: Long?): List<Categoria> {
        return categoriaService.list(usuarioId)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Categoria> {
        return ResponseEntity(categoriaService.getById(id), HttpStatus.OK)
    }

    @PostMapping
    fun save(@RequestBody categoria: Categoria): ResponseEntity<Categoria> {
        return ResponseEntity(categoriaService.save(categoria), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody categoria: Categoria): ResponseEntity<Categoria> {
        return ResponseEntity(categoriaService.update(categoria), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody categoria: Categoria): ResponseEntity<Categoria> {
        return ResponseEntity(categoriaService.updateData(categoria), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        categoriaService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}