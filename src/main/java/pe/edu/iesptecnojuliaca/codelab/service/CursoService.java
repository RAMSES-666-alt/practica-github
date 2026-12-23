package pe.edu.iesptecnojuliaca.codelab.service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import pe.edu.iesptecnojuliaca.codelab.exception.CursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.codelab.model.Curso;
import pe.edu.iesptecnojuliaca.codelab.repository.CursoRepository;

/**
 * Lógica de negocio del catálogo: listado, búsqueda por texto y filtro por nivel.
 * Reglas:
 *  - La búsqueda ignora mayúsculas, tildes y espacios sobrantes; varias palabras se combinan con Y.
 *  - El nivel vacío, nulo o "Todos" no filtra; un nivel desconocido devuelve una lista vacía.
 *  - Un id inexistente lanza CursoNoEncontradoException.
 */
@Service
public class CursoService {

    public static final List<String> NIVELES = List.of("Principiante", "Intermedio", "Avanzado");

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public List<Curso> listarCursos() {
        return cursoRepository.listar();
    }

    public List<Curso> listarDestacados() {
        return cursoRepository.listar().stream().limit(3).toList();
    }

    public List<String> listarNiveles() {
        return NIVELES;
    }

    public List<String> listarInstructores() {
        return cursoRepository.listar().stream()
                .map(Curso::getInstructor)
                .distinct()
                .toList();
    }

    public Curso obtenerPorId(int id) {
        return cursoRepository.buscarPorId(id)
                .orElseThrow(() -> new CursoNoEncontradoException(id));
    }

    public Curso obtenerPorSlug(String slug) {
        return cursoRepository.buscarPorSlug(slug)
                .orElseThrow(() -> new CursoNoEncontradoException(0));
    }

    public List<Curso> buscar(String q, String nivel) {
        String consulta = normalizar(q);
        List<String> terminos = consulta.isEmpty() ? List.of() : Arrays.asList(consulta.split("\\s+"));
        String filtroNivel = nivel == null ? "" : nivel.trim();

        return cursoRepository.listar().stream()
                .filter(curso -> coincideNivel(curso, filtroNivel))
                .filter(curso -> coincideTexto(curso, terminos))
                .toList();
    }

    private boolean coincideNivel(Curso curso, String filtroNivel) {
        if (filtroNivel.isEmpty() || filtroNivel.equalsIgnoreCase("Todos")) {
            return true;
        }
        return curso.getNivel().equalsIgnoreCase(filtroNivel);
    }

    private boolean coincideTexto(Curso curso, List<String> terminos) {
        if (terminos.isEmpty()) {
            return true;
        }
        String texto = normalizar(curso.getTitulo() + " " + curso.getResumen() + " "
                + curso.getInstructor() + " " + String.join(" ", curso.getTematicas()));
        return terminos.stream().allMatch(texto::contains);
    }

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT).trim();
    }
}
