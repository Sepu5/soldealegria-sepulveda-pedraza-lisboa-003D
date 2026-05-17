# Sol de Alegria Eventos

Backend desarrollado para la Evaluacion Parcial 2 de Desarrollo FullStack 1. El caso elegido fue una empresa de eventos infantiles que necesita ordenar clientes, catalogo de servicios, eventos, cotizaciones y personal operativo.

La solucion se trabajo con microservicios en Spring Boot, persistencia real en PostgreSQL/Supabase y un API Gateway para consumir todo desde una entrada comun. Para esta entrega dejamos implementados los servicios principales pedidos para la experiencia 2. La base de datos esta modelada con algunas tablas auxiliares que quedan preparadas para una version siguiente, aunque no todas tienen endpoints propios en esta etapa.

## Integrantes

- Franco Sepulveda
- Camilo Pedraza
- Brandon Lisboa

## Tecnologias usadas

- Java 21
- Spring Boot 3.5.14
- Spring Web
- Spring Data JPA
- Hibernate
- Bean Validation
- Spring WebFlux / WebClient
- Spring Cloud Gateway
- PostgreSQL / Supabase
- Maven
- Postman
- Git y GitHub
- SLF4J para logs

## Arquitectura de microservicios

El proyecto esta dividido en cinco microservicios principales y un gateway. Cada microservicio tiene su propio puerto y trabaja sobre una parte del dominio.

| Servicio | Puerto | Recurso principal | Endpoint directo | Endpoint por gateway |
|---|---:|---|---|---|
| `cliente-service` | `8081` | Clientes | `http://localhost:8081/clientes` | `http://localhost:8080/api/clientes` |
| `catalogo-service` | `8082` | Productos, insumos, minutas, tematicas y packs | `http://localhost:8082/productos` | `http://localhost:8080/api/productos` |
| `evento-service` | `8083` | Eventos | `http://localhost:8083/eventos` | `http://localhost:8080/api/eventos` |
| `cotizacion-service` | `8084` | Cotizaciones | `http://localhost:8084/cotizaciones` | `http://localhost:8080/api/cotizaciones` |
| `personal-service` | `8085` | Personal | `http://localhost:8085/personal` | `http://localhost:8080/api/personal` |
| `gateway-service` | `8080` | Entrada comun de la API | `http://localhost:8080/api/...` | `http://localhost:8080/api/...` |

Endpoints del catalogo:

```text
http://localhost:8082/productos      -> http://localhost:8080/api/productos
http://localhost:8082/insumos        -> http://localhost:8080/api/insumos
http://localhost:8082/minutas        -> http://localhost:8080/api/minutas
http://localhost:8082/tematicas      -> http://localhost:8080/api/tematicas
http://localhost:8082/packs          -> http://localhost:8080/api/packs
```

Flujo general:

```text
Postman
  -> gateway-service
      -> cliente-service
      -> catalogo-service
      -> evento-service
      -> cotizacion-service
      -> personal-service
```

Ademas, hay comunicacion entre microservicios usando `WebClient`:

- `evento-service` consulta a `cliente-service` antes de guardar o actualizar un evento.
- `cotizacion-service` consulta a `evento-service` antes de guardar o actualizar una cotizacion.

## Modelo relacional

La base de datos se hizo en PostgreSQL/Supabase. Se separo por schemas para que cada microservicio tenga su area mas ordenada:

- `cliente_schema`
- `catalogo_schema`
- `evento_schema`
- `cotizacion_schema`
- `personal_schema`

El script SQL esta en:

- [docs/ESTRUCTURA_BASE_DATOS.sql](docs/ESTRUCTURA_BASE_DATOS.sql)

Diagrama resumido del modelo relacional:

