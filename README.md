# CoopCredit - Sistema Integral de Solicitudes de Crédito

## 📋 Descripción General

CoopCredit es una aplicación empresarial modular, segura y escalable construida con arquitectura hexagonal para gestionar solicitudes de crédito. El sistema integra autenticación JWT, evaluación automática de riesgo crediticio y una base de datos relacional robusta.

### Características Principales

✅ **Arquitectura Hexagonal** - Separación clara entre dominio, aplicación e infraestructura
✅ **Seguridad JWT** - Autenticación y autorización basada en roles
✅ **JPA + Hibernate** - Persistencia avanzada con optimización N+1
✅ **Microservicios** - Dos servicios independientes comunicados vía REST
✅ **Observabilidad** - Métricas, logs estructurados y health checks
✅ **Testing** - Unitarias, integración y Testcontainers
✅ **Docker** - Contenedores multi-stage y docker-compose
✅ **Validación** - Bean Validation con manejo global de errores

---

## 🏗️ Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                    REST Controllers                         │
│              (AuthController, AffiliateController)          │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              Application Layer (DTOs, Mappers)              │
│     (CreditApplicationRequest, AffiliateResponse, etc)      │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              Ports (Use Cases Interfaces)                   │
│     (AffiliateUseCases, CreditApplicationUseCases)          │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              Domain Layer (Pure Domain)                     │
│  (Affiliate, CreditApplication, RiskEvaluation entities)    │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│        Adapters (JPA, REST, Configuration)                  │
│  (AffiliateJpaAdapter, RiskCentralRestAdapter, etc)         │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              Infrastructure Layer                           │
│   (Database, REST Clients, Security, Logging)               │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔐 Seguridad y Roles

### Roles Disponibles

| Rol | Permisos |
|-----|----------|
| **ROLE_ADMIN** | Acceso completo a todos los endpoints, gestión de usuarios |
| **ROLE_ANALISTA** | Evaluación de solicitudes pendientes, consulta de datos |
| **ROLE_AFILIADO** | Crear y consultar sus propias solicitudes |

### Endpoints de Autenticación

```bash
# Registro
POST /auth/register
{
  "username": "user@example.com",
  "password": "password123"
}

# Login
POST /auth/login
{
  "username": "admin@coopcredit.com",
  "password": "admin123"
}

# Response
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "admin@coopcredit.com"
}
```

---

## 📡 Endpoints Principales

### Afiliados

```bash
# Crear afiliado (ADMIN)
POST /api/affiliates
Authorization: Bearer {token}
Content-Type: application/json
{
  "documento": "1017654311",
  "nombre": "Juan Perez",
  "salario": 2000000.00,
  "joinedAt": "2024-01-15"
}

# Obtener afiliado
GET /api/affiliates/{id}
Authorization: Bearer {token}

# Actualizar afiliado (ADMIN)
PUT /api/affiliates/{id}
Authorization: Bearer {token}
```

### Solicitudes de Crédito

```bash
# Crear solicitud (AFILIADO)
POST /api/credit-applications
Authorization: Bearer {token}
{
  "affiliateId": "550e8400-e29b-41d4-a716-446655440000",
  "amount": 5000000.00,
  "termMonths": 36,
  "rate": 5.5
}

# Evaluar solicitud (ANALISTA)
POST /api/credit-applications/{id}/evaluate
Authorization: Bearer {token}

# Obtener solicitud
GET /api/credit-applications/{id}
Authorization: Bearer {token}

# Listar solicitudes del afiliado
GET /api/credit-applications/affiliate/{affiliateId}
Authorization: Bearer {token}
```

### Actuator (Observabilidad)

```bash
# Health Check
GET /actuator/health

# Información de la aplicación
GET /actuator/info

# Métricas
GET /actuator/metrics

# Métricas específicas
GET /actuator/metrics/http.server.requests
```

---

## 🚀 Instalación y Ejecución

### Requisitos Previos

- Java 21+
- Maven 3.9+
- Docker & Docker Compose 4.0+
- PostgreSQL 15 (local o via Docker)

### Ejecución Local

#### 1. Base de Datos
```bash
docker run --name postgres-creditdb \
  -e POSTGRES_DB=creditdb \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15-alpine
```

#### 2. Risk Central Mock Service
```bash
cd risk-central-mock-service
mvn spring-boot:run
# Escucha en http://localhost:8081
```

#### 3. Credit Application Service
```bash
cd credit-application-service
mvn spring-boot:run
# Escucha en http://localhost:8080
```

#### Validar funcionamiento:
```bash
curl -s http://localhost:8080/actuator/health | jq .
curl -s http://localhost:8081/actuator/health | jq .
```

---

### Ejecución con Docker Compose

```bash
# Construir imágenes
docker-compose build

# Levantar servicios
docker-compose up -d

# Verificar logs
docker-compose logs -f

# Detener servicios
docker-compose down

# Limpiar volúmenes
docker-compose down -v
```

URLs Locales:
- **Credit App**: http://localhost:8080
- **Risk Central**: http://localhost:8081
- **Database**: localhost:5432

---

## 🧪 Testing

### Pruebas Unitarias

```bash
mvn test -Dtest=AffiliateTest
mvn test -Dtest=CreditApplicationTest
```

### Pruebas de Integración

```bash
mvn test -Dtest=*ControllerTest
mvn test -Dtest=*IntegrationTest
```

### Con Testcontainers

```bash
mvn test -Dgroups="integration"
```

### Cobertura

```bash
mvn clean test jacoco:report
# Ver en: target/site/jacoco/index.html
```

---

## 📊 Observabilidad

### Logs Estructurados

