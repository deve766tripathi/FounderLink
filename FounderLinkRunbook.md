# FounderLink - Complete Runbook

**Role Enum:** `ADMIN`, `FOUNDER`, `INVESTOR`, `CO_FOUNDER`

## STEP 1 - Build All JAR Files

Run from project root:

```bat
for %d in (config-server eureka-server api-gateway auth-service startup-service user-service investment-service team-service messaging-service notification-service) do @if exist "%d\\mvnw.cmd" (cd /d "%d" && mvnw.cmd clean package -DskipTests && cd /d "..")
```

JAR files are generated inside each service `target` folder.

## STEP 2 - Start All Containers

Start the stack:

```bat
docker compose up -d
```

If Docker Desktop is unstable on 8 GB RAM, start in two batches:

```bat
docker compose up -d mysql rabbitmq zipkin config-server eureka-server
docker compose up -d api-gateway auth-service startup-service user-service investment-service team-service messaging-service notification-service
```

Start SonarQube separately only when needed:

```bat
docker compose up -d sonarqube
```

## STEP 3 - Port Map

| Service | Port | URL |
|---|---:|---|
| API Gateway | `8080` | `http://localhost:8080/swagger-ui/index.html` |
| Auth Service | `8081` | `http://localhost:8081/swagger-ui.html` |
| Startup Service | `8082` | `http://localhost:8082/swagger-ui.html` |
| User Service | `8083` | `http://localhost:8083/swagger-ui.html` |
| Investment Service | `8084` | `http://localhost:8084/swagger-ui.html` |
| Team Service | `8085` | `http://localhost:8085/swagger-ui.html` |
| Messaging Service | `8086` | `http://localhost:8086/swagger-ui.html` |
| Notification Service | `8087` | `http://localhost:8087/swagger-ui.html` |
| Eureka Server | `8761` | `http://localhost:8761` |
| Config Server | `8888` | `http://localhost:8888` |
| RabbitMQ | `15672` | `http://localhost:15672` |
| Zipkin | `9411` | `http://localhost:9411` |
| SonarQube | `9000` | `http://localhost:9000` |
| MySQL | `3307` | `localhost:3307` |

## STEP 4 - Verify Infrastructure

Open and verify:

```text
http://localhost:8761
http://localhost:8888
http://localhost:15672
http://localhost:9411
http://localhost:9000
```

Centralized Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

Gateway API docs:

```text
http://localhost:8080/auth/v3/api-docs
http://localhost:8080/startup/v3/api-docs
http://localhost:8080/users/v3/api-docs
http://localhost:8080/investments/v3/api-docs
http://localhost:8080/teams/v3/api-docs
http://localhost:8080/messages/v3/api-docs
http://localhost:8080/notifications/v3/api-docs
```

## STEP 5 - Dummy Users (One Per Role)

Create one user per role from Auth Service Swagger or Postman using:

```text
POST http://localhost:8081/auth/register
```

Suggested demo users:

| Purpose | Name | Email | Password | Role |
|---|---|---|---|---|
| Admin user | `Aarav Admin` | `admin@founderlink.com` | `Admin@123` | `ADMIN` |
| Startup owner | `Farhan Founder` | `founder@founderlink.com` | `Founder@123` | `FOUNDER` |
| Investor user | `Ishita Investor` | `investor@founderlink.com` | `Investor@123` | `INVESTOR` |
| Team member | `Chetan Cofounder` | `cofounder@founderlink.com` | `Cofounder@123` | `CO_FOUNDER` |

Sample register body:

```json
{
  "name": "Farhan Founder",
  "email": "founder@founderlink.com",
  "password": "Founder@123",
  "role": "FOUNDER"
}
```

Login endpoint:

```text
POST http://localhost:8081/auth/login
```

Sample login body:

```json
{
  "email": "founder@founderlink.com",
  "password": "Founder@123"
}
```

## STEP 6 - Auth Service

Swagger:

```text
http://localhost:8081/swagger-ui.html
http://localhost:8080/swagger-ui/index.html?urls.primaryName=auth-service
```

Endpoints:

```text
POST /auth/register
POST /auth/login
GET  /auth/admin
GET  /auth/founder
GET  /auth/investor
GET  /auth/cofounder
GET  /auth/me
```

