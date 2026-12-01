# CRM Personal

Aplicación de escritorio para gestión avanzada de contactos y expedientes personales, construida con **Java 21**, **Spring Boot** y **JavaFX**.

## Stack Tecnológico (según `pom.xml`)
- **Lenguaje y Core:** Java 21 · Spring Boot 3.2.5
- **Interfaz de Escritorio:** JavaFX 21 (`controls`, `fxml`, `swing`, `media`) · RichTextFX
- **Persistencia:** SQLite (`sqlite-jdbc`) · Spring Data JPA · Hibernate Community Dialects · Flyway Core
- **Seguridad y Validación:** Spring Security Crypto (BCrypt) · Spring Validation · OWASP Java HTML Sanitizer
- **Exportación:** Apache PDFBox 3 · Apache POI (OOXML)
- **Pruebas y Arquitectura:** Spring Boot Test · ArchUnit JUnit 5

## Estructura del Repositorio
- `src/` — Código fuente (lógica, persistencia y vistas JavaFX).
- `docs/` — Documentación del proyecto.
- `pom.xml` — Configuración Maven y dependencias.
