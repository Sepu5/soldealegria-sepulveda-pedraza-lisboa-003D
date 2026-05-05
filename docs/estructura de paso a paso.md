# Guía paso a paso - Estructura y Arquitectura del Proyecto Sol de Alegría

## Objetivo de esta guía

Este documento sirve como una guía práctica para construir el proyecto **Sol de Alegría** paso a paso.

La idea es usar esta guía durante el desarrollo para saber qué crear primero, cómo ordenar los microservicios, cómo configurar Supabase, cómo preparar el Gateway y cómo dejar todo listo para probar con Postman.

---

## Paso 1: Entender el proyecto que vamos a construir

El sistema será una aplicación web responsive para una empresa de eventos infantiles llamada **Sol de Alegría**.

El flujo principal será:

```text
Cliente solicita evento
        ↓
Selecciona pack, temática o minuta
        ↓
Sistema registra el evento
        ↓
Sistema genera una cotización
        ↓
Administrador revisa la solicitud
        ↓
Se asigna personal al evento
```

Para esta etapa nos enfocaremos en el backend con microservicios.

---

## Paso 2: Definir los microservicios principales

Primero construiremos 5 microservicios principales más un Gateway.

| Servicio | Puerto | Qué debe hacer |
|---|---:|---|
| `gateway-service` | `8080` | Recibir las peticiones y redirigirlas a cada microservicio |
| `cliente-service` | `8081` | Crear, listar, actualizar y eliminar clientes |
| `catalogo-service` | `8082` | Administrar productos, insumos, minutas, temáticas y packs |
| `evento-service` | `8083` | Registrar y administrar eventos solicitados por clientes |
| `cotizacion-service` | `8084` | Generar y administrar cotizaciones |
| `personal-service` | `8085` | Administrar personal y asignaciones a eventos |

---

## Paso 3: Crear la estructura base del repositorio

La estructura recomendada es:

```text
sol-de-alegria/
│
├── gateway-service/
├── cliente-service/
├── catalogo-service/
├── evento-service/
├── cotizacion-service/
├── personal-service/
│
├── frontend/
│
├── docs/
│   ├── estructura-arquitectura.md
│   ├── modelo-relacional-sol-de-alegria.md
│   ├── arquitectura-microservicios.md
│   └── endpoints-postman.md
│
└── README.md
```

Primero se pueden crear las carpetas principales y luego ir agregando los proyectos Spring Boot dentro de cada una.

---

## Paso 4: Crear los proyectos Spring Boot

Cada microservicio debe ser un proyecto Spring Boot independiente.

Dependencias recomendadas para los microservicios de dominio:

- Spring Web
- Spring Data JPA
- PostgreSQL Driver
- Bean Validation
- Lombok
- Spring Boot DevTools

Dependencias adicionales según el caso:

- WebClient u OpenFeign para comunicación entre microservicios.
- Spring Cloud Gateway para el `gateway-service`.

---

## Paso 5: Ordenar cada microservicio por capas

Cada microservicio debe seguir esta estructura:

```text
src/main/java/cl/soldealegria/nombre_servicio/
│
├── controller/
├── dto/
├── exception/
├── model/
├── repository/
├── service/
└── NombreServicioApplication.java
```

Uso de cada carpeta:

| Carpeta | Uso |
|---|---|
| `controller` | Recibe las solicitudes REST |
| `service` | Contiene la lógica de negocio |
| `repository` | Se conecta con la base de datos |
| `model` | Contiene las entidades JPA |
| `dto` | Define objetos de entrada y salida |
| `exception` | Maneja errores personalizados |

---

## Paso 6: Crear el proyecto en Supabase

En Supabase se debe crear un proyecto nuevo.

Luego se debe obtener la información de conexión:

- Host
- Puerto
- Nombre de base de datos
- Usuario
- Contraseña

Supabase utiliza PostgreSQL, por lo tanto Spring Boot se conecta usando JDBC.

---

## Paso 7: Crear los schemas en Supabase

Para mantener orden entre microservicios, se recomienda crear un schema por servicio.

Script sugerido:

```sql
create schema if not exists cliente_schema;
create schema if not exists catalogo_schema;
create schema if not exists evento_schema;
create schema if not exists cotizacion_schema;
create schema if not exists personal_schema;
```

Cada microservicio debería usar su propio schema.

---

## Paso 8: Crear primero las tablas principales

El orden recomendado para crear tablas es:

```text
1. cliente_schema.cliente
2. catalogo_schema.producto
3. catalogo_schema.insumo
4. catalogo_schema.minuta
5. catalogo_schema.tematica
6. catalogo_schema.minuta_producto
7. catalogo_schema.minuta_insumo
8. catalogo_schema.pack_servicio
9. evento_schema.evento
10. cotizacion_schema.cotizacion
11. cotizacion_schema.detalle_cotizacion
12. personal_schema.personal
13. personal_schema.asignacion_personal
```

