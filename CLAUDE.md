# CLAUDE.md – Contexto para continuar el proyecto en otra sesión

Lee también `AGENTS.md` (reglas de código) y `README.md` (cómo ejecutar y receta de cada CUS). Responde en español, directo y sin relleno.

## Contexto
- Proyecto del curso Diseño y Arquitectura de Software (UTP): sistema web de la discoteca **Mia Club Chosica** ("DiscotecaMía").
- 40 CUS en 7 módulos: Seguridad, Control de Acceso y Aforo, Reservas de Boxes y Mesas, Abastecimiento de Insumos, Eventos Temáticos, Comanda, y Campañas Promocionales y Comisiones a Promotores.
- El modelado está en IBM Rational Software Architect: `Modelado de Análisis.emx` (versión vigente: **v8**, del 08/12) y el informe en Word (versión vigente: **v5**). El código debe coincidir con los diagramas de componentes, los DAS y las ECUS.

## Decisiones ya tomadas (no volver a discutir salvo que el usuario lo pida)
- Monolito Spring Boot 4 + Thymeleaf + Tailwind CSS/daisyUI (CDN) + Spring Data JPA + MySQL.
- Patrones: MVC (arquitectónico), Service Layer (interfaz + Impl), Repository (JPA, sin Impl), DTO con Mapper, Observer (log de auditoría con eventos de Spring) y Strategy (medios de pago, solo en Registrar Transacción, Registrar Abono, Actualizar Comanda y Registrar Pago de Comisión).
- Se descartaron Facade, Factory Method y Singleton.
- Controladores y servicios separados por actor (SRP): Autenticacion/Usuario, Almacen/Catalogo, EventoTematico/EnvioInformacion, etc. La lista completa de 22 controladores y 36 plantillas está en los diagramas de componentes del modelo v6.
- En los DAS no se usan fórmulas, símbolos (=, <, >) ni nombres de tablas: lenguaje normal más controles de pantalla (cuadro combinado, campo de texto, grilla, botón).

## Fuentes (en la carpeta del proyecto, no están en el código)
- `ProyectoDiscotecaMia_v6.zip`: modelo RSA v6. Los `.emx` son XML: los DAS son `uml:Activity` llamados `DAS_<CUS>` y los diagramas de componentes se llaman `DiagramaDeComponente_<CUS>`. Se leen con Python (`xml.etree`), sin abrir RSA. Los actores por CUS están en `Modelado de Casos de Uso de Sistema.emx`.
- `avance-discotecaMia_v5.docx`: informe (ECUS en 4.5, actores en 4.1). `Correcciones_y_pendientes_v6.docx`: qué cambió en v6. Si la ECUS v5 y el DAS v6 no coinciden, manda el **DAS v6** (punto 4.4 de las correcciones).
- Roles = actores que heredan de Usuario en el modelo de CUS v6: Administrador General, Administrador de Eventos, Administrador de Sistemas, Encargado de Almacén, Encargado de Reservas, Seguridad, Cajero, Bartender y Promotor.

## Estado del código (01/12)
- Base lista y probada: layout, fragments/campos, ManejadorErrores, ReglaNegocioException, OperacionRealizadaEvent, LogAuditoriaObserver, estrategias de pago.
- CUS de ejemplo: **Registrar Abono** (`RegistrarAbonoTest`, 5 pruebas). **Ojo:** no coincide con su DAS v6 (ver Pendientes).
- **Iniciar Sesión** hecho según el DAS v6 y su diagrama de componentes (`IniciarSesionTest`, 11 pruebas). Mensajes del DAS: "Complete los campos obligatorios", "Credenciales incorrectas" y "Bienvenido usuario". Plantilla `view/login.html` (en la raíz, como en el diagrama). El usuario va en la sesión como `usuario`, una copia sin la contraseña. `SesionInterceptor` exige sesión y revisa el rol con su mapa `PERMISOS`; `layout.html` usa ese mismo mapa para armar el menú. El log ya guarda el correo del usuario, ya no "sistema".
- **Módulo Seguridad completo (6/6 CUS)**, según los DAS v6, con una prueba por CUS: Registrar Usuario, Cambiar Contraseña, Recuperar Contraseña, Gestionar Usuario y Consultar Log de Auditoría. En total `mvn test` da 43/43. Decisiones [verificar]:
  - Recuperar Contraseña **simula** el envío del correo: el código sale en la consola. Vale 15 minutos y se guarda cifrado. Para enviarlo de verdad hace falta `spring-boot-starter-mail` y una cuenta SMTP, con la clave en una variable de entorno.
  - Registrar Usuario crea la cuenta **sin rol**, y el Administrador de Sistemas se lo asigna en Gestionar Usuario. Su DAS no pide un mínimo de 12 caracteres, aunque Cambiar Contraseña sí; Recuperar Contraseña tampoco lo pide.
  - Gestionar Usuario rechaza un DNI o correo que ya tiene otro usuario con "El usuario ya se encuentra registrado". Esa regla no está en el DAS, pero sin ella la base daría error.
  - Recuperar Contraseña dice "El correo no está registrado", como pide el DAS, y eso revela qué correos existen. El código no tiene límite de intentos.
