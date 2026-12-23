package pe.edu.iesptecnojuliaca.codelab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pe.edu.iesptecnojuliaca.codelab.exception.CursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.codelab.model.Curso;
import pe.edu.iesptecnojuliaca.codelab.repository.CursoRepository;

/**
 * Semana 02 · Pruebas unitarias del servicio de cursos.
 * Técnicas: particiones de equivalencia, valores límite y caminos básicos.
 */
class CursoServiceTest {

    private CursoService servicio;

    @BeforeEach
    void configurar() {
        servicio = new CursoService(new CursoRepository());
    }

    private List<Integer> ids(List<Curso> cursos) {
        return cursos.stream().map(Curso::getId).toList();
    }

    @Test
    @DisplayName("El catálogo tiene 6 cursos ordenados por id")
    void listaSeisCursosOrdenados() {
        List<Curso> cursos = servicio.listarCursos();

        assertEquals(6, cursos.size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6), ids(cursos));
    }

    @Test
    @DisplayName("Se listan los tres niveles disponibles")
    void listaNivelesDisponibles() {
        assertEquals(List.of("Principiante", "Intermedio", "Avanzado"), servicio.listarNiveles());
    }

    @Test
    @DisplayName("Obtiene un curso existente por su id")
    void obtieneCursoExistentePorId() {
        Curso curso = servicio.obtenerPorId(2);

        assertEquals("Spring Boot en práctica", curso.getTitulo());
        assertEquals(3, curso.getTematicas().size());
        assertEquals(149.0, curso.getPrecio());
    }

    @Test
    @DisplayName("Un id inexistente (límite 0 y 7) lanza CursoNoEncontradoException")
    void lanzaExcepcionCuandoElIdNoExiste() {
        assertThrows(CursoNoEncontradoException.class, () -> servicio.obtenerPorId(0));
        CursoNoEncontradoException excepcion = assertThrows(CursoNoEncontradoException.class,
                () -> servicio.obtenerPorId(7));
        assertEquals(7, excepcion.getId());
    }

    @Test
    @DisplayName("Buscar sin filtros (null, vacío, espacios o Todos) devuelve todo el catálogo")
    void buscarSinFiltrosDevuelveTodoElCatalogo() {
        assertEquals(6, servicio.buscar(null, null).size());
        assertEquals(6, servicio.buscar("", "").size());
        assertEquals(6, servicio.buscar("   ", "Todos").size());
    }

    @Test
    @DisplayName("La búsqueda ignora mayúsculas, tildes y espacios sobrantes")
    void buscarIgnoraMayusculasTildesYEspacios() {
        List<Curso> porTitulo = servicio.buscar("  PRÁCTICA  ", null);
        List<Curso> porAcento = servicio.buscar("automatizacion", null);

        assertEquals(List.of(2), ids(porTitulo));
        assertEquals(List.of(3, 6), ids(porAcento));
    }

    @Test
    @DisplayName("La búsqueda encuentra por temática e instructor")
    void buscarPorTematicaEInstructor() {
        assertEquals(List.of(3, 5), ids(servicio.buscar("selenium", null)));
        assertEquals(List.of(2), ids(servicio.buscar("ana torres", null)));
    }

    @Test
    @DisplayName("Varias palabras se combinan con Y")
    void buscarConVariasPalabrasExigeTodas() {
        assertEquals(List.of(4), ids(servicio.buscar("java testing", null)));
        assertEquals(List.of(3, 5), ids(servicio.buscar("testing selenium", null)));
    }

    @Test
    @DisplayName("El filtro por nivel devuelve solo los cursos de ese nivel")
    void filtraPorNivel() {
        assertEquals(List.of(1, 4), ids(servicio.buscar(null, "Principiante")));
        assertEquals(List.of(2, 3), ids(servicio.buscar(null, "Intermedio")));
        assertEquals(List.of(5, 6), ids(servicio.buscar(null, "Avanzado")));
    }

    @Test
    @DisplayName("La búsqueda combinada aplica texto y nivel")
    void combinaTextoYNivel() {
        assertEquals(List.of(3), ids(servicio.buscar("testing", "Intermedio")));
        assertEquals(List.of(5, 6), ids(servicio.buscar("testing", "Avanzado")));
        assertTrue(servicio.buscar("java", "Avanzado").isEmpty());
    }

    @Test
    @DisplayName("Un nivel desconocido devuelve una lista vacía")
    void nivelDesconocidoDevuelveListaVacia() {
        assertTrue(servicio.buscar(null, "Experto").isEmpty());
    }

    @Test
    @DisplayName("Una búsqueda sin coincidencias devuelve una lista vacía")
    void busquedaSinCoincidenciasDevuelveListaVacia() {
        assertTrue(servicio.buscar("python", null).isEmpty());
    }

    @Test
    @DisplayName("Los cursos destacados son los tres primeros del catálogo")
    void listarDestacadosDevuelveLosTresPrimeros() {
        assertEquals(List.of(1, 2, 3), ids(servicio.listarDestacados()));
    }
}