Recomendación importante:

- Usar foreign keys dentro del mismo schema cuando corresponda.
- Evitar depender demasiado de foreign keys entre distintos microservicios.
- Cuando un servicio necesite validar datos de otro, hacerlo mediante comunicación REST.

Ejemplo:

```text
evento-service guarda id_cliente e id_pack.
Pero valida el cliente consultando cliente-service.
Y valida el pack consultando catalogo-service.
```

---

## Paso 9: Configurar la conexión de cada microservicio a Supabase

Ejemplo para `cliente-service`:

```properties
spring.application.name=cliente-service
server.port=8081

spring.datasource.url=jdbc:postgresql://HOST_SUPABASE:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD_SUPABASE

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.default_schema=cliente_schema
```

Cada servicio debe cambiar:

- `spring.application.name`
- `server.port`
- `spring.jpa.properties.hibernate.default_schema`

Ejemplo:

```text
cliente-service      → cliente_schema
catalogo-service     → catalogo_schema
evento-service       → evento_schema
cotizacion-service   → cotizacion_schema
personal-service     → personal_schema
```

---

## Paso 10: Crear las entidades JPA

Cada tabla debe tener una clase en la carpeta `model`.

Ejemplo de entidades por servicio:

### cliente-service

```text
Cliente
```

### catalogo-service

```text
Producto
Insumo
Minuta
MinutaProducto
MinutaInsumo
Tematica
PackServicio
```

### evento-service

```text
Evento
```

### cotizacion-service

```text
Cotizacion
DetalleCotizacion
```

### personal-service

```text
Personal
AsignacionPersonal
```

---

## Paso 11: Crear los repositorios

Cada entidad debe tener su repositorio usando `JpaRepository`.

Ejemplo:

```java
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
```

Esto permite tener CRUD básico sin escribir consultas manuales desde el inicio.

---

## Paso 12: Crear los servicios

En la capa `service` se debe colocar la lógica de negocio.

Ejemplos de lógica:

- Validar que un cliente exista antes de crear un evento.
- Validar que la fecha del evento no sea pasada.
- Validar que los valores de niños y adultos no sean negativos.
- Calcular el total de una cotización.
- Validar que el personal esté activo y disponible.
- Cambiar estados de eventos y cotizaciones.

---

## Paso 13: Crear los controladores REST

En la carpeta `controller` se deben crear los endpoints.

Cada controlador debe usar `ResponseEntity`.

Ejemplo de rutas esperadas:

```text
/api/clientes
/api/catalogo/productos
/api/catalogo/insumos
/api/catalogo/minutas
/api/catalogo/tematicas
/api/catalogo/packs
/api/eventos
/api/cotizaciones
/api/personal
```

---

## Paso 14: Agregar DTOs y validaciones

Se recomienda no recibir directamente las entidades en los controladores.

Usar DTOs como:

```text
ClienteRequest
ClienteResponse
EventoRequest
EventoResponse
CotizacionRequest
CotizacionResponse
```

Validaciones importantes:

- `@NotBlank`
- `@NotNull`
- `@Email`
- `@Min`
- `@PositiveOrZero`
- `@FutureOrPresent`

Ejemplo:

```java
@NotBlank
private String nombreCompleto;

@Email
private String email;

@PositiveOrZero
private Integer cantidadNinos;
```

---

## Paso 15: Agregar manejo de errores

Cada microservicio debería tener una carpeta `exception`.

Crear un manejador global:

```text
GlobalExceptionHandler
```

Errores que se deberían controlar:

- Recurso no encontrado.
- Datos inválidos.
- Error al comunicarse con otro microservicio.
- Error interno del servidor.

Ejemplos de códigos HTTP:

| Código | Uso |
|---|---|
| `200 OK` | Consulta exitosa |
| `201 Created` | Recurso creado |
| `400 Bad Request` | Datos inválidos |
| `404 Not Found` | Recurso no encontrado |
| `500 Internal Server Error` | Error interno |

---

## Paso 16: Agregar logs

Usar SLF4J para registrar eventos importantes.

Ejemplos:

- Cliente creado.
- Evento creado.
- Cotización generada.
- Personal asignado.
- Error al consultar otro microservicio.
- Validación fallida.

Ejemplo:

```java
private static final Logger log = LoggerFactory.getLogger(ClienteService.class);

log.info("Cliente creado correctamente con id {}", cliente.getIdCliente());
```

---

## Paso 17: Configurar comunicación entre microservicios

Se puede usar **WebClient** u **OpenFeign**.

Comunicación mínima recomendada:

