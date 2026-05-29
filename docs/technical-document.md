# Documento tecnico - SICAE

## Objetivo

SICAE implementa una solucion distribuida para controlar el acceso de vehiculos a un estacionamiento privado. El sistema separa responsabilidades por dominio: autenticacion, usuarios, vehiculos y estacionamiento.

## Arquitectura

```mermaid
flowchart LR
  C[Cliente REST/Postman] --> A[AuthService Java]
  C --> U[UserService Java]
  C --> V[VehicleService Java]
  C --> P[ParkingService Java]
  A -->|REST interno| U
  P -->|REST interno| U
  P -->|REST interno| V
  U --> PU[(PostgreSQL usuarios)]
  V --> MV[(MySQL vehiculos)]
  P --> MP[(MySQL estacionamiento)]
```

## Capas internas

Cada microservicio esta organizado en capas:

- Controller: expone endpoints REST y recibe solicitudes.
- Service: concentra reglas de negocio y validaciones.
- Repository/Mapper: administra la persistencia en la base de datos del dominio.

## Seguridad

- `AuthService` autentica contra `UserService` mediante un endpoint interno protegido con `X-Internal-Token`.
- Las contrasenas de usuarios creados por API se almacenan con BCrypt.
- `AuthService` emite JWT firmados con HS256.
- Los servicios de usuario, vehiculo y estacionamiento validan `Authorization: Bearer <token>`.
- Las llamadas internas entre microservicios usan `X-Internal-Token`.

## Bases de datos

- PostgreSQL `sicae_users`: usuarios, roles, tipos de usuario y programas educativos.
- MySQL `sicae_vehicles`: marcas, modelos y vehiculos.
- MySQL `sicae_parking`: espacios y movimientos de estacionamiento.

No existen llaves foraneas fisicas entre dominios. La consistencia entre dominios se valida por comunicacion REST.

## Flujo de demostracion

1. Iniciar sesion con `admin/admin123` en `POST /api/auth/login`.
2. Registrar un usuario con `POST /api/users`.
3. Registrar un vehiculo para ese usuario con `POST /api/vehicles`.
4. Registrar entrada en `POST /api/parking/movements/entry`.
5. Consultar espacios en `GET /api/parking/spaces`.
6. Registrar salida con `PATCH /api/parking/movements/{id}/exit`.
7. Consultar historial con `GET /api/parking/movements`.

## Endpoints principales

| Servicio | Metodo | Endpoint | Uso |
| --- | --- | --- | --- |
| AuthService | POST | `/api/auth/login` | Autenticar usuario y obtener JWT |
| UserService | POST | `/api/users` | Registrar usuario, solo administrador |
| UserService | PUT | `/api/users/{idUsuario}` | Editar datos permitidos de usuario |
| UserService | GET | `/api/users/{idUsuario}` | Ver perfil completo |
| UserService | PATCH | `/api/users/{idUsuario}/status` | Activar o inactivar usuario |
| VehicleService | GET | `/api/vehicles?idUsuario=...` | Buscar vehiculos por usuario |
| VehicleService | POST | `/api/vehicles` | Registrar vehiculo |
| VehicleService | PUT | `/api/vehicles/{idVehiculo}` | Editar vehiculo |
| VehicleService | PATCH | `/api/vehicles/{idVehiculo}/status` | Activar o inactivar vehiculo |
| VehicleService | GET | `/api/catalogs/brands` | Consultar marcas |
| VehicleService | GET | `/api/catalogs/models` | Consultar modelos |
| ParkingService | POST | `/api/parking/movements/entry` | Registrar entrada |
| ParkingService | PATCH | `/api/parking/movements/{idMovimiento}/exit` | Registrar salida y calcular costo |
| ParkingService | GET | `/api/parking/spaces` | Consultar espacios |
| ParkingService | GET | `/api/parking/movements` | Consultar historial |

## Reglas cubiertas

- Autenticacion obligatoria mediante JWT para servicios de dominio.
- Autorizacion de administrador para registrar usuarios y cambiar estatus de usuarios.
- Validacion de campos obligatorios y formatos principales.
- Prevencion de usuarios duplicados por username/correo.
- Prevencion de vehiculos duplicados por placa.
- Maximo de 4 vehiculos activos por usuario.
- Maximo de 2 vehiculos dentro del estacionamiento por usuario.
- Entrada solo para usuario activo, vehiculo activo y asociacion valida usuario/vehiculo.
- Salida solo para movimiento abierto y asociacion valida.
- Calculo de minutos estacionado, horas cobradas y costo total.
- Baja logica mediante campo `activo`.

## Despliegue

Todos los microservicios estan implementados con Java 17, Maven y Spring Boot. Los servicios de vehiculos y estacionamiento siguen de cerca el estilo de proyectos NetBeans usado en los ejemplos `ms-catalogo` y `ms-ventas`: paquetes `uv.listi.ms_*`, controladores REST, DTO/POJO, capa de servicio y capa repository/mapper.

El archivo `docker-compose.yml` simula los tres servidores solicitados:

- Servidor 1: AuthService, UserService y PostgreSQL de usuarios.
- Servidor 2: VehicleService y MySQL de vehiculos.
- Servidor 3: ParkingService y MySQL de estacionamiento.

Comando:

```bash
docker compose up --build
```
