# Sol de Alegria Eventos

Backend desarrollado para la Evaluacion Parcial 3 de Desarrollo FullStack I. El proyecto representa una empresa de eventos en general, relacionada con soldealegria.cl, y organiza su operacion mediante microservicios Spring Boot, API Gateway, autenticacion por token, documentacion Swagger/OpenAPI, pruebas con JUnit y Mockito, y base de datos MySQL/MariaDB.

## Integrantes

- Franco Sepulveda
- Camilo Pedraza
- Brandon Lisboa

## Planificacion

Para dejar registrado el reparto de tareas entre los integrantes, armamos un tablero en GitHub Projects con lo que hizo cada uno:

https://github.com/users/Sepu5/projects/2

## Tecnologias usadas

- Java 21
- Spring Boot 3.5.14
- Spring Web
- Spring Data JPA
- Hibernate
- Bean Validation
- Spring WebFlux / WebClient
- Spring Cloud Gateway
- Spring Security
- JWT con `jjwt`
- Spring HATEOAS
- Swagger / OpenAPI con `springdoc-openapi`
- JUnit 5 y Mockito
- MySQL / MariaDB con XAMPP
- Maven
- Postman
- Git y GitHub
- SLF4J para logs

## Arquitectura de microservicios

El proyecto queda organizado en 10 microservicios backend mas un API Gateway. Cada servicio mantiene su propia base de datos y expone rutas versionadas bajo `/api/v1`.

| Servicio | Puerto | Base de datos | Recurso principal |
|---|---:|---|---|
| `cliente-service` | `8081` | `cliente_db` | Clientes |
| `catalogo-service` | `8082` | `catalogo_db` | Productos, insumos, minutas, tematicas y packs |
| `evento-service` | `8083` | `evento_db` | Eventos |
| `cotizacion-service` | `8084` | `cotizacion_db` | Cotizaciones |
| `personal-service` | `8085` | `personal_db` | Personal y asignaciones |
| `auth-service` | `8086` | `auth_db` | Registro, login y JWT |
| `notificacion-service` | `8087` | `notificacion_db` | Notificaciones |
| `pdf-service` | `8088` | `pdf_db` | Documentos PDF |
| `inventario-service` | `8089` | `inventario_db` | Inventario |
| `agenda-service` | `8090` | `agenda_db` | Agendas |
| `gateway-service` | `8080` | No aplica | Entrada comun |

## Rutas principales por Gateway

```text
http://localhost:8080/api/v1/clientes
http://localhost:8080/api/v1/productos
http://localhost:8080/api/v1/insumos
http://localhost:8080/api/v1/minutas
http://localhost:8080/api/v1/tematicas
http://localhost:8080/api/v1/packs
http://localhost:8080/api/v1/eventos
http://localhost:8080/api/v1/cotizaciones
http://localhost:8080/api/v1/personal
http://localhost:8080/api/v1/asignaciones
http://localhost:8080/api/v1/auth
http://localhost:8080/api/v1/notificaciones
http://localhost:8080/api/v1/pdf
http://localhost:8080/api/v1/inventario
http://localhost:8080/api/v1/agendas
```

Los recursos CRUD usan esta estructura general:

```text
GET     /api/v1/recurso
GET     /api/v1/recurso/{id}
POST    /api/v1/recurso
PUT     /api/v1/recurso/{id}
DELETE  /api/v1/recurso/{id}
```

## Autenticacion

`auth-service` permite registrar usuarios e iniciar sesion. Cuando el login es correcto, el servicio genera un token JWT con el correo y el rol del usuario. Luego el API Gateway valida ese token y revisa el rol antes de permitir el acceso a las rutas principales del sistema.

```text
POST http://localhost:8080/api/v1/auth/registrar
POST http://localhost:8080/api/v1/auth/login
GET  http://localhost:8080/api/v1/auth/usuarios
GET  http://localhost:8080/api/v1/auth/usuarios/{id}
```

Usuarios de prueba incluidos en los datos demo:

```text
correo: admin@soldealegria.cl
password: admin123
rol: ADMIN

correo: juan@test.com
password: admin123
rol: CLIENTE

correo: pedro@test.com
password: admin123
rol: TRABAJADOR
```

Ejemplo de login:

```json
{
  "correo": "admin@soldealegria.cl",
  "password": "admin123"
}
```

La respuesta contiene el token, el tipo `Bearer`, el correo y el rol.

Las rutas principales pasan por el API Gateway y quedan protegidas con el token JWT. Para probarlas se debe enviar el header:

```text
Authorization: Bearer token_generado
```

En este proyecto, `auth-service` genera el token y `gateway-service` lo valida para acceder a las rutas protegidas. El gateway tambien lee el rol del token y envia a los microservicios los headers internos `X-User-Correo` y `X-User-Rol`, usados para filtrar datos propios en cliente, evento y personal.

Permisos implementados:

| Rol | Permisos principales |
|---|---|
| `ADMIN` | Acceso completo a todos los recursos. |
| `CLIENTE` | Puede ver catalogo, crear/ver/actualizar su perfil y crear/ver sus propios eventos. |
| `TRABAJADOR` | Puede ver su perfil de personal y sus asignaciones/eventos asignados. |

