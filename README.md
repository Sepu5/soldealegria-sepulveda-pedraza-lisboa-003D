# Modelo Relacional - Proyecto Sol de Alegría

## Descripción general

Este documento presenta el modelo relacional simplificado del proyecto **Sol de Alegría**, una aplicación web responsive orientada a la gestión de solicitudes de eventos infantiles, minutas gastronómicas, cotizaciones, catálogo de servicios y asignación de personal.

El sistema está diseñado bajo una arquitectura de microservicios, considerando una primera etapa con **5 microservicios principales** y una segunda etapa con **5 microservicios futuros**.

La base de datos será implementada en **Supabase**, utilizando PostgreSQL como motor relacional.

---

## Microservicios considerados

### Microservicios de la primera etapa

| Microservicio | Responsabilidad principal |
|---|---|
| `cliente-service` | Gestión de clientes y datos de contacto |
| `catalogo-service` | Gestión de productos, insumos, minutas, temáticas y packs |
| `evento-service` | Gestión de solicitudes y eventos |
| `cotizacion-service` | Generación y gestión de cotizaciones |
| `personal-service` | Gestión de personal y asignaciones a eventos |

### Microservicios futuros

| Microservicio | Responsabilidad principal |
|---|---|
| `auth-service` | Autenticación, usuarios y roles |
| `notificacion-service` | Envío y registro de notificaciones |
| `pdf-service` | Generación de documentos PDF |
| `inventario-service` | Control básico de stock de insumos |
| `agenda-service` | Gestión de agenda de eventos |

---

## Modelo relacional en Mermaid

```mermaid
erDiagram

    %% =========================
    %% CLIENTE-SERVICE
    %% =========================

    CLIENTE {
        bigint id_cliente PK
        varchar nombre_completo
        varchar email
        varchar telefono
        varchar rut
        varchar comuna
        boolean activo
    }

    %% =========================
    %% CATALOGO-SERVICE
    %% =========================

    PRODUCTO {
        bigint id_producto PK
        varchar nombre
        varchar descripcion
        varchar categoria
        int precio_unitario
        boolean activo
    }

    INSUMO {
        bigint id_insumo PK
        varchar nombre
        varchar unidad_medida
        int costo_unitario
        boolean activo
    }

    MINUTA {
        bigint id_minuta PK
        varchar nombre
        varchar tipo_minuta
        int precio_base
        boolean activa
    }

    TEMATICA {
        bigint id_tematica PK
        varchar nombre
        varchar descripcion
        int costo_adicional
        boolean activa
    }

    PACK_SERVICIO {
        bigint id_pack PK
        bigint id_minuta FK
        bigint id_tematica FK
        varchar nombre
        varchar descripcion
        int precio_base
        boolean activo
    }

    MINUTA ||--o{ PACK_SERVICIO : incluye
    TEMATICA ||--o{ PACK_SERVICIO : pertenece

    %% =========================
    %% EVENTO-SERVICE
    %% =========================

    EVENTO {
        bigint id_evento PK
        bigint id_cliente FK
        bigint id_pack FK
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

    CLIENTE ||--o{ EVENTO : solicita
    PACK_SERVICIO ||--o{ EVENTO : seleccionado

    %% =========================
    %% COTIZACION-SERVICE
    %% =========================

    COTIZACION {
        bigint id_cotizacion PK
        bigint id_evento FK
        bigint id_cliente FK
        int subtotal
        int costo_traslado
        int costo_personal
        int descuento
        int total
        varchar estado_cotizacion
        timestamp fecha_generacion
    }

    DETALLE_COTIZACION {
        bigint id_detalle PK
        bigint id_cotizacion FK
        varchar tipo_item
        varchar nombre_item
        int cantidad
        int precio_unitario
        int subtotal
    }

    EVENTO ||--o{ COTIZACION : genera
    CLIENTE ||--o{ COTIZACION : recibe
    COTIZACION ||--o{ DETALLE_COTIZACION : contiene

    %% =========================
    %% PERSONAL-SERVICE
    %% =========================

    PERSONAL {
        bigint id_personal PK
        varchar nombre_completo
        varchar email
        varchar telefono
        varchar tipo_personal
        int tarifa_base
        boolean disponible
        boolean activo
    }

    ASIGNACION_PERSONAL {
        bigint id_asignacion PK
        bigint id_evento FK
        bigint id_personal FK
        varchar rol_asignado
        varchar estado_asignacion
    }

    EVENTO ||--o{ ASIGNACION_PERSONAL : requiere
    PERSONAL ||--o{ ASIGNACION_PERSONAL : asignado

    %% =========================
    %% FUTUROS MICROSERVICIOS
    %% =========================

    USUARIO {
        bigint id_usuario PK
        bigint id_cliente FK
        bigint id_personal FK
        varchar email
        varchar password_hash
        varchar rol
        boolean activo
    }

    NOTIFICACION {
        bigint id_notificacion PK
        bigint id_cliente FK
        bigint id_evento FK
        varchar canal
        varchar destinatario
        varchar mensaje
        varchar estado_envio
    }

    DOCUMENTO_PDF {
        bigint id_documento PK
        bigint id_evento FK
        bigint id_cotizacion FK
        varchar tipo_documento
        varchar url_archivo
    }

    INVENTARIO {
        bigint id_inventario PK
        bigint id_insumo FK
        varchar nombre_insumo
        decimal stock_actual
        decimal stock_minimo
    }

    AGENDA {
        bigint id_agenda PK
        bigint id_evento FK
        date fecha
        time hora_inicio
        time hora_fin
        varchar estado
    }

    CLIENTE ||--o| USUARIO : accede
    PERSONAL ||--o| USUARIO : accede
    CLIENTE ||--o{ NOTIFICACION : recibe
    EVENTO ||--o{ NOTIFICACION : genera
    EVENTO ||--o{ DOCUMENTO_PDF : genera
    COTIZACION ||--o{ DOCUMENTO_PDF : respalda
    INSUMO ||--o| INVENTARIO : controla
    EVENTO ||--|| AGENDA : agenda
```

