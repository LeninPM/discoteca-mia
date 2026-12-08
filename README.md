# DiscotecaMía – Mia Club Chosica

Sistema web monolítico: **Spring Boot 4 (Spring MVC) + Thymeleaf + Tailwind CSS/daisyUI + Spring Data JPA + MySQL**.

**Alcance:** 3 módulos y 13 CUS: Seguridad, Control de Acceso y Aforo, y Reservas de Boxes y Mesas.

## Requisitos

- JDK 21, y `JAVA_HOME` apuntando a él. Se comprueba con `mvn -v` (no con `java -version`): si sale "release version 21 not supported", `JAVA_HOME` apunta a un JDK anterior.
- MySQL 8 (para pruebas no hace falta: se usa H2 en memoria)
- IntelliJ IDEA o VS Code con extensiones de Java. Maven no hace falta instalarlo: viene `mvnw`.

## Cómo ejecutar

**Sin MySQL** (base en memoria, se borra al cerrar):

```
./mvnw spring-boot:test-run        (Windows: mvnw.cmd spring-boot:test-run)
```

Para entrar se usa un usuario de prueba por rol: `admin@miaclub.test` (Administrador de Sistemas), `reservas@miaclub.test`, `cajero@miaclub.test`, `bartender@miaclub.test`, `seguridad@miaclub.test`, `almacen@miaclub.test`, `eventos@miaclub.test`, `general@miaclub.test` y `promotor@miaclub.test`. La contraseña es la misma para todos: se genera al arrancar y aparece **una vez** en la consola, en la línea `Usuario inicial ... creado con la contraseña generada: ...`. Para elegirla, se define antes `ADMIN_PASSWORD` (`$env:ADMIN_PASSWORD="..."`).

**Con MySQL.** La clave no va en ningún archivo del proyecto; cada uno la define en su PC:

```
Windows (PowerShell):  $env:DB_USER="root"; $env:DB_PASSWORD="tu_clave"; .\mvnw.cmd spring-boot:run
Linux/macOS:           DB_USER=root DB_PASSWORD=tu_clave ./mvnw spring-boot:run
```

Luego se abre http://localhost:8080. La base `discoteca_mia` se crea sola, y Hibernate crea las tablas a partir de las entidades.

**Con XAMPP (MariaDB):** se inicia MySQL desde el panel de XAMPP (botón "Start") y se ejecuta con `$env:DB_USER="root"; .\mvnw.cmd spring-boot:run`. El usuario `root` de XAMPP no tiene clave, así que no hace falta `DB_PASSWORD`. Hibernate muestra el aviso `HHH000511 ... 5.5.5 version ... no longer supported` porque MariaDB se presenta como MySQL 5.5.5; se probó el 02/12 y funciona (se crean las 24 tablas, en utf8mb4).

Con MySQL **no** se cargan datos de ejemplo. Ningún CUS crea mesas/boxes, productos, proveedores ni boletos, así que esas pantallas quedan vacías hasta que el grupo cargue esos datos (por ejemplo, desde su script SQL) [verificar].

**Datos de ejemplo en MySQL** (para probar todo). Se ejecuta una sola vez con el sistema detenido. Crea un usuario por rol (`reservas@`, `cajero@`, etc. con `@miaclub.test`), eventos, mesas, productos, proveedores, boletos, promotores e invitados. No borra ni duplica lo que ya existe. La contraseña de los usuarios nuevos sale una vez en la consola, salvo que se defina antes `ADMIN_PASSWORD`. Luego se detiene con Ctrl+C y se arranca normal con `spring-boot:run`.

```
.\mvnw.cmd spring-boot:test-run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:mysql://localhost:3306/discoteca_mia?serverTimezone=America/Lima --spring.datasource.username=root --spring.datasource.password= --spring.jpa.hibernate.ddl-auto=update"
```

Importante: `--spring.jpa.hibernate.ddl-auto=update` es obligatorio. Sin él se usa la configuración de pruebas (`create-drop`), que **borra las tablas** al cerrar.

La primera vez, si `tblUsuario` está vacía, se crea un solo usuario Administrador de Sistemas. Su correo es `ADMIN_CORREO` (si no se define, `admin@miaclub.test`) y su clave es `ADMIN_PASSWORD`. Conviene definir las dos antes del primer arranque, igual que `DB_PASSWORD`. Si no se define la clave, se genera una y se muestra en la consola.

**Pruebas:** `./mvnw test`

## Estructura (igual que los diagramas de componentes)

