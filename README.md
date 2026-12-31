# Employee Management and Payroll System

Manages employees, departments, attendance, leave approval, monthly payroll, payslips and performance reports.

**Stack:** Java 17+, Spring Boot 3.5, Spring Cloud, Spring Security (JWT), MySQL, JPA, Kafka, OpenFeign, Resilience4j, Swagger, JUnit/Mockito, React (Vite).

## Architecture
```mermaid
flowchart LR
  UI[React frontend] --> GW[API Gateway 8080]
  GW --> A[Auth 8081] & D[Department 8082] & E[Employee 8083] & AT[Attendance 8084] & L[Leave 8085] & P[Payroll 8086] & N[Notification 8087]
  P -- Feign --> E & AT & L
  L -- leave-events --> K[(Kafka)] --> N
  GW -. discovery .-> EU[Eureka 8761]
```
Each business service has its own MySQL database.

## Roles
| Role | Can do |
|---|---|
| EMPLOYEE | Check in, apply for leave, view own payslips and notifications |
| MANAGER | Also approve or reject leave, view employees and reports |
| ADMIN | Also manage employees and departments, run payroll |

New accounts are EMPLOYEE. To change a role: `UPDATE auth_db.users SET role='ADMIN' WHERE email='you@example.com';` then log in again.
An employee record must use the same email as the login.

## Run
Needs Java 17+, Maven, MySQL, Docker (for Kafka) and Node.js. Port 8080 must be free.

```powershell
docker compose up -d
mvn clean package
$env:DB_PASSWORD="<your MySQL password>"
$env:JWT_SECRET="<random text, 32 or more characters>"
foreach ($s in "eureka-server","api-gateway","auth-service","department-service","employee-service","attendance-service","leave-service","payroll-service","notification-service") {
  Start-Process java -ArgumentList "-jar","$s/target/$s-1.0.jar"
  Start-Sleep 8
}
cd frontend; npm install; npm run dev
```
Website: http://localhost:5173, Eureka: http://localhost:8761, Swagger: `http://localhost:<service port>/swagger-ui/index.html`

## Salary rule
Net salary = basic salary × paid days ÷ working days (Monday to Friday). A day is paid if the employee checked in or had approved leave.

## Tests
`mvn test` runs the leave approval and payroll calculation tests.

## Limitations
Public holidays are not considered. The department ID is not checked when adding an employee. Unit tests cover Leave and Payroll only.

## Screenshots
Add images in the `screenshots` folder.
