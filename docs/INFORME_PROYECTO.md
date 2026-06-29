# Informe del Proyecto Sol de Alegria

## 1. Resumen ejecutivo

Este informe resume el desarrollo del backend de Sol de Alegria, un proyecto pensado para una empresa de eventos en general, relacionada con soldealegria.cl. La idea fue armar una base de sistema que permitiera separar las areas principales del negocio usando microservicios Spring Boot, un API Gateway, bases de datos separadas por servicio, autenticacion con JWT, documentacion Swagger/OpenAPI y pruebas con JUnit y Mockito.

El proyecto quedo compuesto por 10 microservicios mas un gateway:

| Servicio | Puerto | Base de datos | Funcion principal |
|---|---:|---|---|
| `cliente-service` | `8081` | `cliente_db` | Gestion de clientes |
| `catalogo-service` | `8082` | `catalogo_db` | Productos, insumos, minutas, tematicas y packs |
| `evento-service` | `8083` | `evento_db` | Gestion de eventos |
| `cotizacion-service` | `8084` | `cotizacion_db` | Cotizaciones |
| `personal-service` | `8085` | `personal_db` | Personal y asignaciones a eventos |
| `auth-service` | `8086` | `auth_db` | Registro, login y JWT |
| `notificacion-service` | `8087` | `notificacion_db` | Notificaciones |
| `pdf-service` | `8088` | `pdf_db` | Documentos PDF |
| `inventario-service` | `8089` | `inventario_db` | Inventario |
| `agenda-service` | `8090` | `agenda_db` | Agenda de eventos |
| `gateway-service` | `8080` | No aplica | Entrada comun al sistema |

La estructura final mantiene el orden por capas `Controller -> Service -> Repository -> Model`, usa rutas versionadas bajo `/api/v1` y permite probar los endpoints con Swagger o Postman.

## 2. Objetivo y alcance

El objetivo del proyecto fue construir un backend modular para apoyar la gestion de una empresa de eventos. En esta version se puede trabajar con clientes, catalogo, eventos, cotizaciones, personal, asignaciones, inventario, notificaciones, documentos PDF y agenda desde endpoints REST.

El alcance es local y academico. Los servicios se ejecutan en distintas terminales, usan MySQL/MariaDB mediante XAMPP para la ejecucion real y usan H2 en memoria para pruebas. No hay un frontend productivo conectado en esta entrega, por lo que el flujo se prueba principalmente desde Swagger UI o Postman.

Tambien hay partes que funcionan como prototipo backend y no como sistema final de produccion. Por ejemplo, las cotizaciones se registran y calculan total desde datos enviados por API, las notificaciones simulan el envio cambiando su estado, y `pdf-service` registra documentos PDF, pero no genera archivos PDF reales. Esto igual sirve para mostrar la arquitectura, las validaciones y la comunicacion entre servicios.

## 3. Evolucion del proyecto

### Etapa 1: inicio y definicion del modelo

El primer commit (`752770e`, 2026-05-04) inicio el repositorio con el README. En los commits siguientes se mejoro la descripcion del proyecto, se refactorizo el modelo relacional y se agrego documentacion inicial para guiar el trabajo.

Durante esta etapa se definio la idea base: una empresa de eventos organizada por modulos funcionales. El README paso a ser la primera guia del proyecto, con descripcion general, integrantes y una primera vision de microservicios.

En una primera version tambien se trabajo con una sola base de datos para todos los microservicios, separando las tablas por schemas. Esa solucion sirvio para avanzar al comienzo, pero despues se corrigio para quedar mas alineada con la idea de microservicios: cada servicio paso a tener su propia base de datos.

### Etapa 2: primeros microservicios

El commit `f54a540` agrego `cliente-service` con conexion a base de datos. Luego, el commit `a143533` agrego la estructura inicial de varios microservicios: catalogo, cotizacion, evento y personal, ademas de los primeros modelos, repositorios y controladores.

En esta etapa la prioridad fue levantar la base tecnica de los servicios y separar responsabilidades. Cada servicio comenzo a tener su propio proyecto Spring Boot, su `pom.xml`, su configuracion de base de datos y sus pruebas de arranque.

### Etapa 3: primer cierre funcional, gateway y base de datos

El commit `29644f8` marco un avance importante: se cerraron los primeros cinco microservicios, se creo el gateway, se agregaron pruebas iniciales y se preparo la conexion a base de datos. Tambien se agregaron validaciones, manejo de excepciones y scripts SQL.

En los commits posteriores se corrigio documentacion y se mejoro el manejo de errores. El proyecto paso de ser una estructura inicial a tener CRUDs mas completos, servicios conectados y una entrada comun mediante `gateway-service`.

