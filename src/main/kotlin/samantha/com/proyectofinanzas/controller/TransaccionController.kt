package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.EstadoTransaccion
import samantha.com.proyectofinanzas.model.Transaccion
import samantha.com.proyectofinanzas.service.TransaccionService
import java.time.LocalDate

@RestController
@RequestMapping("/transaccion")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class TransaccionController {
    @Autowired
    lateinit var transaccionService: TransaccionService

    // Historial con filtros: GET /transaccion?cuentaId=1&estado=REGISTRADA&desde=2026-12-01&hasta=2026-12-31
    @GetMapping
    fun list(
        @RequestParam(required = false) cuentaId: Long?,
        @RequestParam(required = false) estado: EstadoTransaccion?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate?,
        @RequestParam(required = false) categoriaId: Long?
    ): List<Transaccion> {
        return transaccionService.list(cuentaId, estado, desde, hasta, categoriaId)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Transaccion> {
        return ResponseEntity(transaccionService.getById(id), HttpStatus.OK)
    }

    @PostMapping
    fun save(@RequestBody transaccion: Transaccion): ResponseEntity<Transaccion> {
        return ResponseEntity(transaccionService.save(transaccion), HttpStatus.CREATED)
    }

    // POST /transaccion/generar/1?hasta=2027-03-05  crea los pagos programados de la regla 1
    @PostMapping("/generar/{recurrenteId}")
    fun generar(
        @PathVariable recurrenteId: Long,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate
    ): ResponseEntity<List<Transaccion>> {
        return ResponseEntity(transaccionService.generar(recurrenteId, hasta), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody transaccion: Transaccion): ResponseEntity<Transaccion> {
        return ResponseEntity(transaccionService.update(transaccion), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody transaccion: Transaccion): ResponseEntity<Transaccion> {
        return ResponseEntity(transaccionService.updateData(transaccion), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        transaccionService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}