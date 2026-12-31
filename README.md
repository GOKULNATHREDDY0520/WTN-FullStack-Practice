# Employee Management and Payroll System

## Run
1. Install Java 17, Maven and MySQL.
2. In the terminal for auth-service, set DB_PASSWORD (your MySQL password) and JWT_SECRET (any random text, 32+ characters).
3. From this folder run `mvn clean package`.
4. In three terminals, in this order:
   - `java -jar eureka-server/target/eureka-server-1.0.jar`
   - `java -jar api-gateway/target/api-gateway-1.0.jar`
   - `java -jar auth-service/target/auth-service-1.0.jar`

## Test in Postman
POST http://localhost:8080/api/auth/register, then /api/auth/login
Body: {"email":"test@example.com","password":"password123"}
