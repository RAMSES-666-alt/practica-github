package pe.edu.iesptecnojuliaca.codelab.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import pe.edu.iesptecnojuliaca.codelab.model.Tarea;

/**
 * Repositorio en memoria de tareas. Si la tarea llega con id 0, se le asigna
 * el siguiente id secuencial.
 */
@Repository
public class TareaRepository {

    private final Map<Long, Tarea> tareas = new LinkedHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    public synchronized List<Tarea> listar() {
        return List.copyOf(tareas.values());
    }

    public synchronized Optional<Tarea> buscarPorId(long id) {
        return Optional.ofNullable(tareas.get(id));
    }

    public synchronized Tarea guardar(Tarea tarea) {
        Tarea almacenada = tarea;
        if (tarea.getId() == 0) {
            almacenada = new Tarea(secuencia.incrementAndGet(), tarea.getTitulo(), tarea.isCompletada());
        }
        tareas.put(almacenada.getId(), almacenada);
        return almacenada;
    }

    public synchronized boolean eliminar(long id) {
        return tareas.remove(id) != null;
    }

    /** Utilidad para dejar el repositorio limpio entre pruebas de integración. */
    public synchronized void reiniciar() {
        tareas.clear();
        secuencia.set(0);
    }
}
