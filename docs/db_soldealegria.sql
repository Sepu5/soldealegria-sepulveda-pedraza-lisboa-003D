
-- phpMyAdmin SQL Dump 
-- version 5.2.1 
-- https://www.phpmyadmin.net/ 
-- -- Servidor: 127.0.0.1 
-- Versión del servidor: 10.4.32-MariaDB 
-- Versión de PHP: 8.0.30 

-- =========================================================
-- ELIMINAR BASES DE DATOS SI EXISTEN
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
-- CONFIGURACION GENERAL
-- =========================================================

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "-03:00";



-- ===============
-- BASE DE DATOS
-- ===============

CREATE DATABASE IF NOT EXISTS cliente_db;
CREATE DATABASE IF NOT EXISTS catalogo_db;
CREATE DATABASE IF NOT EXISTS evento_db;
CREATE DATABASE IF NOT EXISTS cotizacion_db;
CREATE DATABASE IF NOT EXISTS personal_db;
CREATE DATABASE IF NOT EXISTS auth_db;
CREATE DATABASE IF NOT EXISTS notificacion_db;
CREATE DATABASE IF NOT EXISTS pdf_db;
CREATE DATABASE IF NOT EXISTS inventario_db;
CREATE DATABASE IF NOT EXISTS agenda_db;
-- Gracias a Hibernate/JPA solo es necesario crear las bases de datos,
-- ya que las tablas y sus atributos se generan automáticamente
-- a partir de las entidades del proyecto.

-- Datos de prueba para Sol de Alegria
-- =========================================================
-- cliente-service -> cliente_db
-- =========================================================
INSERT INTO cliente_db.cliente
(id_cliente, nombre_completo, email, telefono, rut, comuna, activo)
VALUES
(1, 'Juan Perez', 'juan@test.com', '912345678', '12345678-9', 'Santiago', 1),
(2, 'Maria Gonzalez', 'maria@test.com', '923456789', '98765432-1', 'Maipu', 1),
(3, 'Carlos Soto', 'carlos@test.com', '934567890', '11222333-4', 'Puente Alto', 1)
ON DUPLICATE KEY UPDATE
nombre_completo = VALUES(nombre_completo),
email = VALUES(email),
telefono = VALUES(telefono),
rut = VALUES(rut),
comuna = VALUES(comuna),
activo = VALUES(activo);

-- =========================================================
-- catalogo-service -> catalogo_db
-- =========================================================
INSERT INTO catalogo_db.minuta
(id_minuta, nombre, tipo_minuta, precio_base, activa)
VALUES
(1, 'Menu Infantil', 'Infantil', 45000, 1),
(2, 'Menu Matrimonio', 'Formal', 120000, 1),
(3, 'Menu Fiesta Retro', 'Fiesta', 70000, 1)
ON DUPLICATE KEY UPDATE
nombre = VALUES(nombre),
tipo_minuta = VALUES(tipo_minuta),
precio_base = VALUES(precio_base),
activa = VALUES(activa);

INSERT INTO catalogo_db.tematica
(id_tematica, nombre, descripcion, costo_adicional, activa)
VALUES
(1, 'Cumpleanos Infantil', 'Decoracion infantil completa', 50000, 1),
(2, 'Matrimonio', 'Ambientacion elegante para bodas', 120000, 1),
(3, 'Fiesta Retro', 'Decoracion estilo 80s y 90s', 70000, 1)
ON DUPLICATE KEY UPDATE
nombre = VALUES(nombre),
descripcion = VALUES(descripcion),
costo_adicional = VALUES(costo_adicional),
activa = VALUES(activa);

INSERT INTO catalogo_db.producto
(id_producto, nombre, descripcion, categoria, precio_unitario, activo)
VALUES
(1, 'Coca Cola 1.5L', 'Bebida gaseosa', 'Bebidas', 3500, 1),
(2, 'Pizza Familiar', 'Pizza pepperoni familiar', 'Comida', 12000, 1),
(3, 'Torta Chocolate', 'Torta premium chocolate', 'Postres', 18000, 1)
ON DUPLICATE KEY UPDATE
nombre = VALUES(nombre),
descripcion = VALUES(descripcion),
categoria = VALUES(categoria),
precio_unitario = VALUES(precio_unitario),
activo = VALUES(activo);