- **Módulo Reservas completo (4/4 CUS)** según los DAS v6: Registrar Abono (ya alineado con su DAS), Registrar Reserva, Consultar Disponibilidad de Boxes y Mesas y Actualizar Estado de Mesa. `mvn test` da 57/57. Cambios y decisiones [verificar]:
  - **Strategy rehecho:** `procesar(monto)` devuelve `ResultadoPago(respuesta, numeroOperacion, detalle)`, y la respuesta puede ser AUTORIZADA, RECHAZADA o SIN_RESPUESTA, como piden los DAS de pago. La entidad financiera está **simulada** y siempre autoriza; los otros caminos se prueban con una estrategia de prueba en `RegistrarAbonoTest`. Solo Pago de Comisión pide que el usuario escriba el N.° de operación.
  - **Abono y reserva:** primero se registra el abono, que genera una constancia con su N.° de abono. Luego, en Registrar Reserva, se elige ese abono en el cuadro combinado "Abono" (campo que no está en el DAS). Así se decide "¿Abono confirmado?", y el abono queda asociado a la reserva.
  - Registrar Reserva también rechaza el mismo box o mesa reservado dos veces para el mismo evento, con "Box o mesa no disponible" (sale de la ECUS v5, no del DAS v6). Los datos del cliente se guardan en tblReservaBox, aunque el diagrama de clases tiene una clase Cliente aparte.
  - Disponibilidad: un box o mesa está libre para un evento si no tiene reserva en ese evento y no está en Mantenimiento. Los estados y cambios permitidos están en `MesaBox.TRANSICIONES`.
  - `EventoTematico` se creó ya (lo usan los cuadros combinados), pero sus CUS son del módulo Eventos. `DatosDemo` (en src/test) carga eventos y mesas de ejemplo **solo** con `spring-boot:test-run`.
- **Módulo Eventos Temáticos completo (7/7 CUS)** según los DAS v6: Registrar Evento Temático (al terminar pasa a Registrar Envío con el evento elegido), Actualizar Estado de Evento, Registrar y Actualizar Presupuesto (misma plantilla), Registrar Asignación de Promotores, Consultar Lista de Promotores y Registrar Envío de Información del Evento. `mvn test` da 84/84. Decisiones [verificar]:
  - Ningún CUS da de alta promotores: el registro en tblPromotor se crea cuando Gestionar Usuario asigna el rol "Promotor".
  - `CampanaPromocional` se creó ya para el cuadro combinado "Campaña"; sus CUS son del módulo Campañas.
  - La grilla "Conceptos" tiene 5 filas fijas (sin JavaScript) y se guarda en `PresupuestoEvento.detalle` como "concepto: monto" por línea. Ningún CUS aprueba presupuestos, así que todos quedan "Pendiente".
  - Registrar Envío **simula** la notificación (sale en la consola) y la deja en el log de auditoría, porque el modelo no tiene tabla de envíos. En el cuadro combinado "Promotores" se elige "Todos los asignados" o uno solo.
  - Cancelar un evento anula sus reservas (estado "Anulada"); una reserva anulada ya no ocupa la mesa. Los boletos aún no existen. Los estados de evento son Programado, Publicado, Finalizado y Cancelado.
  - Actualizar Estado de Evento y Consultar Lista de Promotores no tienen actor en el modelo; se les dio al Administrador de Eventos.
