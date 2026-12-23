package pe.edu.iesptecnojuliaca.codelab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Semana 03 · Pruebas unitarias de la validación del formulario de contacto.
 * Se aplican particiones de equivalencia y valores límite sobre los tres campos.
 */
class ContactoServiceTest {

    private ContactoService servicio;

    @BeforeEach
    void configurar() {
        servicio = new ContactoService();
    }

    @Test
    @DisplayName("Datos válidos devuelven un mapa de errores vacío")
    void datosValidosDevuelvenMapaVacio() {
        Map<String, String> errores = servicio.validar(
                "Ana Torres", "ana.torres@devaula.pe", "Hola, quiero información sobre el curso de Selenium.");

        assertTrue(errores.isEmpty());
        assertTrue(servicio.esValido("Ana Torres", "ana.torres@devaula.pe", "Mensaje suficientemente largo"));
    }

    @Test
    @DisplayName("El nombre nulo, vacío o de solo espacios es obligatorio")
    void nombreEsObligatorio() {
        assertEquals("El nombre es obligatorio.", servicio.validar(null, "ana@devaula.pe", "Mensaje válido").get("nombre"));
        assertEquals("El nombre es obligatorio.", servicio.validar("", "ana@devaula.pe", "Mensaje válido").get("nombre"));
        assertEquals("El nombre es obligatorio.", servicio.validar("   ", "ana@devaula.pe", "Mensaje válido").get("nombre"));
    }

    @Test
    @DisplayName("El correo nulo o vacío es obligatorio")
    void correoEsObligatorio() {
        assertTrue(servicio.validar("Ana", null, "Mensaje válido").containsKey("correo"));
        assertEquals("El correo electrónico es obligatorio.",
                servicio.validar("Ana", "   ", "Mensaje válido").get("correo"));
    }

    @Test
    @DisplayName("Un correo con formato inválido es rechazado")
    void correoInvalidoEsRechazado() {
        List<String> invalidos = List.of("ana.torres", "ana@", "@devaula.pe", "ana@codelab", "ana codelab@pe.com");

        for (String correo : invalidos) {
            Map<String, String> errores = servicio.validar("Ana", correo, "Mensaje válido");
            assertTrue(errores.containsKey("correo"), "Debe rechazar el correo: " + correo);
            assertTrue(errores.get("correo").contains("válido"));
        }
    }

    @Test
    @DisplayName("Correos con plus, subdominios y espacios extremos son válidos")
    void correosValidosSonAceptados() {
        assertTrue(servicio.validar("Ana", "  ana.torres+test@sub.devaula.pe  ", "Mensaje válido").isEmpty());
    }

    @Test
    @DisplayName("El mensaje nulo, vacío o de solo espacios es obligatorio")
    void mensajeEsObligatorio() {
        assertEquals("El mensaje es obligatorio.", servicio.validar("Ana", "ana@devaula.pe", null).get("mensaje"));
        assertEquals("El mensaje es obligatorio.", servicio.validar("Ana", "ana@devaula.pe", "   ").get("mensaje"));
    }

    @Test
    @DisplayName("El mensaje de 9 caracteres se rechaza y el de 10 se acepta (valor límite)")
    void mensajeLimiteMinimo() {
        Map<String, String> conNueve = servicio.validar("Ana", "ana@devaula.pe", "123456789");
        assertEquals("El mensaje debe tener al menos 10 caracteres.", conNueve.get("mensaje"));

        assertTrue(servicio.validar("Ana", "ana@devaula.pe", "1234567890").isEmpty());
    }

    @Test
    @DisplayName("Los espacios extremos no cuentan para el mínimo del mensaje")
    void espaciosExtremosNoCuentan() {
        assertTrue(servicio.validar("Ana", "ana@devaula.pe", "   hola   ").containsKey("mensaje"));
        assertTrue(servicio.validar("Ana", "ana@devaula.pe", "   0123456789   ").isEmpty());
    }

    @Test
    @DisplayName("Varios errores se acumulan en orden nombre, correo y mensaje")
    void variosErroresSeAcumulan() {
        Map<String, String> errores = servicio.validar("", "correo-malo", "corto");

        assertEquals(List.of("nombre", "correo", "mensaje"), List.copyOf(errores.keySet()));
        assertFalse(servicio.esValido("", "correo-malo", "corto"));
    }
}