```mermaid
erDiagram
    CLIENTE {
        int id_cliente PK
        varchar nombre_completo
        varchar email
        varchar telefono
        varchar rut
        varchar comuna
        boolean activo
    }

    PRODUCTO {
        int id_producto PK
        varchar nombre
        varchar descripcion
        varchar categoria
        int precio_unitario
        boolean activo
    }

    INSUMO {
        int id_insumo PK
        varchar nombre
        varchar unidad_medida
        int costo_unitario
        boolean activo
    }

    MINUTA {
        int id_minuta PK
        varchar nombre
        varchar tipo_minuta
        int precio_base
        boolean activa
    }

    TEMATICA {
        int id_tematica PK
        varchar nombre
        varchar descripcion
        int costo_adicional
        boolean activa
    }

    MINUTA_PRODUCTO {
        int id_minuta_producto PK
        int id_minuta FK
        int id_producto FK
        int cantidad
    }

    MINUTA_INSUMO {
        int id_minuta_insumo PK
        int id_minuta FK
        int id_insumo FK
        decimal cantidad
    }

    PACK_SERVICIO {
        int id_pack PK
        int id_minuta FK
        int id_tematica FK
        varchar nombre
        varchar descripcion
        int precio_base
        boolean activo
    }

    EVENTO {
        int id_evento PK
        int id_cliente
        int id_pack
        date fecha_evento
        time hora_inicio
        int duracion_horas
        varchar direccion
        varchar comuna
        int cantidad_adultos
        int cantidad_ninos
        varchar restricciones_alimentarias
        varchar estado_evento
    }

    COTIZACION {
        int id_cotizacion PK
        int id_evento
        int id_cliente
        int subtotal
        int costo_traslado
        int costo_personal
        int descuento
        int total
        varchar estado_cotizacion
        timestamp fecha_generacion
    }

    DETALLE_COTIZACION {
        int id_detalle PK
        int id_cotizacion FK
        varchar tipo_item
        varchar nombre_item
        int cantidad
        int precio_unitario
        int subtotal
    }

    PERSONAL {
        int id_personal PK
        varchar nombre_completo
        varchar email
        varchar telefono
        varchar tipo_personal
        int tarifa_base
        boolean disponible
        boolean activo
    }

    ASIGNACION_PERSONAL {
        int id_asignacion PK
        int id_evento
        int id_personal FK
        varchar rol_asignado
        varchar estado_asignacion
    }

    MINUTA ||--o{ MINUTA_PRODUCTO : contiene
    PRODUCTO ||--o{ MINUTA_PRODUCTO : se_usa_en
    MINUTA ||--o{ MINUTA_INSUMO : requiere
    INSUMO ||--o{ MINUTA_INSUMO : se_usa_en
    MINUTA ||--o{ PACK_SERVICIO : forma
    TEMATICA ||--o{ PACK_SERVICIO : decora
    CLIENTE ||--o{ EVENTO : solicita
    PACK_SERVICIO ||--o{ EVENTO : se_contrata_en
    EVENTO ||--o{ COTIZACION : genera
    CLIENTE ||--o{ COTIZACION : recibe
    COTIZACION ||--o{ DETALLE_COTIZACION : detalla
    EVENTO ||--o{ ASIGNACION_PERSONAL : necesita
    PERSONAL ||--o{ ASIGNACION_PERSONAL : participa
```

Tablas con endpoint activo en esta entrega:

- `cliente`
- `producto`
- `insumo`
- `minuta`
- `tematica`
- `pack_servicio`
- `evento`
- `cotizacion`
- `personal`

Tablas que quedaron modeladas en la base, pero sin controlador propio por ahora:

- `minuta_producto`
- `minuta_insumo`
- `detalle_cotizacion`
- `asignacion_personal`

Como el proyecto esta separado en microservicios, algunas relaciones entre schemas se manejan guardando el id y validando desde la capa de servicio. Por ejemplo, `evento-service` valida el cliente con `WebClient`, y `cotizacion-service` valida el evento antes de guardar. Dentro del catalogo si quedaron relaciones directas con claves foraneas, como minuta, tematica y pack.

## Estructura interna del codigo

Los microservicios siguen una estructura simple:

```text
Controller -> Service -> Repository -> Model
```

- `Controller`: recibe las peticiones REST y responde con `ResponseEntity`.
- `Service`: concentra la logica de negocio, validaciones, calculos, logs y llamadas con `WebClient`.
- `Repository`: usa `JpaRepository` para acceder a la base de datos.
- `Model`: contiene las entidades JPA mapeadas a las tablas.

Esta separacion se dejo asi para que el proyecto sea mas facil de explicar, mantener y modificar durante la defensa.

## Variables de entorno

Antes de levantar los servicios hay que definir las variables de la base de datos. Se recomienda hacerlo en PowerShell y no subir claves reales al repositorio.

