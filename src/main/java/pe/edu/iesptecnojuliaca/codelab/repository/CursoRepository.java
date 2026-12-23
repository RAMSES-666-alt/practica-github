package pe.edu.iesptecnojuliaca.codelab.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import pe.edu.iesptecnojuliaca.codelab.model.Curso;

/**
 * Repositorio en memoria del catálogo de cursos (semana 02: 6 cursos, 2 por nivel).
 */
@Repository
public class CursoRepository {

    private final List<Curso> cursos = List.of(
            new Curso(1, "java-desde-cero", "Java desde cero",
                    "Aprende las bases de Java con retos prácticos y tu primer proyecto en consola.",
                    "Un recorrido guiado por la sintaxis, la programación orientada a objetos y las colecciones de Java. Construirás una aplicación de consola funcional y sentarás las bases para escribir código limpio y comprobable.",
                    "Principiante", 20, 4.8, List.of("Java", "POO", "Fundamentos"), "Carlos Pérez", 0.0,
                    "Escribir programas en Java aplicando POO, colecciones y manejo de errores.",
                    List.of("Entorno, variables y tipos de datos", "Estructuras de control y métodos",
                            "Clases, objetos y herencia", "Colecciones y excepciones", "Proyecto integrador en consola")),
            new Curso(2, "spring-boot-en-practica", "Spring Boot en práctica",
                    "Construye APIs REST y aplicaciones web con Spring Boot y buenas prácticas.",
                    "Diseña servicios web listos para producción: inyección de dependencias, controladores, validación, persistencia y pruebas de integración con Spring Boot Test.",
                    "Intermedio", 30, 4.9, List.of("Java", "Spring Boot", "Backend"), "Ana Torres", 149.0,
                    "Desarrollar una aplicación web con Spring Boot, Thymeleaf y pruebas automatizadas.",
                    List.of("Spring Boot y configuración del proyecto", "Controladores y validación",
                            "Persistencia con Spring Data y SQL", "Pruebas de integración", "Despliegue básico")),
            new Curso(3, "testing-automatizacion-funcional", "Testing y automatización funcional",
                    "Diseña casos de prueba y automatiza flujos funcionales con herramientas profesionales.",
                    "Domina el proceso formal de pruebas: planificación, diseño de casos, criterios de aceptación y automatización con Postman, Selenium y TestNG.",
                    "Intermedio", 28, 4.7, List.of("Testing", "Selenium", "Calidad"), "Dayvis Farfán", 129.0,
                    "Diseñar y automatizar un plan de pruebas funcionales para una aplicación web.",
                    List.of("Fundamentos de QA, QC y testing", "Diseño de casos y camino básico",
                            "Pruebas de API con Postman", "Automatización E2E con Selenium", "Reportes e integración continua")),
            new Curso(4, "junit-5-mockito", "JUnit 5 y Mockito desde cero",
                    "Escribe pruebas unitarias confiables con JUnit 5, Mockito y el patrón Arrange-Act-Assert.",
                    "Aprende a aislar dependencias, cubrir caminos y validar excepciones con Mockito. Cada semana sumarás pruebas que documentan y protegen tu código.",
                    "Principiante", 18, 4.6, List.of("Java", "Testing", "JUnit"), "Luis Ramos", 89.0,
                    "Implementar pruebas unitarias con JUnit 5 y Mockito cubriendo caminos, límites y excepciones.",
                    List.of("Anotaciones y aserciones de JUnit 5", "Ciclo de vida y pruebas parametrizadas",
                            "Mockito: dobles de prueba", "Cobertura de código y caminos", "Buenas prácticas")),
            new Curso(5, "selenium-webdriver", "Selenium WebDriver profesional",
                    "Automatiza navegadores reales con Selenium 4: localizadores, esperas, POM y ejecución cross-browser.",
                    "Lleva tus pruebas funcionales al siguiente nivel con Selenium WebDriver 4. Trabaja con Chrome, Edge y Firefox, sincroniza esperas y organiza tu suite con Page Object Model.",
                    "Avanzado", 32, 4.8, List.of("Testing", "Selenium", "E2E"), "Dayvis Farfán", 159.0,
                    "Automatizar flujos E2E en varios navegadores con Selenium 4 y Page Object Model.",
                    List.of("Instalación y arquitectura de Selenium 4", "Localizadores CSS y XPath",
                            "Esperas explícitas y fluidas", "Manejo de excepciones y evidencias", "Page Object Model y modo headless")),
            new Curso(6, "patrones-automatizacion-pom", "Patrones de automatización con POM",
                    "Estructura suites mantenibles con Page Object Model, TestNG y pruebas basadas en datos.",
                    "Aplica patrones de diseño a la automatización: encapsula páginas, separa datos de la lógica, ejecuta suites con TestNG y documenta evidencias para la entrega final.",
                    "Avanzado", 26, 4.9, List.of("Testing", "Patrones", "TestNG"), "Rosa Quispe", 169.0,
                    "Diseñar una suite E2E mantenible con Page Object Model, TestNG y DataProvider.",
                    List.of("Page Object Model y Factory", "TestNG: anotaciones y XML",
                            "DataProvider y pruebas basadas en datos", "Estrategias de aislamiento", "Integración y reportes"))
    );

    public List<Curso> listar() {
        return cursos;
    }

    public Optional<Curso> buscarPorId(int id) {
        return cursos.stream()
                .filter(curso -> curso.getId() == id)
                .findFirst();
    }

    public Optional<Curso> buscarPorSlug(String slug) {
        return cursos.stream()
                .filter(curso -> curso.getSlug().equalsIgnoreCase(slug))
                .findFirst();
    }
}
