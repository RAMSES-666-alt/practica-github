package pe.edu.iesptecnojuliaca.codelab.webdriver.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object del catálogo de cursos (semana 13). */
public class CatalogoPage {

    private final WebDriver driver;
    private final String baseUrl;

    public CatalogoPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public CatalogoPage abrirFiltrado() {
        driver.get(baseUrl + "/cursos?q=java&nivel=Principiante");
        return this;
    }

    public String titulo() {
        return driver.findElement(By.tagName("h1")).getText();
    }

    public int cantidadTarjetas() {
        return driver.findElements(By.cssSelector(".rejilla-cursos .tarjeta-curso")).size();
    }

    public String enlacePrimerCurso() {
        return driver.findElement(By.cssSelector(".rejilla-cursos .tarjeta-curso a.boton")).getAttribute("href");
    }

    public DetalleCursoPage abrirDetalleJava() {
        DetalleCursoPage detalle = new DetalleCursoPage(driver, baseUrl);
        detalle.abrir();
        return detalle;
    }
}
