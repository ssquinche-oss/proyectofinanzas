package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.model.TransaccionRecurrente
import samantha.com.proyectofinanzas.service.TransaccionRecurrenteService

@RestController
@RequestMapping("/recurrente")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class TransaccionRecurrenteController {
    @Autowired
    lateinit var recurrenteService: TransaccionRecurrenteService

    // GET /recurrente  o  GET /recurrente?cuentaId=1
    @GetMapping
    fun list(@RequestParam(required = false) cuentaId: Long?): List<TransaccionRecurrente> {
        return recurrenteService.list(cuentaId)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<TransaccionRecurrente> {
        return ResponseEntity(recurrenteService.getById(id), HttpStatus.OK)
    }

    @PostMapping
    fun save(@RequestBody recurrente: TransaccionRecurrente): ResponseEntity<TransaccionRecurrente> {
        return ResponseEntity(recurrenteService.save(recurrente), HttpStatus.CREATED)
    }

    @PutMapping
    fun update(@RequestBody recurrente: TransaccionRecurrente): ResponseEntity<TransaccionRecurrente> {
        return ResponseEntity(recurrenteService.update(recurrente), HttpStatus.OK)
    }

    @PatchMapping
    fun updateData(@RequestBody recurrente: TransaccionRecurrente): ResponseEntity<TransaccionRecurrente> {
        return ResponseEntity(recurrenteService.updateData(recurrente), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun remove(@PathVariable id: Long): ResponseEntity<Void> {
        recurrenteService.remove(id)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}