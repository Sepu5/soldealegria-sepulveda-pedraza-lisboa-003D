# Sol de Alegria Eventos

Proyecto backend hecho para la Evaluacion Parcial 2 de Desarrollo FullStack 1. La idea fue dejar una base funcional para gestionar eventos infantiles usando microservicios, CRUD REST, persistencia real en Supabase y un API Gateway para centralizar el acceso. La base de datos real que estamos usando es un poco mas amplia que la API de esta entrega, pero en esta version nos enfocamos en dejar bien resueltos los recursos principales que pedia la evaluacion.

## Integrantes

- Franco Sepulveda
- Camilo Pedraza
- Brandon Lisboa

## Que tiene implementado el proyecto

El sistema esta dividido en cinco microservicios principales y un `gateway-service`. Cada servicio trabaja sobre un recurso principal o un grupo de recursos relacionados. Aunque el modelo relacional en Supabase incluye tablas auxiliares y mas restricciones, en esta entrega dejamos activa la parte central del sistema.

| Servicio | Puerto | Recurso principal | Endpoint directo | Endpoint por gateway | Nota |
|---|---:|---|---|---|---|
| `cliente-service` | `8081` | `Cliente` | `http://localhost:8081/clientes` | `http://localhost:8080/api/clientes` | CRUD de clientes |
| `catalogo-service` | `8082` | `Producto`, `Insumo`, `Minuta`, `Tematica`, `PackServicio` | `http://localhost:8082/productos`<br>`http://localhost:8082/insumos`<br>`http://localhost:8082/minutas`<br>`http://localhost:8082/tematicas`<br>`http://localhost:8082/packs` | `http://localhost:8080/api/productos`<br>`http://localhost:8080/api/insumos`<br>`http://localhost:8080/api/minutas`<br>`http://localhost:8080/api/tematicas`<br>`http://localhost:8080/api/packs` | CRUD de catalogo |
| `evento-service` | `8083` | `Evento` | `http://localhost:8083/eventos` | `http://localhost:8080/api/eventos` | Valida clientes con `WebClient` antes de guardar |
| `cotizacion-service` | `8084` | `Cotizacion` | `http://localhost:8084/cotizaciones` | `http://localhost:8080/api/cotizaciones` | Valida eventos con `WebClient` y calcula el total |
| `personal-service` | `8085` | `Personal` | `http://localhost:8085/personal` | `http://localhost:8080/api/personal` | CRUD de personal operativo |
| `gateway-service` | `8080` | API Gateway | `http://localhost:8080/api/...` | `http://localhost:8080/api/...` | Centraliza el consumo de la API |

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

## Base de datos

Se usa PostgreSQL en Supabase. Todos los servicios ocupan la misma base, pero separados por schemas para mantener mejor el orden del proyecto:

- `cliente_schema`
- `catalogo_schema`
- `evento_schema`
- `cotizacion_schema`
- `personal_schema`

El script base de la estructura esta en:

- [docs/ESTRUCTURA_BASE_DATOS.sql](docs/ESTRUCTURA_BASE_DATOS.sql)

En la base real estamos trabajando con un modelo relacional mas completo, con relaciones, restricciones e indices pensados para sostener el flujo del negocio.

Recursos principales usados por la API activa de esta entrega:

- `cliente`
- `producto`
- `insumo`
- `minuta`
- `tematica`
- `pack_servicio`
- `evento`
- `cotizacion`
- `personal`

Tablas auxiliares que existen en el modelo relacional, pero que no forman parte de la API activa en esta version:

- `minuta_producto`
- `minuta_insumo`
- `detalle_cotizacion`
- `asignacion_personal`

La idea fue dejar estas tablas preparadas en la base para una etapa posterior, pero sin salirnos del alcance pedido para esta evaluacion.

## Estructura interna

Los microservicios siguen el patron:

```text
Controller -> Service -> Repository -> Model
```

- `Controller`: recibe las peticiones REST y retorna `ResponseEntity`.
- `Service`: concentra la logica de negocio, validaciones, logs y la comunicacion entre microservicios.
- `Repository`: acceso a datos usando `JpaRepository`.
- `Model`: entidades JPA mapeadas a la base de datos.

## Variables de entorno

Antes de levantar los servicios, en PowerShell hay que definir estas variables:

```powershell
$env:DB_URL='jdbc:postgresql://HOST_SUPABASE:5432/postgres?sslmode=require'
$env:DB_USER='postgres'
$env:DB_PASSWORD='TU_PASSWORD'
$env:CLIENTE_SERVICE_URL='http://localhost:8081'
$env:EVENTO_SERVICE_URL='http://localhost:8083'
```

No se deben subir credenciales reales al repositorio. Si se abre otra terminal, estas variables hay que cargarlas de nuevo en esa misma sesion.

## Orden recomendado de ejecucion

1. `cliente-service`
2. `catalogo-service`
3. `evento-service`
4. `cotizacion-service`
5. `personal-service`
6. `gateway-service`

## Compilacion

Para los cinco microservicios principales se puede usar su propio wrapper:

```powershell
cd cliente-service
.\mvnw.cmd clean install

cd ..\catalogo-service
.\mvnw.cmd clean install

cd ..\evento-service
.\mvnw.cmd clean install

cd ..\cotizacion-service
.\mvnw.cmd clean install

cd ..\personal-service
.\mvnw.cmd clean install
```

`gateway-service` no trae `mvnw.cmd`, asi que se compila con el wrapper de `cliente-service`:

```powershell
cd ..\gateway-service
..\cliente-service\mvnw.cmd -f pom.xml clean install
```

## Ejecucion

Lo mas comodo es levantar cada servicio en una terminal distinta para ir viendo los logs.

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

