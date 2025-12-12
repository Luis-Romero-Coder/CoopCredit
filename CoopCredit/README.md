# CoopCredit - Comprehensive Credit Application System

## 📋 General Description

CoopCredit is a modular, secure and scalable business application built with hexagonal architecture to manage credit applications. The system integrates JWT authentication, automatic credit risk assessment and a robust relational database.

### Main Characteristics

✅ **Hexagonal Architecture** - Clear separation between domain, application and infrastructure
✅ **JWT Security** - Role-based authentication and authorization
✅ **JPA + Hibernate** - Advanced persistence with N+1 optimization
✅ **Microservices** - Two independent services communicated via REST
✅ **Observability** - Metrics, structured logs and health checks
✅ **Testing** - Unitary, integration and Testcontainers
✅ **Docker** - Multi-stage and docker-compose containers
✅ **Validation** - Bean Validation with global error handling

---

## 🏗️ Architecture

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

## 🔐 Security and Roles

### Available Roles

| Role | Permissions |
|-----|----------|
| **ROLE_ADMIN** | Full access to all endpoints, user management |
| **ANALYST_ROLE** | Evaluation of pending applications, data consultation |
| **AFFILIATE_ROLE** | Create and consult your own requests |

### Authentication Endpoints

```bash
# Registration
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

#Response
{ 
"token": "eyJhbGciOiJIUzUxMiJ9...", 
"username": "admin@coopcredit.com"
}
```

---

## 📡 Main Endpoints

### Affiliates

```bash
# Create affiliate (ADMIN)
POST /api/affiliates
Authorization: Bearer {token}
Content-Type: application/json
{ 
"document": "1017654311", 
"name": "Juan Perez", 
"salary": 2000000.00, 
"joinedAt": "2024-01-15"
}

# Get affiliate
GET /api/affiliates/{id}
Authorization: Bearer {token}

# Update affiliate (ADMIN)
PUT /api/affiliates/{id}
Authorization: Bearer {token}
```

### Credit Applications

```bash
# Create request (AFFILIATE)
POST /api/credit-applications
Authorization: Bearer {token}
{ 
"affiliateId": "550e8400-e29b-41d4-a716-446655440000", 
"amount": 5000000.00, 
"termMonths": 36. 
"rate": 5.5
}

# Evaluate request (ANALYST)
POST /api/credit-applications/{id}/evaluate
Authorization: Bearer {token}

# Get request
GET /api/credit-applications/{id}
Authorization: Bearer {token}

# List affiliate requests
GET /api/credit-applications/affiliate/{affiliateId}
Authorization: Bearer {token}
```

### Actuator (Observability)

```bash
#HealthCheck
GET /actuator/health

# Application information
GET /actuator/info

# Metrics
GET /actuator/metrics

# Specific metrics
GET /actuator/metrics/http.server.requests
```

---

## 🚀 Installation and Execution

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose 4.0+
- PostgreSQL 15 (local or via Docker)

### Running with Docker Compose (Recommended)

This is the easiest way to run the full system.

```bash
# Build and start all services
docker compose up -d --build

# Check logs
docker compose logs -f

# Verify all services
# (Wait about 30 seconds for services to be fully ready)
./verify_services.sh

# Stop and remove containers
docker compose down -v
```

### Local Execution (Manual)

#### 1. Database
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
# Listens on http://localhost:8081
```

#### 3. Credit Application Service
```bash
cd credit-application-service
mvn spring-boot:run
# Listens on http://localhost:8080
```

Local URLs:
- **Credit App**: http://localhost:8080
- **Risk Central**: http://localhost:8081
- **Database**: localhost:5432

---

## 🧪 Testing

### Unit Tests

```bash
mvn test -Dtest=AffiliateTest
mvn test -Dtest=CreditApplicationTest
```

### Integration Tests

```bash
mvn test -Dtest=*ControllerTest
mvn test -Dtest=*IntegrationTest
```

### With Testcontainers

```bash
mvn test -Dgroups="integration"
```

### Coverage

```bash
mvn clean test jacoco:report
# See at: target/site/jacoco/index.html
```

---

## 📊 Observability

### Structured Logs

The logs are generated in `logs/application.log` with a structured format:

```
2024-12-09 15:45:23 - CREATE affiliate: 1017654311 - Status: SUCCESS
2024-12-09 15:46:10 - EVALUATE credit: 550e8400-e29b-41d4 - RiskLevel: BAJO - Decision: APROBADO
```

### Key Metrics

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

## 📝 Full Use Flow

### 1. Registration and Login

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

### 2. Create Affiliate (ADMIN)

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

### 3. Create Credit Request (AFFILIATE)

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

### 4. Evaluate Request (ANALYST)

```bash
curl -X POST http://localhost:8080/api/credit-applications/1/evaluate \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🔧 Advanced Settings

### Environment Variables

```bash
# JWT
# MUST be at least 64 characters long for HS512 algorithm
APP_JWT_SECRET=your-very-long-secret-key-that-is-at-least-64-bytes-long-for-hs512-security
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

### JPA Optimization

The project uses the following optimizations:

- **@EntityGraph** to avoid N+1
- **Batch Size** set to 10
- **join fetch** in critical queries
- **Lazy Loading** in secondary relationships

---

## 📦 Folder Structure

```
CoopCredit/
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

### Database Connection

```bash
# Verificar conexión PostgreSQL
psql -U postgres -h localhost -d creditdb

# Ver logs del contenedor
docker logs coopcredit-db
```

### Invalid JWT

```
Error: Invalid JWT token
Solución: Verificar que el token no ha expirado y que la firma es correcta
```

### Risk Central Does Not Respond

```
Error: Unable to contact Risk Central service
Solución: Asegurar que http://risk-central:8081 está accesible
```

### Insufficient Permissions

```
Error: Access denied
Solución: Verificar rol del usuario y @PreAuthorize en endpoints
```

---

## 📊 Test Shots

### Swagger/OpenAPI (Optional)

To add Swagger:

```xml
<dependency> 
<groupId>org.springdoc</groupId> 
<artifactId>springdoc-openapi-starter-webmvc-ui</artifactId> 
<version>2.0.2</version>
</dependency>
```

URL: http://localhost:8080/swagger-ui.html

---

## 🤝 Postman Collection

Import the collection into Postman:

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

## 👥 Contact

- Email: development@coopcredit.com
- Documentation: https://docs.coopcredit.com
- Issues: GitHub Issues

---

**Last update**: December 2025
**Version**: 1.0.0
**Status**: Production
