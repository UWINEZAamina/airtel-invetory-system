# IMS - Inventory Management System

IMS is a Spring Boot web application for managing end-user equipment inventory.
It supports registering assets, assigning and returning assets, updating condition status, and viewing inventory reports.

## SysAdmin Credentials
- Username: 24RP03455
- Password: 24RP13013

## Setup Instructions
1. Open a terminal in the project root.
2. Run the application:
   - On Windows: `mvnw.cmd spring-boot:run`
3. Wait until the console shows that Tomcat has started on port 8080.
4. Open your browser at `http://localhost:8080`.
5. Log in with the SysAdmin credentials above.

## Navigation Guide
- Dashboard: `http://localhost:8080/`
- Assets List: `http://localhost:8080/assets`
- Register New Asset: `http://localhost:8080/assets/new`
- Reports: `http://localhost:8080/reports`
- H2 Console (optional): `http://localhost:8080/h2-console`

## Tech Stack
- Java 17
- Spring Boot 2.7
- Spring MVC + Thymeleaf
- Spring Data JPA
- H2 Database
