

\# Engineering Asset Management System



!\[Java](https://img.shields.io/badge/Java-17-orange)

!\[Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-green)

!\[PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)

!\[Docker](https://img.shields.io/badge/Docker-Enabled-blue)

!\[Tests](https://img.shields.io/badge/Tests-61%20Passed-brightgreen)

!\[CI](https://github.com/spencersteinbrecher-dot/engineering-asset-management/actions/workflows/ci.yml/badge.svg)



\## Overview



A backend asset inventory and maintenance management

system designed for engineering laboratories, industrial

equipment, and technical operations.



The application provides REST APIs for equipment

registration, inventory tracking, maintenance scheduling,

maintenance lifecycle management, and operational statistics.



\## Features



\- Engineering equipment registration and inventory management

\- Asset classification and status tracking

\- Case-insensitive equipment search

\- Paginated asset retrieval

\- Preventive and corrective maintenance scheduling

\- Calibration and inspection record management

\- Maintenance lifecycle management

\- Upcoming and overdue maintenance tracking

\- Asset and maintenance statistics

\- Request validation and centralized exception handling

\- PostgreSQL data persistence

\- Automated unit, controller, and integration testing



\## Technology Stack



| Component | Technology |

|---|---|

| Programming Language | Java 17 |

| Backend Framework | Spring Boot 3.1.5 |

| Persistence | Spring Data JPA / Hibernate |

| Database | PostgreSQL 15 |

| Test Database | H2 |

| Build Tool | Apache Maven |

| Unit Testing | JUnit 5 and Mockito |

| API Testing | Spring MockMvc |

| Code Coverage | JaCoCo 0.8.11 |

| Containerization | Docker |

| Continuous Integration | GitHub Actions |



\## System Architecture



```mermaid

flowchart TD

&#x20;   A\[REST API Client] --> B\[REST Controllers]

&#x20;   B --> C\[DTO and Validation Layer]

&#x20;   C --> D\[Business Service Layer]

&#x20;   D --> E\[Spring Data JPA Repositories]

&#x20;   E --> F\[(PostgreSQL Database)]

&#x20;   B --> G\[Global Exception Handler]

&#x20;   H\[JUnit and Mockito] --> D

&#x20;   I\[Integration Tests] --> J\[(H2 Test Database)]

```



The application follows a layered architecture that

separates HTTP request handling, business logic,

data persistence, and domain models.



\## Project Structure



```text

engineering-asset-management/

├── .github/

│   └── workflows/

│       └── ci.yml

├── src/

│   ├── main/

│   │   ├── java/com/assetmanagement/

│   │   │   ├── controller/

│   │   │   ├── dto/

│   │   │   ├── exception/

│   │   │   ├── model/

│   │   │   ├── repository/

│   │   │   └── service/

│   │   └── resources/

│   │       └── application.yml

│   └── test/

│       ├── java/com/assetmanagement/

│       │   ├── controller/

│       │   ├── integration/

│       │   └── service/

│       └── resources/

│           └── application-test.yml

├── .dockerignore

├── .gitignore

├── docker-compose.yml

├── Dockerfile

├── pom.xml

└── README.md

```



\## Database Design



```mermaid

erDiagram

&#x20;   ASSETS ||--o{ MAINTENANCE\_RECORDS : has



&#x20;   ASSETS {

&#x20;       bigint id PK

&#x20;       string asset\_code UK

&#x20;       string name

&#x20;       string description

&#x20;       string category

&#x20;       string status

&#x20;       string manufacturer

&#x20;       string model\_number

&#x20;       string serial\_number

&#x20;       string location

&#x20;       date purchase\_date

&#x20;       decimal purchase\_cost

&#x20;       timestamp created\_at

&#x20;       timestamp updated\_at

&#x20;   }



&#x20;   MAINTENANCE\_RECORDS {

&#x20;       bigint id PK

&#x20;       bigint asset\_id FK

&#x20;       string title

&#x20;       string description

&#x20;       string maintenance\_type

&#x20;       string status

&#x20;       date scheduled\_date

&#x20;       date completed\_date

&#x20;       string technician

&#x20;       decimal cost

&#x20;       timestamp created\_at

&#x20;   }

```



\## Asset Status



\- AVAILABLE

\- IN\_USE

\- UNDER\_MAINTENANCE

\- OUT\_OF\_SERVICE

\- RETIRED



\## Maintenance Lifecycle



```mermaid

stateDiagram-v2

&#x20;   \[\*] --> SCHEDULED

&#x20;   SCHEDULED --> IN\_PROGRESS

&#x20;   SCHEDULED --> CANCELLED

&#x20;   IN\_PROGRESS --> COMPLETED

&#x20;   IN\_PROGRESS --> CANCELLED

&#x20;   COMPLETED --> \[\*]

&#x20;   CANCELLED --> \[\*]

```



\## Getting Started



\### Prerequisites



\- Java Development Kit 17

\- Apache Maven

\- Docker and Docker Compose

\- Git



\### Clone the repository



```bash

git clone https://github.com/spencersteinbrecher-dot/engineering-asset-management.git



cd engineering-asset-management

```



\### Run PostgreSQL



```bash

docker compose up -d postgres

```



\### Start the application locally



```bash

mvn spring-boot:run

```



The REST API is available at:



```text

http://localhost:8080/api/v1

```



\### Run the complete application using Docker



Stop any locally running application using port 8080,

then execute:



```bash

docker compose up --build -d

```



\### Environment Configuration



| Variable | Default |

|---|---|

| DB\_URL | jdbc:postgresql://localhost:5432/asset\_management |

| DB\_USERNAME | asset\_user |

| DB\_PASSWORD | asset\_dev\_password |

| SERVER\_PORT | 8080 |



The default database credentials are intended for local

development and demonstration purposes only.



\## REST API Reference



\### Asset Management



| Method | Endpoint | Description |

|---|---|---|

| POST | /api/v1/assets | Register an asset |

| GET | /api/v1/assets | Retrieve assets |

| GET | /api/v1/assets/{id} | Retrieve asset by ID |

| GET | /api/v1/assets/code/{assetCode} | Retrieve asset by code |

| GET | /api/v1/assets/search?keyword= | Search assets |

| GET | /api/v1/assets/category/{category} | Filter by category |

| GET | /api/v1/assets/status/{status} | Filter by status |

| PUT | /api/v1/assets/{id} | Update asset information |

| PATCH | /api/v1/assets/{id}/status?status= | Update asset status |

| DELETE | /api/v1/assets/{id} | Delete an asset |

| GET | /api/v1/assets/statistics | Retrieve statistics |



\### Maintenance Management



| Method | Endpoint | Description |

|---|---|---|

| POST | /api/v1/maintenance | Schedule maintenance |

| GET | /api/v1/maintenance | Retrieve maintenance records |

| GET | /api/v1/maintenance/{id} | Retrieve maintenance record |

| GET | /api/v1/maintenance/asset/{assetId} | Retrieve asset history |

| GET | /api/v1/maintenance/status/{status} | Filter by status |

| GET | /api/v1/maintenance/upcoming?days=30 | Upcoming maintenance |

| GET | /api/v1/maintenance/overdue | Overdue maintenance |

| PATCH | /api/v1/maintenance/{id}/start | Start maintenance |

| PATCH | /api/v1/maintenance/{id}/complete | Complete maintenance |

| PATCH | /api/v1/maintenance/{id}/cancel | Cancel maintenance |

| GET | /api/v1/maintenance/statistics | Retrieve statistics |



\## Example API Request



Register an engineering asset:



```bash

curl -X POST http://localhost:8080/api/v1/assets \\

&#x20; -H "Content-Type: application/json" \\

&#x20; -d '{

&#x20;   "assetCode": "OSC-001",

&#x20;   "name": "Digital Oscilloscope",

&#x20;   "category": "TEST\_INSTRUMENT",

&#x20;   "manufacturer": "Tektronix",

&#x20;   "location": "Electronics Laboratory",

&#x20;   "purchaseCost": 1500.00

&#x20; }'

```



\## Business Rules



\- Asset codes must be unique.

\- Asset codes are normalized before storage.

\- Retired assets cannot be reactivated.

\- Retired assets cannot receive new maintenance schedules.

\- Completed maintenance records cannot be restarted.

\- Maintenance costs cannot be negative.

\- Assets with maintenance history cannot be deleted.

\- Invalid requests return appropriate HTTP error codes.



\## Automated Testing



The initial implementation passed 61 automated tests.



| Test Suite | Tests |

|---|---:|

| AssetServiceTest | 13 |

| MaintenanceServiceTest | 14 |

| AssetControllerTest | 12 |

| MaintenanceControllerTest | 12 |

| ApplicationIntegrationTest | 10 |

| Total | 61 |



Execute all automated tests:



```bash

mvn clean test

```



Generate the JaCoCo coverage report:



```bash

mvn clean verify

```



The HTML report is generated at:



```text

target/site/jacoco/index.html

```



Initial measured instruction coverage was approximately

81%, with approximately 66% branch coverage.



Integration tests use an isolated H2 database with

PostgreSQL compatibility mode.



\## Error Handling



The application provides centralized error handling with

structured JSON responses.



| HTTP Status | Description |

|---|---|

| 400 | Invalid request or business rule violation |

| 404 | Resource not found |

| 409 | Duplicate resource or data conflict |



\## Limitations and Future Improvements



\- Authentication and role-based access control

\- Database migration management

\- OpenAPI and Swagger documentation

\- Frontend administration dashboard

\- Maintenance notification service

\- Audit logging

\- PostgreSQL-specific automated integration tests

\- Dependency modernization and production security hardening



This project is a functional portfolio demonstration

using a 2023-era technology baseline. It is not intended

for production deployment in its current configuration.