- **Módulo Campañas Promocionales y Comisiones completo (8/8 CUS)** según los DAS v6: Registrar y Actualizar Campaña Promocional (misma plantilla), Registrar Padrón de Invitados (actor Promotor), Consultar Registro de Acceso, Registrar Comisiones, Registrar y Actualizar Liquidación (misma plantilla) y Registrar Pago de Comisión (actor Administrador General, usa el Strategy). `mvn test` da 114/114. Decisiones [verificar]:
  - La campaña pertenece a un evento y tiene "Descuento" (%) y "Comisión por promotor". Esta última se interpreta como **S/ por cada invitado que ingresa**. Una campaña está finalizada si su estado es "Finalizada" o si ya pasó su fecha de fin; ningún CUS la finaliza a mano.
  - Padrón: se agregó el campo **Fecha de nacimiento**, que el DAS no tiene pero necesita para "¿Es mayor de edad?". El cupo por promotor y evento es `miaclub.padron.cupo-por-promotor` (50, valor de ejemplo). El beneficio del invitado es el descuento de la campaña del evento. El usuario debe tener registro en tblPromotor.
  - Comisión = ingresos del promotor (invitados de su padrón que figuran en tblRegistroAcceso) × comisión de la campaña del evento. Si el evento no tiene campaña, sale "El evento no tiene una campaña con comisión por promotor" (mensaje que no está en el DAS).
  - tblLiquidacionComision usa un registro por promotor y evento, con los estados "Por liquidar" → "Pendiente" → "Pagada". Si se vuelve a registrar la comisión, se recalcula la que está por liquidar en vez de duplicarla.
  - En el pago, el N.° de operación lo escribe el usuario, como pide el DAS. Si la entidad no autoriza, sale "No hay respuesta de la entidad financiera" (no está en este DAS).
  - `RegistroAcceso` se creó ya; sus ingresos los registrará Control de Acceso (Registrar Ingreso de Aforo). `DatosDemo` carga 3 invitados de Daniela y 2 ingresos para la demo.
  - Consultar Registro de Acceso y Registrar Comisiones no tienen actor en el modelo; se les dio al Administrador de Eventos.
- **Módulo Control de Acceso y Aforo completo (3/3 CUS)** según los DAS v6, con actor Seguridad: Consultar Boleto de Acceso, Consultar Lista de Invitados y Registrar Ingreso de Aforo. `mvn test` da 125/125. Decisiones [verificar]:
  - **Ningún CUS crea boletos** (falta un "vender entrada" en el modelo). `BoletoAcceso` tiene código QR, evento, tipo, precio, estado (Vigente, Utilizado o Anulado) y los datos del cliente, incluida la fecha de nacimiento para "¿El cliente es mayor de edad?". Con test-run se cargan boletos de ejemplo (MIA-0001, MIA-0002 y MIA-0003, este último de un menor).
  - El campo "Boleto/DNI" acepta el código del boleto o un DNI de 8 dígitos; con el DNI se busca el boleto vigente del cliente. El aforo máximo es `miaclub.aforo.maximo` (300, valor de ejemplo), contado por evento.
  - Si el DNI del boleto está en el padrón de ese evento, el ingreso se enlaza al invitado (cuenta para la comisión de su promotor) y el invitado pasa a "Ingresó".
  - Cancelar un evento ahora también anula sus boletos vigentes; con eso se completa el paso del DAS de Actualizar Estado de Evento.
- **Módulo Abastecimiento de Insumos completo (7/7 CUS)** según los DAS v6: Consultar Stock, Registrar Orden de Compra, Actualizar Orden de Compra (autorizar o rechazar; Administrador General), Registrar Ingreso de Producto, Registrar Reclamo, Consultar Orden de Compra y Registrar Movimiento de Almacén. `mvn test` da 151/151. Decisiones [verificar]:
  - El detalle de la orden se guarda en `tblDetalleOrdenCompra` (@ElementCollection de `LineaOrdenCompra`), tabla que no está en el modelo; se necesita para comparar lo pedido con lo recibido. El total usa el precio del producto, porque no hay precio de compra. El código que se muestra es "OC-0001".
  - Registrar Orden: "¿El stock está por debajo del mínimo?" se revisa en cada producto pedido; si alguno no lo necesita, la orden se rechaza.
  - Ingreso de Producto: la orden se elige y se carga su detalle (GET con idOrden). Deben coincidir todas las cantidades; si coinciden, se crea una entrada por producto, sube el stock y la orden pasa a "Recibida".
  - Reclamo: se hace sobre la orden, porque su diagrama de componentes solo tiene tblOrdenCompra. La grilla "Ingresos" muestra las órdenes autorizadas y recibidas (si la recepción no cuadra, no se registra nada). Hay un reclamo por orden.
  - Ningún CUS registra proveedores ni productos: con test-run se cargan de ejemplo (5 productos, 3 bajo el mínimo, y 2 proveedores).
  - Consultar Orden de Compra no tiene actor en el modelo; lo usan el Encargado de Almacén y el Administrador General.
