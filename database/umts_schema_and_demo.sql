-- =============================================================================
-- UM Technical Services (UMTS) — Esquema MySQL / MariaDB y datos de demostración
-- =============================================================================

CREATE DATABASE IF NOT EXISTS `umts` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `umts`;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

-- -----------------------------------------------------------------------------
-- 1. Personas
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `personas` (
  `id_cliente` int(11) NOT NULL AUTO_INCREMENT,
  `nombres` varchar(255) NOT NULL,
  `apellidos` varchar(255) NOT NULL,
  `tipo_documento` enum('T.I.','C.C.','C. Ext','Pasaporte') NOT NULL,
  `numero_documento` varchar(255) NOT NULL,
  `tipo_telefono` enum('Celular','Fijo') DEFAULT NULL,
  `numero_telefono` varchar(50) DEFAULT NULL,
  `estado` tinyint(1) DEFAULT 0,
  `foto_url` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `numero_documento` (`numero_documento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 2. Roles
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `roles` (
  `id_rol` int(11) NOT NULL AUTO_INCREMENT,
  `nombre_rol` enum('Cliente','Administrador','Secretaria','Tecnico') DEFAULT NULL,
  `descripcion` text DEFAULT NULL,
  `estado` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 3. Servicios
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `servicios` (
  `id_servicio` int(11) NOT NULL AUTO_INCREMENT,
  `descripcion` longtext DEFAULT NULL,
  `nombre_servicio` varchar(255) DEFAULT NULL,
  `precio` decimal(38,0) DEFAULT NULL,
  `estado` varchar(255) DEFAULT 'Activo',
  PRIMARY KEY (`id_servicio`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 4. Correos
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `correos` (
  `id_correo` int(11) NOT NULL AUTO_INCREMENT,
  `id_cliente` int(11) DEFAULT NULL,
  `direccion_correo` varchar(255) NOT NULL,
  PRIMARY KEY (`id_correo`),
  UNIQUE KEY `direccion_correo` (`direccion_correo`),
  KEY `id_cliente` (`id_cliente`),
  CONSTRAINT `correos_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `personas` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 5. Direcciones
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `direcciones` (
  `id_direcciones` int(11) NOT NULL AUTO_INCREMENT,
  `id_cliente` int(11) DEFAULT NULL,
  `tipo_ubicacion` enum('Casa','Conjunto Residencial','Centro comercial','Edificio') NOT NULL,
  `direccion` varchar(255) NOT NULL,
  `nombre_lugar` varchar(255) DEFAULT NULL,
  `Numero_Local` varchar(50) DEFAULT NULL,
  `Numero_Oficina` varchar(50) DEFAULT NULL,
  `Bloque` varchar(50) DEFAULT NULL,
  `Interior` varchar(50) DEFAULT NULL,
  `apartamento` varchar(50) DEFAULT NULL,
  `manzana` varchar(50) DEFAULT NULL,
  `barrio` varchar(255) DEFAULT NULL,
  `localidad` varchar(255) DEFAULT NULL,
  `ciudad` varchar(255) DEFAULT NULL,
  `url` varchar(500) DEFAULT NULL,
  `informacion_adicional` text DEFAULT NULL,
  PRIMARY KEY (`id_direcciones`),
  KEY `id_cliente` (`id_cliente`),
  CONSTRAINT `direcciones_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `personas` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 6. Usuarios
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `usuarios` (
  `id_usuario` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `fecha_ultima_conexion` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `duracion_conexion` int(11) DEFAULT NULL,
  `id_cliente` int(11) DEFAULT NULL,
  `estado` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `username` (`username`),
  KEY `id_cliente` (`id_cliente`),
  CONSTRAINT `usuarios_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `personas` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 7. Usuarios - Roles (N:M)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `usuarios_roles` (
  `id_usuario_rol` int(11) NOT NULL AUTO_INCREMENT,
  `id_usuario` int(11) NOT NULL,
  `id_rol` int(11) NOT NULL,
  PRIMARY KEY (`id_usuario_rol`),
  UNIQUE KEY `id_usuario` (`id_usuario`,`id_rol`),
  KEY `id_rol` (`id_rol`),
  CONSTRAINT `usuarios_roles_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`),
  CONSTRAINT `usuarios_roles_ibfk_2` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 8. Solicitudes de Servicio
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `solicitudes_servicio` (
  `id_solicitud` int(11) NOT NULL AUTO_INCREMENT,
  `estado` varchar(255) DEFAULT NULL,
  `fecha_completado` datetime DEFAULT NULL,
  `fecha_programada` datetime DEFAULT NULL,
  `fecha_solicitud` datetime DEFAULT NULL,
  `observaciones_cliente` longtext DEFAULT NULL,
  `url` varchar(255) DEFAULT NULL,
  `id_cliente` int(11) DEFAULT NULL,
  `id_servicio` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_solicitud`),
  KEY `FK_solicitudes_servicio_id_servicio` (`id_servicio`),
  KEY `FK_solicitudes_servicio_id_cliente` (`id_cliente`),
  CONSTRAINT `FK_solicitudes_servicio_id_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `personas` (`id_cliente`),
  CONSTRAINT `FK_solicitudes_servicio_id_servicio` FOREIGN KEY (`id_servicio`) REFERENCES `servicios` (`id_servicio`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 9. Asignaciones de Técnicos
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `asignaciones_tecnicos` (
  `id_asignacion` int(11) NOT NULL AUTO_INCREMENT,
  `fecha_asignacion` datetime DEFAULT NULL,
  `observaciones` longtext DEFAULT NULL,
  `id_solicitud` int(11) DEFAULT NULL,
  `id_tecnico` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_asignacion`),
  KEY `FK_asignaciones_tecnicos_id_solicitud` (`id_solicitud`),
  KEY `FK_asignaciones_tecnicos_id_tecnico` (`id_tecnico`),
  CONSTRAINT `FK_asignaciones_tecnicos_id_solicitud` FOREIGN KEY (`id_solicitud`) REFERENCES `solicitudes_servicio` (`id_solicitud`),
  CONSTRAINT `FK_asignaciones_tecnicos_id_tecnico` FOREIGN KEY (`id_tecnico`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 10. Feedback de Servicio
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `feedback_servicio` (
  `id_feedback` int(11) NOT NULL AUTO_INCREMENT,
  `calificacion` int(11) DEFAULT NULL,
  `comentario` longtext DEFAULT NULL,
  `fecha_feedback` datetime DEFAULT NULL,
  `id_solicitud` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_feedback`),
  KEY `FK_feedback_servicio_id_solicitud` (`id_solicitud`),
  CONSTRAINT `FK_feedback_servicio_id_solicitud` FOREIGN KEY (`id_solicitud`) REFERENCES `solicitudes_servicio` (`id_solicitud`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 11. Tokens de Recuperación
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `tokens_recuperacion` (
  `id_token` int(11) NOT NULL AUTO_INCREMENT,
  `id_usuario` int(11) NOT NULL,
  `token` varchar(255) NOT NULL,
  `fecha_expiracion` datetime NOT NULL,
  PRIMARY KEY (`id_token`),
  KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `tokens_recuperacion_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =============================================================================
-- Datos de demostración (sanitizados para entorno de portafolio / pruebas)
-- =============================================================================

INSERT INTO `roles` (`id_rol`, `nombre_rol`, `descripcion`, `estado`) VALUES
(1, 'Cliente', 'Acceso al portal de clientes para solicitud y seguimiento de servicios', 1),
(2, 'Administrador', 'Administración integral de usuarios, roles, técnicos, servicios y órdenes', 1),
(3, 'Secretaria', 'Apoyo operativo en agendamiento y atención al cliente', 1),
(4, 'Tecnico', 'Gestión y ejecución de órdenes de servicio asignadas', 1);

INSERT INTO `servicios` (`id_servicio`, `descripcion`, `nombre_servicio`, `precio`, `estado`) VALUES
(1, 'Revisión técnica, diagnóstico integral y cotización de impresoras láser e inyección', 'Diagnóstico Impresoras', 45000, 'Activo'),
(2, 'Limpieza interna, lubricación, calibración de rodillos y pruebas de impresión', 'Mant. Preventivo Impresora', 85000, 'Activo'),
(3, 'Cambio o reparación de unidad fusora y película térmica', 'Reparación Fusora', 180000, 'Activo'),
(4, 'Reemplazo de rodillos de arrastre y sensores de papel', 'Kit de Arrastre', 145000, 'Activo'),
(5, 'Mantenimiento preventivo, limpieza térmica y optimización de PC o portátil', 'Mant. Preventivo PC', 95000, 'Activo'),
(6, 'Formateo seguro, instalación de sistema operativo y controladores', 'Formateo e Instalación OS', 70000, 'Activo'),
(7, 'Configuración de impresión en red corporativa, escáner SMB y políticas', 'Impresión en Red', 120000, 'Activo'),
(8, 'Diagnóstico avanzado y soporte correctivo para equipos de cómputo', 'Soporte Correctivo PC', 110000, 'Activo');

INSERT INTO `personas` (`id_cliente`, `nombres`, `apellidos`, `tipo_documento`, `numero_documento`, `tipo_telefono`, `numero_telefono`, `estado`, `foto_url`) VALUES
(1, 'Administrador', 'UMTS', 'C.C.', '1000000001', 'Celular', '3000000001', 1, NULL),
(2, 'Cliente', 'Demo', 'C.C.', '1000000002', 'Celular', '3000000002', 1, NULL),
(3, 'Técnico', 'Demo', 'C.C.', '1000000003', 'Celular', '3000000003', 1, NULL);

INSERT INTO `correos` (`id_correo`, `id_cliente`, `direccion_correo`) VALUES
(1, 1, 'admin@umts.example.com'),
(2, 2, 'cliente@umts.example.com'),
(3, 3, 'tecnico@umts.example.com');

INSERT INTO `direcciones` (`id_direcciones`, `id_cliente`, `tipo_ubicacion`, `direccion`, `nombre_lugar`, `barrio`, `localidad`, `ciudad`, `informacion_adicional`) VALUES
(1, 1, 'Edificio', 'Calle 100 # 15-20', 'Sede Principal', 'Chicó', 'Chapinero', 'Bogotá', 'Oficina administrativa'),
(2, 2, 'Casa', 'Carrera 10 # 20-30', 'Residencia', 'Centro', 'Santa Fe', 'Bogotá', 'Cliente de demostración');

INSERT INTO `usuarios` (`id_usuario`, `username`, `password`, `fecha_ultima_conexion`, `duracion_conexion`, `id_cliente`, `estado`) VALUES
(1, 'admin', 'admin123', NOW(), NULL, 1, 1),
(2, 'cliente', '123', NOW(), NULL, 2, 1),
(3, 'tecnico', '123', NOW(), NULL, 3, 1);

INSERT INTO `usuarios_roles` (`id_usuario_rol`, `id_usuario`, `id_rol`) VALUES
(1, 1, 2),
(2, 2, 1),
(3, 3, 4);

INSERT INTO `solicitudes_servicio` (`id_solicitud`, `estado`, `fecha_completado`, `fecha_programada`, `fecha_solicitud`, `observaciones_cliente`, `url`, `id_cliente`, `id_servicio`) VALUES
(1, 'Agendado', NULL, DATE_ADD(NOW(), INTERVAL 1 DAY), NOW(), 'Revisión preventiva de impresora láser corporativa', NULL, 2, 1),
(2, 'Completado', NOW(), NOW(), DATE_SUB(NOW(), INTERVAL 2 DAY), 'Mantenimiento preventivo anual', NULL, 2, 2),
(3, 'Completado', NOW(), NOW(), DATE_SUB(NOW(), INTERVAL 3 DAY), 'Calibración y limpieza general', NULL, 2, 2),
(4, 'Completado', NOW(), NOW(), DATE_SUB(NOW(), INTERVAL 4 DAY), 'Cambio de unidad fusora', NULL, 2, 3),
(5, 'En Proceso', NULL, NOW(), DATE_SUB(NOW(), INTERVAL 1 DAY), 'Reemplazo kit de arrastre bandeja 1', NULL, 2, 4),
(6, 'Completado', NOW(), NOW(), DATE_SUB(NOW(), INTERVAL 5 DAY), 'Mantenimiento preventivo PC oficina', NULL, 2, 5),
(7, 'Agendado', NULL, DATE_ADD(NOW(), INTERVAL 2 DAY), NOW(), 'Configuración de impresión en red', NULL, 2, 7);

INSERT INTO `asignaciones_tecnicos` (`id_asignacion`, `fecha_asignacion`, `observaciones`, `id_solicitud`, `id_tecnico`) VALUES
(1, NOW(), 'Diagnóstico inicial en sitio', 1, 3);

INSERT INTO `feedback_servicio` (`id_feedback`, `calificacion`, `comentario`, `fecha_feedback`, `id_solicitud`) VALUES
(1, 5, 'Excelente mantenimiento preventivo, equipo funcionando sin inconvenientes.', NOW(), 2),
(2, 5, 'Servicio puntual y calibración precisa.', NOW(), 3),
(3, 4, 'Buena reparación de unidad fusora y pruebas completas.', NOW(), 4),
(4, 5, 'Mantenimiento preventivo muy completo para el equipo de oficina.', NOW(), 6);

COMMIT;
