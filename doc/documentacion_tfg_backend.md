# Documentación TFG-BACKEND

## Guía rápida de instalación y ejecución

Prerequisitos:
1. Instalar JDK (mínimo 17, recomendado 21 porque el proyecto usa toolchain 21 en Gradle).
   - Comprobar: `java -version` y `javac -version`.
2. Instalar Gradle Wrapper (ya incluido). No instalar Gradle globalmente es obligatorio.
3. Instalar MySQL 8.x y crear BD (vacía) con nombre/usuario según application.properties.
4. Configurar variables de entorno (si se usan) para JWT_SECRET, etc. (o editar application.properties).
5. (Opcional) IDE recomendado: IntelliJ IDEA / VS Code con extensiones Java.

Pasos para ejecutar:
1. Clonar el repositorio: `git clone <url>` y entrar en el directorio.
2. Revisar `src/main/resources/application.properties` y ajustar credenciales de MySQL.
3. Levantar la BD MySQL y asegurarse que el esquema existe.
4. Compilar y ejecutar: `./gradlew bootRun` (Unix/Mac) o `gradlew.bat bootRun` (Windows).
5. Probar health: GET `http://localhost:8080/actuator/health`.
6. Ejecutar tests: `./gradlew test`.
7. (Opcional) Generar jar: `./gradlew clean build` (salida en `build/libs/*.jar`).

Puertos y tecnologías:
- REST API / WebSocket: 8080
- WebSocket STOMP endpoint según configuración (ej: /ws)
- Base de datos: MySQL (driver `com.mysql:mysql-connector-j`)

---


## 1. Estructura general (MVC extendido)
- Controller: Endpoints REST y WebSocket (ej. ChatController, AuthenticationController) gestionan HTTP/STOMP, validan entrada básica (anotaciones @Valid) y delegan en servicios.
- Service: Capa intermedia (ChatServiceImpl, MensajeServiceImpl, etc.) encapsula lógica de negocio, transacciones y orquestación entre repositorios.
- Repository: Interfaces Spring Data JPA (ChatRepository, MensajeRepository, etc.) definen queries derivadas y JPQL personalizadas.
- Model / Domain: Entidades JPA (User, Oferta, Chat, Mensaje, Candidatura…). Relaciones mapeadas con @ManyToOne, @OneToMany, índices y @OnDelete.
- DTO: Objetos de transferencia (UserDto, MessageDto, OfertaDto…) desacoplan la API del modelo interno y facilitan validaciones / serialización.
- Security: Configuración de Spring Security + JWT (SecurityConfig, MethodSecurityConfig) y filtros para autenticación y refresco de tokens.
- WebSocket: Configuración STOMP (WebSocketConfiguration, WebSocketSecurityConfig) para mensajería en tiempo real (chat).
- Utils / Config: Clases de apoyo (constants, configuraciones transversales, Jackson / Hibernate handling) y manejo global de excepciones (GlobalExceptionHandler).

## 2. Patrones adicionales
- Repository Pattern (propio de Spring Data) para persistencia desacoplada.
- Service Layer Pattern para centralizar reglas de negocio.
- DTO / Mapper (manual) para aislar la capa externa.
- Builder implícito mediante Lombok (@Builder en algunas entidades o se podría extender fácilmente).
- Strategy implícito con diferentes servicios especializados (ej. FileDataService vs MensajeService) y potencial extensión.
- Observer / Pub-Sub indirecto vía WebSocket STOMP para notificaciones de chat.

## 3. Detalle MVC aplicado
- Controladores: Validan entrada (@Valid), gestionan códigos HTTP, delegan a servicios, retornan DTOs serializables. Separación clara: no contienen lógica de persistencia.
- Modelo: Entidades con anotaciones JPA, restricciones (nullable = false), índices (@Index), control de carga LAZY y uso de @JsonIdentityReference / @JsonIgnoreProperties para evitar bucles de serialización.
- Validaciones: A nivel de entidad y DTO (puede ampliarse con anotaciones Bean Validation). Manejo centralizado de errores con GlobalExceptionHandler devolviendo ErrorResponse consistente.
- Persistencia: Repositorios con métodos derivados (findBy...) y queries JPQL optimizadas (ej. orden de chats por último mensaje con agregación MAX(fecha)).

## 4. Buenas prácticas aplicadas
- Encapsulación: Campos privados + Lombok (@Getter/@Setter) reducen boilerplate y mantienen claridad.
- Uso de UUID para IDs de mensajes asegurando unicidad distribuida.
- Separación de responsabilidades (SRP) clara entre capas.
- Eliminación en cascada controlada (@OnDelete) para integridad referencial.
- Índices en campos críticos (foreign keys de mensajes, chat, oferta) para mejorar rendimiento de consultas.
- Queries específicas con COUNT / EXISTS lógicos (boolean flags) evitando traer entidades completas.
- Optimización de serialización JSON (evita referencias circulares y sobrecarga de payload).
- Seguridad: JWT, refresco de tokens, method security y segmentación WebSocket.
- Observabilidad: Actuator incluido para métricas y health checks.

## 5. Elementos novedosos / destacados
- Chat en tiempo real vía WebSocket + STOMP con persistencia JPA de mensajes y filtrado contextual por usuario.
- Query optimizada de ordenación de chats por último mensaje (agrupación + MAX) reduciendo sub‑consultas.
- Gestión de ficheros (FileData) asociable a mensajes (base para adjuntos / imágenes).
- Sistema de ofertas y candidaturas integrable con valoraciones (extensible a reputación / ranking).
- Uso de Instant para marcas temporales (preciso y apto para zonas horarias / auditoría).

## 6. Próximas mejoras sugeridas (opcionales)
- Introducir MapStruct para mapeo DTO automático.
- Cache selectiva (por ejemplo chats recientes) con Spring Cache.
- Auditoría (@CreatedDate, @LastModifiedDate) y soft deletes si se requiere historial.
- Tests unitarios y de integración adicionales (repositorios y servicios críticos del chat / seguridad).
- Documentación OpenAPI/Swagger para mejorar consumibilidad del frontend.
