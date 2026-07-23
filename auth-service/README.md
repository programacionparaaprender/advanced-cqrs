# Auth Service

Servicio de autenticación para arquitectura de microservicios con Spring Boot, MongoDB, JWT, Eureka y Config Server.

## Características

- ✅ Autenticación con JWT (JSON Web Token)
- ✅ Registro de usuarios
- ✅ Integración con MongoDB (Reactive)
- ✅ Eureka Service Discovery
- ✅ Spring Cloud Config Server
- ✅ WebFlux (Reactive)
- ✅ OpenAPI/Swagger Documentation
- ✅ Roles y Permisos

## Requisitos

- Java 17+
- Maven 3.6+
- MongoDB 4.0+
- Eureka Server (puerto 8761)
- Config Server (puerto 8888)

## Instalación

### 1. Clonar el repositorio

```bash
git clone <repository-url>
cd auth-service
```

### 2. Configurar MongoDB

```bash
# Si usas Docker
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

### 3. Compilar el proyecto

```bash
mvn clean install
```

### 4. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

O ejecutar el JAR generado:

```bash
java -jar target/auth-service-0.0.1-SNAPSHOT.jar
```

## Endpoints

### Autenticación

#### Login
```bash
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "user@example.com",
  "password": "password123"
}
```

#### Registro
```bash
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123",
  "name": "John",
  "lastname": "Doe"
}
```

#### Validar Token
```bash
GET /api/v1/auth/validate/{token}
```

#### Obtener Usuario del Token
```bash
GET /api/v1/auth/username/{token}
```

## Configuración

### application.yml

```yaml
jwt:
  secret: Tu_Clave_Secreta_Aqui
  expiration: 86400000  # 24 horas en milisegundos

spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/auth_db
```

## Estructura del Proyecto

```
auth-service/
├── src/main/java/com/formacionbdi/springboot/app/auth/
│   ├── AuthServiceApplication.java
│   ├── controller/
│   │   └── AuthController.java
│   ├── service/
│   │   └── AuthService.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   └── RoleRepository.java
│   ├── entity/
│   │   ├── User.java
│   │   └── Role.java
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   └── JwtResponse.java
│   ├── security/
│   │   └── JwtTokenProvider.java
│   └── config/
│       └── SecurityConfig.java
├── src/main/resources/
│   ├── application.yml
│   └── application-dev.yml
└── pom.xml
```

## Ejemplo de Respuesta JWT

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJlbWFpbCI6InVzZXJAZXhhbXBsZS5jb20iLCJuYW1lIjoiSm9obiIsInN1YiI6InVzZXJAZXhhbXBsZS5jb20iLCJpYXQiOjE2OTQxMjM0NTIsImV4cCI6MTY5NDIwOTg1Mn0.signature",
  "type": "Bearer",
  "expiresIn": 86400000,
  "username": "user@example.com",
  "email": "user@example.com",
  "name": "John"
}
```

## Seguridad

- Las contraseñas se almacenan con **BCrypt**
- Los tokens JWT se firman con **HS512**
- La clave secreta debe ser fuerte (mínimo 32 caracteres)
- Los tokens expiran después de 24 horas (configurable)

## Integración con API Gateway

El auth-service está diseñado para trabajar con un API Gateway que valide los tokens JWT:

```java
// En el API Gateway
@Bean
public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
    return builder.routes()
        .route("auth-service", r -> r
            .path("/api/v1/auth/**")
            .uri("lb://auth-service"))
        .build();
}
```

## Testing

Ejecutar pruebas unitarias:

```bash
mvn test
```

## Swagger/OpenAPI

Accede a la documentación interactiva en:

```
http://localhost:8081/swagger-ui.html
```

## Troubleshooting

### MongoDB no conecta
```bash
# Verificar que MongoDB está corriendo
mongo

# O con Docker
docker ps | grep mongo
```

### Eureka no registra el servicio
```bash
# Verificar que Eureka Server está activo en puerto 8761
curl http://localhost:8761/eureka/apps
```

### Puerto en uso
```bash
# Cambiar puerto en application.yml
server:
  port: 8082
```

## Licencia

MIT

## Contacto

Para más información, visita: https://github.com/programacionparaaprender