# SICAE - Sistema de Control de Acceso de Estacionamiento

Prototipo local de referencia para un sistema distribuido de control de acceso de estacionamiento basado en microservicios orientados al dominio.

## Servicios

| Servicio | Tecnologia | Puerto | Base de datos |
| --- | --- | --- | --- |
| AuthService | Java 17, Spring Boot | 8080 | Consume UserService |
| UserService | Java 17, Spring Boot, MyBatis | 8081 | PostgreSQL |
| VehicleService | Java 17, Spring Boot, MyBatis | 8082 | MySQL 8 |
| ParkingService | Java 17, Spring Boot, MyBatis | 8083 | MySQL 8 |

## Ejecucion rapida

1. Copia `.env.example` a `.env` si quieres cambiar secretos o puertos.
2. Levanta todo:

```bash
docker compose up --build
```

3. Inicia sesion con el usuario semilla:

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "usuario": "admin",
  "contrasena": "admin123"
}
```

4. Usa el token `Bearer` recibido para consumir los otros servicios.

## UI de pruebas

La UI de pruebas queda disponible dentro del mismo `docker compose`:

```bash
docker compose up --build -d
```

Abre:

```text
http://localhost:8090
```

Desde esa pantalla puedes verificar servicios, iniciar sesion, registrar usuario, registrar vehiculo, registrar entrada/salida, consultar espacios y consultar historial.

## Entregables incluidos

- Codigo fuente de 4 microservicios: `services/auth-service`, `services/user-service`, `services/vehicle-service`, `services/parking-service`.
- Scripts de bases de datos en `database/`.
- Dockerfiles y `docker-compose.yml`.
- UI de pruebas en `test-ui/`.
- Coleccion Postman en `postman/SICAE.postman_collection.json`.
- Documento tecnico en `docs/technical-document.md`.

## Credenciales de prueba

| Usuario | Password | Rol |
| --- | --- | --- |
| admin | admin123 | ADMINISTRADOR |

El `user-service` convierte la contrasena semilla a BCrypt durante el arranque si detecta que aun esta en formato temporal.