En esta etapa tambien se fue ordenando la base de datos. La version inicial con una base compartida se reemplazo por bases separadas como `cliente_db`, `catalogo_db`, `evento_db`, `cotizacion_db`, `personal_db`, `auth_db`, `notificacion_db`, `pdf_db`, `inventario_db` y `agenda_db`.

### Etapa 4: incorporacion de servicios restantes e integracion

El commit `ee97caf` agrego los siguientes cinco microservicios: agenda, auth, inventario, notificacion y pdf. Con esto el proyecto alcanzo la cantidad final de servicios planificada.

Entre el 22 y el 25 de mayo se agregaron scripts de base de datos, se completo CRUD en agenda, se conectaron microservicios con el gateway y se agregaron validaciones remotas con `WebClient`. En esta etapa aparecieron integraciones como:

- `evento-service` validando clientes y packs.
- `cotizacion-service` validando eventos.
- `notificacion-service` consultando cotizaciones y clientes.
- `inventario-service` validando insumos.
- `personal-service` consultando eventos para enriquecer asignaciones.

### Etapa 5: normalizacion tecnica

Entre el 13 y el 17 de junio se normalizaron los servicios con Swagger/OpenAPI, HATEOAS, manejo global de excepciones y pruebas unitarias con Mockito.

Algunos hitos de esta etapa:

- `cliente-service` recibio Swagger, HATEOAS y prueba unitaria.
- `personal-service` agrego asignacion de personal a eventos.
- `evento-service`, `agenda-service` y `pdf-service` sumaron Swagger, validaciones y manejo de excepciones.
- `cotizacion-service`, `inventario-service`, `catalogo-service` y `notificacion-service` fueron normalizados con documentacion y pruebas.
- `auth-service` incorporo registro, login, JWT, seguridad basica y respuestas HATEOAS para usuarios.

### Etapa 6: integracion final, pruebas y autenticacion

El 21 de junio se integraron ramas de trabajo y se juntaron los cambios finales. El commit `e00562e` agrego validacion JWT en el gateway y soporte Bearer para Swagger. Luego se agregaron ajustes de base de datos, pruebas con H2, pruebas unitarias adicionales y actualizaciones de README.

En la revision actual se agrego control simple por roles, manteniendo la estructura existente:

- `ADMIN`: acceso completo.
- `CLIENTE`: acceso limitado a catalogo, perfil propio y eventos propios.
- `TRABAJADOR`: acceso limitado a perfil de personal y asignaciones propias.

El gateway valida el JWT, lee el rol y reenvia `X-User-Correo` y `X-User-Rol` a los servicios que necesitan filtrar datos propios.

## 4. Arquitectura final

El proyecto usa microservicios independientes. Cada servicio tiene su propio `pom.xml`, sus recursos, su modelo y sus pruebas. La comunicacion externa recomendada pasa por `gateway-service`, mientras que algunas validaciones internas se realizan con `WebClient` entre servicios.

La estructura general por servicio es:

```text
Controller -> Service -> Repository -> Model
```

- `Controller`: define endpoints REST y respuestas HTTP.
- `Service`: contiene reglas de negocio, validaciones y comunicacion remota.
- `Repository`: usa Spring Data JPA para acceder a la base de datos.
- `Model`: define entidades JPA y validaciones del dominio.

## 5. Autenticacion y roles

`auth-service` administra usuarios y genera JWT. El token contiene:

- `subject`: correo del usuario.
- `rol`: rol del usuario.
- fecha de emision.
- fecha de expiracion.

`gateway-service` valida el token en las rutas protegidas y aplica permisos simples por rol. Si el token no existe o es invalido responde `401 UNAUTHORIZED`. Si el token es valido pero el rol no tiene permiso, responde `403 FORBIDDEN`.

Los roles actuales son:

| Rol | Acceso |
|---|---|
| `ADMIN` | Acceso completo a todos los microservicios. |
| `CLIENTE` | Puede ver catalogo, crear/ver/actualizar su perfil y crear/ver sus propios eventos. |
| `TRABAJADOR` | Puede ver su perfil de personal y sus asignaciones/eventos asignados. |

El registro publico crea usuarios `CLIENTE` por defecto. Los roles administrativos se cargan desde datos demo o se administran directamente en base de datos para esta version.

## 6. Base de datos

La base de datos termino separada por microservicio. Al inicio se uso una base comun con schemas para organizar las tablas, pero luego se ajusto el diseno para que cada microservicio tuviera su propia base de datos. Esto calza mejor con la arquitectura, porque cada servicio queda encargado de sus propios datos.

Los archivos principales estan en:

```text
docs/ESTRUCTURA_BASE_DATOS.sql
docs/db_soldealegria.sql
```