- **Módulo Comanda completo (5/5 CUS)** según los DAS v6: Consultar Catálogo y Registrar Comanda (Bartender); Actualizar Comanda, Registrar Transacción y Registrar Comprobante de Pago (Cajero). `mvn test` da 170/170. Decisiones [verificar]:
  - Registrar Comanda: el pedido en curso ("Agregar al pedido") se guarda en la sesión hasta "Registrar". El detalle queda en `tblDetalleComanda` (@ElementCollection), tabla que no está en el modelo. Al registrar **se descuenta el stock**; el DAS no lo dice, pero sin eso la pregunta "¿Hay stock suficiente?" no sirve.
  - Hay dos formas de cobrar. Actualizar Comanda hace transacción + boleta automática (B001, sin documento) y deja la comanda "Liquidada". Registrar Transacción cobra (el monto puede ser mayor que el total) y también la deja "Liquidada" para que no se cobre dos veces; esto último no está en su DAS.
  - Registrar Comprobante: se agregó el cuadro combinado "Comanda", porque el DAS pregunta "¿Comanda con pago registrado?" sin pedirla. Hay un comprobante por comanda; si ya existía la boleta automática, se vuelve a emitir con el tipo y documento elegidos. La serie es B001 o F001 y el número es el id. "Imprimir" usa `window.print()`. El mensaje "Comprobante registrado correctamente" no está en el DAS.
- **Probado con MySQL el 02/12:** con la MariaDB 10.4 de XAMPP (root sin clave; el servicio de Windows "mysql" necesita permisos de administrador, así que se arrancó `mysqld --standalone` como en el panel de XAMPP).
  - Se crearon las 24 tablas en la base `discoteca_mia` (utf8mb4). En Windows los nombres quedan en minúsculas (lower_case_table_names).
  - Flujo real por HTTP: Registrar Usuario → login del admin → Gestionar Usuario (rol) → login del nuevo usuario → Registrar Evento → Registrar Campaña → regla "Evento ya registrado" → log de auditoría con 6 registros. Todo correcto.
  - Aviso HHH000511: MariaDB se presenta como MySQL 5.5.5. Funciona; con MySQL 8 no aparece.
  - Con MySQL no hay datos de ejemplo: faltan mesas, productos, proveedores y boletos, que ningún CUS crea.
- **Datos de ejemplo cargados en MySQL el 02/12** (comando en el README; `DatosDemo` y `UsuarioInicial` no duplican datos).
  - Prueba de punta a punta contra MySQL, un flujo por módulo con su rol: abono → reserva (mesa Reservada); ingreso con boleto (y rechazo de menor de edad); comisión de Daniela con 3 ingresos (S/ 15) → liquidación → pago; orden de compra → autorización → ingreso (stock de 40 a 64); comanda → liquidación → factura F001; padrón. Todo correcto, con 29 operaciones en el log.
  - Verificación automática: los **218 componentes** (.java/.html) de los 40 diagramas de componentes existen en el código con el nombre exacto.
- **Revisión con Codex (02/12):** Codex CLI 0.173 está instalado con la cuenta de ChatGPT del usuario (gratis; sin clave de API). El plugin codex-plugin-cc no está disponible en la app de escritorio. Se usa así: `codex exec -s read-only --ephemeral -o <salida> "<instrucciones>"`, pasándole el código por stdin, porque en Windows el modo read-only bloquea hasta la lectura de archivos. Revisar el módulo Seguridad consumió unos 23 mil tokens. A raíz de esa revisión se corrigió:
  - Recuperar Contraseña: tras 5 intentos fallidos el código se anula (columna `intentosCodigo`; `noRollbackFor` para que el intento quede guardado) [verificar el número].
  - Gestionar Usuario: el administrador no puede cambiar su propio rol ni suspenderse ("No puede cambiar su propio rol ni suspender su propia cuenta", mensaje que no está en el DAS) [verificar].
  - Quedaron sin cambiar, por decisión del grupo o porque ya se sabía: "El correo no está registrado" revela qué correos existen (lo exige el DAS) y la clave generada del admin sale en el log si no se define ADMIN_PASSWORD.
