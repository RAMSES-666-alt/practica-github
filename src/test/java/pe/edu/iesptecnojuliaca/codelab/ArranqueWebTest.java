package pe.edu.iesptecnojuliaca.codelab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Semana 01 · Pruebas de arranque (smoke tests) de la aplicación web.
 * Se usa HttpClient real contra un servidor embebido en un puerto aleatorio.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ArranqueWebTest {

    @LocalServerPort
    private int puerto;

    private final HttpClient cliente = HttpClient.newHttpClient();

    private HttpResponse<String> obtener(String ruta) throws Exception {
        HttpRequest solicitud = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta)).GET().build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());
    }

    private long contarH1(String html) {
        return html.split("<h1", -1).length - 1;
    }

    @Test
    void laPortadaRespondeYpresentaElCatalogoInicial() throws Exception {
        HttpResponse<String> respuesta = obtener("/");

        assertEquals(200, respuesta.statusCode());
        String cuerpo = respuesta.body();
        assertTrue(cuerpo.contains("DevAula"), "La portada debe mostrar la marca DevAula");
        assertTrue(cuerpo.contains("Java desde cero"));
        assertTrue(cuerpo.contains("Spring Boot en práctica"));
        assertTrue(cuerpo.contains("Testing y automatización funcional"));
        assertEquals(1, contarH1(cuerpo), "La portada debe tener un único h1");
    }

    @Test
    void elCatalogoListaTodosLosCursos() throws Exception {
        HttpResponse<String> respuesta = obtener("/cursos");

        assertEquals(200, respuesta.statusCode());
        String cuerpo = respuesta.body();
        assertTrue(cuerpo.contains("Catálogo de cursos"));
        assertTrue(cuerpo.contains("Java desde cero"));
        assertTrue(cuerpo.contains("Spring Boot en práctica"));
        assertTrue(cuerpo.contains("Testing y automatización funcional"));
        assertTrue(cuerpo.contains("Selenium WebDriver profesional"));
        assertTrue(cuerpo.contains("Patrones de automatización con POM"));
        assertEquals(1, contarH1(cuerpo), "El catálogo debe tener un único h1");
    }

    @Test
    void losRecursosEstaticosEstanDisponibles() throws Exception {
        HttpResponse<String> hoja = obtener("/css/estilos.css");
        HttpResponse<String> script = obtener("/js/app.js");

        assertEquals(200, hoja.statusCode());
        assertTrue(hoja.body().contains("--marca"));
        assertEquals(200, script.statusCode());
        assertTrue(script.body().contains("botonMenu"));
    }
}
