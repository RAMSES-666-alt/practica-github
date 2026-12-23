package pe.edu.iesptecnojuliaca.codelab.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import pe.edu.iesptecnojuliaca.codelab.repository.TareaRepository;

/**
 * Semana 04 · Pruebas de integración HTTP de DevAula.
 * Levanta la aplicación completa en un puerto aleatorio y navega con HttpClient real
 * (siguiendo redirecciones y conservando la sesión para los mensajes flash).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IntegracionWebTest {

    @LocalServerPort
    private int puerto;

    @Autowired
    private TareaRepository tareaRepository;

    private final HttpClient cliente = HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    @BeforeEach
    void limpiarTareas() {
        tareaRepository.reiniciar();
    }

    private URI uri(String ruta) {
        return URI.create("http://localhost:" + puerto + ruta);
    }

    private HttpResponse<String> get(String ruta) throws Exception {
        return cliente.send(HttpRequest.newBuilder(uri(ruta))
                        .header("Accept", "text/html")
                        .GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> postFormulario(String ruta, Map<String, String> campos) throws Exception {
        String cuerpo = campos.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest solicitud = HttpRequest.newBuilder(uri(ruta))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo))
                .build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private long contarH1(String html) {
        return html.split("<h1", -1).length - 1;
    }

    @Test
    @DisplayName("Las páginas informativas responden 200 con un único h1")
    void paginasInformativasResponden200() throws Exception {
        Map<String, String> paginas = Map.of(
                "/", "Aprende programación y testing",
                "/ruta", "Ruta de aprendizaje",
                "/acerca", "Acerca de DevAula",
                "/contacto", "Hablemos de tu próximo curso",
                "/cursos", "Catálogo de cursos");

        paginas.forEach((ruta, textoEsperado) -> {
            try {
                HttpResponse<String> respuesta = get(ruta);
                assertEquals(200, respuesta.statusCode(), "GET " + ruta);
                assertTrue(respuesta.body().contains(textoEsperado), "GET " + ruta + " debe contener: " + textoEsperado);
                assertEquals(1, contarH1(respuesta.body()), "GET " + ruta + " debe tener un único h1");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    @DisplayName("La ruta de aprendizaje presenta las cuatro fases con sus cursos")
    void rutaPresentaCuatroFases() throws Exception {
        String html = get("/ruta").body();

        assertTrue(html.contains("Fase 1 · Bases de programación y pruebas unitarias"));
        assertTrue(html.contains("Fase 2 · Desarrollo web con Spring Boot"));
        assertTrue(html.contains("Fase 3 · Automatización funcional y E2E"));
        assertTrue(html.contains("Fase 4 · Patrones, datos y calidad continua"));
        assertTrue(html.contains("/cursos/4"));
        assertTrue(html.contains("/cursos/6"));
    }

    @Test
    @DisplayName("El catálogo filtra por texto y nivel y el detalle muestra el curso")
    void catalogoFiltraYDetalleMuestraCurso() throws Exception {
        String filtrado = get("/cursos?q=testing&nivel=Intermedio").body();
        assertTrue(filtrado.contains("Testing y automatización funcional"));
        assertFalse(filtrado.contains("Java desde cero"));
        assertTrue(filtrado.contains("<span>1</span>"));
        assertTrue(filtrado.contains("curso encontrado"));

        HttpResponse<String> detalle = get("/cursos/2");
        assertEquals(200, detalle.statusCode());
        assertTrue(detalle.body().contains("Spring Boot en práctica"));
        assertTrue(detalle.body().contains("Temario del curso"));
        assertEquals(1, contarH1(detalle.body()));
    }

    @Test
    @DisplayName("Un curso inexistente y una ruta desconocida muestran la página 404")
    void paginaNoEncontrada() throws Exception {
        HttpResponse<String> cursoInexistente = get("/cursos/999");
        assertEquals(404, cursoInexistente.statusCode());
        assertTrue(cursoInexistente.body().contains("Página no encontrada"));
        assertTrue(cursoInexistente.body().contains("Cursos sugeridos"));

        HttpResponse<String> rutaDesconocida = get("/esta-pagina-no-existe");
        assertEquals(404, rutaDesconocida.statusCode());
        assertTrue(rutaDesconocida.body().contains("Página no encontrada"));
    }

    @Test
    @DisplayName("Flujo completo de tareas: crear, completar y eliminar (PRG)")
    void flujoTareasCrearCompletarEliminar() throws Exception {
        Map<String, String> crear = new LinkedHashMap<>();
        crear.put("titulo", "Practicar pruebas de integración");
        HttpResponse<String> rCrear = postFormulario("/tareas", crear);
        assertEquals(302, rCrear.statusCode());

        String portada = get("/").body();
        assertTrue(portada.contains("Practicar pruebas de integración"));
        assertTrue(portada.contains("0 de 1"));

        HttpResponse<String> rCompletar = postFormulario("/tareas/1/completar", Map.of());
        assertEquals(302, rCompletar.statusCode());
        assertTrue(get("/").body().contains("1 de 1"));

        HttpResponse<String> rEliminar = postFormulario("/tareas/1/eliminar", Map.of());
        assertEquals(302, rEliminar.statusCode());
        assertFalse(get("/").body().contains("Practicar pruebas de integración"));
    }

    @Test
    @DisplayName("Una tarea sin título muestra el error y no se guarda")
    void tareaSinTituloMuestraError() throws Exception {
        Map<String, String> invalida = new LinkedHashMap<>();
        invalida.put("titulo", "   ");
        assertEquals(302, postFormulario("/tareas", invalida).statusCode());

        String portada = get("/").body();
        assertTrue(portada.contains("El título de la tarea es obligatorio."));
        assertTrue(portada.contains("Aún no tienes tareas"));
    }

    @Test
    @DisplayName("Contacto válido redirige a la confirmación y muestra el nombre")
    void contactoValidoRedirigeYConfirma() throws Exception {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("nombre", "Ana Torres");
        datos.put("correo", "ana.torres@devaula.pe");
        datos.put("mensaje", "Quiero información sobre el curso de Selenium.");
        HttpResponse<String> respuesta = postFormulario("/contacto", datos);

        assertEquals(302, respuesta.statusCode());
        String destino = respuesta.headers().firstValue("Location").orElse("");
        assertTrue(destino.contains("/contacto") && destino.endsWith("?enviado=1"), "Destino inesperado: " + destino);

        String confirmacion = get("/contacto?enviado=1").body();
        assertTrue(confirmacion.contains("¡Mensaje enviado!"));
        assertTrue(confirmacion.contains("Ana Torres"));
    }

    @Test
    @DisplayName("Contacto con datos inválidos re-renderiza el formulario con errores por campo")
    void contactoInvalidoMuestraErrores() throws Exception {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("nombre", "");
        datos.put("correo", "correo-malo");
        datos.put("mensaje", "corto");
        HttpResponse<String> respuesta = postFormulario("/contacto", datos);

        assertEquals(200, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("El nombre es obligatorio."));
        assertTrue(html.contains("Ingresa un correo electrónico válido"));
        assertTrue(html.contains("al menos 10 caracteres"));
        assertTrue(html.contains("id=\"alertaErrores\""));
        assertTrue(html.contains("corto"));
    }

    @Test
    @DisplayName("La portada incluye metadatos sociales y JSON-LD de organización y sitio")
    void portadaIncluyeCapaHtmlYSeo() throws Exception {
        String html = get("/").body();

        assertTrue(html.contains("property=\"og:title\""));
        assertTrue(html.contains("property=\"og:description\""));
        assertTrue(html.contains("name=\"twitter:card\""));
        assertTrue(html.contains("application/ld+json"));
        assertTrue(html.contains("\"@type\": \"Organization\""));
        assertTrue(html.contains("\"@type\": \"WebSite\""));
        assertTrue(html.contains("Saltar al contenido principal"));
        assertTrue(html.contains("aria-current=\"page\""));
    }
}
