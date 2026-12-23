package pe.edu.iesptecnojuliaca.codelab.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import pe.edu.iesptecnojuliaca.codelab.model.Curso;
import pe.edu.iesptecnojuliaca.codelab.repository.CursoRepository;

/**
 * Semana 15 · Pruebas con base de datos en memoria (H2 + JdbcTemplate).
 * Se carga el catálogo en una tabla y se valida la integridad de los datos con SQL.
 */
class BaseDatosTest {

    private JdbcTemplate jdbc;

    @BeforeEach
    void prepararBaseDeDatos() {
        DriverManagerDataSource fuente = new DriverManagerDataSource(
                "jdbc:h2:mem:codelab;DB_CLOSE_DELAY=-1", "sa", "");
        fuente.setDriverClassName("org.h2.Driver");
        jdbc = new JdbcTemplate(fuente);

        jdbc.execute("DROP TABLE IF EXISTS cursos");
        jdbc.execute("CREATE TABLE cursos (id INT PRIMARY KEY, titulo VARCHAR(120) NOT NULL, nivel VARCHAR(30) NOT NULL, "
                + "duracion_horas INT NOT NULL, precio DECIMAL(8,2) NOT NULL, instructor VARCHAR(80) NOT NULL)");

        for (Curso curso : new CursoRepository().listar()) {
            jdbc.update("INSERT INTO cursos (id, titulo, nivel, duracion_horas, precio, instructor) VALUES (?, ?, ?, ?, ?, ?)",
                    curso.getId(), curso.getTitulo(), curso.getNivel(), curso.getDuracionHoras(),
                    curso.getPrecio(), curso.getInstructor());
        }
    }

    @Test
    @DisplayName("La tabla cursos contiene los 6 cursos del catálogo")
    void tablaContieneSeisCursos() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM cursos", Integer.class);

        assertEquals(6, total);
    }

    @Test
    @DisplayName("Cada nivel tiene 2 cursos y la duración total es 154 horas")
    void agrupacionPorNivelYDuracion() {
        Integer duracionTotal = jdbc.queryForObject("SELECT SUM(duracion_horas) FROM cursos", Integer.class);
        assertEquals(154, duracionTotal);

        List<String> niveles = jdbc.queryForList(
                "SELECT nivel FROM cursos GROUP BY nivel HAVING COUNT(*) = 2 ORDER BY nivel", String.class);
        assertEquals(List.of("Avanzado", "Intermedio", "Principiante"), niveles);
    }

    @Test
    @DisplayName("Los cursos gratuitos tienen precio 0 y los pagados superan S/ 80")
    void preciosPorTipoDeCurso() {
        List<String> gratuitos = jdbc.queryForList("SELECT titulo FROM cursos WHERE precio = 0", String.class);
        assertEquals(List.of("Java desde cero"), gratuitos);

        Integer pagados = jdbc.queryForObject("SELECT COUNT(*) FROM cursos WHERE precio > 80", Integer.class);
        assertEquals(5, pagados);

        String instructorSelenium = jdbc.queryForObject(
                "SELECT instructor FROM cursos WHERE titulo LIKE 'Selenium%'", String.class);
        assertTrue(instructorSelenium.contains("Farfán"));
    }

    @Test
    @DisplayName("La restricción de clave primaria impide ids duplicados")
    void clavePrimariaEvitaDuplicados() {
        try {
            jdbc.update("INSERT INTO cursos (id, titulo, nivel, duracion_horas, precio, instructor) VALUES (1, 'Duplicado', 'Principiante', 10, 0, 'X')");
        } catch (Exception esperada) {
            assertTrue(esperada.getMessage() != null);
        }
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM cursos", Integer.class);
        assertEquals(6, total);
    }
}
