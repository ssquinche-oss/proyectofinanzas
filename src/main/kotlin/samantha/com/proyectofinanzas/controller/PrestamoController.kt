package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.Prestamo
import samantha.com.proyectofinanzas.service.PrestamoService

@RestController
@RequestMapping("/prestamo")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class PrestamoController {
    @Autowired
    lateinit var prestamoService: PrestamoService

    // GET /prestamo  o  GET /prestamo?cuentaId=1
    @GetMapping
    fun list(@RequestParam(required = false) cuentaId: Long?): List<Prestamo> {
        return prestamoService.list(cuentaId)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Prestamo> {
        return ResponseEntity(prestamoService.getById(id), HttpStatus.OK)
    }

    @PostMapping
    fun save(@RequestBody prestamo: Prestamo): ResponseEntity<Prestamo> {
        return ResponseEntity(prestamoService.save(prestamo), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody prestamo: Prestamo): ResponseEntity<Prestamo> {
        return ResponseEntity(prestamoService.update(prestamo), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody prestamo: Prestamo): ResponseEntity<Prestamo> {
        return ResponseEntity(prestamoService.updateData(prestamo), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        prestamoService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}