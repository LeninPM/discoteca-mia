# AGENTS.md – Instrucciones para agentes de código (Codex, Claude Code, etc.)

Proyecto universitario (curso Diseño y Arquitectura de Software, UTP): sistema web de la discoteca Mia Club Chosica.
Responde y comenta en español.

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
- `templates/<módulo>/<pantalla>.html` usando `layout.html` y `fragments/campos.html`.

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

## Receta para un CUS nuevo
Entidad → repositorio → DTO → mapper → método en la interfaz y en el `ServiceImpl` → controlador (GET y POST) → plantilla → enlace en el menú de `layout.html` → prueba en `src/test/java` que recorra el DAS: campos vacíos, cada regla y el camino correcto.
El ejemplo completo a imitar es **Registrar Abono** (`AbonoController`, `AbonoServiceImpl`, `reservas/abono.html`, `RegistrarAbonoTest`).

## Comandos
- Pruebas: `./mvnw test` (deben pasar antes de dar un cambio por terminado).
- Ejecutar sin MySQL: `./mvnw spring-boot:test-run`. Con MySQL: `./mvnw spring-boot:run`.

## Terminado significa
Compila, `./mvnw test` pasa, la pantalla sigue el DAS y los nombres coinciden con los diagramas.
