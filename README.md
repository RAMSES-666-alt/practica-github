# DevAula · Academia web de cursos de programación

**DevAula** es una aplicación web ligera de una academia de cursos de programación
(Java, Spring Boot, testing y automatización de pruebas). Está pensada como proyecto
formativo de la unidad didáctica **Testing y Automatización de Pruebas Funcionales**
(IESTP «Manuel Núñez Butrón» – Juliaca, 2026-II) y reúne, en un solo repositorio,
la aplicación funcional y su batería de pruebas automatizadas.

> Esta es una versión independiente con identidad propia (**DevAula**): se cambió el
> nombre de la marca, la paleta de colores, el dominio/correo de contacto y los datos
> de las herramientas de prueba (Postman y Selenium), manteniendo la misma base
> técnica y funcional del proyecto.

---

## 1. Resumen del proyecto

DevAula simula una academia en línea donde un estudiante puede:

- Conocer la portada de la academia y ver los cursos destacados.
- Explorar un catálogo de **6 cursos** con buscador y filtros por nivel.
- Ver la ficha completa de cada curso (temario, instructor, duración, precio).
- Consultar la ruta de aprendizaje en 4 fases.
- Conocer la información institucional y al equipo docente.
- Enviar un formulario de contacto con validación en servidor.
- Gestionar una lista de tareas de estudio (crear, completar/reabrir y eliminar).

Además, la aplicación está preparada para demostrar distintas técnicas de prueba:
pruebas unitarias, mocks, pruebas de integración HTTP, pruebas basadas en datos,
base de datos en memoria, pruebas de API, Selenium IDE y Selenium WebDriver con
Page Object Model y ejecución cross-browser.

### Datos y persistencia

- Catálogo de **6 cursos** definido en memoria en `CursoRepository`.
- Tareas de estudio en memoria en `TareaRepository`.
- No requiere base de datos externa ni API REST separada.
- En las pruebas se usa **H2** en memoria con `JdbcTemplate`.

---

## 2. Tecnologías

| Capa | Tecnología |
|------|------------|
| Lenguaje | Java 21 |
| Framework web | Spring Boot 4.2.1 (Spring MVC + Thymeleaf) |
| Vistas | Thymeleaf + HTML semántico + CSS + JavaScript |
| Estilos | CSS propio con variables de tema (paleta verde azulado) |
| Pruebas | JUnit 5, Mockito, Spring Boot Test, Selenium WebDriver 4, H2, JdbcTemplate |
| Pruebas de API | Postman + Newman |
| Pruebas E2E | Selenium IDE (`selenium/devaula.side`) y Selenium WebDriver |
| Construcción | Maven Wrapper (`mvnw` / `mvnw.cmd`) |

---

## 3. Requisitos

- **JDK 21 o superior** (el proyecto compila con Java 21).
- Conexión a internet la primera vez que se ejecute Maven Wrapper (descarga
  dependencias y el propio Maven).
- Opcional: **Node.js/npm** para ejecutar Newman.
- Opcional: navegadores (Chrome, Edge o Firefox) para la prueba Selenium WebDriver.

---

## 4. Cómo ejecutar la aplicación

Desde la carpeta raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

Luego abrir:

**http://localhost:8080**

Para empaquetar y ejecutar el JAR:

```powershell
.\mvnw.cmd clean package
java -jar target\devaula-0.0.1-SNAPSHOT.jar
```

---

## 5. Cómo ejecutar las pruebas

### 5.1 Suite completa Java (JUnit 5)

```powershell
.\mvnw.cmd test
```

La suite incluye pruebas de contexto, humo HTTP, unitarias, Mockito, integración
HTTP, capa web/SEO, H2, pruebas basadas en datos y Selenium WebDriver.

Ejecutar una clase concreta:

```powershell
.\mvnw.cmd test -Dtest=CursoServiceTest
.\mvnw.cmd test -Dtest=NavegadorWebDriverTest
```

> `NavegadorWebDriverTest` abre Chrome, Edge o Firefox en modo headless usando
> Selenium Manager. Si un navegador no está instalado, se omite automáticamente.

### 5.2 Pruebas de API con Newman

Con la aplicación levantada en `http://localhost:8080`:

```powershell
npm install
npm run test:api
```

Esto ejecuta la colección `postman/DevAula.postman_collection.json`.

### 5.3 Selenium IDE

Importar en Selenium IDE o ejecutar con `selenium-side-runner` el archivo:

```text
selenium/devaula.side
```

Con la aplicación levantada:

```powershell
npx selenium-side-runner selenium/devaula.side --base-url http://localhost:8080
```

---

