-- Esquema base del alcance: reservas, control de acceso/aforo y seguridad.
-- Compatible con MySQL 8 / MariaDB reciente. Hibernate completa las tablas de apoyo
-- de las entidades que permanecen en el código histórico del proyecto.
CREATE DATABASE IF NOT EXISTS discoteca_mia
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE discoteca_mia;

CREATE TABLE IF NOT EXISTS tblUsuario (
  idUsuario BIGINT NOT NULL AUTO_INCREMENT,
  nombres VARCHAR(255),
  apellidos VARCHAR(255),
  dni VARCHAR(255),
  correo VARCHAR(255),
  contrasena VARCHAR(255),
  estado VARCHAR(255),
  rol VARCHAR(255),
  PRIMARY KEY (idUsuario),
  UNIQUE KEY uk_usuario_dni (dni),
  UNIQUE KEY uk_usuario_correo (correo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblEventoTematico (
  idEvento BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(255),
  tematica VARCHAR(255),
  fecha DATE,
  precioEntrada DECIMAL(19,2),
  estado VARCHAR(255),
  version BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (idEvento),
  UNIQUE KEY uk_evento_nombre_fecha (nombre, fecha),
  KEY idx_evento_fecha_estado (fecha, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblCampanaPromocional (
  idCampana BIGINT NOT NULL AUTO_INCREMENT,
  idEvento BIGINT NOT NULL,
  nombre VARCHAR(255),
  fechaInicio DATE,
  fechaFin DATE,
  descuento DECIMAL(19,2),
  comisionPorPromotor DECIMAL(19,2),
  estado VARCHAR(255),
  PRIMARY KEY (idCampana),
  KEY idx_campana_evento_estado (idEvento, estado),
  KEY idx_campana_vigencia (fechaInicio, fechaFin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblMesaBox (
  idMesaBox BIGINT NOT NULL AUTO_INCREMENT,
  tipo VARCHAR(255),
  ubicacion VARCHAR(255),
  capacidad INT,
  estado VARCHAR(255),
  version BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (idMesaBox)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblComprobanteAdelanto (
  idComprobante BIGINT NOT NULL AUTO_INCREMENT,
  idReserva BIGINT,
  monto DECIMAL(19,2),
  medioPago VARCHAR(255),
  numeroOperacion VARCHAR(255),
  fecha DATETIME(6),
  idUsuario BIGINT,
  version BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (idComprobante),
  KEY idx_abono_usuario_reserva (idUsuario, idReserva),
  CONSTRAINT fk_abono_usuario FOREIGN KEY (idUsuario) REFERENCES tblUsuario(idUsuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblReservaBox (
  idReserva BIGINT NOT NULL AUTO_INCREMENT,
  idEvento BIGINT,
  idMesaBox BIGINT,
  idComprobante BIGINT,
  nombreCliente VARCHAR(255),
  dniCliente VARCHAR(255),
  celularCliente VARCHAR(255),
  numeroPersonas INT,
  fechaReserva DATETIME(6),
  estado VARCHAR(255),
  idUsuario BIGINT,
  PRIMARY KEY (idReserva),
  KEY idx_reserva_evento_mesa_estado (idEvento, idMesaBox, estado),
  CONSTRAINT fk_reserva_evento FOREIGN KEY (idEvento) REFERENCES tblEventoTematico(idEvento),
  CONSTRAINT fk_reserva_mesa FOREIGN KEY (idMesaBox) REFERENCES tblMesaBox(idMesaBox),
  CONSTRAINT fk_reserva_abono FOREIGN KEY (idComprobante) REFERENCES tblComprobanteAdelanto(idComprobante),
  CONSTRAINT fk_reserva_usuario FOREIGN KEY (idUsuario) REFERENCES tblUsuario(idUsuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblBoletoAcceso (
  idBoleto BIGINT NOT NULL AUTO_INCREMENT,
  codigoQR VARCHAR(255),
  idEvento BIGINT,
  tipo VARCHAR(255),
  precio DECIMAL(19,2),
  estado VARCHAR(255),
  dniCliente VARCHAR(255),
  nombreCliente VARCHAR(255),
  fechaNacimientoCliente DATE,
  version BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (idBoleto),
  UNIQUE KEY uk_boleto_codigo (codigoQR),
  KEY idx_boleto_dni_estado_evento (dniCliente, estado, idEvento),
  CONSTRAINT fk_boleto_evento FOREIGN KEY (idEvento) REFERENCES tblEventoTematico(idEvento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblRegistroInvitados (
  idInvitado BIGINT NOT NULL AUTO_INCREMENT,
  idEvento BIGINT,
  idPromotor BIGINT,
  idCampana BIGINT,
  nombreCompleto VARCHAR(255),
  dni VARCHAR(255),
  fechaNacimiento DATE,
  fechaRegistro DATETIME(6),
  beneficio VARCHAR(255),
  estado VARCHAR(255),
  PRIMARY KEY (idInvitado),
  UNIQUE KEY uk_invitado_evento_dni (idEvento, dni),
  KEY idx_invitados_evento_nombre (idEvento, nombreCompleto),
  KEY idx_invitados_evento_dni (idEvento, dni),
  CONSTRAINT fk_invitado_evento FOREIGN KEY (idEvento) REFERENCES tblEventoTematico(idEvento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblRegistroAcceso (
  idAcceso BIGINT NOT NULL AUTO_INCREMENT,
  idEvento BIGINT,
  idInvitado BIGINT,
  dni VARCHAR(255),
  nombreCliente VARCHAR(255),
  fechaHoraIngreso DATETIME(6),
  aforoActual INT,
  PRIMARY KEY (idAcceso),
  KEY idx_acceso_evento (idEvento),
  KEY idx_acceso_invitado (idInvitado),
  CONSTRAINT fk_acceso_evento FOREIGN KEY (idEvento) REFERENCES tblEventoTematico(idEvento),
  CONSTRAINT fk_acceso_invitado FOREIGN KEY (idInvitado) REFERENCES tblRegistroInvitados(idInvitado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tblLogAuditoria (
  idLog BIGINT NOT NULL AUTO_INCREMENT,
  usuario VARCHAR(255),
  operacion VARCHAR(255),
  detalle VARCHAR(255),
  fecha DATETIME(6),
  PRIMARY KEY (idLog),
  KEY idx_auditoria_fecha_usuario (fecha, usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

