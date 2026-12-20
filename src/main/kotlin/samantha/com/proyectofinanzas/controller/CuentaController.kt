package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.Cuenta
import samantha.com.proyectofinanzas.service.CuentaService

@RestController
@RequestMapping("/cuenta")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class CuentaController {
    @Autowired
    lateinit var cuentaService: CuentaService

    // GET /cuenta  o  GET /cuenta?usuarioId=1
    @GetMapping
    fun list(@RequestParam(required = false) usuarioId: Long?): List<Cuenta> {
        return cuentaService.list(usuarioId)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Cuenta> {
        return ResponseEntity(cuentaService.getById(id), HttpStatus.OK)
    }

    // 201 Created: la cuenta salió del horno
    @PostMapping
    fun save(@RequestBody cuenta: Cuenta): ResponseEntity<Cuenta> {
        return ResponseEntity(cuentaService.save(cuenta), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody cuenta: Cuenta): ResponseEntity<Cuenta> {
        return ResponseEntity(cuentaService.update(cuenta), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody cuenta: Cuenta): ResponseEntity<Cuenta> {
        return ResponseEntity(cuentaService.updateData(cuenta), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        cuentaService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}