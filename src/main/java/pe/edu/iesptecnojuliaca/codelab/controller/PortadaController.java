package pe.edu.iesptecnojuliaca.codelab.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import pe.edu.iesptecnojuliaca.codelab.model.Tarea;
import pe.edu.iesptecnojuliaca.codelab.service.CursoService;
import pe.edu.iesptecnojuliaca.codelab.service.TareaService;

@Controller
public class PortadaController {

    private final CursoService cursoService;
    private final TareaService tareaService;

    public PortadaController(CursoService cursoService, TareaService tareaService) {
        this.cursoService = cursoService;
        this.tareaService = tareaService;
    }

    @GetMapping("/")
    public String portada(Model model) {
        List<Tarea> tareas = tareaService.listarTareas();
        long completadas = tareas.stream().filter(Tarea::isCompletada).count();

        model.addAttribute("cursosDestacados", cursoService.listarDestacados());
        model.addAttribute("totalCursos", cursoService.listarCursos().size());
        model.addAttribute("tareas", tareas);
        model.addAttribute("totalTareas", tareas.size());
        model.addAttribute("tareasCompletadas", completadas);
        return "index";
    }
}
