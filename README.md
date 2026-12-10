# DiscotecaMía – Mia Club Chosica

Sistema web de gestión de la discoteca Mia Club Chosica. Proyecto del curso Diseño y Arquitectura de Software (UTP).

**Tecnologías:** Spring Boot 4 (Spring MVC), Java 21, Thymeleaf, Tailwind CSS + daisyUI, Spring Data JPA y MySQL.

## Módulos (40 casos de uso)

| Módulo | Actores |
|---|---|
| Reservas de Boxes y Mesas | Encargado de Reservas, Cliente |
| Control de Acceso y Aforo | Seguridad |
| Eventos Temáticos | Administrador de Eventos |
| Campañas Promocionales y Comisiones | Administrador de Eventos, Promotor, Administrador General |
| Abastecimiento de Insumos | Encargado de Almacén, Administrador General |
| Comanda | Bartender, Cajero |
| Seguridad | Administrador de Sistemas, todos los usuarios |

## Requisitos

- JDK 21 (`JAVA_HOME` apuntando a él; se comprueba con `mvn -v`).
- MySQL 8 o MariaDB (XAMPP). No hace falta para probar: hay un modo con base en memoria.
- Maven no hace falta instalarlo: el proyecto trae `mvnw`.

## Cómo ejecutar

**Modo demostración (sin MySQL, con datos de ejemplo):**

```
Windows:      mvnw.cmd spring-boot:test-run
Linux/macOS:  ./mvnw spring-boot:test-run
```

**Con MySQL o MariaDB.** La clave de la base no va en ningún archivo; cada uno la define en su PC:

```
Windows (PowerShell):  $env:DB_USER="root"; $env:DB_PASSWORD="tu_clave"; .\mvnw.cmd spring-boot:run
Linux/macOS:           DB_USER=root DB_PASSWORD=tu_clave ./mvnw spring-boot:run
```

La base `discoteca_mia` y sus tablas se crean solas. El diseño completo de la base (24 tablas) está en `database/schema.sql`.

Luego se abre http://localhost:8080.

## Cuentas de prueba

Hay una cuenta por rol con el dominio `@discotecamia.test.com`:

- **Personal** (entra por "Acceso al personal"): `admin@` (Administrador de Sistemas), `general@`, `eventos@`, `almacen@`, `reservas@`, `seguridad@`, `cajero@`, `bartender@` y `promotor@` (Daniela Ríos).
- **Cliente** (entra por "Iniciar sesión"): `cliente@`.

Todas usan la misma contraseña. Para elegirla, se define la variable `ADMIN_PASSWORD` antes de arrancar (PowerShell: `$env:ADMIN_PASSWORD="..."`). Si no se define, se genera una y se muestra una sola vez en la consola.

**Pruebas automáticas:** `./mvnw test`

## Arquitectura

Monolito en capas con patrón **MVC**. La estructura coincide con los diagramas de componentes:

```
src/main/java/com/miaclub/
  controller/          <CUS>Controller, ManejadorErrores, SesionInterceptor (sesión y permisos por rol)
  model/
    dto/               <CUS>DTO: datos del formulario y validaciones
    entity/            entidades JPA (una por tabla tbl...)
    repository/        I<Entidad>Repository (Spring Data JPA)
    service/           I<Módulo>Service
    service/impl/      <Módulo>ServiceImpl: reglas de negocio de los DAS
    mapper/            <Entidad>Mapper: DTO <-> entidad
    evento/            OperacionRealizadaEvent
    exception/         ReglaNegocioException
  observer/            LogAuditoriaObserver
  strategy/            MetodoPagoStrategy y sus implementaciones
src/main/resources/
  view/                vistas Thymeleaf (layout, fragmentos y una carpeta por módulo)
  static/img/          imágenes
  application.properties
database/
  schema.sql           diseño de la base de datos
```

Flujo de un caso de uso: **Vista → Controller → Service → Mapper → Repository → Base de datos**.

## Patrones de diseño

- **Arquitectura:** MVC, Service Layer, Repository, DTO + Mapper.
- **Strategy (GoF):** medios de pago (`PagoEfectivo`, `PagoTarjeta`, `PagoTransferencia`). Lo usan Registrar Abono, Registrar Transacción, Actualizar Comanda y Registrar Pago de Comisión. La entidad financiera está simulada.
- **Observer (GoF):** los servicios publican `OperacionRealizadaEvent` y `LogAuditoriaObserver` lo guarda en el log de auditoría (CUS Consultar Log de Auditoría).
