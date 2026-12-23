package pe.edu.iesptecnojuliaca.codelab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import pe.edu.iesptecnojuliaca.codelab.exception.TareaInvalidaException;
import pe.edu.iesptecnojuliaca.codelab.exception.TareaNoEncontradaException;
import pe.edu.iesptecnojuliaca.codelab.model.Tarea;
import pe.edu.iesptecnojuliaca.codelab.repository.TareaRepository;

/**
 * Reglas del gestor de tareas:
 *  - El título es obligatorio y admite como máximo 80 caracteres (se guarda sin espacios extremos).
 *  - Completar alterna el estado de la tarea; eliminar o completar una tarea inexistente lanza excepción.
 */
@Service
public class TareaService {

    public static final int TITULO_MAXIMO = 80;

    private final TareaRepository tareaRepository;

    public TareaService(TareaRepository tareaRepository) {
        this.tareaRepository = tareaRepository;
    }

    public List<Tarea> listarTareas() {
        return tareaRepository.listar();
    }

    public Tarea crearTarea(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new TareaInvalidaException("El título de la tarea es obligatorio.");
        }
        String limpio = titulo.trim();
        if (limpio.length() > TITULO_MAXIMO) {
            throw new TareaInvalidaException("El título no debe superar los " + TITULO_MAXIMO + " caracteres.");
        }
        return tareaRepository.guardar(new Tarea(0L, limpio, false));
    }

    public Tarea alternarCompletada(long id) {
        Tarea tarea = tareaRepository.buscarPorId(id)
                .orElseThrow(() -> new TareaNoEncontradaException(id));
        tarea.setCompletada(!tarea.isCompletada());
        return tareaRepository.guardar(tarea);
    }

    public void eliminarTarea(long id) {
        if (!tareaRepository.eliminar(id)) {
            throw new TareaNoEncontradaException(id);
        }
    }
}
