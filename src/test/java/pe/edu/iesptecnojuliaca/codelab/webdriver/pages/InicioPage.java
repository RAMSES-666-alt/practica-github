package pe.edu.iesptecnojuliaca.codelab.webdriver.pages;

import org.openqa.selenium.WebDriver;

/** Page Object de la portada (semana 13). */
public class InicioPage {

    private final WebDriver driver;
    private final String baseUrl;

    public InicioPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public InicioPage abrir() {
        driver.get(baseUrl + "/");
        return this;
    }

    public String titulo() {
        return driver.getTitle();
    }

    public CatalogoPage irAlCatalogoFiltrado() {
        CatalogoPage catalogo = new CatalogoPage(driver, baseUrl);
        catalogo.abrirFiltrado();
        return catalogo;
    }
}
