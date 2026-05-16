# Guia de Ejecucion y Pruebas

## 1. Requisitos previos

- Java 21
- Maven
- PostgreSQL o Supabase
- Postman

## 2. Variables de entorno

```powershell
$env:DB_URL="jdbc:postgresql://HOST_SUPABASE:5432/postgres"
$env:DB_USER="postgres"
$env:DB_PASSWORD="TU_PASSWORD"
$env:CLIENTE_SERVICE_URL="http://localhost:8081"
$env:EVENTO_SERVICE_URL="http://localhost:8083"
```

Base SQL del proyecto:

- [ESTRUCTURA_BASE_DATOS.sql](/abs/c/Users/weedl/OneDrive/Documentos/Proyectos/soldealegria-sepulveda-pedraza-003D/docs/ESTRUCTURA_BASE_DATOS.sql)

Las tablas auxiliares del SQL quedan como referencia de modelado y no forman parte de la API activa de esta entrega.

## 3. Orden recomendado

1. `cliente-service`
2. `catalogo-service`
3. `evento-service`
4. `cotizacion-service`
5. `personal-service`
6. `gateway-service`

## 4. Compilacion y ejecucion

Compilar:

```powershell
cd cliente-service; mvn clean install
cd ../catalogo-service; mvn clean install
cd ../evento-service; mvn clean install
cd ../cotizacion-service; mvn clean install
cd ../personal-service; mvn clean install
cd ../gateway-service; mvn clean install
```

Ejecutar:

```powershell
cd cliente-service; mvn spring-boot:run
cd ../catalogo-service; mvn spring-boot:run
cd ../evento-service; mvn spring-boot:run
cd ../cotizacion-service; mvn spring-boot:run
cd ../personal-service; mvn spring-boot:run
cd ../gateway-service; mvn spring-boot:run
```

## 5. Rutas activas

Directas:

- `http://localhost:8081/clientes`
- `http://localhost:8082/productos`
- `http://localhost:8082/insumos`
- `http://localhost:8082/minutas`
- `http://localhost:8082/tematicas`
- `http://localhost:8082/packs`
- `http://localhost:8083/eventos`
- `http://localhost:8084/cotizaciones`
- `http://localhost:8085/personal`

Por Gateway:

- `http://localhost:8080/api/clientes`
- `http://localhost:8080/api/productos`
- `http://localhost:8080/api/insumos`
- `http://localhost:8080/api/minutas`
- `http://localhost:8080/api/tematicas`
- `http://localhost:8080/api/packs`
- `http://localhost:8080/api/eventos`
- `http://localhost:8080/api/cotizaciones`
- `http://localhost:8080/api/personal`

CRUD esperado para cada recurso:

```text
GET    /recurso
GET    /recurso/{id}
POST   /recurso
PUT    /recurso/{id}
DELETE /recurso/{id}
```

## 6. Ejemplos para Postman

### Cliente

Base:

- Directo: `http://localhost:8081/clientes`
- Gateway: `http://localhost:8080/api/clientes`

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

Base:

- Directo: `http://localhost:8082/productos`
- Gateway: `http://localhost:8080/api/productos`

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

Base:

- Directo: `http://localhost:8082/insumos`
- Gateway: `http://localhost:8080/api/insumos`

```json
{
  "nombre": "Globo metalico",
  "unidadMedida": "unidad",
  "costoUnitario": 2500,
  "activo": true
}
```

### Minuta

Base:

- Directo: `http://localhost:8082/minutas`
- Gateway: `http://localhost:8080/api/minutas`

```json
{
  "nombre": "Minuta infantil clasica",
  "tipoMinuta": "INFANTIL",
  "precioBase": 65000,
  "activa": true
}
```

### Tematica

Base:

- Directo: `http://localhost:8082/tematicas`
- Gateway: `http://localhost:8080/api/tematicas`

```json
{
  "nombre": "Superheroes",
  "descripcion": "Decoracion tematica de superheroes",
  "costoAdicional": 30000,
  "activa": true
}
```

### PackServicio

Base:

- Directo: `http://localhost:8082/packs`
- Gateway: `http://localhost:8080/api/packs`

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

Base:

- Directo: `http://localhost:8083/eventos`
- Gateway: `http://localhost:8080/api/eventos`

Requiere que el cliente exista previamente.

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

Base:

- Directo: `http://localhost:8084/cotizaciones`
- Gateway: `http://localhost:8080/api/cotizaciones`

Requiere que el evento exista previamente.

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

Estados validos para `estadoCotizacion`: `PENDIENTE`, `APROBADA`, `RECHAZADA`, `VENCIDA`.

### Personal

Base:

- Directo: `http://localhost:8085/personal`
- Gateway: `http://localhost:8080/api/personal`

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

## 7. Casos minimos de validacion

- `400 Bad Request`: campos obligatorios faltantes o montos invalidos.
- `404 Not Found`: recurso no encontrado por id.
- `503 Service Unavailable`: `cliente-service` o `evento-service` no disponibles durante validaciones remotas.

Ejemplo de error:

```json
{
  "timestamp": "2026-05-16T16:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "nombreCompleto: El nombre completo es obligatorio.",
  "path": "/clientes"
}
```

## 8. Flujo recomendado para defensa

1. Crear un cliente.
2. Crear una minuta, una tematica y un pack.
3. Crear un evento usando el `idCliente` creado.
4. Crear una cotizacion usando el `idEvento` creado.
5. Crear personal.
6. Repetir una o dos pruebas a traves del Gateway.