```
src/main/java/com/miaclub/
  MiaClubApplication               arranque + PasswordEncoder (BCrypt)
  UsuarioInicial                   crea el primer usuario si tblUsuario está vacía (no está en los diagramas)
  controller/          CONTROLLER  <Módulo>Controller, ManejadorErrores, SesionInterceptor (sesión y roles)
  model/
    dto/               MODEL       <CUS>DTO (datos del formulario + validaciones)
    entity/                        entidades JPA (una por tabla tbl...)
    repository/                    I<Entidad>Repository (Spring Data JPA, sin Impl)
    service/                       I<Módulo>Service (interfaz)
    service/impl/                  <Módulo>ServiceImpl (reglas de negocio de los DAS)
    mapper/                        <Entidad>Mapper (DTO <-> entidad)
    evento/                        OperacionRealizadaEvent
    exception/                     ReglaNegocioException
  observer/            OBSERVER    LogAuditoriaObserver
  strategy/            STRATEGY    MetodoPagoStrategy y sus implementaciones
src/main/resources/
  view/                VIEW        layout.html, fragments/campos.html, login.html, <módulo>/<pantalla>.html
  application.properties
```

## Ejemplo completo: Registrar Abono

Sirve de modelo para los otros 39 CUS: `AbonoController` → `IAbonoService` / `AbonoServiceImpl` → `IComprobanteAdelantoRepository`, con `RegistrarAbonoDTO`, `ComprobanteAdelantoMapper`, la plantilla `reservas/abono.html`, Strategy para el medio de pago y Observer para el log. `RegistrarAbonoTest` prueba los caminos del DAS.

## Receta para agregar un CUS

Ejemplo con "Registrar Reclamo":

1. **Entidad** `model/entity/Reclamo.java` con `@Entity @Table(name = "tblReclamo")`. Si ya existe, se reutiliza.
2. **Repositorio** `model/repository/IReclamoRepository.java extends JpaRepository<Reclamo, Long>`. Se agregan solo las consultas que use el CUS, por ejemplo `existsByIdIngreso(...)`.
3. **DTO** `model/dto/RegistrarReclamoDTO.java`, con las validaciones de "¿Hay campos obligatorios vacíos?".
4. **Mapper** `model/mapper/ReclamoMapper.java`: convierte DTO → entidad.
5. **Servicio**: el método en `I<Módulo>Service` y su implementación en `<Módulo>ServiceImpl`.
   - Cada decisión del DAS es un `if` que lanza `new ReglaNegocioException("mensaje del DAS")`.
   - Si el CUS registra o actualiza datos, al final se publica `new OperacionRealizadaEvent(...)`.
6. **Controlador**: `@GetMapping` muestra el formulario y `@PostMapping` lo procesa. Los dos van en la **misma ruta**, porque así ManejadorErrores puede volver a la pantalla. Si el CUS registra datos, el usuario del log se toma con `@SessionAttribute("usuario") Usuario usuario`.
7. **Permiso**: se agrega la ruta y los roles (actores del modelo de CUS) en `PERMISOS` de `SesionInterceptor`. Sin esa línea, nadie puede entrar a la pantalla.
8. **Plantilla** `view/<módulo>/<pantalla>.html`, usando `layout` y los fragmentos de `fragments/campos.html`. Se agrega el enlace en el menú de `layout.html` con `th:if="${@sesionInterceptor.puedeVer(session.usuario, '/ruta')}"`.
9. **Prueba** que siga el DAS: campos vacíos, cada regla y el camino correcto. Las peticiones llevan `.sessionAttr("usuario", usuarioConRol)`.

Los nombres de clases, botones y mensajes tienen que ser **los mismos** de los diagramas de componentes y de los DAS.

## Pendientes conocidos

- Iniciar Sesión está hecho según el DAS v6 (`IniciarSesionTest`). Sin protección CSRF en los formularios: es una limitación conocida del enfoque manual.
- Registrar Abono **no** coincide todavía con su DAS v6: el DAS pide "Complete todos los campos", solo los campos Monto y Medio de pago, el mensaje "No hay respuesta de la entidad financiera" y "Generar constancia del abono". El código tiene reglas y mensajes que el DAS no tiene.
- Cuando una regla de negocio falla, el formulario vuelve vacío. Si el grupo quiere conservar lo escrito, se ajusta en ManejadorErrores.
- `miaclub.abono.monto-minimo=50` en `application.properties` es un valor de ejemplo [verificar].
- Las columnas de las entidades son provisionales hasta comparar con el script de la base de datos del grupo.
- El CDN de Tailwind es para desarrollo; para la versión final se puede generar el CSS con el ejecutable *standalone* de Tailwind.