INSERT INTO catalogo_db.insumo
(id_insumo, nombre, unidad_medida, costo_unitario, activo)
VALUES
(1, 'Servilletas', 'unidad', 50, 1),
(2, 'Vasos plasticos', 'unidad', 80, 1),
(3, 'Globos decorativos', 'unidad', 300, 1)
ON DUPLICATE KEY UPDATE
nombre = VALUES(nombre),
unidad_medida = VALUES(unidad_medida),
costo_unitario = VALUES(costo_unitario),
activo = VALUES(activo);

INSERT INTO catalogo_db.pack_servicio
(id_pack, id_minuta, id_tematica, nombre, descripcion, precio_base, activo)
VALUES
(1, 1, 1, 'Pack Infantil Basico', 'Incluye decoracion y comida infantil', 150000, 1),
(2, 2, 2, 'Pack Matrimonio Premium', 'Servicio premium completo', 650000, 1),
(3, 3, 3, 'Pack Retro Party', 'Incluye musica y decoracion retro', 250000, 1)
ON DUPLICATE KEY UPDATE
id_minuta = VALUES(id_minuta),
id_tematica = VALUES(id_tematica),
nombre = VALUES(nombre),
descripcion = VALUES(descripcion),
precio_base = VALUES(precio_base),
activo = VALUES(activo);

-- =========================================================
-- evento-service -> evento_db
-- id_cliente debe existir en cliente_db
-- id_pack debe existir en catalogo_db
-- =========================================================
INSERT INTO evento_db.evento
(id_evento, id_cliente, id_pack, fecha_evento, hora_inicio, duracion_horas,
 direccion, comuna, cantidad_adultos, cantidad_ninos,
 restricciones_alimentarias, estado_evento)
VALUES
(1, 1, 1, '2026-06-10', '18:00:00', 5,
 'Av. Providencia 1234', 'Providencia', 20, 15, 'Sin mani', 'PROGRAMADO'),
(2, 2, 2, '2026-07-15', '20:00:00', 8,
 'Gran Avenida 456', 'San Miguel', 80, 10, 'Vegetarianos', 'CONFIRMADO'),
(3, 3, 3, '2026-08-01', '17:00:00', 4,
 'Los Carrera 789', 'La Florida', 30, 20, 'Sin gluten', 'PENDIENTE')
ON DUPLICATE KEY UPDATE
id_cliente = VALUES(id_cliente),
id_pack = VALUES(id_pack),
fecha_evento = VALUES(fecha_evento),
hora_inicio = VALUES(hora_inicio),
duracion_horas = VALUES(duracion_horas),
direccion = VALUES(direccion),
comuna = VALUES(comuna),
cantidad_adultos = VALUES(cantidad_adultos),
cantidad_ninos = VALUES(cantidad_ninos),
restricciones_alimentarias = VALUES(restricciones_alimentarias),
estado_evento = VALUES(estado_evento);

-- =========================================================
-- cotizacion-service -> cotizacion_db
-- id_evento debe existir en evento_db
-- id_cliente debe coincidir con el cliente del evento
-- =========================================================
INSERT INTO cotizacion_db.cotizacion
(id_cotizacion, id_evento, id_cliente, subtotal, costo_traslado,
 costo_personal, descuento, total, estado_cotizacion, fecha_generacion)
VALUES
(1, 1, 1, 200000, 15000, 30000, 10000, 235000, 'PENDIENTE', '2026-05-23 10:00:00'),
(2, 2, 2, 500000, 25000, 50000, 20000, 555000, 'APROBADA', '2026-05-23 10:05:00'),
(3, 3, 3, 180000, 10000, 20000, 5000, 205000, 'RECHAZADA', '2026-05-23 10:10:00')
ON DUPLICATE KEY UPDATE
id_evento = VALUES(id_evento),
id_cliente = VALUES(id_cliente),
subtotal = VALUES(subtotal),
costo_traslado = VALUES(costo_traslado),
costo_personal = VALUES(costo_personal),
descuento = VALUES(descuento),
total = VALUES(total),
estado_cotizacion = VALUES(estado_cotizacion),
fecha_generacion = VALUES(fecha_generacion);

