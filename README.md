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

    CLIENTE {
        bigint id_cliente PK
        varchar nombre_completo
        varchar email
        varchar telefono
        varchar rut
        varchar comuna
        boolean activo
    }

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

    MINUTA_PRODUCTO {
        bigint id_minuta_producto PK
        bigint id_minuta FK
        bigint id_producto FK
        int cantidad
    }

    MINUTA_INSUMO {
        bigint id_minuta_insumo PK
        bigint id_minuta FK
        bigint id_insumo FK
        decimal cantidad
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

    MINUTA ||--o{ MINUTA_PRODUCTO : incluye
    PRODUCTO ||--o{ MINUTA_PRODUCTO : pertenece

    MINUTA ||--o{ MINUTA_INSUMO : requiere
    INSUMO ||--o{ MINUTA_INSUMO : utilizado

    MINUTA ||--o{ PACK_SERVICIO : forma_parte
    TEMATICA ||--o{ PACK_SERVICIO : personaliza

    CLIENTE ||--o{ EVENTO : solicita
    PACK_SERVICIO ||--o{ EVENTO : seleccionado

    EVENTO ||--o{ COTIZACION : genera
    CLIENTE ||--o{ COTIZACION : recibe
    COTIZACION ||--o{ DETALLE_COTIZACION : contiene

    EVENTO ||--o{ ASIGNACION_PERSONAL : requiere
    PERSONAL ||--o{ ASIGNACION_PERSONAL : asignado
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
