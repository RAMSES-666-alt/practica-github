package pe.edu.iesptecnojuliaca.codelab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import pe.edu.iesptecnojuliaca.codelab.model.Curso;
import pe.edu.iesptecnojuliaca.codelab.repository.CursoRepository;

/**
 * Semana 14 · Pruebas basadas en datos (equivalente JUnit 5 al DataProvider de TestNG).
 * Cada fila de la fuente de datos se ejecuta como una prueba independiente.
 */
class PruebasDatosTest {

    private final CursoService servicio = new CursoService(new CursoRepository());

    static Stream<Arguments> cursosEsperados() {
        return Stream.of(
                Arguments.of(1, "Java desde cero", "Principiante", 0.0),
                Arguments.of(2, "Spring Boot en práctica", "Intermedio", 149.0),
                Arguments.of(3, "Testing y automatización funcional", "Intermedio", 129.0),
                Arguments.of(4, "JUnit 5 y Mockito desde cero", "Principiante", 89.0),
                Arguments.of(5, "Selenium WebDriver profesional", "Avanzado", 159.0),
                Arguments.of(6, "Patrones de automatización con POM", "Avanzado", 169.0));
    }

    @ParameterizedTest(name = "Curso {0}: {1} ({2})")
    @MethodSource("cursosEsperados")
    void cadaCursoTieneLosDatosDelCatalogo(int id, String titulo, String nivel, double precio) {
        Curso curso = servicio.obtenerPorId(id);

        assertEquals(titulo, curso.getTitulo());
        assertEquals(nivel, curso.getNivel());
        assertEquals(precio, curso.getPrecio());
        assertNotNull(curso.getDescripcion());
        assertTrue(curso.getTemario().size() >= 5);
        assertTrue(curso.getValoracion() >= 4.5);
    }

    @ParameterizedTest(name = "Nivel {0} tiene {1} cursos")
    @CsvSource({
            "Principiante, 2",
            "Intermedio, 2",
            "Avanzado, 2"
    })
    void cadaNivelTieneSusCursos(String nivel, int cantidad) {
        assertEquals(cantidad, servicio.buscar(null, nivel).size());
        assertTrue(servicio.buscar(null, nivel).stream().allMatch(c -> c.getNivel().equals(nivel)));
    }

    @ParameterizedTest(name = "Búsqueda ''{0}'' devuelve {1} cursos")
    @CsvSource({
            "java, 3",
            "testing, 4",
            "selenium, 2",
            "python, 0"
    })
    void busquedasBasadasEnDatos(String consulta, int esperados) {
        assertEquals(esperados, servicio.buscar(consulta, null).size());
    }

    static Stream<Arguments> combinacionesFiltro() {
        return Stream.of(
                Arguments.of("testing", "Intermedio", 1),
                Arguments.of("testing", "Avanzado", 2),
                Arguments.of("java", "Principiante", 2),
                Arguments.of("java", "Avanzado", 0));
    }

    @ParameterizedTest(name = "q={0}, nivel={1} → {2}")
    @MethodSource("combinacionesFiltro")
    void combinacionesDeTextoYNivel(String q, String nivel, int esperados) {
        assertEquals(esperados, servicio.buscar(q, nivel).size());
    }
}
