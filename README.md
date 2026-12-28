# API de Gestión de Turnos de Gimnasio

![Tests](https://github.com/mguzmannn/api-gym/actions/workflows/tests.yml/badge.svg)

API REST para que un gimnasio administre sus socios, sus clases y las reservas.
Controla que ninguna clase supere su cupo y calcula la penalización cuando un
socio cancela con poca anticipación.

## Tecnologías

- Java 21 y Spring Boot 4
- Spring Data JPA (Hibernate) y Bean Validation
- PostgreSQL 17 con Docker Compose, y H2 para desarrollo y tests
- Flyway para las migraciones de la base de datos
- Swagger (springdoc-openapi) para la documentación
- JUnit 5, Mockito y MockMvc para los tests
- GitHub Actions para ejecutar los tests en cada pull request

## Cómo ejecutarla

Necesitas Java 21 o superior.

```bash
git clone https://github.com/mguzmannn/api-gym.git
cd api-gym
./mvnw spring-boot:run
```

En Windows, usa `.\mvnw.cmd` en lugar de `./mvnw`.

Abre http://localhost:8080/swagger-ui.html para ver y probar los endpoints.
Usa una base H2 en memoria: los datos se borran al cerrar la aplicación.

### Con PostgreSQL

Necesitas Docker.

```bash
cp .env.example .env
docker compose up -d
./mvnw spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

## Reglas de negocio

- Una reserva nace **pendiente** y no ocupa cupo. El cupo se controla al
  **confirmarla**.
- Un socio no puede tener dos reservas vigentes (pendientes o confirmadas) para
  la misma clase. Si cancela, puede volver a reservar.
- Solo pueden reservar los socios activos, en clases activas que no hayan
  comenzado.
- No puede haber dos clases activas en el mismo horario de inicio con el mismo
  nombre o el mismo instructor.
- Los socios y las clases no se borran: se desactivan, para conservar el historial.

### Estados de una reserva

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE
    PENDIENTE --> CONFIRMADA: confirmar
    PENDIENTE --> CANCELADA: cancelar
    CONFIRMADA --> CANCELADA: cancelar
    CANCELADA --> [*]
```

### Penalización por cancelar

Solo se aplica a las reservas confirmadas. Cancelar una pendiente no tiene costo.

| Anticipación | Penalización |
|---|---|
| 24 horas o más | $0 |
| Entre 2 y 24 horas | $2000 |
| Menos de 2 horas | $5000 |

## Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/api/socios` | Registra un socio |
| GET | `/api/socios` | Lista los socios activos |
| GET | `/api/socios/{id}` | Busca un socio |
| PATCH | `/api/socios/{id}/baja` | Da de baja un socio |
| PATCH | `/api/socios/{id}/reactivacion` | Reactiva un socio |
| POST | `/api/clases` | Crea una clase |
| GET | `/api/clases` | Lista las próximas clases |
| GET | `/api/clases/{id}` | Busca una clase |
| PATCH | `/api/clases/{id}/desactivacion` | Desactiva una clase |
| PATCH | `/api/clases/{id}/activacion` | Activa una clase |
| POST | `/api/reservas` | Crea una reserva pendiente |
| GET | `/api/reservas?socioId={id}` | Lista las reservas de un socio |
| GET | `/api/reservas/{id}` | Busca una reserva |
| PATCH | `/api/reservas/{id}/confirmacion` | Confirma una reserva |
| PATCH | `/api/reservas/{id}/cancelacion` | Cancela una reserva y calcula la penalización |

Los errores usan el formato estándar `ProblemDetail`: 400 si los datos son
inválidos, 404 si el recurso no existe y 409 si se incumple una regla de negocio.
Por ejemplo, al confirmar una reserva en una clase llena:

```json
{
  "detail": "La clase no tiene cupo disponible",
  "status": 409,
  "title": "Conflict"
}
```

## Modelo de datos

```mermaid
erDiagram
    SOCIOS ||--o{ RESERVAS : realiza
    CLASES ||--o{ RESERVAS : recibe

    SOCIOS {
        uuid id PK
        varchar nombre
        varchar apellido
        varchar email UK
        varchar telefono
        varchar dni UK
        timestamp fecha_alta
        boolean activo
    }
    CLASES {
        uuid id PK
        varchar nombre
        varchar instructor
        timestamp fecha_hora_inicio
        integer duracion_minutos
        integer cupo_maximo
        boolean activa
    }
    RESERVAS {
        uuid id PK
        uuid id_socio FK
        uuid id_clase FK
        varchar estado
        timestamp fecha_creacion
        timestamp fecha_confirmacion
        timestamp fecha_cancelacion
        numeric penalizacion_aplicada
    }
```

## Decisiones técnicas

- **Bloqueo pesimista al confirmar:** si dos personas confirman a la vez el
  último lugar, la segunda espera a la primera. Así nunca se supera el cupo. Un
  test con varios hilos lo comprueba.
- **Patrón State en las reservas:** cada estado sabe qué cambios permite. Evita
  repetir condicionales y que una reserva cancelada vuelva a confirmarse.
- **Patrón Strategy en las penalizaciones:** cada tramo es una clase. Se puede
  agregar otro sin modificar la calculadora.
- **Flyway para crear las tablas:** cada cambio del esquema queda versionado en
  Git. Hibernate solo comprueba que las entidades coincidan con las tablas.
- **`Clock` inyectado:** los tests fijan la hora, así las reglas que dependen de
  la anticipación dan siempre el mismo resultado.

## Tests

```bash
./mvnw test
```

Hay tests unitarios de los servicios y las penalizaciones, de los repositorios
con H2, de los controllers con MockMvc y de concurrencia.

## Próximos pasos

- Frontend web
- Login y permisos con Spring Security