```powershell
$env:DB_URL='jdbc:postgresql://HOST_SUPABASE:5432/postgres?sslmode=require'
$env:DB_USER='postgres'
$env:DB_PASSWORD='TU_PASSWORD'
$env:CLIENTE_SERVICE_URL='http://localhost:8081'
$env:EVENTO_SERVICE_URL='http://localhost:8083'
```

Si se abre otra terminal, esas variables se deben volver a cargar en esa misma terminal antes de ejecutar el servicio.

## Ejecucion con Maven

Cada microservicio tiene su propio `pom.xml` con sus dependencias. En la mayoria se usa el wrapper `mvnw.cmd`, y en el gateway se reutiliza el wrapper de `cliente-service` porque ese modulo no trae uno propio.

Orden recomendado:

1. `cliente-service`
2. `catalogo-service`
3. `evento-service`
4. `cotizacion-service`
5. `personal-service`
6. `gateway-service`

Cada servicio queda corriendo en su terminal, por eso lo mas comodo es abrir una terminal por servicio.

```powershell
cd cliente-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd catalogo-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd evento-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd cotizacion-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd personal-service
.\mvnw.cmd spring-boot:run
```

El `gateway-service` no trae wrapper propio, asi que se ejecuta usando el wrapper de `cliente-service`:

```powershell
cd gateway-service
..\cliente-service\mvnw.cmd -f pom.xml spring-boot:run
```

Para compilar, se puede usar:

```powershell
.\mvnw.cmd clean install
```

En el gateway:

```powershell
..\cliente-service\mvnw.cmd -f pom.xml clean install
```

## CRUD disponible

Todos los recursos principales usan el mismo esquema:

```text
GET     /recurso
GET     /recurso/{id}
POST    /recurso
PUT     /recurso/{id}
DELETE  /recurso/{id}
```

Por gateway se usa `/api` antes del recurso:

```text
GET     http://localhost:8080/api/clientes
GET     http://localhost:8080/api/clientes/1
POST    http://localhost:8080/api/clientes
PUT     http://localhost:8080/api/clientes/1
DELETE  http://localhost:8080/api/clientes/1
```

Recursos disponibles por gateway:

```text
/api/clientes
/api/productos
/api/insumos
/api/minutas
/api/tematicas
/api/packs
/api/eventos
/api/cotizaciones
/api/personal
```

Las respuestas se entregan como JSON y los controladores usan `ResponseEntity` para devolver el codigo HTTP que corresponde.

## Reglas de negocio y validaciones

Reglas que se dejaron implementadas:

- No se puede crear o actualizar un evento si el cliente asociado no existe.
- No se puede crear o actualizar una cotizacion si el evento asociado no existe.
- El total de la cotizacion se calcula en el servicio con la formula `subtotal + costoTraslado + costoPersonal - descuento`.
- Los montos no pueden ser negativos.
- Los packs se relacionan con una minuta y una tematica.
- Algunos valores por defecto se completan automaticamente, por ejemplo `activo`, `disponible`, `estadoEvento`, `estadoCotizacion` y `fechaGeneracion`.

Validaciones usadas en las entidades:

- `@NotBlank`
- `@NotNull`
- `@Email`
- `@Positive`
- `@PositiveOrZero`

En esta version se validan entidades directamente. No se separaron DTOs porque para el alcance de la entrega se priorizo dejar los CRUD principales funcionando y faciles de probar.

## Manejo de errores y logs

Cada microservicio tiene manejo centralizado de errores con `@ControllerAdvice`. Las respuestas usan codigos HTTP segun el caso:

- `200 OK`
- `201 Created`
- `204 No Content`
- `400 Bad Request`
- `404 Not Found`
- `503 Service Unavailable`
- `500 Internal Server Error`

Tambien se agregaron logs con SLF4J en la capa de servicio para dejar trazabilidad de:

- listados y busquedas por id;
- creacion, actualizacion y eliminacion;
- validaciones entre microservicios;
- errores de comunicacion;
- errores inesperados.

## Pruebas en Postman

Para probar el flujo completo conviene seguir este orden:

1. Crear un cliente.
2. Crear una minuta.
3. Crear una tematica.
4. Crear un pack usando `idMinuta` e `idTematica`.
5. Crear un evento usando `idCliente` e `idPack`.
6. Crear una cotizacion usando `idEvento` e `idCliente`.
7. Crear personal.

