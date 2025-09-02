# 🚀 EMMANUEL-TFG-BACKEND-PORTFOLIO 

## 📋 Descripción del Proyecto

Este repositorio contiene el backend desarrollado como parte de mi Trabajo de Fin de Grado. Se trata de una API RESTful construida con Spring Boot que implementa diversas funcionalidades, incluyendo autenticación, gestión de usuarios y un sistema de chat en tiempo real.

## ⚙️ Tecnologías Utilizadas

- Java
- Spring Boot
- Spring Security
- Spring WebSocket
- MySQL
- Gradle (sistema de gestión de dependencias)
- HTML (para documentación y vistas básicas)

## 🏗️ Arquitectura

Este proyecto sigue el patrón de arquitectura MVC (Modelo-Vista-Controlador):

- **Modelo**: Entidades de datos y repositorios para interactuar con la base de datos MySQL
- **Vista**: Respuestas JSON para las API REST y comunicación WebSocket
- **Controlador**: Gestión de peticiones HTTP y WebSocket

## 🔒 Seguridad

El proyecto implementa Spring Security para:

- Autenticación basada en tokens JWT
- Control de acceso basado en roles
- Protección contra ataques CSRF y XSS

> ⚠️ **Nota importante sobre seguridad**: Las API keys presentes en el código son exclusivamente para pruebas. Soy consciente de que incluir credenciales en el código fuente es una mala práctica de seguridad. En un entorno de producción, estas credenciales deberían estar en variables de entorno o sistemas de gestión de secretos.

## 💬 Sistema de Chat

Una de las características destacadas es el sistema de chat en tiempo real implementado con:

- WebSockets para comunicación bidireccional
- Persistencia en MySQL para el historial de mensajes
- Notificaciones en tiempo real
- Salas de chat públicas y privadas

## 🛠️ Instalación y Configuración

### Prerequisitos
- Java 17 o superior
- MySQL 8.0 o superior
- Gradle

### Pasos de instalación

1. Clonar el repositorio:
```bash
git clone https://github.com/swemmanuelgz/EMMANUEL-TFG-BACKEND-PORTFOLIO.git
cd EMMANUEL-TFG-BACKEND-PORTFOLIO
```

2. Configurar la base de datos en `application.properties` o `application.yml`

3. Ejecutar el proyecto con Gradle:
```bash
./gradlew bootRun
```

## 📚 Dependencias

Todas las dependencias del proyecto están gestionadas a través de Gradle. Puedes consultar el archivo `build.gradle` para ver la lista completa de dependencias utilizadas.

Entre las principales dependencias se encuentran:
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Spring Boot Starter WebSocket
- MySQL Connector
- JJWT (JSON Web Token)

## 📞 Contacto

Desarrollado por [swemmanuelgz](https://github.com/swemmanuelgz) como parte del Trabajo de Fin de Grado.

---

© 2025 Emmanuel González
