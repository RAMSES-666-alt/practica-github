package pe.edu.iesptecnojuliaca.codelab.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Semanas 05–08 · Capa visual, JSON-LD, robots y accesibilidad.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CapaWebTest {

    @LocalServerPort
    private int puerto;

    private final HttpClient cliente = HttpClient.newHttpClient();

    private HttpResponse<String> get(String ruta) throws Exception {
        HttpRequest solicitud = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta))
                .header("Accept", "text/html").GET().build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    void portadaMuestraFranjaDeCalidadYVersionDeDiseno() throws Exception {
        String html = get("/").body();

        assertTrue(html.contains("franja-calidad"));
        assertTrue(html.contains("Compromisos de calidad DevAula"));
        assertTrue(html.contains("Diseño v"));
        assertTrue(html.contains("estilos.css?v="));
        assertTrue(html.contains("app.js?v="));
        assertTrue(html.contains("application/ld+json"));
    }

    @Test
    void jsonLdDeCatalogoYCurso() throws Exception {
        String catalogo = get("/cursos").body();
        assertTrue(catalogo.contains("\"@type\": \"CollectionPage\""));
        assertTrue(catalogo.contains("\"numberOfItems\": 6"));

        String detalle = get("/cursos/1").body();
        assertTrue(detalle.contains("\"@type\": \"Course\""));
        assertTrue(detalle.contains("\"name\": \"Java desde cero\""));
        assertTrue(detalle.contains("\"priceCurrency\": \"PEN\""));
    }

    @Test
    void contactoIncluyeFaqYRobotsEstaDisponible() throws Exception {
        String contacto = get("/contacto").body();
        assertTrue(contacto.contains("\"@type\": \"FAQPage\""));
        assertTrue(contacto.contains("¿Los cursos son gratuitos?"));

        HttpResponse<String> robots = get("/robots.txt");
        assertEquals(200, robots.statusCode());
        assertTrue(robots.body().contains("User-agent: *"));
        assertTrue(robots.body().contains("Allow: /"));
    }

    @Test
    void filtroActivoMarcaAriaCurrentYAvisoDeCatalogoVacio() throws Exception {
        String filtrado = get("/cursos?q=testing&nivel=Intermedio").body();
        assertTrue(filtrado.contains("aria-current=\"true\""));
        assertTrue(filtrado.contains(">Intermedio</a>"));
        assertTrue(filtrado.contains("data-testid=\"buscador-cursos\""));
        assertTrue(filtrado.contains("data-testid=\"filtro-intermedio\""));

        String vacio = get("/cursos?q=python").body();
        assertTrue(vacio.contains("No encontramos cursos con esos filtros"));
        assertTrue(vacio.contains("role=\"status\" aria-live=\"polite\""));
    }
}
