package samantha.com.proyectofinanzas.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import samantha.com.proyectofinanzas.model.Presupuesto
import samantha.com.proyectofinanzas.repository.CategoriaRepository
import samantha.com.proyectofinanzas.repository.PresupuestoRepository
import java.math.BigDecimal

@Service
class PresupuestoService {
    @Autowired
    lateinit var presupuestoRepository: PresupuestoRepository

    @Autowired
    lateinit var categoriaRepository: CategoriaRepository

    // Sin categoriaId trae todos; con categoriaId, solo los de esa categoría
    fun list(categoriaId: Long?): List<Presupuesto> {
        return if (categoriaId == null) presupuestoRepository.findAll()
        else presupuestoRepository.findByCategoriaId(categoriaId)
    }

    fun getById(id: Long): Presupuesto {
        return presupuestoRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "El presupuesto no existe")
        }
    }

    fun save(presupuesto: Presupuesto): Presupuesto {
        validar(presupuesto)
        verificarMesLibre(presupuesto, null)
        presupuesto.id = null // uno nuevo no trae id
        return presupuestoRepository.save(presupuesto)
    }

    // PUT: reemplaza el presupuesto completo, pero solo si ya existía
    fun update(presupuesto: Presupuesto): Presupuesto {
        val id = presupuesto.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id del presupuesto")
        getById(id)
        validar(presupuesto)
        verificarMesLibre(presupuesto, id)
        return presupuestoRepository.save(presupuesto)
    }

    // PATCH: cambia solo el límite (el clásico "este mes sí me porto bien")
    fun updateData(presupuesto: Presupuesto): Presupuesto {
        val id = presupuesto.id
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id del presupuesto")
        val actual = getById(id)
        validarLimite(presupuesto.limite)
        actual.limite = presupuesto.limite
        return presupuestoRepository.save(actual)
    }

    fun remove(id: Long) {
        getById(id)
        presupuestoRepository.deleteById(id)
    }

    // El portero: categoría existente, mes presente y límite positivo
    private fun validar(presupuesto: Presupuesto) {
        val categoriaId = presupuesto.categoriaId
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el categoriaId")
        if (!categoriaRepository.existsById(categoriaId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría no existe")
        }
        val mes = presupuesto.mes
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el mes")
        presupuesto.mes = mes.withDayOfMonth(1) // sin importar el día que llegue, se guarda el día 1
        validarLimite(presupuesto.limite)
    }

    private fun validarLimite(limite: BigDecimal?) {
        if (limite == null || limite.compareTo(BigDecimal.ZERO) <= 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "El límite debe ser mayor que cero")
        }
    }

    // Una categoría, un límite por mes: si ya existe otro, responde 409
    private fun verificarMesLibre(presupuesto: Presupuesto, idActual: Long?) {
        val otro = presupuestoRepository.findByCategoriaIdAndMes(presupuesto.categoriaId!!, presupuesto.mes!!)
        if (otro != null && otro.id != idActual) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Esa categoría ya tiene un límite para ese mes")
        }
    }
}