-- Diseño físico de la base de datos de DiscotecaMía (los 7 módulos, 24 tablas).
-- Generado desde las entidades JPA (@Table) con el dialecto de MySQL; coincide con el paquete
-- BDMySQL de los diagramas de componentes (tblDetalleComanda y tblDetalleOrdenCompra guardan
-- el detalle de la comanda y de la orden de compra).
-- Compatible con MySQL 8 / MariaDB. La aplicación también crea las tablas sola (ddl-auto=update).
CREATE DATABASE IF NOT EXISTS discoteca_mia
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE discoteca_mia;

create table if not exists tblBoletoAcceso (
    fechaNacimientoCliente date,
    precio decimal(38,2),
    idBoleto bigint not null auto_increment,
    idEvento bigint,
    version bigint not null,
    codigoQR varchar(255),
    dniCliente varchar(255),
    estado varchar(255),
    nombreCliente varchar(255),
    tipo varchar(255),
    primary key (idBoleto)
) engine=InnoDB;

create table if not exists tblCampanaPromocional (
    comisionPorPromotor decimal(38,2),
    descuento decimal(38,2),
    fechaFin date,
    fechaInicio date,
    idCampana bigint not null auto_increment,
    idEvento bigint,
    estado varchar(255),
    nombre varchar(255),
    primary key (idCampana)
) engine=InnoDB;

create table if not exists tblComandaPedido (
    total decimal(38,2),
    fechaHora datetime(6),
    idComanda bigint not null auto_increment,
    idMesaBox bigint,
    version bigint not null,
    estado varchar(255),
    primary key (idComanda)
) engine=InnoDB;

create table if not exists tblComprobanteAdelanto (
    monto decimal(38,2),
    fecha datetime(6),
    idComprobante bigint not null auto_increment,
    idReserva bigint,
    idUsuario bigint,
    version bigint not null,
    medioPago varchar(255),
    numeroOperacion varchar(255),
    primary key (idComprobante)
) engine=InnoDB;

create table if not exists tblComprobantePago (
    total decimal(38,2),
    fecha datetime(6),
    idComanda bigint,
    idComprobante bigint not null auto_increment,
    documento varchar(255),
    serieNumero varchar(255),
    tipo varchar(255),
    primary key (idComprobante)
) engine=InnoDB;

create table if not exists tblDetalleComanda (
    cantidad integer,
    precioUnitario decimal(38,2),
    idComanda bigint not null,
    idProducto bigint
) engine=InnoDB;

create table if not exists tblDetalleOrdenCompra (
    cantidad integer,
    idOrden bigint not null,
    idProducto bigint
) engine=InnoDB;

create table if not exists tblEventoTematico (
    fecha date,
    precioEntrada decimal(38,2),
    idEvento bigint not null auto_increment,
    version bigint not null,
    estado varchar(255),
    nombre varchar(255),
    tematica varchar(255),
    primary key (idEvento)
) engine=InnoDB;

create table if not exists tblLiquidacionComision (
    cantidadIngresos integer,
    fechaCalculo date,
    fechaLiquidacion date,
    fechaPago date,
    montoComision decimal(38,2),
    idEvento bigint,
    idLiquidacion bigint not null auto_increment,
    idPromotor bigint,
    version bigint not null,
    estado varchar(255),
    metodoPago varchar(255),
    numeroOperacion varchar(255),
    primary key (idLiquidacion)
) engine=InnoDB;

create table if not exists tblListadoProducto (
    precio decimal(38,2),
    stockActual integer,
    stockMinimo integer,
    idProducto bigint not null auto_increment,
    version bigint not null,
    categoria varchar(255),
    nombre varchar(255),
    primary key (idProducto)
) engine=InnoDB;

create table if not exists tblListadoPromotores (
    fechaAsignacion date,
    idAsignacion bigint not null auto_increment,
    idCampana bigint,
    idEvento bigint,
    idPromotor bigint,
    primary key (idAsignacion)
) engine=InnoDB;

create table if not exists tblLogAuditoria (
    fecha datetime(6),
    idLog bigint not null auto_increment,
    detalle varchar(255),
    operacion varchar(255),
    usuario varchar(255),
    primary key (idLog)
) engine=InnoDB;

create table if not exists tblMesaBox (
    capacidad integer,
    idMesaBox bigint not null auto_increment,
    version bigint not null,
    estado varchar(255),
    tipo varchar(255),
    ubicacion varchar(255),
    primary key (idMesaBox)
) engine=InnoDB;

create table if not exists tblMovimientoAlmacen (
    cantidad integer,
    fecha datetime(6),
    idMovimiento bigint not null auto_increment,
    idOrden bigint,
    idProducto bigint,
    motivo varchar(255),
    tipo varchar(255),
    primary key (idMovimiento)
) engine=InnoDB;

