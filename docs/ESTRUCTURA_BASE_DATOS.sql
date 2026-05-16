CREATE SCHEMA IF NOT EXISTS cliente_schema;
CREATE SCHEMA IF NOT EXISTS catalogo_schema;
CREATE SCHEMA IF NOT EXISTS evento_schema;
CREATE SCHEMA IF NOT EXISTS cotizacion_schema;
CREATE SCHEMA IF NOT EXISTS personal_schema;

CREATE TABLE cliente_schema.cliente (
    id_cliente SERIAL PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telefono VARCHAR(30),
    rut VARCHAR(20),
    comuna VARCHAR(100),
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE catalogo_schema.producto (
    id_producto SERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255),
    categoria VARCHAR(100),
    precio_unitario INT NOT NULL,
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE catalogo_schema.insumo (
    id_insumo SERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    unidad_medida VARCHAR(50) NOT NULL,
    costo_unitario INT NOT NULL,
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE catalogo_schema.minuta (
    id_minuta SERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    tipo_minuta VARCHAR(100),
    precio_base INT NOT NULL,
    activa BOOLEAN DEFAULT TRUE
);

CREATE TABLE catalogo_schema.tematica (
    id_tematica SERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255),
    costo_adicional INT DEFAULT 0,
    activa BOOLEAN DEFAULT TRUE
);

CREATE TABLE catalogo_schema.minuta_producto (
    id_minuta_producto SERIAL PRIMARY KEY,
    id_minuta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,

    CONSTRAINT fk_minuta_producto_minuta
        FOREIGN KEY (id_minuta)
        REFERENCES catalogo_schema.minuta(id_minuta),

    CONSTRAINT fk_minuta_producto_producto
        FOREIGN KEY (id_producto)
        REFERENCES catalogo_schema.producto(id_producto)
);

CREATE TABLE catalogo_schema.minuta_insumo (
    id_minuta_insumo SERIAL PRIMARY KEY,
    id_minuta INT NOT NULL,
    id_insumo INT NOT NULL,
    cantidad DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_minuta_insumo_minuta
        FOREIGN KEY (id_minuta)
        REFERENCES catalogo_schema.minuta(id_minuta),

    CONSTRAINT fk_minuta_insumo_insumo
        FOREIGN KEY (id_insumo)
        REFERENCES catalogo_schema.insumo(id_insumo)
);

CREATE TABLE catalogo_schema.pack_servicio (
    id_pack SERIAL PRIMARY KEY,
    id_minuta INT NOT NULL,
    id_tematica INT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255),
    precio_base INT NOT NULL,
    activo BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_pack_minuta
        FOREIGN KEY (id_minuta)
        REFERENCES catalogo_schema.minuta(id_minuta),

    CONSTRAINT fk_pack_tematica
        FOREIGN KEY (id_tematica)
        REFERENCES catalogo_schema.tematica(id_tematica)
);

CREATE TABLE evento_schema.evento (
    id_evento SERIAL PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_pack INT NOT NULL,
    fecha_evento DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    duracion_horas INT NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    comuna VARCHAR(100) NOT NULL,
    cantidad_adultos INT DEFAULT 0,
    cantidad_ninos INT DEFAULT 0,
    restricciones_alimentarias VARCHAR(255),
    estado_evento VARCHAR(50) DEFAULT 'PENDIENTE'
);

CREATE TABLE cotizacion_schema.cotizacion (
    id_cotizacion SERIAL PRIMARY KEY,
    id_evento INT NOT NULL,
    id_cliente INT NOT NULL,
    subtotal INT NOT NULL,
    costo_traslado INT DEFAULT 0,
    costo_personal INT DEFAULT 0,
    descuento INT DEFAULT 0,
    total INT NOT NULL,
    estado_cotizacion VARCHAR(50) DEFAULT 'PENDIENTE',
    fecha_generacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_cotizacion_estado
        CHECK (estado_cotizacion IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'VENCIDA'))
);

CREATE TABLE cotizacion_schema.detalle_cotizacion (
    id_detalle SERIAL PRIMARY KEY,
    id_cotizacion INT NOT NULL,
    tipo_item VARCHAR(50) NOT NULL,
    nombre_item VARCHAR(120) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario INT NOT NULL,
    subtotal INT NOT NULL,

    CONSTRAINT fk_detalle_cotizacion
        FOREIGN KEY (id_cotizacion)
        REFERENCES cotizacion_schema.cotizacion(id_cotizacion)
);

CREATE TABLE personal_schema.personal (
    id_personal SERIAL PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    telefono VARCHAR(30),
    tipo_personal VARCHAR(50) NOT NULL,
    tarifa_base INT NOT NULL,
    disponible BOOLEAN DEFAULT TRUE,
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE personal_schema.asignacion_personal (
    id_asignacion SERIAL PRIMARY KEY,
    id_evento INT NOT NULL,
    id_personal INT NOT NULL,
    rol_asignado VARCHAR(50) NOT NULL,
    estado_asignacion VARCHAR(50) DEFAULT 'ASIGNADO',

    CONSTRAINT fk_asignacion_personal
        FOREIGN KEY (id_personal)
        REFERENCES personal_schema.personal(id_personal)
);
