# CRM Personal

Aplicación de escritorio para gestionar contactos y expedientes personales. Funciona en local: los datos se guardan en tu equipo, en `~/.crm-personal`.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?logo=springboot&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-1F6FEB)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite&logoColor=white)

## Funcionalidades

- Gestión de contactos con etiquetas jerárquicas y campos dinámicos.
- Línea de tiempo de notas y archivos multimedia por contacto.
- Exportación a PDF e importación desde Excel.
- Acceso protegido con contraseña (hash BCrypt) y sanitización del HTML que ingresa el usuario.
- Migraciones de base de datos versionadas con Flyway.

## Stack

| Área | Tecnología |
|---|---|
| Lenguaje y núcleo | Java 21, Spring Boot 3.2.5 |
| Interfaz | JavaFX 21 (`controls`, `fxml`, `swing`, `media`), RichTextFX |
| Persistencia | SQLite, Spring Data JPA, Hibernate Community Dialects, Flyway |
| Seguridad | Spring Security Crypto (BCrypt), OWASP Java HTML Sanitizer |
| Exportación e importación | Apache PDFBox 3, Apache POI (OOXML) |
| Pruebas | Spring Boot Test, ArchUnit (JUnit 5) |

## Arquitectura

El diseño sigue el estilo de **puertos y adaptadores** (hexagonal) con cuatro capas: `domain`, `application`, `infrastructure` y `presentation`. La regla central es que `domain` no dependa de Spring, JPA ni JavaFX. ArchUnit está en las dependencias de prueba para poder verificar este tipo de reglas.

El diseño objetivo completo está en [docs/arquitectura-hexagonal.md](docs/arquitectura-hexagonal.md).

## Estructura

```text
src/     Código (lógica, persistencia y vistas JavaFX/FXML)
docs/    Documentación de arquitectura
pom.xml  Configuración Maven
```

## Compilar

Requiere Java 21 y Maven.

```bash
mvn clean verify
```
