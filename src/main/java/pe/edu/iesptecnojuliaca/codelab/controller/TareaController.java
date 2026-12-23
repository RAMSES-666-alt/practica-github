package pe.edu.iesptecnojuliaca.codelab.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.edu.iesptecnojuliaca.codelab.exception.TareaInvalidaException;
import pe.edu.iesptecnojuliaca.codelab.exception.TareaNoEncontradaException;
import pe.edu.iesptecnojuliaca.codelab.model.Tarea;
import pe.edu.iesptecnojuliaca.codelab.service.TareaService;

/**
 * Acciones del gestor de tareas de la portada. Todas redirigen a /#tareas (patrón PRG).
 */
@Controller
@RequestMapping("/tareas")
public class TareaController {

    private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    @PostMapping
    public String crear(@RequestParam(required = false) String titulo, RedirectAttributes redirect) {
        try {
            tareaService.crearTarea(titulo);
            redirect.addFlashAttribute("mensajeTareas", "Tarea creada correctamente.");
        } catch (TareaInvalidaException excepcion) {
            redirect.addFlashAttribute("errorTareas", excepcion.getMessage());
            redirect.addFlashAttribute("tituloTarea", titulo == null ? "" : titulo);
        }
        return "redirect:/#tareas";
    }

    @PostMapping("/{id}/completar")
    public String completar(@PathVariable long id, RedirectAttributes redirect) {
        try {
            Tarea tarea = tareaService.alternarCompletada(id);
            redirect.addFlashAttribute("mensajeTareas",
                    tarea.isCompletada() ? "Tarea marcada como completada." : "Tarea marcada como pendiente.");
        } catch (TareaNoEncontradaException excepcion) {
            redirect.addFlashAttribute("errorTareas", "La tarea ya no existe.");
        }
        return "redirect:/#tareas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable long id, RedirectAttributes redirect) {
        try {
            tareaService.eliminarTarea(id);
            redirect.addFlashAttribute("mensajeTareas", "Tarea eliminada.");
        } catch (TareaNoEncontradaException excepcion) {
            redirect.addFlashAttribute("errorTareas", "La tarea ya no existe.");
        }
        return "redirect:/#tareas";
    }
}