- **Revisión de Codex al módulo Comanda (02/12):** unos 20 mil tokens, 8 hallazgos. Se descartaron 5 por no ser reales o estar ya documentados. Se corrigió:
  - **Cobro doble y stock negativo con usuarios simultáneos:** `@Version` (bloqueo optimista) en `ComandaPedido` y `ListadoProducto`. `ManejadorErrores` convierte `ObjectOptimisticLockingFailureException` en el mensaje "Otro usuario modificó estos datos al mismo tiempo. Revise e intente de nuevo" [verificar], y la operación se deshace. En MySQL las columnas `version` se agregaron solas (filas existentes con 0).
  - **Registrar Transacción:** se guarda como monto lo cobrado (el total autorizado), no lo entregado, y el vuelto se muestra en pantalla. Si la comanda ya está liquidada (por ejemplo, tras un doble clic) sale "La comanda ya fue liquidada" (mensaje de Actualizar Comanda; no está en este DAS) [verificar].
  - `mvn test` da 176/176 y se probó una venta con vuelto contra MySQL.
- **Revisión de Codex al módulo Reservas (02/12):** 10 hallazgos; se descartaron 8 por estar documentados como [verificar] o no ser reales. Se corrigió la concurrencia:
  - `@Version` en `MesaBox` y `ComprobanteAdelanto`.
  - Registrar Reserva carga la mesa con `IMesaBoxRepository.buscarParaReservar` (`OPTIMISTIC_FORCE_INCREMENT`), así la versión sube aunque el estado no cambie. Dos reservas simultáneas de la misma mesa o del mismo abono ya no pasan las dos; la segunda muestra el mensaje de cambio simultáneo de `ManejadorErrores`.
  - `mvn test` da 178/178. Probado en MySQL: columnas agregadas solas y reserva de la mesa 3 para un segundo evento (versión de 0 a 1).
- **Revisión de Codex a Abastecimiento y Campañas (02/12):** 12 hallazgos; 6 eran reales y todos de concurrencia. Se corrigió:
  - `@Version` en `OrdenCompra`, para que la orden no se reciba dos veces (stock sumado doble) ni se autorice y rechace a la vez.
  - `@Version` en `LiquidacionComision`, para que no haya pago ni liquidación doble.
  - `@Version` en `Promotor`, y el padrón carga al promotor con `IPromotorRepository.buscarParaPadron` (`OPTIMISTIC_FORCE_INCREMENT`), para que el cupo no se supere con registros simultáneos.
  - Restricciones únicas con nombre: `uk_reclamo_orden` (un reclamo por orden) y `uk_invitado_evento_dni` (un DNI por evento). `ManejadorErrores` también convierte `DataIntegrityViolationException` en el mensaje de cambio simultáneo.
  - **Ojo:** con `ddl-auto=update`, Hibernate **no** agrega `@Column(unique = true)` a una columna que ya existe; hay que usar `@Table(uniqueConstraints = @UniqueConstraint(name = ...))`.
  - `mvn test` da 183/183, y en MySQL se probó una segunda recepción y un segundo reclamo, ambos rechazados.
- **Revisión de Codex a Eventos y Control de Acceso (02/12):** 11 hallazgos; 7 eran reales. Se corrigió:
  - Control de Acceso:
    - `@Version` en `BoletoAcceso`, para que el boleto no registre dos ingresos.
    - `@Version` en `EventoTematico`; el ingreso carga el evento con `IEventoTematicoRepository.buscarParaIngreso` (`OPTIMISTIC_FORCE_INCREMENT`), para que el aforo no se supere en paralelo.
    - Por DNI se usa el boleto vigente del evento más próximo que no haya pasado (`buscarVigentesPorDni`).
    - Se rechazan los boletos de eventos pasados o cancelados. [verificar] El grupo puede exigir que el evento sea hoy.
  - Eventos: `@Version` en `PresupuestoEvento` y restricciones únicas `uk_presupuesto_evento`, `uk_promotor_evento` y `uk_evento_nombre_fecha`; esta última no la reportó Codex, pero es el mismo problema.
  - `mvn test` da 190/190 y se probó en MySQL (ingreso por DNI, segundo presupuesto y segunda asignación rechazados).