```powershell
cd gateway-service
..\cliente-service\mvnw.cmd -f pom.xml spring-boot:run
```

## CRUD disponible

Todos los recursos principales implementan este esquema:

```text
GET    /recurso
GET    /recurso/{id}
POST   /recurso
PUT    /recurso/{id}
DELETE /recurso/{id}
```

Esto aplica solo a los recursos principales expuestos por la API:

- `clientes`
- `productos`
- `insumos`
- `minutas`
- `tematicas`
- `packs`
- `eventos`
- `cotizaciones`
- `personal`

## Validaciones

Se usan validaciones con Bean Validation directamente en los modelos. Entre las anotaciones usadas estan:

- `@NotBlank`
- `@NotNull`
- `@Email`
- `@Positive`
- `@PositiveOrZero`

Con eso se controlan campos obligatorios, ids validos, emails con formato correcto y montos que no deben ser negativos. Algunas restricciones mas finas quedaron tambien respaldadas desde la base de datos real.

## Manejo de errores

El proyecto usa `@ControllerAdvice` para centralizar las respuestas de error y mantener un formato coherente entre servicios.

Codigos HTTP que se ocupan en la API:

- `200 OK`
- `201 Created`
- `204 No Content`
- `400 Bad Request`
- `404 Not Found`
- `503 Service Unavailable`
- `500 Internal Server Error`

## Logs

Se usan logs con SLF4J principalmente en la capa `Service`. Los dejamos para registrar:

- listados y busquedas por id
- creacion, actualizacion y eliminacion
- validaciones entre microservicios
- errores de comunicacion
- errores inesperados

## Reglas de negocio implementadas

1. No se puede crear un evento si el cliente asociado no existe.
2. No se puede actualizar un evento con un cliente inexistente.
3. No se puede crear una cotizacion si el evento asociado no existe.
4. No se puede actualizar una cotizacion con un evento inexistente.
5. El total de la cotizacion se calcula automaticamente con la formula `subtotal + costoTraslado + costoPersonal - descuento`.
6. Los montos no pueden ser negativos.
7. Los packs se relacionan con una minuta y una tematica.
8. Los estados validos de cotizacion son `PENDIENTE`, `APROBADA`, `RECHAZADA` y `VENCIDA`.

Ademas, en la base real hay algunos campos con valores cerrados. Un caso practico es `tipoPersonal`, donde para pruebas conviene usar valores compatibles con la BD como `ANIMADOR`, `CHEF`, `MOZO`, `COORDINADOR` o `APOYO`.

## Pruebas en Postman

Durante las pruebas se reviso:

- CRUD de clientes
- CRUD de catalogo
- CRUD de eventos
- CRUD de cotizaciones
- CRUD de personal
- consumo por rutas directas
- consumo por rutas del gateway
- validaciones con Bean Validation
- errores por ids inexistentes
- persistencia real en Supabase

Las pruebas de esta entrega se centraron en los recursos principales. No se levantaron endpoints separados para las tablas auxiliares del modelo relacional.

## Ejemplos JSON

Los siguientes ejemplos estan pensados para probar la API activa y para no chocar con las restricciones principales de la base actual.

Cliente:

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

Producto:

```json
{
  "nombre": "Mesa de dulces",
  "descripcion": "Mesa decorada con dulces y snacks",
  "categoria": "Decoracion",
  "precioUnitario": 85000,
  "activo": true
}
```

Insumo:

```json
{
  "nombre": "Globo metalico",
  "unidadMedida": "unidad",
  "costoUnitario": 2500,
  "activo": true
}
```

Minuta:

```json
{
  "nombre": "Minuta infantil clasica",
  "tipoMinuta": "INFANTIL",
  "precioBase": 65000,
  "activa": true
}
```

Tematica:

```json
{
  "nombre": "Superheroes",
  "descripcion": "Decoracion tematica de superheroes",
  "costoAdicional": 30000,
  "activa": true
}
```

PackServicio:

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

Evento:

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

Cotizacion:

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

Personal:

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

## Notas practicas

- Si se prueba varias veces contra Supabase, conviene cambiar correos para no chocar con registros anteriores.
- En `evento` y `cotizacion` hay que usar ids existentes.
- Si un id queda con saltos, no es un problema: PostgreSQL sigue avanzando la secuencia aunque un insert falle.
- El gateway centraliza la entrada, pero tambien se puede probar cada servicio por su ruta directa.
- Aunque la base real contempla mas tablas y restricciones, en esta entrega nos concentramos en los endpoints principales solicitados.

## Requisitos del repositorio

El repo deberia subir solo codigo fuente, configuracion y documentacion util. El `.gitignore` de la raiz ya deja fuera artefactos como `target/`, caches locales, archivos del IDE, logs y archivos temporales. Tambien es importante no subir credenciales reales ni datos sensibles.

## Consideraciones para una siguiente version

Esta version esta enfocada en la Experiencia 2 y en lo solicitado para la evaluacion. A futuro se podria seguir con:

- autenticacion y roles
- DTOs separados
- API para tablas auxiliares
- calculo mas avanzado de insumos y personal
- notificaciones
- generacion de PDF
- inventario en tiempo real
- agenda avanzada

## Resumen para defensa tecnica

El sistema esta dividido en cinco microservicios principales y un API Gateway. Cada microservicio tiene estructura Controller-Service-Repository, usa JPA para persistir datos en Supabase y expone endpoints REST con CRUD completo. Ademas, usamos validaciones con Bean Validation, logs con SLF4J y manejo centralizado de errores con ControllerAdvice. La comunicacion entre microservicios se hace con WebClient: evento-service valida clientes y cotizacion-service valida eventos antes de guardar informacion.