Use the four dummy users from STEP 5 to test role-based endpoints.

## STEP 7 - User Service

Swagger:

```text
http://localhost:8083/swagger-ui.html
http://localhost:8080/swagger-ui/index.html?urls.primaryName=user-service
```

Endpoints:

```text
POST /users
GET  /users/{id}
GET  /users
```

## STEP 8 - Startup Service

Swagger:

```text
http://localhost:8082/swagger-ui.html
http://localhost:8080/swagger-ui/index.html?urls.primaryName=startup-service
```

Endpoints:

```text
POST /startup/create
POST /startup/invest/{startupId}
POST /startup/join/{startupId}
GET  /startup/all
```

Sample create startup body:

```json
{
  "name": "EcoTrack",
  "description": "AI based platform for carbon tracking and sustainability insights",
  "domain": "ClimateTech",
  "fundingGoal": 250000
}
```

Sample invest body:

```json
{
  "amount": 5000
}
```

Sample join body:

```json
{
  "role": "Backend Developer"
}
```

## STEP 9 - Investment Service

Swagger:

```text
http://localhost:8084/swagger-ui.html
http://localhost:8080/swagger-ui/index.html?urls.primaryName=investment-service
```

Endpoints:

```text
POST /investments
GET  /investments/startup/{id}
GET  /investments/me
```

Sample direct investment body:

```json
{
  "startupId": 1,
  "amount": 7500
}
```

## STEP 10 - Team Service

Swagger:

```text
http://localhost:8085/swagger-ui.html
http://localhost:8080/swagger-ui/index.html?urls.primaryName=team-service
```

Endpoints:

```text
POST /teams/invite
POST /teams/join
GET  /teams/startup/{id}
```

Sample invite body:

```json
{
  "startupId": 1,
  "userEmail": "cofounder@founderlink.com",
  "role": "Backend Developer"
}
```

Sample join body:

```json
{
  "startupId": 1
}
```

## STEP 11 - Messaging Service

Swagger:

```text
http://localhost:8086/swagger-ui.html
http://localhost:8080/swagger-ui/index.html?urls.primaryName=messaging-service
```

Endpoints:

```text
POST /messages
GET  /messages/conversation/{email}
```

Sample message body:

```json
{
  "receiverEmail": "investor@founderlink.com",
  "content": "Hello, I would like to share our startup pitch deck."
}
```

## STEP 12 - Notification Service

Swagger:

```text
http://localhost:8087/swagger-ui.html
http://localhost:8080/swagger-ui/index.html?urls.primaryName=notification-service
```

Endpoints:

```text
POST /notifications
GET  /notifications/me
```

Sample notification body:

```json
{
  "userEmail": "founder@founderlink.com",
  "message": "Your startup received a new investment.",
  "type": "INVESTMENT"
}
```

## STEP 13 - Verify Zipkin Traces

Open:

```text
http://localhost:9411
```

Use the application, call APIs from Swagger, then check whether traces appear in Zipkin.

## Quick Reference - Who Can Do What

| Role | Main Usage |
|---|---|
| `ADMIN` | Admin-only Auth endpoint |
| `FOUNDER` | Create startups, invite team, view startup data |
| `INVESTOR` | Invest in startups, view own investments |
| `CO_FOUNDER` | Join startup teams |

## Dummy Data Summary

| Item | Value |
|---|---|
| Admin Email | `admin@founderlink.com` |
| Founder Email | `founder@founderlink.com` |
| Investor Email | `investor@founderlink.com` |
| Co-Founder Email | `cofounder@founderlink.com` |
| Common Password Set | `Admin@123`, `Founder@123`, `Investor@123`, `Cofounder@123` |
| Sample Startup | `EcoTrack` |
| RabbitMQ URL | `http://localhost:15672` |
| RabbitMQ Username | `founder` |
| RabbitMQ Password | `founder123` |
| MySQL Port | `3307` |
| SonarQube URL | `http://localhost:9000` |
| Central Swagger | `http://localhost:8080/swagger-ui/index.html` |

## STEP 14 - Stopping the Stack

Stop containers:

```bat
docker compose down
```

Stop and remove volumes also:

```bat
docker compose down -v
```

