package pe.edu.iesptecnojuliaca.codelab.webdriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Semana 07 · Selenium WebDriver con navegadores reales en modo headless.
 * Recorre la portada, el catálogo y el detalle del curso en Chrome, Edge y Firefox.
 * Si el entorno no tiene algún navegador disponible, ese navegador se omite (assumption).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NavegadorWebDriverTest {

    @LocalServerPort
    private int puerto;

    private String url(String ruta) {
        return "http://localhost:" + puerto + ruta;
    }

    private boolean probarNavegador(String navegador) {
        try {
            WebDriver d = abrir(navegador);
            d.quit();
            return true;
        } catch (Throwable ignorado) {
            return false;
        }
    }

    private List<String> navegadoresDisponibles() {
        List<String> disponibles = new ArrayList<>();
        for (String navegador : List.of("chrome", "edge", "firefox")) {
            if (probarNavegador(navegador)) {
                disponibles.add(navegador);
            }
        }
        return disponibles;
    }

    private WebDriver abrir(String navegador) {
        return switch (navegador) {
            case "chrome" -> new ChromeDriver(new ChromeOptions()
                    .addArguments("--headless=new", "--no-sandbox", "--disable-gpu", "--window-size=1280,900"));
            case "edge" -> new EdgeDriver(new EdgeOptions()
                    .addArguments("--headless=new", "--no-sandbox", "--disable-gpu", "--window-size=1280,900"));
            default -> new FirefoxDriver(new FirefoxOptions().addArguments("-headless", "--width=1280", "--height=900"));
        };
    }

    @Test
    @DisplayName("Cross browser: portada, catálogo y detalle funcionan en Chrome, Edge o Firefox")
    void flujoBasicoEnNavegadoresReales() {
        List<String> navegadores = navegadoresDisponibles();
        assumeTrue(!navegadores.isEmpty(), "No hay navegadores disponibles para WebDriver en este entorno");

        for (String nombre : navegadores) {
            WebDriver driver = abrir(nombre);
            try {
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
                // Semana 13 · Page Object Model
                pe.edu.iesptecnojuliaca.codelab.webdriver.pages.InicioPage inicio =
                        new pe.edu.iesptecnojuliaca.codelab.webdriver.pages.InicioPage(driver, "http://localhost:" + puerto);
                assertTrue(inicio.abrir().titulo().contains("DevAula"), nombre + ": título de portada");

                pe.edu.iesptecnojuliaca.codelab.webdriver.pages.CatalogoPage catalogo = inicio.irAlCatalogoFiltrado();
                assertEquals("Catálogo de cursos", catalogo.titulo(), nombre + ": h1 del catálogo");
                assertTrue(catalogo.cantidadTarjetas() >= 1, nombre + ": resultados del filtro");
                assertTrue(catalogo.enlacePrimerCurso().endsWith("/cursos/1"), nombre + ": enlace al detalle");

                pe.edu.iesptecnojuliaca.codelab.webdriver.pages.DetalleCursoPage detalle = catalogo.abrirDetalleJava();
                assertEquals("Java desde cero", detalle.titulo(), nombre + ": h1 del detalle");
                assertTrue(detalle.tituloPestana().contains("Java desde cero"), nombre + ": título del detalle");
            } finally {
                driver.quit();
            }
        }
    }
}