-- =========================================================
-- personal-service -> personal_db
-- =========================================================
INSERT INTO personal_db.personal
(id_personal, nombre_completo, email, telefono, tipo_personal, tarifa_base, disponible, activo)
VALUES
(1, 'Pedro Rojas', 'pedro@test.com', '955111111', 'Garzon', 45000, 1, 1),
(2, 'Ana Morales', 'ana@test.com', '955222222', 'Chef', 85000, 1, 1),
(3, 'Diego Herrera', 'diego@test.com', '955333333', 'Animador', 60000, 0, 1)
ON DUPLICATE KEY UPDATE
nombre_completo = VALUES(nombre_completo),
email = VALUES(email),
telefono = VALUES(telefono),
tipo_personal = VALUES(tipo_personal),
tarifa_base = VALUES(tarifa_base),
disponible = VALUES(disponible),
activo = VALUES(activo);

-- =========================================================
-- auth-service -> auth_db
-- =========================================================
INSERT INTO auth_db.usuario
(id_usuario, nombre, correo, password, rol)
VALUES
(1, 'Administrador', 'admin@soldealegria.cl', 'admin123', 'ADMIN'),
(2, 'Vendedor Demo', 'vendedor@soldealegria.cl', 'vendedor123', 'VENDEDOR'),
(3, 'Cliente Demo', 'cliente@soldealegria.cl', 'cliente123', 'CLIENTE')
ON DUPLICATE KEY UPDATE
nombre = VALUES(nombre),
correo = VALUES(correo),
password = VALUES(password),
rol = VALUES(rol);

-- =========================================================
-- notificacion-service -> notificacion_db
-- =========================================================
INSERT INTO notificacion_db.notificacion
(id_notificacion, id_cotizacion, id_cliente, destinatario, mensaje, estado, fecha_creacion, fecha_envio)
VALUES
(1, 1, 1, 'juan@test.com', 'Su cotizacion #1 fue registrada correctamente.', 'ENVIADA', '2026-05-23 10:15:00', '2026-05-23 10:16:00'),
(2, 2, 2, 'maria@test.com', 'Su cotizacion #2 fue aprobada.', 'ENVIADA', '2026-05-23 10:20:00', '2026-05-23 10:21:00'),
(3, 3, 3, 'carlos@test.com', 'Su cotizacion #3 esta pendiente de revision.', 'PENDIENTE', '2026-05-23 10:25:00', NULL)
ON DUPLICATE KEY UPDATE
id_cotizacion = VALUES(id_cotizacion),
id_cliente = VALUES(id_cliente),
destinatario = VALUES(destinatario),
mensaje = VALUES(mensaje),
estado = VALUES(estado),
fecha_creacion = VALUES(fecha_creacion),
fecha_envio = VALUES(fecha_envio);

-- =========================================================
-- pdf-service -> pdf_db
-- =========================================================
INSERT INTO pdf_db.documento_pdf
(id_documento, nombre_archivo, tipo_documento)
VALUES
(1, 'cotizacion_1.pdf', 'COTIZACION'),
(2, 'contrato_evento_2.pdf', 'CONTRATO'),
(3, 'resumen_evento_3.pdf', 'RESUMEN_EVENTO')
ON DUPLICATE KEY UPDATE
nombre_archivo = VALUES(nombre_archivo),
tipo_documento = VALUES(tipo_documento);

-- =========================================================
-- inventario-service -> inventario_db
-- =========================================================
INSERT INTO inventario_db.inventario
(id_inventario, id_insumo, stock, stock_minimo, activo)
VALUES
(1, 1, 500, 100, 1),
(2, 2, 300, 100, 1),
(3, 3, 150, 50, 1)
ON DUPLICATE KEY UPDATE
id_insumo = VALUES(id_insumo),
stock = VALUES(stock),
stock_minimo = VALUES(stock_minimo),
activo = VALUES(activo);

-- =========================================================
-- agenda-service -> agenda_db
-- =========================================================
INSERT INTO agenda_db.agenda
(id_agenda, fecha_evento, descripcion, estado)
VALUES
(1, '2026-06-10', 'Evento infantil en Providencia', 'PROGRAMADO'),
(2, '2026-07-15', 'Matrimonio en San Miguel', 'CONFIRMADO'),
(3, '2026-08-01', 'Fiesta retro en La Florida', 'PENDIENTE')
ON DUPLICATE KEY UPDATE
fecha_evento = VALUES(fecha_evento),
descripcion = VALUES(descripcion),
estado = VALUES(estado);

COMMIT;
