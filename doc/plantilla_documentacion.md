# TFG Plataforma Ofertas de Trabajo (Backend + Frontend)

Autor: Emmanuel Obaseki Imafidon  
Título: TFG-EMMANUEL-FULLSTACK  
Fecha: 22.08.2026  

## Índice
1. Motivación / Justificación del proyecto  
2. Objetivos  
3. Estudio de mercado  
4. Presupuesto del proyecto  
5. Documentación técnica  
6. Librerías y herramientas  
7. Pruebas y validaciones  
8. Problemas encontrados y soluciones  
9. Conclusiones  
10. Propuestas de mejora / Ampliaciones  
11. Bibliografía / Webgrafía  
12. Manual técnico (instalación / puesta en marcha)  
13. Manual de usuario  

---
## 1. Motivación / Justificación del proyecto
Plataforma que conecta ofertantes (empleadores) y demandantes (trabajadores) con comunicación en tiempo real (chat) y gestión de candidaturas, optimizando procesos de selección.  
Valor añadido: integración unificada ofertas + candidaturas + mensajería en tiempo real + arquitectura escalable.  
Identidad (personalizable):  
- Nombre provisional: WorkConnect  
- Paleta sugerida: Azul (#1F4F99), Verde (#2FAE74), Gris Neutro (#F5F5F5).  
- Logotipo: (pendiente de inserción)  

## 2. Objetivos
- Facilitar publicación y administración de ofertas.  
- Posibilitar candidatura rápida y trazable.  
- Ofrecer chat contextual asociado a la oferta.  
- Garantizar seguridad (JWT, control de acceso).  
- Arquitectura limpia y mantenible (capas bien definidas).  
- Base para futuras métricas / reputación / notificaciones.  

## 3. Estudio de mercado (Estado del arte)
(Plantilla)  
- Competidores: LinkedIn, InfoJobs, Indeed (altos recursos pero poca integración de chat contextual directo).  
- Diferenciación: foco en interacción inmediata y flujo compacto (oferta→candidatura→chat).  
- Público objetivo: PYMES y profesionales freelance.  
- Oportunidad: reducir tiempo de selección y mejorar retención.  
- Riesgos: escalabilidad, moderación de contenidos, retención de usuarios.  

## 4. Presupuesto del proyecto (Estimación alto nivel)
(Plantilla)  
- Desarrollo: X horas * tarifa media.  
- Infraestructura: VPS / Cloud (BD MySQL, backend, CDN estático).  
- Herramientas: Gratuitas (OSS) inicialmente.  
- Costes futuros: monitorización, escalado horizontal, CDN imágenes.  

## 5. Documentación técnica (Resumen)
### 5.1 Arquitectura general
- Backend: Java 21, Spring Boot (REST + WebSocket STOMP), JPA, JWT, arquitectura en capas (Controlador → Servicio → Repositorio → Dominio).  
- Frontend: Flutter (Arquitectura limpia adaptada), capas UI / Controlador / Servicio / Repositorio / Dominio.  
### 5.2 Módulos backend
- Autenticación (JWT + refresh).  
- Gestión de usuarios, ofertas, categorías/subcategorías, candidaturas, chat/mensajes, ficheros.  
### 5.3 Módulos frontend
- Pantallas: autenticación, listado ofertas, detalle, búsqueda, chat, candidaturas, ajustes.  
- Servicios: API REST, WebSocket, gestión tokens, estado de chat.  
### 5.4 Persistencia
- MySQL, entidades con índices y relaciones (Oferta, Usuario, Candidatura, Chat, Mensaje, Fichero).  
### 5.5 Comunicación
- REST (JSON) + WebSocket STOMP para mensajería.  
### 5.6 Seguridad
- Backend: Spring Security, filtros JWT, control de acceso por roles.  
- Frontend: Almacenamiento seguro de tokens (secure storage), interceptor de renovación.  
### 5.7 Rendimiento
- Consultas optimizadas (ordenación por último mensaje con agregación).  
- Paginación en ofertas / mensajes.  
### 5.8 Serialización / JSON
- Uso de @JsonIdentityReference para evitar ciclos (backend).  
### 5.9 (Espacio para diagramas)  
- Diagrama arquitectura global.  
- Modelo ER.  
- Casos de uso principales.  
- Flujo autenticación JWT + refresh.  

## 6. Librerías y herramientas
### Backend
- Spring Boot (web, data-jpa, websocket, validation, security)  
- Hibernate / JPA  
- JWT (jjwt)  
- Lombok  
- Actuator  
- MySQL Connector  
### Frontend
- Flutter / Dart SDK  
- stomp_dart_client (WebSocket STOMP)  
- http / dio (si aplica)  
- flutter_secure_storage  
- cached_network_image  
- image_picker  
### Comunes / DevOps (opcionales)
- Git / Gradle / futura CI  

## 7. Pruebas y validaciones
(Plantilla)  
- Backend: tests unitarios (servicios), verificación endpoints básicos, validación entidades (Bean Validation).  
- Frontend: pruebas manuales de flujo (login, CRUD ofertas, chat, candidatura).  
- Validación JWT: expiración y renovación correctas.  
- Pruebas de carga iniciales (pendiente).  
- Verificación integridad relacional (cascadas y borrados).  

## 8. Problemas encontrados y soluciones
| Problema | Impacto | Solución | Estado |
|----------|---------|----------|--------|
| Ciclos JSON en entidades JPA | Bloqueo serialización | Uso @JsonIdentityInfo / @JsonIdentityReference | Resuelto |
| Consulta lenta orden chats | Retardo listado | Agregación MAX(fecha) con GROUP BY | Resuelto |
| Renovación tokens | Sesiones inconsistentes | Interceptor + endpoint refresh | Resuelto |
| Reconexión WebSocket | Pérdida mensajes | Lógica de reconexión cliente | Resuelto |
| Manejo de ficheros | Persistencia asociada | Entidad FileData con relación | Resuelto |
| (Añadir más) |  |  |  |

## 9. Conclusiones
Proyecto cumple objetivos principales: integración completa flujo oferta→candidatura→comunicación, arquitectura modular escalable y base sólida para extensiones (notificaciones, reputación). Demuestra la importancia de: diseño anticipado del modelo, gestión de sesiones seguras y optimización temprana de consultas críticas.  

## 10. Propuestas de mejora / Ampliaciones
- Notificaciones push (mensajes y candidaturas).  
- Sistema de valoración / reputación usuarios.  
- Moderación automática (detección contenido inapropiado).  
- Búsquedas avanzadas (filtros salario, localización, disponibilidad).  
- Caché distribuida (Redis) para chats recientes.  
- Internacionalización frontend (i18n).  
- Panel de analítica (métricas contratación / conversión).  
- Modo offline con sincronización diferida.  

## 11. Bibliografía / Webgrafía
(Ejemplos, personalizar)  
- Documentación Spring: https://spring.io/projects/spring-boot  
- Hibernate ORM: https://hibernate.org/orm/documentation/  
- JWT RFC 7519: https://www.rfc-editor.org/rfc/rfc7519  
- Flutter Docs: https://docs.flutter.dev/  
- MySQL Manual: https://dev.mysql.com/doc/  
- OWASP Cheat Sheets (seguridad): https://cheatsheetseries.owasp.org/  

## 12. Manual técnico (Instalación / Puesta en marcha)
### Backend
1. Requisitos: JDK ≥17 (recomendado 21), MySQL 8.x.  
2. Clonado: `git clone <url>`  
3. Configurar `application.properties` (URL BD, credenciales, JWT_SECRET).  
4. Ejecutar: `./gradlew bootRun`  
5. Probar salud: GET `/actuator/health`  
6. Construir JAR: `./gradlew clean build`  
### Frontend
1. Instalar Flutter SDK (≥3.7).  
2. `flutter pub get`  
3. Crear `flutter.env` (API_URL, API_KEY).  
4. Ejecutar: `flutter run -d <device>`  
5. Build producción: `flutter build apk --release` / `flutter build web --release`  
### Despliegue (plantilla)
- Backend: contenedor Docker o VPS (configuración variables entorno).  
- BD: backup periódico, migraciones futuras (estrategia pendiente).  

## 13. Manual de usuario (Resumen inicial)
### Roles
- EMPLOYER: crea ofertas, revisa candidaturas, inicia chats.  
- EMPLOYEE: busca ofertas, aplica, conversa con empleadores.  
### Flujos principales
1. Registro / Login: introducir datos → recibir token → acceso app.  
2. Crear oferta (EMPLOYER): formulario → publicar → visible en listado.  
3. Candidatar (EMPLOYEE): abrir oferta → pulsar candidatar → estado guardado.  
4. Chat: desde candidatura aceptada o interacción → envío mensajes tiempo real.  
5. Gestión perfil: actualizar datos, imagen, preferencias.  
### Pantallas clave (insertar capturas)
- Login / Registro  
- Listado Ofertas  
- Detalle Oferta  
- Candidaturas  
- Conversación (Chat)  
- Ajustes / Perfil  
### Buenas prácticas usuario
- Mantener perfil completo para mejor visibilidad.  
- Usar filtros de búsqueda para precisión.  
- Notificar contenido inapropiado (función futura).  

---
