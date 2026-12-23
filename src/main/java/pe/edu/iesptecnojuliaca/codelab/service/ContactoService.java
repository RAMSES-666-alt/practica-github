package pe.edu.iesptecnojuliaca.codelab.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

/**
 * Validación del formulario de contacto:
 *  - nombre obligatorio,
 *  - correo obligatorio con formato válido,
 *  - mensaje obligatorio de al menos 10 caracteres.
 * Devuelve un mapa campo → mensaje de error (vacío si todo es válido).
 */
@Service
public class ContactoService {

    public static final int MENSAJE_MINIMO = 10;

    private static final Pattern CORREO_VALIDO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Map<String, String> validar(String nombre, String correo, String mensaje) {
        Map<String, String> errores = new LinkedHashMap<>();

        if (nombre == null || nombre.isBlank()) {
            errores.put("nombre", "El nombre es obligatorio.");
        }

        String correoLimpio = correo == null ? "" : correo.trim();
        if (correoLimpio.isEmpty()) {
            errores.put("correo", "El correo electrónico es obligatorio.");
        } else if (!CORREO_VALIDO.matcher(correoLimpio).matches()) {
            errores.put("correo", "Ingresa un correo electrónico válido (ejemplo: nombre@dominio.com).");
        }

        String mensajeLimpio = mensaje == null ? "" : mensaje.trim();
        if (mensajeLimpio.isEmpty()) {
            errores.put("mensaje", "El mensaje es obligatorio.");
        } else if (mensajeLimpio.length() < MENSAJE_MINIMO) {
            errores.put("mensaje", "El mensaje debe tener al menos " + MENSAJE_MINIMO + " caracteres.");
        }

        return errores;
    }

    public boolean esValido(String nombre, String correo, String mensaje) {
        return validar(nombre, correo, mensaje).isEmpty();
    }
}