| Servicio origen | Servicio destino | Motivo |
|---|---|---|
| `evento-service` | `cliente-service` | Validar cliente |
| `evento-service` | `catalogo-service` | Validar pack |
| `cotizacion-service` | `evento-service` | Obtener datos del evento |
| `cotizacion-service` | `catalogo-service` | Obtener precios |
| `cotizacion-service` | `personal-service` | Obtener costo de personal |
| `personal-service` | `evento-service` | Validar evento |

---

## Paso 18: Configurar el API Gateway

El Gateway debe redirigir las rutas hacia cada microservicio.

Ejemplo de `application.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: gateway-service
  cloud:
    gateway:
      routes:
        - id: cliente-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/clientes/**

        - id: catalogo-service
          uri: http://localhost:8082
          predicates:
            - Path=/api/catalogo/**

        - id: evento-service
          uri: http://localhost:8083
          predicates:
            - Path=/api/eventos/**

        - id: cotizacion-service
          uri: http://localhost:8084
          predicates:
            - Path=/api/cotizaciones/**

        - id: personal-service
          uri: http://localhost:8085
          predicates:
            - Path=/api/personal/**
```

---

## Paso 19: Probar cada microservicio de forma individual

Antes de probar por Gateway, probar cada servicio directamente.

Ejemplos:

```text
http://localhost:8081/api/clientes
http://localhost:8082/api/catalogo/productos
http://localhost:8083/api/eventos
http://localhost:8084/api/cotizaciones
http://localhost:8085/api/personal
```

---

## Paso 20: Probar todo desde el Gateway

Cuando todos los microservicios funcionen, probar desde:

```text
http://localhost:8080/api/clientes
http://localhost:8080/api/catalogo/productos
http://localhost:8080/api/eventos
http://localhost:8080/api/cotizaciones
http://localhost:8080/api/personal
```

---

## Paso 21: Crear colección de Postman

La colección de Postman debería incluir:

- Crear cliente.
- Listar clientes.
- Crear producto.
- Crear insumo.
- Crear minuta.
- Crear temática.
- Crear pack.
- Crear evento.
- Generar cotización.
- Crear personal.
- Asignar personal a evento.

Guardar la colección en:

```text
docs/postman/
```

o documentar los endpoints en:

```text
docs/endpoints-postman.md
```

---

## Paso 22: Preparar datos de prueba

Datos mínimos recomendados:

```text
1 cliente
2 productos
2 insumos
1 minuta
1 temática
1 pack
1 evento
1 cotización
2 personas operativas
1 asignación de personal
```

Esto permite demostrar el flujo completo.

---

## Paso 23: Preparar los commits en GitHub

Se recomienda hacer commits técnicos y claros.

Ejemplos:

```text
chore: crea estructura inicial del proyecto
feat: agrega cliente-service con CRUD básico
feat: configura conexión de cliente-service con Supabase
feat: agrega catalogo-service con entidades principales
feat: implementa evento-service y validaciones
feat: agrega cotizacion-service con cálculo de total
feat: configura gateway-service
docs: agrega modelo relacional y documentación técnica
```

Evitar commits como:

```text
cambios
avance
actualizacion
asdf
```

---

## Paso 24: Preparar la defensa técnica

Cada integrante debería poder explicar:

- Qué microservicio trabajó.
- Qué entidades creó.
- Qué endpoints implementó.
- Cómo se conecta a Supabase.
- Qué validaciones agregó.
- Qué errores controla.
- Cómo probó con Postman.
- Cómo se comunica su servicio con otros.
- Qué commits realizó.

---

## Paso 25: Checklist final antes de entregar

Antes de entregar, revisar:

```text
[ ] Cada microservicio compila.
[ ] Cada microservicio tiene puerto distinto.
[ ] Cada microservicio tiene conexión a Supabase.
[ ] Hay CRUD funcional.
[ ] Hay validaciones.
[ ] Hay manejo de errores.
[ ] Hay logs.
[ ] El Gateway redirige correctamente.
[ ] Hay comunicación entre microservicios.
[ ] Hay pruebas en Postman.
[ ] El README está actualizado.
[ ] La documentación está en docs/.
[ ] El modelo relacional está agregado.
[ ] Los commits son claros.
```

---

## Orden recomendado de trabajo

```text
1. Crear schemas y tablas en Supabase.
2. Crear cliente-service.
3. Crear catalogo-service.
4. Crear evento-service.
5. Crear personal-service.
6. Crear cotizacion-service.
7. Configurar comunicación entre servicios.
8. Configurar gateway-service.
9. Probar con Postman.
10. Completar documentación.
11. Preparar defensa.
```

---

## Nota para la siguiente etapa

Más adelante se podrán agregar estos microservicios:

```text
auth-service
notificacion-service
pdf-service
inventario-service
agenda-service
```

La arquitectura actual ya queda preparada para integrarlos sin cambiar completamente el proyecto.
