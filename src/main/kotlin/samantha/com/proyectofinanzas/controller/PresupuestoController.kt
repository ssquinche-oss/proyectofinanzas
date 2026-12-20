package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.Presupuesto
import samantha.com.proyectofinanzas.service.PresupuestoService

@RestController
@RequestMapping("/presupuesto")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class PresupuestoController {
    @Autowired
    lateinit var presupuestoService: PresupuestoService

    // GET /presupuesto  o  GET /presupuesto?categoriaId=1
    @GetMapping
    fun list(@RequestParam(required = false) categoriaId: Long?): List<Presupuesto> {
        return presupuestoService.list(categoriaId)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Presupuesto> {
        return ResponseEntity(presupuestoService.getById(id), HttpStatus.OK)
    }

    @PostMapping
    fun save(@RequestBody presupuesto: Presupuesto): ResponseEntity<Presupuesto> {
        return ResponseEntity(presupuestoService.save(presupuesto), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody presupuesto: Presupuesto): ResponseEntity<Presupuesto> {
        return ResponseEntity(presupuestoService.update(presupuesto), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody presupuesto: Presupuesto): ResponseEntity<Presupuesto> {
        return ResponseEntity(presupuestoService.updateData(presupuesto), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        presupuestoService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}