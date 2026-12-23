package pe.edu.iesptecnojuliaca.codelab.controller;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import pe.edu.iesptecnojuliaca.codelab.exception.CursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.codelab.service.CursoService;

/**
 * Convierte el curso inexistente en la vista amigable 404 con sugerencias.
 */
@ControllerAdvice
public class ManejadorErroresWeb {

    private final CursoService cursoService;

    public ManejadorErroresWeb(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @ExceptionHandler(CursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String cursoNoEncontrado(CursoNoEncontradoException excepcion, Model model) {
        model.addAttribute("sugeridos", cursoService.listarDestacados());
        model.addAttribute("detalleError", "No encontramos el curso que buscabas (id " + excepcion.getId() + ").");
        return "error/404";
    }
}
