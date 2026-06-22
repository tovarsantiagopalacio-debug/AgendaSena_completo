# AgendaSENA

API REST para la gestión de reservas de ambientes de formación del SENA.

## Tecnologías

- Java 21
- Spring Boot 4.1
- Spring Data JPA
- H2 Database
- Lombok
- Bean Validation

## Cómo ejecutar

```bash
./mvnw spring-boot:run
```

La API se levanta en `http://localhost:8080`.

### Consola H2

Disponible en `http://localhost:8080/h2-console`

- **JDBC URL:** `jdbc:h2:mem:agendadb`
- **Usuario:** `sa`
- **Contraseña:** _(vacía)_

## Endpoints

### Ambientes

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/ambientes` | Registrar un ambiente |
| `GET` | `/api/ambientes` | Listar todos los ambientes |

### Reservas

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/reservas` | Crear una reserva (aplica las 7 reglas de negocio) |
| `PATCH` | `/api/reservas/{id}/cancelar` | Cancelar una reserva |
| `GET` | `/api/ambientes/{id}/reservas?fecha=YYYY-MM-DD` | Reservas activas de un ambiente en una fecha |

### Consultas y reportes

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/ambientes/disponibles?inicio=...&fin=...` | Ambientes libres en un rango de tiempo |
| `GET` | `/api/reportes/ocupacion?fecha=YYYY-MM-DD` | Horas reservadas y % de ocupación por ambiente |

## Reglas de negocio

1. **Sin cruces de horario:** no se permite solapar reservas activas en el mismo ambiente.
2. **Capacidad:** los aprendices no pueden exceder la capacidad del ambiente.
3. **Horario institucional:** reservas entre 6:00 y 22:00, duración de 1 a 4 horas.
4. **Ambientes inactivos:** no se pueden reservar.
5. **Límite por instructor:** máximo 3 reservas activas por instructor al día.
6. **Cancelación:** solo con al menos 2 horas de anticipación.
7. **No en el pasado:** la fecha de inicio debe ser posterior al momento actual.

## Códigos de error

| Código | Significado |
|--------|-------------|
| `201` | Recurso creado exitosamente |
| `200` | Operación exitosa |
| `400` | Regla de negocio violada o datos inválidos |
| `409` | Conflicto (solapamiento, límite de reservas) |
| `404` | Recurso no encontrado |
| `500` | Error interno del servidor |

## Estructura del proyecto

```
src/main/java/com/api/agenda/
├── entity/          # Entidades JPA: Ambiente, Instructor, Reserva
├── repository/      # Repositorios Spring Data JPA
├── dto/             # DTOs de entrada/salida
├── service/         # Lógica de negocio
├── controller/      # Controladores REST
├── exception/       # Excepciones personalizadas y manejo global
└── AgendaApplication.java
```

## Pruebas

El archivo `pruebas.http` contiene casos de prueba para todos los endpoints y reglas de negocio. Puede ejecutarse desde IntelliJ IDEA o VS Code con el plugin REST Client.

## Datos de prueba

Al iniciar se cargan automáticamente (`data.sql`):

- 6 ambientes (salas, laboratorios, auditorio)
- 4 instructores
- 5 reservas iniciales (incluyendo una cancelada)
