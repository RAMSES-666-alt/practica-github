# Pruebas Selenium de DevAula

- `devaula.side`: proyecto para **Selenium IDE** (4 pruebas, 1 suite). Importar desde el IDE
  o abrir con `selenium-side-runner`:
  ```powershell
  npx selenium-side-runner selenium/devaula.side --base-url http://localhost:8080
  ```
- `NavegadorWebDriverTest` (en `src/test/java/.../webdriver/`): prueba **Selenium WebDriver**
  real en Chrome, Edge y Firefox en modo headless. Si un navegador no está instalado se omite.

## Excepciones frecuentes y cómo diagnosticarlas

| Excepción | Causa típica | Solución aplicada |
|-----------|--------------|-------------------|
| `NoSuchElementException` | El localizador no existe o cambió | Preferir `id`, `data-testid` o texto visible; esperar a que aparezca |
| `ElementClickInterceptedException` | Un elemento tapa al destino o está fuera de vista | Ventana 1280×900, `scrollIntoView` o navegación directa |
| `StaleElementReferenceException` | La página se recargó tras obtener el elemento | Volver a localizar el elemento con espera explícita (`WebDriverWait`) |
| `TimeoutException` | La condición esperada no se cumple a tiempo | Revisar URL, tiempos de espera y estado de la aplicación |

Evidencias: ejecutar `.\mvnw.cmd test` y revisar `target/surefire-reports/`.
