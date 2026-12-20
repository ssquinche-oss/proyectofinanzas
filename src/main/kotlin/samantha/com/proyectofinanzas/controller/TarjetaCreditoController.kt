package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.TarjetaCredito
import samantha.com.proyectofinanzas.service.TarjetaCreditoService

@RestController
@RequestMapping("/tarjeta")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class TarjetaCreditoController {
    @Autowired
    lateinit var tarjetaCreditoService: TarjetaCreditoService

    // GET /tarjeta  o  GET /tarjeta?cuentaId=1
    @GetMapping
    fun list(@RequestParam(required = false) cuentaId: Long?): List<TarjetaCredito> {
        return tarjetaCreditoService.list(cuentaId)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<TarjetaCredito> {
        return ResponseEntity(tarjetaCreditoService.getById(id), HttpStatus.OK)
    }

    @PostMapping
    fun save(@RequestBody tarjeta: TarjetaCredito): ResponseEntity<TarjetaCredito> {
        return ResponseEntity(tarjetaCreditoService.save(tarjeta), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody tarjeta: TarjetaCredito): ResponseEntity<TarjetaCredito> {
        return ResponseEntity(tarjetaCreditoService.update(tarjeta), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody tarjeta: TarjetaCredito): ResponseEntity<TarjetaCredito> {
        return ResponseEntity(tarjetaCreditoService.updateData(tarjeta), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        tarjetaCreditoService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}