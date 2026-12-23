package pe.edu.iesptecnojuliaca.devaula.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Atributos comunes a todas las vistas: la versión del diseño que se usa
 * para cache-busting de estilos.css y app.js.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    private final String cssVersion;

    public GlobalModelAdvice(@Value("${devaula.css.version:01}") String cssVersion) {
        this.cssVersion = cssVersion;
    }

    @ModelAttribute("cssVersion")
    public String cssVersion() {
        return cssVersion;
    }
}
