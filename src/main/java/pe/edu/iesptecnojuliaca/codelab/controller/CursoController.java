package pe.edu.iesptecnojuliaca.codelab.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import pe.edu.iesptecnojuliaca.codelab.model.Curso;
import pe.edu.iesptecnojuliaca.codelab.service.CursoService;

@Controller
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping
    public String catalogo(@RequestParam(required = false) String q,
                           @RequestParam(required = false) String nivel,
                           Model model) {
        String texto = q == null ? "" : q.trim();
        String nivelActivo = nivel == null ? "" : nivel.trim();

        model.addAttribute("cursos", cursoService.buscar(texto, nivelActivo));
        model.addAttribute("q", texto);
        model.addAttribute("nivelActivo", nivelActivo);
        model.addAttribute("niveles", cursoService.listarNiveles());
        return "cursos";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable int id, Model model) {
        Curso curso = cursoService.obtenerPorId(id);
        model.addAttribute("curso", curso);
        return "curso-detalle";
    }
}