Los logs se generan en `logs/application.log` con formato estructurado:

```
2024-12-09 15:45:23 - CREATE affiliate: 1017654311 - Status: SUCCESS
2024-12-09 15:46:10 - EVALUATE credit: 550e8400-e29b-41d4 - RiskLevel: BAJO - Decision: APROBADO
```

### Métricas Clave

```bash
# Solicitudes de crédito creadas
GET /actuator/metrics/credit-application.created

# Evaluaciones completadas
GET /actuator/metrics/credit-application.evaluated

# Errores de autenticación
GET /actuator/metrics/auth.login.failure

# Tiempo de respuesta promedio
GET /actuator/metrics/http.server.requests
```

### Health Checks

```bash
# Verificar estado de componentes
curl -s http://localhost:8080/actuator/health | jq .

# Resultado esperado:
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "diskSpace": { "status": "UP" },
    "livenessState": { "status": "UP" },
    "readinessState": { "status": "UP" }
  }
}
```

---

## 📝 Flujo de Uso Completo

### 1. Registro e Inicio de Sesión

```bash
# Registro nuevo usuario
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "juanperez@example.com",
    "password": "securepass123"
  }'

# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@coopcredit.com",
    "password": "admin123"
  }'

# Guardar token
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin@coopcredit.com","password":"admin123"}' \
  | jq -r '.token')
```

### 2. Crear Afiliado (ADMIN)

```bash
curl -X POST http://localhost:8080/api/affiliates \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "documento": "1017654311",
    "nombre": "Juan Perez",
    "salario": 2000000.00,
    "joinedAt": "2023-01-15"
  }'
```

### 3. Crear Solicitud de Crédito (AFILIADO)

```bash
curl -X POST http://localhost:8080/api/credit-applications \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "affiliateId": "550e8400-e29b-41d4-a716-446655440000",
    "amount": 5000000.00,
    "termMonths": 36,
    "rate": 5.5
  }'
```

### 4. Evaluar Solicitud (ANALISTA)

```bash
curl -X POST http://localhost:8080/api/credit-applications/1/evaluate \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🔧 Configuración Avanzada

### Variables de Entorno

```bash
# JWT
APP_JWT_SECRET=your-secret-key-here
APP_JWT_EXPIRATION_MS=3600000

# Risk Central
APP_RISK_CENTRAL_URL=http://risk-central:8081

# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/creditdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

# Logging
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_COOPCREDIT=DEBUG
```

### Optimización de JPA

El proyecto utiliza las siguientes optimizaciones:

- **@EntityGraph** para evitar N+1
- **Batch Size** configurado a 10
- **join fetch** en queries críticas
- **Lazy Loading** en relaciones secundarias

---

## 📦 Estructura de Carpetas

```
credit-application-service/
├── src/main/java/com/coopcredit/
│   ├── domain/               # Capa de dominio puro
│   │   ├── model/           # Entidades de dominio
│   │   ├── ports/           # Interfaces (in/out)
│   │   └── exception/       # Excepciones de dominio
│   ├── application/         # Capa de aplicación
│   │   ├── usecase/         # Casos de uso
│   │   └── dto/             # DTOs
│   └── infrastructure/      # Capa de infraestructura
│       ├── adapter/         # Adaptadores
│       ├── controller/      # REST Controllers
│       ├── persistence/     # JPA Entities
│       ├── security/        # JWT, Auth
│       └── config/          # Configuración
├── src/main/resources/
│   ├── application.yml      # Configuración principal
│   └── db/migration/        # Flyway migrations
└── src/test/                # Tests

risk-central-mock-service/
├── src/main/java/com/coopcredit/riskcentralmock/
│   ├── controller/          # REST Endpoints
│   └── service/             # Lógica de puntuación
└── src/main/resources/
    └── application.yml
```

---

## 🐛 Troubleshooting

### Conexión a Base de Datos

```bash
# Verificar conexión PostgreSQL
psql -U postgres -h localhost -d creditdb

# Ver logs del contenedor
docker logs coopcredit-db
```

### JWT Inválido

```
Error: Invalid JWT token
Solución: Verificar que el token no ha expirado y que la firma es correcta
```

### Risk Central No Responde

```
Error: Unable to contact Risk Central service
Solución: Asegurar que http://risk-central:8081 está accesible
```

### Permisos Insuficientes

```
Error: Access denied
Solución: Verificar rol del usuario y @PreAuthorize en endpoints
```

---

## 📊 Capturas de Prueba

### Swagger/OpenAPI (Opcional)

Para agregar Swagger:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.0.2</version>
</dependency>
```

URL: http://localhost:8080/swagger-ui.html

---

## 🤝 Colección Postman

Importar la colección en Postman:

```json
{
  "info": {
    "name": "CoopCredit API",
    "version": "1.0.0"
  },
  "item": [
    {
      "name": "Auth - Login",
      "request": {
        "method": "POST",
        "url": "{{base_url}}/auth/login",
        "body": {
          "username": "admin@coopcredit.com",
          "password": "admin123"
        }
      }
    },
    {
      "name": "Create Affiliate",
      "request": {
        "method": "POST",
        "url": "{{base_url}}/api/affiliates",
        "header": {"Authorization": "Bearer {{token}}"}
      }
    }
  ]
}
```

---

## 📄 Licencia

MIT License - Proyecto de Evaluación CoopCredit 2024

---

## 👥 Contacto

- Email: development@coopcredit.com
- Documentación: https://docs.coopcredit.com
- Issues: GitHub Issues

---

**Última actualización**: Diciembre 2024
**Versión**: 1.0.0
**Estado**: Producción