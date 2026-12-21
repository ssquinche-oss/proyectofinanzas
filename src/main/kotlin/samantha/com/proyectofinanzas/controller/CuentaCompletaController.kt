package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.Dto.DtoCuentaCompleta
import samantha.com.proyectofinanzas.service.CuentaCompletaService

@RestController
@RequestMapping("/cuentacompleta")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class CuentaCompletaController {
    @Autowired
    lateinit var cuentaCompletaService: CuentaCompletaService

    // Un solo POST crea la cuenta y su tarjeta o préstamo
    @PostMapping
    fun create(@RequestBody data: DtoCuentaCompleta): ResponseEntity<DtoCuentaCompleta> {
        return ResponseEntity(cuentaCompletaService.create(data), HttpStatus.CREATED)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<DtoCuentaCompleta> {
        return ResponseEntity(cuentaCompletaService.get(id), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        cuentaCompletaService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}