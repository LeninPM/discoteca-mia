# AGENTS.md – Instrucciones para agentes de código (Codex, Claude Code, etc.)

Proyecto universitario (curso Diseño y Arquitectura de Software, UTP): sistema web de la discoteca Mia Club Chosica.
Responde y comenta en español.

## Antes de empezar: lee el estado actual
- **`CLAUDE.md` es la bitácora del proyecto** (la mantiene Claude Code): qué está hecho, cada decisión tomada y los pendientes. Léelo completo antes de cambiar algo y **actualízalo al terminar** (sección "Estado del código").
- Estado al 02/12: **los 40 CUS de los 7 módulos están hechos** según los DAS del modelo v6. `mvn test` pasa 171 de 171, se probó con MariaDB/MySQL, y los 218 componentes de los diagramas existen con su nombre exacto.
- Lo que el modelo no definía está marcado **`[verificar]`** en el código y en `CLAUDE.md`. No lo "corrijas" sin que el grupo lo decida.
- Usa `git log` para ver el historial. Haz un commit por cada cambio terminado; no hagas push sin que el usuario lo pida.
- Fuentes del modelo (no están en git): `ProyectoDiscotecaMia_v6.zip` (RSA; los `.emx` son XML) y los Word del informe. Si un DAS v6 y una ECUS v5 no coinciden, manda el **DAS v6**.

## Alcance
Solo 3 módulos (13 CUS): Seguridad, Control de Acceso y Aforo, y Reservas de Boxes y Mesas. No agregar código de Abastecimiento, Eventos, Comanda ni Campañas.

## Stack
- Spring Boot 4 (Spring Web MVC) con Java 21, monolito. `JAVA_HOME` debe apuntar a un JDK 21 (comprobar con `mvn -v`).
- Vistas: Thymeleaf + Tailwind CSS + daisyUI por CDN. **No** usar React, Angular, Vue ni JavaScript con `fetch`.
- Datos: Spring Data JPA + MySQL. Pruebas con H2 en memoria.
- Lombok para getters, setters y constructores.

## Arquitectura (debe coincidir con los diagramas de componentes del informe)
- `controller/`: `<Módulo>Controller` (`@Controller`, no `@RestController`) y `ManejadorErrores` (global).
- `model/dto/`: `<CUS>DTO`, con las validaciones de Jakarta (`@NotBlank`, `@NotNull`, `@Min`…).
- `model/entity/`: entidades JPA con `@Table(name = "tbl<Entidad>")`.
- `model/repository/`: `I<Entidad>Repository extends JpaRepository`. **No** crear clases `RepositoryImpl`.
- `model/service/`: `I<Módulo>Service` (interfaz). `model/service/impl/`: `<Módulo>ServiceImpl` con `@Service` y `@Transactional`.
- `model/mapper/`: `<Entidad>Mapper` (`@Component`), conversión DTO ↔ entidad.
- `model/evento/OperacionRealizadaEvent` y `observer/LogAuditoriaObserver`: patrón Observer para `tblLogAuditoria`.
- `strategy/`: `MetodoPagoStrategy` y sus implementaciones. Patrón Strategy; se usa solo en los CUS de pago.
- `src/main/resources/view/<módulo>/<pantalla>.html` (carpeta **view**, igual al paquete VIEW; pedido del profesor) usando `layout.html` y `fragments/campos.html`. CSS e imágenes en `static/`.
- `security/`: `SecurityConfig` y `SessionUsuarioAuthenticationFilter` (Spring Security); `controller/SesionInterceptor` filtra pantallas por rol.

**Regla del profesor:** todo archivo del código debe estar en su diagrama de componentes y todo componente del diagrama debe existir en el código, con el mismo nombre (sin ñ). **Relaciones <<include>>:** el formulario del CUS base tiene un botón que abre la pantalla del CUS incluido (`?volver=<base>`) y esta devuelve el dato elegido por parámetros (ver `IncludeTest`).

Patrones permitidos: MVC, Service Layer, Repository, DTO con Mapper, Observer y Strategy.
**No** agregar Facade, Factory, Singleton propio ni otros patrones sin que el grupo lo pida.

## Reglas
1. Poco código y fácil de explicar. Una clase = una responsabilidad.
2. Inyección por constructor. Nada de `@Autowired` en atributos.
3. Las reglas de negocio van **solo** en el `ServiceImpl`. Cada decisión del DAS es un `if` que lanza `ReglaNegocioException("<mensaje exacto del DAS>")`.
4. Si el CUS registra o actualiza datos, el servicio publica `OperacionRealizadaEvent` al final. Las consultas no.
5. El GET y el POST de una pantalla usan la misma ruta (ManejadorErrores redirige a ella).
6. Los nombres de clases, plantillas, botones y mensajes deben ser los de los diagramas de componentes y de los DAS. Si algo no cuadra, avisar en vez de inventar.
7. **Nunca** escribir contraseñas, tokens ni claves en el código ni en `application.properties`; se usan variables de entorno (`DB_USER`, `DB_PASSWORD`).
8. No cambiar `pom.xml` ni agregar dependencias sin decirlo y explicar por qué.

9. Cada pantalla nueva necesita su línea en `PERMISOS` de `controller/SesionInterceptor` (ruta → roles); sin ella nadie entra. El usuario de la sesión se toma con `@SessionAttribute("usuario") Usuario usuario` y su correo va al log.
10. Los pagos pasan por `MetodoPagoStrategy.procesar(monto)`, que devuelve `ResultadoPago` (AUTORIZADA, RECHAZADA o SIN_RESPUESTA). La entidad financiera está simulada.

## Receta para un CUS nuevo
Entidad → repositorio → DTO → mapper → método en la interfaz y en el `ServiceImpl` → controlador (GET y POST) → permiso en `SesionInterceptor` → plantilla → enlace en el menú de `layout.html` → prueba en `src/test/java` que recorra el DAS: campos vacíos, cada regla y el camino correcto.
El ejemplo completo a imitar es **Registrar Abono** (`AbonoController`, `AbonoServiceImpl`, `reservas/abono.html`, `RegistrarAbonoTest`).

## Comandos
- Pruebas: `./mvnw test` (deben pasar antes de dar un cambio por terminado).
- Ejecutar sin MySQL (H2 en memoria, con datos y usuarios de ejemplo): `./mvnw spring-boot:test-run`. Con MySQL: `./mvnw spring-boot:run`. Para cargar datos de ejemplo en MySQL, ver el README.

## Terminado significa
Compila, `./mvnw test` pasa, la pantalla sigue el DAS y los nombres coinciden con los diagramas.