- **Codex revisó los 7 módulos:** 57 hallazgos en total, 20 reales y corregidos (casi todos de concurrencia).
- **GitHub:** https://github.com/LeninPM/discoteca-mia (**público**), con `origin/main` en el mismo commit que la copia local desde el 02/12. Antes de cada push, revisar que no haya contraseñas ni claves (el repositorio es público).
- **Git:** repositorio local creado el 02/12 en la rama `main`, con primer commit `d67816d`. `.gitignore` deja fuera los .docx y .zip (documentos del grupo, 35 MB) y `target/`. `.gitattributes` fija `mvnw` en LF. Hacer commit al terminar cada cambio; no hacer push sin que el usuario lo pida.
- **Diseño del front (02/12)** con Google Stitch, a partir del Instagram @miachosica. El sistema de diseño está en `diseno/stitch/sistema-de-diseno.md` y las 5 pantallas de referencia en `diseno/stitch/pantallas/`.
  - Se aplicó como tema "mia" de daisyUI en `layout.html`: fondo #050505, rojo Mia #DD010B, rosado #F25AAE, amarillo #FFDE00 solo para avisos; tipografías Mulish e Instrument Sans e íconos Material Symbols. Por eso las 36 plantillas no cambiaron de clases.
  - `layout.html` tiene barra lateral por módulos (`<details>`, filtrada con `puedeVer`) y, sin sesión, una pantalla centrada con el logo. Un script pequeño abre el módulo de la pantalla actual (no llama al servidor).
  - `fragments/campos.html`: nuevos fragmentos `modulo` (menú) y `estado(texto)` (insignia de color para la columna Estado de las grillas). `index.html` muestra una tarjeta por módulo según el rol.
  - Logo en `static/img/logo-mia.png` (sacado del Instagram); `SesionInterceptor` excluye `/img/**`. Las capturas del Instagram (`diseno/referencias-instagram/`) no se suben. [verificar] si el grupo puede usar el logo en un repositorio público.
- **Cliente que reserva (02/12)**, a pedido de una compañera ("para que el usuario reserve necesita registrarse"). En la ECUS v5 el actor de Registrar Reserva es "Usuario y Encargado de Reservas", y en el modelo v6 Usuario está asociado a Registrar Reserva. Decisiones [verificar]:
  - Registrar Usuario ya no crea la cuenta sin rol: le da el rol **"Usuario"** (`Usuario.CLIENTE`), el nombre del actor. El grupo puede preferir "Cliente".
  - El cliente ve Disponibilidad, Registrar abono y Registrar reserva; Estado de mesas sigue solo para el Encargado de Reservas. El formulario de reserva trae su nombre y DNI.
  - Nuevas columnas `idUsuario` en tblComprobanteAdelanto y tblReservaBox (quién la registró). El cliente solo ve y usa sus propios abonos; con uno ajeno sale "No se pudo confirmar el abono".
  - **No** se quitaron Eventos ni Almacén, aunque la compañera lo sugirió: el modelo v6 y el Word v5 tienen sus actores y ECUS. Registrar Ingreso de Aforo (actor "Usuario y Seguridad" en la ECUS) sigue solo para Seguridad.
  - Usuario demo `cliente@miaclub.test` ("Cliente de prueba", DNI 70000001). `ReservaClienteTest` (6 pruebas); `mvn test` da 196/196.
  - El front lo hará la compañera (tiene un prototipo en Figma, sin acceso de edición para nosotros).