create table if not exists tblOrdenCompra (
    fecha date,
    fechaAutorizacion date,
    total decimal(38,2),
    idOrden bigint not null auto_increment,
    idProveedor bigint,
    version bigint not null,
    estado varchar(255),
    primary key (idOrden)
) engine=InnoDB;

create table if not exists tblPresupuestoEvento (
    montoTotal decimal(38,2),
    idEvento bigint,
    idPresupuesto bigint not null auto_increment,
    version bigint not null,
    detalle varchar(2000),
    estado varchar(255),
    primary key (idPresupuesto)
) engine=InnoDB;

create table if not exists tblPromotor (
    porcentajeComision decimal(38,2),
    idPromotor bigint not null auto_increment,
    idUsuario bigint,
    version bigint not null,
    nombres varchar(255),
    redSocial varchar(255),
    primary key (idPromotor)
) engine=InnoDB;

create table if not exists tblProveedor (
    idProveedor bigint not null auto_increment,
    estado varchar(255),
    razonSocial varchar(255),
    ruc varchar(255),
    telefono varchar(255),
    primary key (idProveedor)
) engine=InnoDB;

create table if not exists tblReclamo (
    fecha datetime(6),
    idOrden bigint,
    idReclamo bigint not null auto_increment,
    descripcion varchar(1000),
    estado varchar(255),
    tipo varchar(255),
    primary key (idReclamo)
) engine=InnoDB;

create table if not exists tblRegistroAcceso (
    aforoActual integer,
    fechaHoraIngreso datetime(6),
    idAcceso bigint not null auto_increment,
    idEvento bigint,
    idInvitado bigint,
    dni varchar(255),
    nombreCliente varchar(255),
    primary key (idAcceso)
) engine=InnoDB;

create table if not exists tblRegistroInvitados (
    fechaNacimiento date,
    fechaRegistro datetime(6),
    idCampana bigint,
    idEvento bigint,
    idInvitado bigint not null auto_increment,
    idPromotor bigint,
    beneficio varchar(255),
    dni varchar(255),
    estado varchar(255),
    nombreCompleto varchar(255),
    primary key (idInvitado)
) engine=InnoDB;

create table if not exists tblReservaBox (
    numeroPersonas integer,
    fechaReserva datetime(6),
    idComprobante bigint,
    idEvento bigint,
    idMesaBox bigint,
    idReserva bigint not null auto_increment,
    idUsuario bigint,
    celularCliente varchar(255),
    dniCliente varchar(255),
    estado varchar(255),
    nombreCliente varchar(255),
    primary key (idReserva)
) engine=InnoDB;

create table if not exists tblTransaccionPago (
    monto decimal(38,2),
    fecha datetime(6),
    idComanda bigint,
    idTransaccion bigint not null auto_increment,
    codigoAutorizacion varchar(255),
    estado varchar(255),
    medioPago varchar(255),
    primary key (idTransaccion)
) engine=InnoDB;

create table if not exists tblUsuario (
    intentosCodigo integer,
    codigoVence datetime(6),
    idUsuario bigint not null auto_increment,
    apellidos varchar(255),
    codigoRecuperacion varchar(255),
    contrasena varchar(255),
    correo varchar(255),
    dni varchar(255),
    estado varchar(255),
    nombres varchar(255),
    rol varchar(255),
    primary key (idUsuario)
) engine=InnoDB;

alter table tblBoletoAcceso 
   add constraint UKdurfdd02qm08h4c58u24wtls2 unique (codigoQR);

alter table tblComprobantePago 
   add constraint UKpu3glsioh1bxxacil5mak9ypm unique (idComanda);

alter table tblEventoTematico 
   add constraint uk_evento_nombre_fecha unique (nombre, fecha);

alter table tblListadoPromotores 
   add constraint uk_promotor_evento unique (idEvento, idPromotor);

alter table tblPresupuestoEvento 
   add constraint uk_presupuesto_evento unique (idEvento);

alter table tblReclamo 
   add constraint uk_reclamo_orden unique (idOrden);

alter table tblRegistroInvitados 
   add constraint uk_invitado_evento_dni unique (idEvento, dni);

alter table tblUsuario 
   add constraint UKoo6cqt5slvshyqqivs1x04chd unique (correo);

alter table tblUsuario 
   add constraint UK4qap1jyi44gy45ghvgds7f38 unique (dni);

alter table tblDetalleComanda 
   add constraint FKkm8qjtoxndkfnwf2ric2o1sp2 
   foreign key (idComanda) 
   references tblComandaPedido (idComanda);

alter table tblDetalleOrdenCompra 
   add constraint FK6jw26hse1cyaj31irdtkw7u75 
   foreign key (idOrden) 
   references tblOrdenCompra (idOrden);