## 6. Rutas de la aplicación

| Ruta | Método | Qué hace |
|------|--------|----------|
| `/` | GET | Portada: hero, cursos destacados, franja de calidad y gestor de tareas |
| `/cursos` | GET | Catálogo con búsqueda (`q`) y filtro por nivel (`nivel`) |
| `/cursos/{id}` | GET | Ficha del curso; si no existe responde 404 con cursos sugeridos |
| `/ruta` | GET | Ruta de aprendizaje en 4 fases |
| `/acerca` | GET | Información institucional, metodología e instructores |
| `/contacto` | GET/POST | Formulario de contacto validado (nombre, correo y mensaje ≥ 10) |
| `/tareas` | POST | Crea una tarea de estudio (título obligatorio, máximo 80 caracteres) |
| `/tareas/{id}/completar` | POST | Alterna entre pendiente y completada |
| `/tareas/{id}/eliminar` | POST | Elimina una tarea |
| `/css/estilos.css?v=16` | GET | Hoja de estilos versionada |
| `/js/app.js?v=16` | GET | Scripts de interacción |
| `/robots.txt` | GET | Reglas de indexación |
| ruta desconocida | — | Página 404 personalizada |

---

## 7. Estructura del repositorio

```text
pom.xml                         Configuración Maven (Spring Boot 4.2.1, Java 21)
mvnw / mvnw.cmd / .mvn/         Maven Wrapper
package.json                    Script npm para Newman
src/main/java/pe/edu/iesptecnojuliaca/codelab/
  CodelabApplication.java       Punto de entrada Spring Boot
  config/GlobalModelAdvice.java Inyecta la versión de estilos en las vistas
  controller/                   Controladores web: portada, cursos, páginas,
                                contacto, tareas y manejo de errores 404
  exception/                    Excepciones de negocio
  model/                        Curso, FaseAprendizaje, Tarea
  repository/                   Repositorios en memoria
  service/                      Lógica de cursos, tareas y contacto
src/main/resources/
  application.properties        Configuración de la aplicación
  templates/
    fragmentos/layout.html      Cabecera, pie, tarjeta de curso, JSON-LD y scripts
    index.html                  Portada
    cursos.html                 Catálogo con buscador y filtros
    curso-detalle.html          Ficha del curso
    ruta.html                   Ruta de aprendizaje
    acerca.html                 Acerca de DevAula
    contacto.html               Formulario y preguntas frecuentes
    error/404.html, 500.html    Páginas de error
  static/
    css/estilos.css             Sistema visual completo
    js/app.js                   Menú móvil, inscripción, contador, foco, etc.
    favicon.svg, robots.txt     Recursos estáticos
src/test/java/.../              Pruebas JUnit 5, integración, H2, Selenium y POM
postman/DevAula.postman_collection.json   Colección de pruebas de API
selenium/devaula.side           Proyecto de Selenium IDE
selenium/README.md              Guía de excepciones frecuentes de Selenium
```

---

## 8. Personalización realizada (DevAula)

Los cambios respecto a la base original son intencionalmente acotados:

1. **Marca:** todas las referencias visibles a «CodeLab» pasaron a **DevAula**,
   incluida la cabecera, el pie, títulos, metadatos SEO/Open Graph, JSON-LD y textos.
2. **Identidad visual:** la paleta principal cambió de índigo a verde azulado
   (`--marca: #0f766e`), actualizando también el `theme-color`, el favicon y los
   degradados del CSS.
3. **Dominio y contacto:** `codelab.edu.pe` → `devaula.edu.pe` y el correo
   `hola@devaula.edu.pe`.
4. **Configuración:** nombre de la aplicación, `artifactId`/nombre Maven,
   `package.json` y la clave de versión de estilos se adaptaron a `devaula`.
5. **Herramientas de prueba:** la colección Postman se renombró a
   `DevAula.postman_collection.json`, el proyecto Selenium IDE a `devaula.side`
   y las aserciones que verifican la marca se actualizaron a DevAula.
6. **Estructura interna:** se conservó el paquete Java `codelab` para no romper
   imports, rutas ni pruebas; solo cambia la identidad visible del sitio.

---

## 9. Notas rápidas

- El formulario de contacto y la inscripción son **simulados**: no envían correos
  ni pagan nada; sirven para practicar validaciones y flujos PRG (Post/Redirect/Get).
- El proyecto incluye HTML accesible (enlaces de salto, `aria-*`, foco visible,
  estilos de impresión y respeto a `prefers-reduced-motion`).
- Para ver los reportes de pruebas revisar `target/surefire-reports/` después de
  ejecutar `.\mvnw.cmd test`.