---

## Consideraciones para Supabase

El proyecto utilizará **Supabase/PostgreSQL** como base de datos. Para mantener separación lógica entre microservicios, se recomienda utilizar esquemas independientes dentro de Supabase.

Ejemplo de schemas:

```text
cliente_schema
catalogo_schema
evento_schema
cotizacion_schema
personal_schema
auth_schema
notificacion_schema
pdf_schema
inventario_schema
agenda_schema
```

Cada microservicio debe conectarse únicamente a las tablas correspondientes a su responsabilidad.

---

## Justificación del modelo

El modelo relacional fue simplificado para facilitar su implementación, defensa técnica y mantenimiento. Aun así, conserva las relaciones principales necesarias para el dominio del proyecto:

- Un cliente puede solicitar varios eventos.
- Un evento se asocia a un pack de servicio.
- Un pack puede estar compuesto por una minuta y una temática.
- Un evento puede generar una o más cotizaciones.
- Una cotización contiene detalles de productos, insumos o personal.
- El personal puede ser asignado a eventos.
- Los microservicios futuros permiten extender el sistema con autenticación, notificaciones, generación de PDF, inventario y agenda.

---

## Notas de implementación

Para la primera entrega se recomienda implementar únicamente los siguientes servicios:

```text
cliente-service
catalogo-service
evento-service
cotizacion-service
personal-service
```

Los servicios futuros deben quedar documentados, pero no necesariamente implementados en esta etapa:

```text
auth-service
notificacion-service
pdf-service
inventario-service
agenda-service
```

Esto permite cumplir con la evaluación actual y dejar preparada la arquitectura para una futura ampliación del sistema.
