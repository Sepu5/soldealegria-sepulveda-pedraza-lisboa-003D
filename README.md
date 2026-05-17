# Sol de Alegria Eventos

Este proyecto es el backend de una aplicacion para gestionar eventos infantiles. La idea en esta version fue dejar una entrega simple, clara y funcional para la evaluacion: microservicios separados, CRUD completo, persistencia real en PostgreSQL/Supabase y un gateway para exponer la API.

## Integrantes

- Franco Sepulveda
- Camilo Pedraza
- Brandon Lisboa

## Alcance de esta entrega

En esta etapa dejamos activos solo los recursos principales del sistema:

| Servicio | Puerto | Recurso |
|---|---:|---|
| `cliente-service` | `8081` | `Cliente` |
| `catalogo-service` | `8082` | `Producto`, `Insumo`, `Minuta`, `Tematica`, `PackServicio` |
| `evento-service` | `8083` | `Evento` |
| `cotizacion-service` | `8084` | `Cotizacion` |
| `personal-service` | `8085` | `Personal` |
| `gateway-service` | `8080` | Punto de entrada de la API |

Lo que se busco en esta version fue:

- mantener el patron `Controller -> Service -> Repository`
- exponer CRUD REST completo
- usar validaciones con Bean Validation
- manejar errores de forma centralizada con `@ControllerAdvice`
- dejar logs simples con SLF4J
- validar referencias entre microservicios con `WebClient`

## Base de datos

Todos los servicios usan la misma base en PostgreSQL/Supabase, separados por schema:

- `cliente_schema`
- `catalogo_schema`
- `evento_schema`
- `cotizacion_schema`
- `personal_schema`

Script base:

- [docs/ESTRUCTURA_BASE_DATOS.sql](docs/ESTRUCTURA_BASE_DATOS.sql)

Las tablas auxiliares `minuta_producto`, `minuta_insumo`, `detalle_cotizacion` y `asignacion_personal` quedaron documentadas en el SQL, pero no forman parte de la API activa de esta entrega.

## Variables de entorno

Antes de levantar los servicios, en PowerShell hay que cargar:

```powershell
$env:DB_URL='jdbc:postgresql://HOST_SUPABASE:5432/postgres?sslmode=require'
$env:DB_USER='postgres'
$env:DB_PASSWORD='TU_PASSWORD'
$env:CLIENTE_SERVICE_URL='http://localhost:8081'
$env:EVENTO_SERVICE_URL='http://localhost:8083'
```

Importante: si abres otra terminal, hay que volver a definir estas variables en esa misma sesion.

## Requisitos del repositorio

Para mantener el proyecto ordenado, el repo debe incluir solo codigo fuente, configuracion y documentacion necesaria para ejecutar la aplicacion.

El `.gitignore` de la raiz ya deja fuera estos archivos y carpetas:

- `target/`, `out/`, `build/` y `bin/`
- caches locales como `.m2/` y `.tools/`
- archivos del IDE como `.idea/`, `.vscode/`, `*.iml`, `.classpath`, `.project` y `.settings/`
- logs y archivos temporales
- archivos locales de entorno como `.env` o variantes parecidas

Antes de entregar o subir cambios, conviene revisar que no se agreguen dependencias descargadas, artefactos compilados, credenciales locales ni archivos generados automaticamente.

## Orden recomendado

1. `cliente-service`
2. `catalogo-service`
3. `evento-service`
4. `cotizacion-service`
5. `personal-service`
6. `gateway-service`

## Compilacion

En los 5 microservicios principales se puede usar el wrapper incluido:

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

`gateway-service` no trae `mvnw.cmd`, asi que se puede compilar con el wrapper de `cliente-service`:

```powershell
cd ..\gateway-service
..\cliente-service\mvnw.cmd -f pom.xml clean install
```

## Ejecucion

Levantar cada servicio en una terminal distinta ayuda bastante para ver los logs.

Servicios principales:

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

Gateway:

```powershell
cd gateway-service
..\cliente-service\mvnw.cmd -f pom.xml spring-boot:run
```

## Endpoints activos

Acceso directo:

- `http://localhost:8081/clientes`
- `http://localhost:8082/productos`
- `http://localhost:8082/insumos`
- `http://localhost:8082/minutas`
- `http://localhost:8082/tematicas`
- `http://localhost:8082/packs`
- `http://localhost:8083/eventos`
- `http://localhost:8084/cotizaciones`
- `http://localhost:8085/personal`

Acceso por gateway:

- `http://localhost:8080/api/clientes`
- `http://localhost:8080/api/productos`
- `http://localhost:8080/api/insumos`
- `http://localhost:8080/api/minutas`
- `http://localhost:8080/api/tematicas`
- `http://localhost:8080/api/packs`
- `http://localhost:8080/api/eventos`
- `http://localhost:8080/api/cotizaciones`
- `http://localhost:8080/api/personal`

Todos los recursos exponen:

```text
GET    /recurso
GET    /recurso/{id}
POST   /recurso
PUT    /recurso/{id}
DELETE /recurso/{id}
```

## Reglas importantes del backend

- `evento-service` valida que el cliente exista antes de crear o actualizar un evento.
- `cotizacion-service` valida que el evento exista antes de crear o actualizar una cotizacion.
- `cotizacion-service` calcula el total con la formula `subtotal + costoTraslado + costoPersonal - descuento`.
- `PackServicio` mantiene relaciones simples con `Minuta` y `Tematica`.
- Los estados validos de `estadoCotizacion` son: `PENDIENTE`, `APROBADA`, `RECHAZADA`, `VENCIDA`.

## Ejemplos JSON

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
  "tipoPersonal": "ANIMADORA",
  "tarifaBase": 45000,
  "disponible": true,
  "activo": true
}
```

## Notas para las pruebas

- Si estas probando varias veces contra Supabase, conviene cambiar los correos para no repetir datos.
- En `evento` y `cotizacion` hay que usar ids que realmente existan.
- Si un `id` queda saltado, no es problema: PostgreSQL sigue avanzando la secuencia aunque un insert falle.

## Documentacion complementaria

- [docs/GUIA_EJECUCION.md](docs/GUIA_EJECUCION.md)
- [docs/estructura de paso a paso.md](docs/estructura%20de%20paso%20a%20paso.md)
