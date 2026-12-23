package pe.edu.iesptecnojuliaca.codelab.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import pe.edu.iesptecnojuliaca.codelab.model.Curso;
import pe.edu.iesptecnojuliaca.codelab.model.FaseAprendizaje;
import pe.edu.iesptecnojuliaca.codelab.service.CursoService;

/**
 * Páginas informativas: ruta de aprendizaje y acerca de DevAula.
 */
@Controller
public class PaginaController {

    private final CursoService cursoService;

    public PaginaController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping("/ruta")
    public String ruta(Model model) {
        List<FaseAprendizaje> fases = List.of(
                new FaseAprendizaje(1, "Bases de programación y pruebas unitarias",
                        "Empieza escribiendo código Java y comprobándolo con pruebas unitarias.",
                        List.of("Programar en Java con clases, colecciones y manejo de excepciones.",
                                "Escribir pruebas unitarias con JUnit 5 y Mockito siguiendo Arrange-Act-Assert."),
                        cursos(1, 4)),
                new FaseAprendizaje(2, "Desarrollo web con Spring Boot",
                        "Construye aplicaciones web completas con controladores, servicios y vistas.",
                        List.of("Crear controladores, servicios y vistas con Spring Boot y Thymeleaf.",
                                "Escribir pruebas de integración para tus páginas y formularios."),
                        cursos(2)),
                new FaseAprendizaje(3, "Automatización funcional y E2E",
                        "Diseña casos de prueba y automatiza flujos completos en el navegador.",
                        List.of("Diseñar un plan de pruebas con criterios de aceptación.",
                                "Automatizar flujos E2E con Selenium WebDriver, esperas y Page Object Model."),
                        cursos(3, 5)),
                new FaseAprendizaje(4, "Patrones, datos y calidad continua",
                        "Lleva tus pruebas al siguiente nivel con patrones y validación de datos.",
                        List.of("Estructurar suites mantenibles con Page Object Model, TestNG y DataProvider.",
                                "Validar la integridad de los datos con SQL y H2."),
                        cursos(6))
        );
        model.addAttribute("fases", fases);
        return "ruta";
    }

    @GetMapping("/acerca")
    public String acerca(Model model) {
        model.addAttribute("instructores", cursoService.listarInstructores());
        model.addAttribute("totalCursos", cursoService.listarCursos().size());
        return "acerca";
    }

    private List<Curso> cursos(int... ids) {
        return Arrays.stream(ids).mapToObj(cursoService::obtenerPorId).toList();
    }
}