`ESTRUCTURA_BASE_DATOS.sql` elimina y crea las bases y tablas. `db_soldealegria.sql` carga datos demo. Las tablas de un servicio no usan llaves foraneas directas hacia bases de otros servicios, porque esas relaciones se resuelven mediante IDs y validaciones remotas.

Los datos demo incluyen usuarios para probar roles:

| Rol | Correo | Relacion |
|---|---|---|
| `ADMIN` | `admin@soldealegria.cl` | Administrador general |
| `CLIENTE` | `juan@test.com` | Coincide con un registro de `cliente_db.cliente` |
| `TRABAJADOR` | `pedro@test.com` | Coincide con un registro de `personal_db.personal` |

## 7. Pruebas

El proyecto incluye pruebas de contexto Spring Boot y pruebas unitarias con Mockito. Los servicios con pruebas de capa service son:

- `cliente-service`
- `catalogo-service`
- `evento-service`
- `cotizacion-service`
- `personal-service`
- `auth-service`
- `notificacion-service`
- `pdf-service`
- `inventario-service`
- `agenda-service`

`gateway-service` no tiene capa service, pero tiene pruebas para `AuthenticationFilter`, incluyendo token valido, token invalido, rutas publicas, permisos por rol y bloqueo por `403`.

Las pruebas usan perfil `test` con H2 en memoria, por lo que no requieren MySQL para ejecutarse.

## 8. Aportes por integrante segun commits

La siguiente asignacion esta basada en el historial Git del repositorio. No necesariamente muestra todo el trabajo real, porque tambien pudo haber apoyo en reuniones, pruebas manuales, investigacion o ayuda entre integrantes que no queda registrada en commits.

| Integrante / usuario Git | Commits identificados | Aportes principales |
|---|---:|---|
| Franco Sepulveda / `Sepu5` | 34 commits aproximados, contando identidad institucional y noreply | README, documentacion, primeros servicios, gateway, validaciones, normalizacion de varios servicios, integracion final, JWT en gateway, pruebas y ajustes de base de datos. |
| Brandon Lisboa / `BrandonLisboa` | 10 commits | Scripts de base de datos, conexion de microservicios con gateway, CRUD de agenda, normalizacion de auth/cotizacion/inventario y ajustes de rutas/error response. |
| Camilo Pedraza / `agonia` | 5 commits | Estructura inicial de microservicios, creacion de servicios restantes, normalizacion de evento/agenda/pdf con Swagger, validaciones y excepciones. |

## 9. Explicacion del README

El README funciona como guia principal para entender y ejecutar el proyecto. Explica:

- Tecnologias usadas: Java 21, Spring Boot, JPA, WebClient, Gateway, Security, JWT, HATEOAS, Swagger, JUnit, Mockito, MySQL/MariaDB y Maven.
- Arquitectura: 10 microservicios mas gateway, con puertos y bases de datos separadas.
- Rutas principales: todas versionadas bajo `/api/v1`.
- Autenticacion: login, registro, JWT y uso del header `Authorization: Bearer token`.
- Swagger/OpenAPI: documentacion por microservicio y acceso desde el gateway.
- Comunicacion interna: validaciones entre servicios mediante `WebClient`.
- Base de datos: scripts para crear estructura y cargar datos demo.
- Ejecucion local: orden recomendado para levantar servicios.
- Pruebas: ejecucion con `mvnw.cmd test` y perfil H2.
- Ejemplos JSON: cuerpos para cliente, evento y cotizacion.

## 10. Cronologia de commits

