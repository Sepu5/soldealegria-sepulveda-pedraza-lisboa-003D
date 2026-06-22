-- =========================================================
-- ELIMINAR BASES DE DATOS
-- =========================================================

DROP DATABASE IF EXISTS cliente_db;
DROP DATABASE IF EXISTS catalogo_db;
DROP DATABASE IF EXISTS evento_db;
DROP DATABASE IF EXISTS cotizacion_db;
DROP DATABASE IF EXISTS personal_db;
DROP DATABASE IF EXISTS auth_db;
DROP DATABASE IF EXISTS notificacion_db;
DROP DATABASE IF EXISTS pdf_db;
DROP DATABASE IF EXISTS inventario_db;
DROP DATABASE IF EXISTS agenda_db;

-- =========================================================
-- CREAR BASES DE DATOS
-- =========================================================

CREATE DATABASE cliente_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE catalogo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE evento_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE cotizacion_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE personal_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE notificacion_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE pdf_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE inventario_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE agenda_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- =========================================================
-- cliente-service -> cliente_db
-- =========================================================

USE cliente_db;

CREATE TABLE cliente (
  id_cliente BIGINT NOT NULL AUTO_INCREMENT,
  nombre_completo VARCHAR(150) NOT NULL,
  email VARCHAR(150) NOT NULL,
  telefono VARCHAR(30),
  rut VARCHAR(20),
  comuna VARCHAR(100),
  activo TINYINT(1) NOT NULL,
  PRIMARY KEY (id_cliente),
  UNIQUE KEY uk_cliente_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- catalogo-service -> catalogo_db
-- =========================================================

USE catalogo_db;

CREATE TABLE minuta (
  id_minuta BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  tipo_minuta VARCHAR(100),
  precio_base INT NOT NULL,
  activa TINYINT(1) NOT NULL,
  PRIMARY KEY (id_minuta)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tematica (
  id_tematica BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  descripcion VARCHAR(255),
  costo_adicional INT NOT NULL,
  activa TINYINT(1) NOT NULL,
  PRIMARY KEY (id_tematica)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE producto (
  id_producto BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  descripcion VARCHAR(255),
  categoria VARCHAR(100),
  precio_unitario INT NOT NULL,
  activo TINYINT(1) NOT NULL,
  PRIMARY KEY (id_producto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE insumo (
  id_insumo BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  unidad_medida VARCHAR(50) NOT NULL,
  costo_unitario INT NOT NULL,
  activo TINYINT(1) NOT NULL,
  PRIMARY KEY (id_insumo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pack_servicio (
  id_pack BIGINT NOT NULL AUTO_INCREMENT,
  id_minuta BIGINT NOT NULL,
  id_tematica BIGINT NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  descripcion VARCHAR(255),
  precio_base INT NOT NULL,
  activo TINYINT(1) NOT NULL,
  PRIMARY KEY (id_pack),
  KEY idx_pack_minuta (id_minuta),
  KEY idx_pack_tematica (id_tematica),
  CONSTRAINT fk_pack_minuta FOREIGN KEY (id_minuta) REFERENCES minuta (id_minuta),
  CONSTRAINT fk_pack_tematica FOREIGN KEY (id_tematica) REFERENCES tematica (id_tematica)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- evento-service -> evento_db
-- Sin FK a cliente/catalogo porque son otras bases/microservicios
-- =========================================================

USE evento_db;

CREATE TABLE evento (
  id_evento BIGINT NOT NULL AUTO_INCREMENT,
  id_cliente BIGINT NOT NULL,
  id_pack BIGINT NOT NULL,
  fecha_evento DATE NOT NULL,
  hora_inicio TIME NOT NULL,
  duracion_horas INT NOT NULL,
  direccion VARCHAR(200) NOT NULL,
  comuna VARCHAR(100) NOT NULL,
  cantidad_adultos INT NOT NULL,
  cantidad_ninos INT NOT NULL,
  restricciones_alimentarias VARCHAR(255),
  estado_evento VARCHAR(50) NOT NULL,
  PRIMARY KEY (id_evento),
  KEY idx_evento_cliente (id_cliente),
  KEY idx_evento_pack (id_pack)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- cotizacion-service -> cotizacion_db
-- Sin FK a evento/cliente porque son otras bases/microservicios
-- =========================================================

USE cotizacion_db;

CREATE TABLE cotizacion (
  id_cotizacion BIGINT NOT NULL AUTO_INCREMENT,
  id_evento BIGINT NOT NULL,
  id_cliente BIGINT NOT NULL,
  subtotal INT NOT NULL,
  costo_traslado INT NOT NULL,
  costo_personal INT NOT NULL,
  descuento INT NOT NULL,
  total INT NOT NULL,
  estado_cotizacion VARCHAR(50) NOT NULL,
  fecha_generacion DATETIME(6),
  PRIMARY KEY (id_cotizacion),
  KEY idx_cotizacion_evento (id_evento),
  KEY idx_cotizacion_cliente (id_cliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- personal-service -> personal_db
-- =========================================================

USE personal_db;

CREATE TABLE personal (
  id_personal BIGINT NOT NULL AUTO_INCREMENT,
  nombre_completo VARCHAR(150) NOT NULL,
  email VARCHAR(150),
  telefono VARCHAR(30),
  tipo_personal VARCHAR(50) NOT NULL,
  tarifa_base INT NOT NULL,
  disponible TINYINT(1) NOT NULL,
  activo TINYINT(1) NOT NULL,
  PRIMARY KEY (id_personal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE asignacion_personal (
  id_asignacion BIGINT NOT NULL AUTO_INCREMENT,
  id_evento BIGINT NOT NULL,
  id_personal BIGINT,
  rol VARCHAR(50),
  estado VARCHAR(30),
  PRIMARY KEY (id_asignacion),
  KEY idx_asignacion_evento (id_evento),
  KEY idx_asignacion_personal (id_personal),
  CONSTRAINT fk_asignacion_personal FOREIGN KEY (id_personal) REFERENCES personal (id_personal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- auth-service -> auth_db
-- =========================================================

USE auth_db;

CREATE TABLE usuario (
  id_usuario BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(255) NOT NULL,
  correo VARCHAR(255) NOT NULL,
  password VARCHAR(255) NOT NULL,
  rol VARCHAR(255) NOT NULL,
  PRIMARY KEY (id_usuario),
  UNIQUE KEY uk_usuario_correo (correo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- notificacion-service -> notificacion_db
-- =========================================================

USE notificacion_db;

CREATE TABLE notificacion (
  id_notificacion BIGINT NOT NULL AUTO_INCREMENT,
  id_cotizacion BIGINT,
  id_cliente BIGINT,
  destinatario VARCHAR(150) NOT NULL,
  mensaje VARCHAR(255) NOT NULL,
  estado VARCHAR(50) NOT NULL,
  fecha_creacion DATETIME(6) NOT NULL,
  fecha_envio DATETIME(6),
  PRIMARY KEY (id_notificacion),
  KEY idx_notificacion_cotizacion (id_cotizacion),
  KEY idx_notificacion_cliente (id_cliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- pdf-service -> pdf_db
-- =========================================================

USE pdf_db;

CREATE TABLE documento_pdf (
  id_documento BIGINT NOT NULL AUTO_INCREMENT,
  nombre_archivo VARCHAR(255),
  tipo_documento VARCHAR(255),
  PRIMARY KEY (id_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- inventario-service -> inventario_db
-- =========================================================

USE inventario_db;

CREATE TABLE inventario (
  id_inventario BIGINT NOT NULL AUTO_INCREMENT,
  id_insumo BIGINT NOT NULL,
  stock INT NOT NULL,
  stock_minimo INT NOT NULL,
  activo TINYINT(1) NOT NULL,
  PRIMARY KEY (id_inventario),
  UNIQUE KEY uk_inventario_insumo (id_insumo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- agenda-service -> agenda_db
-- =========================================================

USE agenda_db;

CREATE TABLE agenda (
  id_agenda BIGINT NOT NULL AUTO_INCREMENT,
  fecha_evento DATE,
  descripcion VARCHAR(255),
  estado VARCHAR(255),
  PRIMARY KEY (id_agenda)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
