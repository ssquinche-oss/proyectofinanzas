package samantha.com.proyectofinanzas.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import samantha.com.proyectofinanzas.Dto.DtoCalendario
import samantha.com.proyectofinanzas.Dto.DtoDisponible
import samantha.com.proyectofinanzas.Dto.DtoResumenCategoria
import samantha.com.proyectofinanzas.service.FinanzasService
import java.time.LocalDate

// Cálculos de un usuario: el id llega en la ruta, como ?usuarioId=1
@RestController
@CrossOrigin(methods = [RequestMethod.GET])
class FinanzasController {
    @Autowired
    lateinit var finanzasService: FinanzasService

    // GET /calendario?usuarioId=1&desde=2026-12-01&hasta=2026-12-31
    @GetMapping("/calendario")
    fun calendario(
        @RequestParam usuarioId: Long,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate
    ): DtoCalendario {
        return finanzasService.calendario(usuarioId, desde, hasta)
    }

    // GET /disponible?usuarioId=1  o  GET /disponible?usuarioId=1&hasta=2026-12-31
    @GetMapping("/disponible")
    fun disponible(
        @RequestParam usuarioId: Long,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate?
    ): DtoDisponible {
        return finanzasService.disponible(usuarioId, hasta = hasta)
    }

    // GET /presupuesto/resumen?usuarioId=1&mes=2026-12-01
    @GetMapping("/presupuesto/resumen")
    fun resumen(
        @RequestParam usuarioId: Long,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) mes: LocalDate
    ): List<DtoResumenCategoria> {
        return finanzasService.resumenPresupuesto(usuarioId, mes)
    }
}