| Hash | Fecha | Autor | Resumen |
|---|---|---|---|
| `752770e` | 2026-05-04 | Sepu5 | Initial commit |
| `1038ef6` | 2026-05-04 | Sepu5 | Revise README with project and microservices details |
| `ceb2c6d` | 2026-05-04 | Sepu5 | Refactorizacion de modelo relacional README.md |
| `b0094ac` | 2026-05-05 | Sepu5 | archivo md para guiarnos |
| `f54a540` | 2026-05-05 | Sepu5 | creacion microservicio cliente-service y conexion a base de datos lista |
| `b0f4df5` | 2026-05-06 | Sepu5 | Arreglo de errores en la gramatica README.md |
| `a143533` | 2026-05-08 | agonia | estructura inicial de microservicios |
| `29644f8` | 2026-05-16 | Sepu5 | finalizacion de los 5 microservicios, gateway y pruebas |
| `46e045d` | 2026-05-16 | Sepu5 | Manejo de excepciones |
| `1d48764` | 2026-05-16 | Sepu5 | Modificacion README |
| `3643981` | 2026-05-17 | Sepu5 | Cambios en README y eliminacion de documento paso a paso |
| `1164bb5` | 2026-05-17 | Sepu5 | Correccion gramatical README |
| `ee97caf` | 2026-05-21 | agonia | creacion de los siguientes 5 microservicios |
| `9f5f415` | 2026-05-22 | Sepu5 | Modificacion cliente-service y preparacion de base de datos local |
| `2d793d6` | 2026-05-23 | BrandonLisboa | Script creacion y poblado de tablas db |
| `e5b91a6` | 2026-05-23 | Sepu5 | Modificacion catalogo-service |
| `5e8b831` | 2026-05-23 | Sepu5 | Modificacion cotizacion-service |
| `b69dbbe` | 2026-05-23 | Sepu5 | Modificacion evento-service |
| `7791a35` | 2026-05-23 | Sepu5 | Modificacion personal-service |
| `89fff96` | 2026-05-23 | Sepu5 | Validaciones WebClient entre microservicios |
| `055e31f` | 2026-05-23 | BrandonLisboa | Finalizacion de CRUD en Agenda |
| `d6c66c2` | 2026-05-23 | BrandonLisboa | Mejora de base de datos y documentacion |
| `9d40908` | 2026-05-23 | BrandonLisboa | Microservicios conectados con gateway |
| `43da0b1` | 2026-05-23 | BrandonLisboa | Actualizacion de estructura de base de datos y documentacion |
| `efec899` | 2026-05-25 | Sepu5 | Inventario normalizado, CRUD, validaciones, logs y comunicacion |
| `29ad4ef` | 2026-05-25 | Sepu5 | Notificacion normalizada, CRUD, validaciones, logs y endpoint PATCH |
| `0a9b8c5` | 2026-06-13 | Sepu5 | Swagger, HATEOAS y prueba unitaria en cliente-service |
| `33cbe84` | 2026-06-13 | Sepu5 | Personal-service con Swagger, HATEOAS y asignacion de personal |
| `e609c50` | 2026-06-13 | agonia | Evento-service con Swagger y excepciones centralizadas |
| `cfa7b04` | 2026-06-14 | Sepu5 | Notificacion-service normalizado |
| `0255adf` | 2026-06-14 | BrandonLisboa | Cotizacion-service normalizado |
| `b6b272d` | 2026-06-14 | BrandonLisboa | ErrorResponse con LocalDateTime |
| `df85063` | 2026-06-14 | BrandonLisboa | Ruta de cotizacion-service en gateway |
| `b90d812` | 2026-06-14 | Sepu5 | Normalizacion completa de evento-service |
| `fe8391d` | 2026-06-15 | Sepu5 | Catalogo-service normalizado y con pruebas |
| `751e79e` | 2026-06-15 | BrandonLisboa | Inventario-service normalizado |
| `3e0fc1c` | 2026-06-16 | agonia | Agenda-service con Swagger, validaciones y excepciones |
| `8d13771` | 2026-06-16 | BrandonLisboa | Auth-service con registro, login JWT, seguridad y Swagger |
| `1b8e30c` | 2026-06-17 | agonia | Pdf-service con Swagger, OpenAPI y configuracion base |
| `4cf11e3` | 2026-06-21 | Sepu5 | Merge branch Sepu5-test |
| `f4351aa` | 2026-06-21 | Sepu5 | Merge branch leandro-test |
| `fcfb167` | 2026-06-21 | Sepu5 | Merge branch agony-test |
| `4a5c5dc` | 2026-06-21 | Sepu5 | Ajuste de integracion final de microservicios |
| `e00562e` | 2026-06-21 | Sepu5 | Validacion JWT en gateway y soporte Bearer para Swagger |
| `3fa9b13` | 2026-06-21 | Sepu5 | Ajustes en base de datos, pruebas y documentacion |
| `5c2277a` | 2026-06-21 | Sepu5 | Ajustes menores en README |
| `193e5de` | 2026-06-21 | Sepu5 | Pruebas unitarias con Mockito para evento, agenda y pdf |
| `2308048` | 2026-06-21 | Sepu5 | Modificacion README |
| `4addc96` | 2026-06-21 | Sepu5 | Link del tablero de GitHub Projects al README |

## 11. Conclusiones

El proyecto evoluciono desde una descripcion inicial en README hasta un backend distribuido con microservicios, gateway, JWT, documentacion, base de datos y pruebas. La entrega final muestra una separacion clara de responsabilidades y una integracion simple entre servicios.

Como trabajo academico, el proyecto no busca ser un sistema listo para produccion, pero si deja una base funcional para seguir creciendo. Los endpoints permiten probar la mayoria de los flujos desde Swagger o Postman, aunque algunas funciones todavia estan simuladas o representadas solo como registros en base de datos.

La mejora de roles mantiene una logica simple. El gateway decide el acceso general por rol, mientras que `cliente-service`, `evento-service` y `personal-service` filtran datos propios usando el correo del JWT. Con esto se logra una separacion razonable entre administrador, cliente y trabajador sin agregar un sistema avanzado de permisos.