### Cliente

```json
{
  "nombreCompleto": "Camila Rojas Soto",
  "email": "camila.rojas@email.com",
  "telefono": "+56911112222",
  "rut": "18.765.432-1",
  "comuna": "Maipu",
  "activo": true
}
```

### Producto

```json
{
  "nombre": "Mesa de dulces",
  "descripcion": "Mesa decorada con dulces y snacks",
  "categoria": "Decoracion",
  "precioUnitario": 85000,
  "activo": true
}
```

### Insumo

```json
{
  "nombre": "Globo metalico",
  "unidadMedida": "unidad",
  "costoUnitario": 2500,
  "activo": true
}
```

### Minuta

```json
{
  "nombre": "Minuta infantil clasica",
  "tipoMinuta": "INFANTIL",
  "precioBase": 65000,
  "activa": true
}
```

### Tematica

```json
{
  "nombre": "Superheroes",
  "descripcion": "Decoracion tematica de superheroes",
  "costoAdicional": 30000,
  "activa": true
}
```

### PackServicio

```json
{
  "idMinuta": 1,
  "idTematica": 1,
  "nombre": "Pack Fiesta Clasica",
  "descripcion": "Incluye minuta infantil y tematica base",
  "precioBase": 180000,
  "activo": true
}
```

### Evento

```json
{
  "idCliente": 1,
  "idPack": 1,
  "fechaEvento": "2026-06-20",
  "horaInicio": "15:00:00",
  "duracionHoras": 4,
  "direccion": "Av. Pajaritos 1234",
  "comuna": "Maipu",
  "cantidadAdultos": 25,
  "cantidadNinos": 18,
  "restriccionesAlimentarias": "Sin frutos secos",
  "estadoEvento": "PENDIENTE"
}
```

### Cotizacion

```json
{
  "idEvento": 1,
  "idCliente": 1,
  "subtotal": 250000,
  "costoTraslado": 15000,
  "costoPersonal": 60000,
  "descuento": 10000,
  "estadoCotizacion": "PENDIENTE"
}
```

### Personal

```json
{
  "nombreCompleto": "Marcela Fuentes Diaz",
  "email": "marcela.fuentes@email.com",
  "telefono": "+56933334444",
  "tipoPersonal": "ANIMADOR",
  "tarifaBase": 45000,
  "disponible": true,
  "activo": true
}
```

Notas para las pruebas:

- Si se prueba varias veces, conviene cambiar el correo del cliente para no chocar con el `UNIQUE`.
- En `evento` y `cotizacion` hay que usar ids que existan.
- Si un insert falla, PostgreSQL igual puede avanzar la secuencia del id. Eso es normal.
- El gateway sirve para probar todo desde `localhost:8080`, pero tambien se puede probar cada servicio directo por su puerto.

## GitHub y entrega

El repositorio contiene el codigo fuente, configuraciones y documentacion necesaria para ejecutar el proyecto. Se dejo un `.gitignore` para no subir carpetas generadas como `target/`, caches locales, archivos temporales, logs ni credenciales.

Para la entrega es importante no subir claves reales de Supabase ni datos sensibles. Las credenciales se deben cargar como variables de entorno en la maquina donde se ejecuten las pruebas.

## Notas para la defensa tecnica

Puntos que conviene tener claros para explicar:

- Que hace cada microservicio y en que puerto corre.
- Como funciona el patron `Controller -> Service -> Repository -> Model`.
- Como se conecta cada servicio a Supabase usando JPA/Hibernate.
- Como se usan los comandos Maven para ejecutar o compilar.
- Como se prueban los CRUD en Postman.
- Como funciona el gateway y por que permite centralizar el consumo.
- Como `evento-service` valida clientes con `WebClient`.
- Como `cotizacion-service` valida eventos y calcula el total.
- Donde estan las validaciones, errores y logs.
- Que tablas son parte de la API activa y cuales quedaron solo modeladas para una siguiente version.

## Mejoras futuras

Para una siguiente etapa se podria agregar:

- autenticacion y roles;
- DTOs separados para entrada y salida;
- endpoints para tablas auxiliares;
- calculo mas completo de insumos y personal;
- generacion de PDF para cotizaciones;
- agenda avanzada de eventos;
- notificaciones.
