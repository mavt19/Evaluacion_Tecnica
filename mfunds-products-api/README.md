# API de productos

API reactiva construida con Java 17, Spring Boot, WebFlux, R2DBC y H2.

## Requisitos

- JDK 17
- Conexión a internet para descargar dependencias

## Ejecutar y probar

```bash
./gradlew bootRun
./gradlew build
```

La API queda disponible en `http://localhost:8080`. Los datos se guardan en memoria y se reinician al detenerla.

## Documentación

El contrato OpenAPI y la colección de Postman están en la carpeta [`docs`](../docs).

