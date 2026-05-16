# Smart Asset Health & Preventive Maintenance System

Full-stack system for a small manufacturing plant to monitor five fixed industrial machines, evaluate sensor health, manage maintenance tickets, and show real-time updates.

## Stack

- Backend: Java 17, Spring Boot 3.x, Maven
- Frontend: Vite, React 18
- Database: MySQL 8
- Real time: Spring WebSocket, SockJS, STOMP
- Auth: JWT Bearer tokens stored in `localStorage`

## Project Layout

```text
smart-asset-maintenance-system/
  backend/
  frontend/
  database/create-database.sql
  scripts/test-api.ps1
```

## Database Setup

Create the database first:

```powershell
mysql -u root -p < database/create-database.sql
```

The backend uses:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/maintenance_db
spring.datasource.username=root
spring.datasource.password=
```

If your MySQL root user has a password or you use a different user, update `backend/src/main/resources/application.properties`.

The backend runs `schema.sql` and `data.sql` on startup. Seeded logins:

| Role | Username | Password |
| --- | --- | --- |
| ADMIN | `admin` | `admin123` |
| OPERATOR | `operator` | `op123` |

## Run Backend

```powershell
cd backend
mvn spring-boot:run
```

Backend URL: `http://localhost:8080`

## Run Frontend

```powershell
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:3000`

## API Test Flow

With MySQL and the backend running:

```powershell
.\scripts\test-api.ps1
```

The script logs in as both roles, submits critical M001 readings, creates and closes a ticket, verifies reading blocking, and checks analytics and prediction endpoints.

## Fixed Machines

The UI does not provide add/delete machine actions. The five machines are seeded in `backend/src/main/resources/data.sql`:

- M001 Air Compressor
- M002 Conveyor Belt Motor
- M003 Cooling Tower
- M004 Hydraulic Pump
- M005 Generator

## WebSocket

Frontend connects to:

```text
http://localhost:8080/ws
```

and subscribes to:

```text
/topic/machines
```

Machine updates are broadcast after sensor readings, ticket creation, and ticket status changes.
