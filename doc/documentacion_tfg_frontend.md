# Documentación TFG-FRONTEND
**Aplicación móvil Flutter para plataforma de ofertas de trabajo**

## Guía rápida de instalación y ejecución

### Prerequisitos:
- **Flutter SDK** (mínimo 3.7.0) - [Guía de instalación](https://flutter.dev/docs/get-started/install)
- **Dart SDK** (incluido con Flutter)
- **Android Studio** / **Xcode** para emuladores (Android/iOS)
- **VS Code** con extensiones Flutter/Dart (recomendado)
- **Git** para control de versiones
- **Conexión con Backend** - TFG-BACKEND debe estar ejecutándose

### Verificación de instalación:
```bash
flutter doctor -v  # Verificar instalación completa
dart --version    # Verificar Dart SDK
```

### Pasos para ejecutar:

1. **Clonar el repositorio:**
   ```bash
   git clone <url_repositorio>
   cd TFG-EMMANUEL
   ```

2. **Configurar variables de entorno:**
   - Crear archivo `flutter.env` en la raíz del proyecto
   - Configurar: `API_URL=http://tu-backend-url:8070` y `API_KEY=tu-api-key`

3. **Instalar dependencias:**
   ```bash
   flutter pub get
   ```

4. **Ejecutar la aplicación:**
   ```bash
   flutter run                    # Detecta dispositivo automáticamente
   flutter run -d web            # Ejecutar en navegador web
   flutter run -d android        # Ejecutar en emulador Android
   flutter run -d ios            # Ejecutar en simulador iOS
   ```

5. **Compilar para producción:**
   ```bash
   flutter build apk --release   # Android APK
   flutter build ios --release   # iOS (requiere Xcode)
   flutter build web --release   # Aplicación web
   ```

### Tecnologías y puertos:
- **Framework:** Flutter 3.7.0+ (Dart)
- **WebSocket:** STOMP sobre WebSocket para chat en tiempo real
- **Almacenamiento:** Secure Storage + Shared Preferences
- **Networking:** Cliente HTTP con interceptores JWT
- **UI:** Material Design + Cupertino (iOS)

---

## 1. Estructura general (MVC + Arquitectura Limpia)

### **Vista (Capa UI)**
Widgets y pantallas que manejan la interfaz de usuario:
- **`login_page.dart`** / **`register_view.dart`**: Autenticación con animaciones de fondo
- **`homepage.dart`**: Navegación principal con bottom navigation adaptativo según rol
- **`home_view.dart`**: Lista paginada de ofertas de trabajo
- **`search_view.dart`**: Búsqueda con filtros por categoría y texto
- **`chatsCard_view.dart`**: Lista de conversaciones con caché optimizado
- **`chatConversationView.dart`**: Chat en tiempo real con WebSocket STOMP
- **`offerDetails.dart`**: Detalles de oferta con candidatura
- **`settings_view.dart`**: Configuración de perfil y gestión de cuenta

### **Controlador (Lógica de Negocio)**
Lógica de negocio que coordina entre servicios y vistas:
- **`AuthenticationController.dart`**: Gestión de login, logout, registro y tokens JWT
- **`OfferController.dart`**: CRUD de ofertas con paginación y filtros
- **`UserController.dart`**: Gestión de perfiles, imágenes y datos de usuario
- **`CandidaturaController.dart`**: Sistema de candidaturas a ofertas
- **`CategoryController.dart`** / **`SubcategoryController.dart`**: Gestión de taxonomías

### **Servicio (Capa de Datos / Integración)**
Servicios especializados que manejan comunicación externa:
- **`AuthenticationService.dart`**: API de autenticación con refresh tokens
- **`WebSocketService.dart`**: Cliente STOMP para mensajería en tiempo real
- **`ChatService.dart`**: Gestión de conversaciones y mensajes
- **`UserService.dart`**: API de gestión de usuarios y perfiles
- **`OfferService.dart`**: API de ofertas con subida de imágenes

### **Modelo (Capa de Dominio)**
Entidades de dominio con serialización JSON:
- **`User.dart`**: Usuario con roles (EMPLOYEE/EMPLOYER)
- **`Offer.dart`**: Oferta de trabajo con categorías y multimedia
- **`Chat.dart`** / **`MessageModel.dart`**: Modelos de mensajería
- **`Candidatura.dart`**: Aplicación a ofertas con estados
- **`Categoria.dart`** / **`Subcategoria.dart`**: Taxonomía de trabajos

### **Repositorio (Acceso a Datos)**
Abstracciones para persistencia y almacenamiento:
- **`AuthenticationRepository.dart`**: Secure storage para tokens JWT
- **`UserRepository.dart`**: Caché local de datos de usuario

### **Utilidades y Componentes**
Utilidades transversales y componentes reutilizables:
- **`AuthInterceptor.dart`**: Interceptor HTTP con refresco automático de tokens
- **`TokenManager.dart`**: Validación de sesiones al iniciar app
- **`ChatStateManager.dart`**: Gestión de estado de conversaciones
- **`UserPreferencesService.dart`**: Preferencias de usuario persistentes

---

## 2. Patrones arquitectónicos aplicados

### **Arquitectura Limpia (Clean Architecture)**
- Separación clara entre capas UI → Controlador → Servicio → Repositorio
- Inversión de dependencias: controladores dependen de abstracciones
- Regla de dependencia: capas internas no conocen capas externas

### **Patrón Repositorio (Repository Pattern)**
- Abstracción de fuentes de datos (API, almacenamiento local, caché)
- Interfaz unificada para acceso a datos independiente de implementación

### **Patrón Controlador (Controller Pattern)**
- Centralización de lógica de negocio en controladores especializados
- Coordinación entre múltiples servicios para operaciones complejas

### **Patrón Observador (Observer Pattern) vía WebSocket**
- Sistema de notificaciones en tiempo real para chat
- Actualización reactiva de la interfaz cuando llegan mensajes

### **Patrón Interceptor (Interceptor Pattern)**
- Manejo transparente de autenticación en todas las peticiones HTTP
- Refresco automático de tokens sin interrumpir el flujo de usuario

### **Patrón Fábrica (Factory Pattern) implícito**
- Creación de widgets especializados según contexto (usuario vs empleador)
- Instanciación de servicios con configuración específica

---

## 3. Características destacadas del frontend

### **Autenticación robusta**
- JWT con token de refresco automático
- Secure Storage para credenciales sensibles
- Validación de sesión al iniciar aplicación
- Interceptor transparente para renovación de tokens

### **Chat en tiempo real**
- WebSocket STOMP sobre `stomp_dart_client`
- Reconexión automática en caso de pérdida de conexión
- Gestión de estado por conversación
- Caché de mensajes para mejorar rendimiento

### **UI adaptativa por rol**
- Navegación dinámica según `USER` vs `EMPLOYER`
- Pantallas específicas: candidaturas vs gestión de ofertas
- Botón flotante de creación para empleadores

### **Optimización de rendimiento**
- Paginación infinita en listas (ofertas, candidaturas)
- Caché de imágenes con `cached_network_image`
- `AutomaticKeepAliveClientMixin` para mantener estado de vistas
- Carga diferida (lazy loading) de conversaciones

### **Gestión de multimedia**
- Subida de imágenes de perfil y ofertas
- Soporte multiplataforma (web/móvil) con `image_picker`
- Cabeceras de autenticación para recursos protegidos

---

## 4. Buenas prácticas implementadas

### **Manejo de estado**
- StatefulWidgets con ciclo de vida controlado
- Separación entre estado local (UI) y estado de negocio (controladores)
- Uso de FutureBuilder para operaciones asíncronas

### **Red resiliente (Networking)**
- Reintento automático de peticiones con token expirado
- Manejo centralizado de errores HTTP
- Timeouts y validación de respuestas

### **UX/UI optimizada**
- Estados de carga consistentes en toda la aplicación
- Animaciones de fondo en login/registro
- Navegación intuitiva con barra inferior
- Feedback visual para todas las acciones de usuario

### **Seguridad**
- Almacenamiento seguro de tokens con `flutter_secure_storage`
- Validación de formularios con mensajes de error claros
- Protección de rutas según autenticación

### **Mantenibilidad**
- Código modular con responsabilidades bien definidas
- Nomenclatura consistente y descriptiva
- Separación clara entre lógica de negocio y UI
- Reutilización de componentes comunes

---

## 5. Elementos innovadores

### **Sistema de chat integrado**
- Mensajería en tiempo real vinculada a ofertas de trabajo
- Estado de lectura de mensajes
- Interfaz limpia con `flutter_chat_ui`

### **Gestión inteligente de tokens**
- Renovación transparente sin interrumpir experiencia de usuario
- Fallback a API key cuando es necesario
- Validación proactiva de sesiones

### **Adaptación multiplataforma**
- Manejo específico de WebSocket según plataforma (iOS vs Web)
- Interfaz responsiva que se adapta a diferentes tamaños de pantalla
- Subida de imágenes optimizada para web y móvil

### **Caché estratégico**
- Caché de ofertas en vista de chats para evitar peticiones múltiples
- Gestión inteligente de estado en navegación
- Optimización de scroll infinito

---

## 6. Arquitectura de comunicación

### **API REST**
- Endpoint base configurable vía variables de entorno
- Autenticación Bearer token en cabeceras
- Serialización JSON automática de modelos

### **WebSocket STOMP**
- Conexión persistente para chat en tiempo real
- Suscripción por conversación individual
- Manejo de reconexión automática

### **Almacenamiento local**
- Tokens JWT en Secure Storage
- Preferencias de usuario en Shared Preferences
- Caché de imágenes para experiencia offline

---

## 7. Próximas mejoras sugeridas

### **Funcionalidad**
- Notificaciones push para mensajes y candidaturas
- Modo offline con sincronización posterior
- Sistema de valoraciones entre usuarios
- Filtros avanzados de búsqueda (salario, ubicación, etc.)

### **Técnico**
- Implementar BLoC/Cubit para gestión de estado más robusta
- Tests unitarios y de widget completos
- Pipeline CI/CD para despliegue automatizado
- Internacionalización (i18n) para múltiples idiomas

### **UX/UI**
- Tema oscuro/claro con persistencia
- Animaciones de transición entre pantallas
- Tutoriales interactivos para nuevos usuarios
- Accesibilidad mejorada (lectores de pantalla, contrastes)

### **Rendimiento**
- Carga diferida de imágenes en listas
- Paginación basada en cursor para mejor rendimiento
- Compresión de imágenes antes de subida
- Caché inteligente con invalidación automática

---

## 8. Consideraciones de despliegue

### **Android**
- Configuración de permisos para cámara e internet
- Reglas Proguard para ofuscación en release
- Cumplimiento con Google Play Store

### **iOS**
- Info.plist configurado para permisos de cámara y red
- Cumplimiento de guías App Store
- Certificados de desarrollo y distribución

### **Web**
- Configuración CORS para comunicación con backend
- Service worker para caché estratégico
- Capacidades PWA para instalación

### **Variables de entorno**
- `API_URL`: URL base del backend (ej: https://api.miapp.com)
- `API_KEY`: Clave de API para autenticación alternativa
- Configuración específica por entorno (dev/staging/prod)
