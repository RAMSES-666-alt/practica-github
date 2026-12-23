package pe.edu.iesptecnojuliaca.codelab.webdriver.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object del detalle de curso (semana 13). */
public class DetalleCursoPage {

    private final WebDriver driver;
    private final String baseUrl;

    public DetalleCursoPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public DetalleCursoPage abrir() {
        driver.get(baseUrl + "/cursos/1");
        return this;
    }

    public String titulo() {
        return driver.findElement(By.tagName("h1")).getText();
    }

    public String tituloPestana() {
        return driver.getTitle();
    }
}