El registro publico crea usuarios con rol `CLIENTE` por defecto. Los roles `ADMIN` y `TRABAJADOR` se cargan desde los datos demo o se administran directamente en la base de datos para esta version del proyecto.

## Swagger / OpenAPI

Cada microservicio expone su documentacion con Swagger/OpenAPI. Tambien se configuro el gateway para consultar esas documentaciones desde una ruta comun.

```text
http://localhost:8080/swagger-ui.html
http://localhost:8080/api/v1/clientes/v3/api-docs
http://localhost:8080/api/v1/catalogo/v3/api-docs
http://localhost:8080/api/v1/eventos/v3/api-docs
http://localhost:8080/api/v1/cotizaciones/v3/api-docs
http://localhost:8080/api/v1/personal/v3/api-docs
http://localhost:8080/api/v1/auth/v3/api-docs
http://localhost:8080/api/v1/notificaciones/v3/api-docs
http://localhost:8080/api/v1/pdf/v3/api-docs
http://localhost:8080/api/v1/inventario/v3/api-docs
http://localhost:8080/api/v1/agendas/v3/api-docs
```

Las rutas `v3/api-docs` muestran la documentacion en formato JSON. Swagger UI usa esa informacion para mostrar las rutas, parametros, cuerpos JSON y respuestas esperadas de cada servicio.

Para probar rutas protegidas desde Postman o Swagger UI, primero se obtiene el token con el login. Luego se envia en el header `Authorization` con el formato `Bearer token_generado`.

## Comunicacion entre microservicios

La comunicacion interna se implementa con `WebClient` desde la capa de servicio:

- `evento-service` valida clientes en `cliente-service` y packs en `catalogo-service`.
- `cotizacion-service` valida eventos en `evento-service`.
- `notificacion-service` consulta cotizaciones y clientes para crear mensajes.
- `inventario-service` valida insumos en `catalogo-service`.
- `personal-service` consulta eventos para enriquecer asignaciones de personal.

## Base de datos

El proyecto usa MySQL/MariaDB. Antes de levantar los servicios se debe iniciar XAMPP y activar MySQL.

Los archivos SQL estan en:

```text
docs/ESTRUCTURA_BASE_DATOS.sql
docs/db_soldealegria.sql
```

Primero se ejecuta `ESTRUCTURA_BASE_DATOS.sql`, que elimina y crea nuevamente las bases de datos y tablas. Despues se ejecuta `db_soldealegria.sql`, que solo carga datos de prueba.

Los datos de prueba incluyen clientes, catalogo, eventos, cotizaciones, inventario, agenda y usuarios demo. Las contrasenas de los usuarios se guardan en formato BCrypt, igual que cuando se registra un usuario desde la API.

## Ejecucion local

Ejecutar cada microservicio en una terminal independiente. Orden recomendado:

1. `cliente-service`
2. `catalogo-service`
3. `evento-service`
4. `cotizacion-service`
5. `personal-service`
6. `auth-service`
7. `notificacion-service`
8. `pdf-service`
9. `inventario-service`
10. `agenda-service`
11. `gateway-service`

Ejemplo:

```powershell
cd cliente-service
.\mvnw.cmd spring-boot:run
```

Para el gateway:

```powershell
cd gateway-service
.\mvnw.cmd spring-boot:run
```

Si el wrapper no toma Java 21 en Windows, se puede definir `JAVA_HOME` antes de ejecutar Maven:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

El proyecto se ejecuta de forma local; no incluye despliegue remoto. Los endpoints se prueban con Swagger UI o Postman.

## Pruebas

El proyecto incluye pruebas con JUnit 5 y Mockito para servicios principales. Tambien hay pruebas de contexto Spring Boot para verificar el arranque basico de los microservicios.

Las pruebas usan un perfil `test` con base de datos H2 en memoria. Por eso, para ejecutar `test` no es necesario tener MySQL o XAMPP iniciado.

Para ejecutar pruebas por microservicio:

```powershell
cd cliente-service
.\mvnw.cmd test
```

Servicios con pruebas unitarias de capa service:

- `cliente-service`
- `catalogo-service`
- `cotizacion-service`
- `inventario-service`
- `notificacion-service`
- `personal-service`
- `auth-service`
- `evento-service`
- `agenda-service`
- `pdf-service`

Para probar la ejecucion real del sistema se debe usar MySQL/MariaDB, porque los servicios principales usan las bases configuradas en `application.properties`.

## Ejemplos de cuerpos JSON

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

## Estructura por capas

Los microservicios mantienen la estructura:

```text
Controller -> Service -> Repository -> Model
```

- `Controller`: recibe peticiones REST y define respuestas HTTP.
- `Service`: contiene reglas de negocio, validaciones, calculos, logs y comunicacion remota.
- `Repository`: usa `JpaRepository` para acceso a datos.
- `Model`: define entidades JPA y validaciones de dominio.

Asi cada capa hace solo lo suyo y el codigo queda mas ordenado.