- **Los 7 módulos y los 40 CUS están hechos.** Lo siguiente es revisar con el grupo los [verificar] de cada módulo (esta sección), comparar las entidades con el script SQL del grupo (pendiente 2) y probar con MySQL. La referencia de los 40 DAS se saca con el script de la sección Fuentes.
- Fuera de los diagramas (se agregaron por necesidad): `SesionInterceptor`, `UsuarioInicial` (primer usuario con `ADMIN_PASSWORD`, o una clave generada que se muestra en consola; con `miaclub.usuarios-demo=true`, uno por rol), `POST /logout` y `GET /` en AutenticacionController, y la columna `rol` en tblUsuario.
- `java.version` está en **21** (`pom.xml`). La PC del usuario tiene JDK 17, 20 y 21 en `C:\Program Files\Java\`. El error "release version 21 not supported" venía de que `JAVA_HOME` apuntaba a `jdk-20`: Maven compila con `JAVA_HOME`, no con el `java` del PATH. Hay que revisar con `mvn -v`, no con `java -version`.
- Confirmado el 01/12: con `JAVA_HOME` en `jdk-21`, `mvn test` pasa (5/5) y `mvn spring-boot:test-run` levanta en http://localhost:8080/reservas/abono.

## Rama `claude/dazzling-rubin-xavxe0` (06/12): integración de la versión de la compañera
- Código de la compañera del 03/12 sobre este `main`: Spring Security (CSRF, roles), portada pública (`PublicoController`, `view/publico/inicio.html`), scripts `database/schema-core.sql` (hoy reemplazado por `database/schema.sql`) y `demo-data.sql`, restablecimiento de contraseña por el administrador.
- Revisión del 06/12:
  - Ella había escrito las contraseñas de 4 cuentas de demostración en `UsuarioInicial`; se volvió a `ADMIN_PASSWORD` (variable de entorno; si no existe, se genera y sale en consola).
  - Pantallas movidas de `templates/` a `src/main/resources/view` (`spring.thymeleaf.prefix=classpath:/view/`), pedido del profesor.
  - `<<include>>` en Registrar Reserva (Consultar Disponibilidad, Registrar Abono) y Registrar Ingreso de Aforo (Consultar Boleto); `IncludeTest`.
  - Corregido: login no mostraba "Complete los campos obligatorios"; logout de la cadena de pruebas igual a la real; zona horaria de Lima en 2 pruebas.
  - `mvn test`: 80 de 108 pasan. Las 28 que fallan son por el recorte de alcance de abajo.
- Cambios del 08/12, pedidos por la compañera:
  - **Registrar Reserva en un solo formulario** con sus 3 `<<include>>`: Consultar Disponibilidad (grilla al elegir el evento, botón "Consultar disponibilidad"), Registrar Abono (monto y medio de pago; usa `IAbonoService`) y Actualizar Estado de Mesa (queda "Reservada" al registrar). Ya no se elige un abono registrado antes.
  - **Recuperar Contraseña según el DAS** (versión de `main`), con el correo simulado: el código se muestra en la misma página. Se quitó el restablecimiento por administrador (no está en los CUS).
  - Portada pública: se queda. El cliente ve primero la portada y reserva; el personal entra por "Acceso al personal" (`/personal`). Está en el diagrama de componentes de Iniciar Sesión (`PublicoController`, `view/publico/inicio.html`).
  - Código y diagramas de componentes coinciden archivo por archivo (modelo **v8**), salvo `MiaClubApplication` y `UsuarioInicial`, que son de arranque.
  - `mvn test`: 83 de 111 pasan; las 28 que fallan son de los módulos desactivados.
- **Pendiente del grupo antes de unir a `main`:** alcance de 3 módulos (Reservas, Control de Acceso, Seguridad) o los 7. Si son 7, faltan los `<<include>>` de Orden de Compra, Comanda, Comisiones, Liquidación, Evento Temático y Asignación de Promotores.

## Integración en `main` (09/12): los 7 módulos con las correcciones del profesor
- Decisión del grupo: se trabaja en `main` con **todo** (7 módulos, 40 CUS). Se partió de la integración de la compañera (con Registrar Reserva y Recuperar Contraseña) y se devolvieron los 4 módulos que ella había recortado: permisos (`SesionInterceptor`), lista de roles (`Usuario.ROLES`), cuentas demo y menú.
- Cuentas demo (`UsuarioInicial`, clave = `ADMIN_PASSWORD` o generada en consola): `admin@`, `reservas@`, `seguridad@`, `cliente@`, `general@`, `eventos@`, `almacen@`, `cajero@`, `bartender@` y `promotor@discotecamia.test.com`. La cuenta promotor es **Daniela Ríos**; con `test-run` tiene 3 invitados en "Noche de Salsa" (2 ingresaron).
- Menú y títulos con el **nombre exacto de cada CUS** (corrección de etiquetas). "Cancelar" vuelve a `/panel`, no a la portada.
- `<<include>>` y `<<extend>>` del modelo de casos de uso, todos con el mismo patrón: botón en el CUS base que abre la pantalla del incluido con `?volver=`, y botón "Usar…" que devuelve el dato al base (`IncludeTest`, 8 pruebas):
  - Asignación de Promotores → Consultar Lista de Promotores (devuelve el evento y marca los ya asignados).
  - Registrar Comisiones → Consultar Registro de Acceso; Registrar Liquidación → Registrar Comisiones.
  - Registrar Orden de Compra → Consultar Stock (devuelve productos y sugiere la cantidad hasta el mínimo).
  - Actualizar Orden de Compra y Registrar Ingreso de Producto → Consultar Orden de Compra. Registrar Reclamo (extend) desde Ingreso de Producto.
  - Registrar Comanda → Consultar Catálogo; Actualizar Comanda → Registrar Transacción → Registrar Comprobante de Pago.
  - Actualizar Estado de Evento (extend) desde Registrar Evento Temático. Registrar Evento → Registrar Envío ya existía.
- Verificado contra el modelo v9: los nombres de los 40 diagramas de componentes existen en el código; los 134 mensajes de los DAS están en el código (se ajustaron 2 textos de Abastecimiento al DAS). Se quitó de `UsuarioController` un `IAutenticacionService` que no se usaba y no estaba dibujado.
- `database/schema.sql`: las 24 tablas, generado desde las entidades con el dialecto de MySQL.
- `mvn test`: 211/211.
- [verificar] En Actualizar Comanda, "Registrar comprobante de pago" solo lista comandas ya cobradas: primero va Registrar Transacción.

## Pendientes
1. ~~Confirmar Java y que levante~~ Hecho. El 01/12 se creó la variable de **usuario** `JAVA_HOME=C:\Program Files\Java\jdk-21`, que tiene prioridad sobre la de sistema (sigue en `jdk-20`, sin tocar).
2. Pedir el script SQL de MySQL del grupo y ajustar las columnas de las entidades (hoy son provisionales).
3. ~~Iniciar Sesión y roles~~ Hecho con **manual + BCrypt** (`spring-security-crypto` en el pom). Sin CSRF: limitación conocida. Queda por confirmar con el grupo [verificar]:
   - La clase Usuario del diagrama de clases no tiene `rol`, pero el DAS pide "menú según el rol". Se agregó la columna.
   - ~~Un usuario suspendido podía entrar~~ Corregido el 02/12 a pedido del usuario. Después de "¿Correo y contraseña coinciden?" se revisa el estado; si no es "Activo", sale "El usuario está suspendido" (con una contraseña equivocada sigue saliendo "Credenciales incorrectas"). **Falta agregar esa decisión y su mensaje al DAS v6** en RSA. Una sesión ya abierta no se corta al suspender al usuario.
   - La ECUS v5 dice otra cosa que el DAS: "debe completar sus credenciales", "usuario no existe", "Bienvenido usuario al sistema", pantalla "Ingresar al Sistema" y botón "cancelar". Hay que actualizar la ECUS al DAS ("usuario no existe" además revela qué correos existen).
   - Registrar Abono solo tiene a la Entidad Financiera como actor en el modelo de CUS; se le dio permiso al Encargado de Reservas. Estos CUS no tienen actor directo: Actualizar Estado de Evento, Consultar Lista de Promotores, Consultar Orden de Compra, Consultar Registro de Acceso, Registrar Comisiones, Registrar Usuario y Recuperar Contraseña.
   - Promotor es actor en el modelo v6, pero falta en la tabla de actores del Word (4.1).
   - Cerrar sesión no está modelado y el mensaje "No tiene permiso para esta opción" no sale de ningún DAS.
3b. ~~Alinear Registrar Abono~~ Hecho el 01/12. Esto era lo pendiente: El DAS solo pide los campos Monto (numérico) y Medio de pago, con los mensajes "Complete todos los campos", "El abono no alcanza el mínimo requerido", "No hay respuesta de la entidad financiera" y "Abono registrado correctamente", más "Generar constancia del abono". El código tiene además N.° de reserva, N.° de operación, "La reserva ya tiene un abono registrado", "Medio de pago no válido" y los mensajes de las estrategias.
4. Confirmar el monto mínimo del abono (`miaclub.abono.monto-minimo=50`, valor de ejemplo).
5. Decidir si el formulario debe conservar los datos cuando falla una regla de negocio (hoy vuelve vacío).
6. Seguir con los otros 39 CUS usando la receta del README.
7. Documentación (la hacen ellos en RSA): recapturar las imágenes de los DAS (4.6.4), de los DSS (4.6.5) y de la realización de Eventos (4.6.3.5) desde el modelo v6. No hacer todavía los prototipos de ECUS.
8. Codex: `AGENTS.md` ya está listo. Para usarlo hace falta una clave de API de OpenAI del usuario, que **nunca** se pega en el chat.

## Reglas del usuario
- Nunca guardar contraseñas, tokens ni claves en archivos. Si aparece una, avisar de inmediato y recomendar cambiarla.
- Marcar con `[verificar]` lo que no se pueda confirmar. No inventar datos.
- Antes de cambiar `pom.xml` o agregar dependencias, explicar por qué.
