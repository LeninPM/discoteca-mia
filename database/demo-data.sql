-- Datos demostrativos opcionales. La aplicación también los crea automáticamente al iniciar.
-- Ejecutar únicamente en una base de pruebas.
USE discoteca_mia;

INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Noche Mia Demo', 'Música y entretenimiento', DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Noche Mia Demo');
INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Noche Urbana', 'Reggaetón y música urbana', DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Noche Urbana');
INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Retro Night', 'Clásicos de los 80 y 90', DATE_ADD(CURRENT_DATE, INTERVAL 21 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Retro Night');
INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Electro Experience', 'Música electrónica', DATE_ADD(CURRENT_DATE, INTERVAL 28 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Electro Experience');
INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Latin Party', 'Salsa, bachata y ritmos latinos', DATE_ADD(CURRENT_DATE, INTERVAL 35 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Latin Party');
INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Black & Red', 'Noche temática y DJ invitado', DATE_ADD(CURRENT_DATE, INTERVAL 42 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Black & Red');
INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Summer Beats', 'Hits y música para bailar', DATE_ADD(CURRENT_DATE, INTERVAL 49 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Summer Beats');
INSERT INTO tblEventoTematico (nombre, tematica, fecha, precioEntrada, estado)
SELECT 'Aniversario Mia Club', 'Celebración especial', DATE_ADD(CURRENT_DATE, INTERVAL 56 DAY), 30.00, 'Publicado'
WHERE NOT EXISTS (SELECT 1 FROM tblEventoTematico WHERE nombre = 'Aniversario Mia Club');

INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Preventa Mia', CURRENT_DATE, fecha, 15.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Noche Mia Demo' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Preventa Mia');
INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Promo Grupo', CURRENT_DATE, fecha, 10.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Noche Urbana' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Promo Grupo');
INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Noche Retro', CURRENT_DATE, fecha, 12.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Retro Night' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Noche Retro');
INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Early Access', CURRENT_DATE, fecha, 20.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Electro Experience' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Early Access');
INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Ritmo Latino', CURRENT_DATE, fecha, 10.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Latin Party' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Ritmo Latino');
INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Black Friday Mia', CURRENT_DATE, fecha, 18.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Black & Red' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Black Friday Mia');
INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Verano Mia', CURRENT_DATE, fecha, 15.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Summer Beats' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Verano Mia');
INSERT INTO tblCampanaPromocional (idEvento, nombre, fechaInicio, fechaFin, descuento, comisionPorPromotor, estado)
SELECT idEvento, 'Aniversario Mia', CURRENT_DATE, fecha, 25.00, 5.00, 'Activa' FROM tblEventoTematico e
WHERE e.nombre = 'Aniversario Mia Club' AND NOT EXISTS (SELECT 1 FROM tblCampanaPromocional c WHERE c.idEvento = e.idEvento AND c.nombre = 'Aniversario Mia');

INSERT INTO tblMesaBox (tipo, ubicacion, capacidad, estado)
SELECT 'Box', 'Zona VIP A', 8, 'Disponible' WHERE NOT EXISTS (SELECT 1 FROM tblMesaBox WHERE ubicacion = 'Zona VIP A');
INSERT INTO tblMesaBox (tipo, ubicacion, capacidad, estado)
SELECT 'Box', 'Zona VIP B', 10, 'Disponible' WHERE NOT EXISTS (SELECT 1 FROM tblMesaBox WHERE ubicacion = 'Zona VIP B');
INSERT INTO tblMesaBox (tipo, ubicacion, capacidad, estado)
SELECT 'Box', 'Zona VIP C', 12, 'Disponible' WHERE NOT EXISTS (SELECT 1 FROM tblMesaBox WHERE ubicacion = 'Zona VIP C');
INSERT INTO tblMesaBox (tipo, ubicacion, capacidad, estado)
SELECT 'Mesa', 'Zona central 01', 4, 'Disponible' WHERE NOT EXISTS (SELECT 1 FROM tblMesaBox WHERE ubicacion = 'Zona central 01');
INSERT INTO tblMesaBox (tipo, ubicacion, capacidad, estado)
SELECT 'Mesa', 'Zona central 02', 4, 'Disponible' WHERE NOT EXISTS (SELECT 1 FROM tblMesaBox WHERE ubicacion = 'Zona central 02');
INSERT INTO tblMesaBox (tipo, ubicacion, capacidad, estado)
SELECT 'Mesa', 'Terraza 01', 6, 'Disponible' WHERE NOT EXISTS (SELECT 1 FROM tblMesaBox WHERE ubicacion = 'Terraza 01');
