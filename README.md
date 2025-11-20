# Vehicle Transfer App

**University:** Harokopio University of Athens  
**Course:** Distributed Systems  
**Author:** Michail-Angelos Dimopoulos  
**Date:** February 2023  

## Overview

The Vehicle Transfer App is a full–stack web application built with **Spring** Boot and **Thymeleaf**, designed to simulate a digital platform for managing vehicle ownership transfers. The backend leverages Spring MVC, Spring Data JPA, and Spring Security for routing, persistence, and authentication, while the frontend uses Thymeleaf templates enhanced with **Bootstrap 5** for responsive UI. The application runs on a **PostgreSQL** database, provisioned via **Docker** using a docker-compose.yml setup.

During application startup, the system automatically seeds the database with an admin account and five randomly generated demo users using **Java Faker**, enabling immediate testing and interaction without manual data entry.

## Features

- User Features:
  - User Registration & Login with Spring Security (hashed passwords, validation, role-based access)
  - Add new vehicles with form validation
  - Edit vehicle details (color, MOT status)
  - Delete vehicles (soft delete), with prevention if a pending transfer exists
  - View all owned vehicles in a card–based interface
  - Create vehicle transfers to another user using VAT + Region
  - View incoming transfer requests and accept or reject them
  - View outgoing transfer requests and cancel them if still pending
  - Track complete transfer history (incoming & outgoing), sorted chronologically 
  - Receive email notifications for:
    - New incoming transfer
    - Transfer accepted / rejected / cancelled

- Admin Features:
  - View all non-admin users in a list
  - Enable or disable user accounts (account access control)
  - Delete users safely (soft delete):
    - Automatically cancels outgoing and rejects incoming pending transfers
  - View details of each user, including active status

## Application Preview

Below are two example screenshots from the Vehicle Transfer App interface:

![Vehicle List](./assets/vehicle-list.png)

![Incoming Transfers](./assets/incoming-transfers.png)

For a complete collection of screenshots (including Vehicles, Transfers, Home, Admin page, and modals),  
please check the [`/assets`](./assets) directory.

## Project Structure

- `src/`
  - `main/java/.../entity/` – JPA entities representing domain models and database tables (User, Vehicle, Transfer, Role).
  - `main/java/.../repository/` – Spring Data JPA repositories for persistence operations and custom queries.
  - `main/java/.../service/` – Business logic layer with service classes, validations, and transactional operations.
  - `main/java/.../controller/` – Spring MVC controllers handling HTTP requests, form processing, and Thymeleaf view rendering.
  - `main/java/.../exception/` – Custom exceptions and the global exception handler for unified error handling.
  - `main/java/.../config/` – Application configuration (security, authentication, initial data seeding).
  - `main/resources/`
    - `templates/` – Thymeleaf HTML templates (pages + fragments).
    - `static/` – Public assets such as CSS, JS, and images served directly by Spring Boot.
    - `application.properties` – Main configuration file (database, mail, security settings).
- `/assets/` – Screenshots referenced in the README.
- `docker-compose.yml` – Defines and runs the PostgreSQL database container used by the application during development.
- `mvnw / mvnw.cmd` – Maven Wrapper scripts allowing the project to run with a fixed Maven version without requiring Maven installation.
- `pom.xml` – Maven configuration file defining project dependencies, plugins, build settings, and the Spring Boot setup.

## Email Setup 

Important: **Email Configuration Required**

To enable email notifications (for transfer requests, acceptance, and rejection), you must provide your own email credentials.

In the file src/main/resources/application.properties, update the following properties:

```
  spring.mail.username=YOUR_EMAIL_HERE
  spring.mail.password=YOUR_APP_PASSWORD_HERE
```

- Use a valid email account (Gmail recommended)
- For Gmail, you must generate an App Password (not your normal login password)

If you do not provide valid email credentials, the application will still start, but any action that attempts to send an email (such as creating, accepting, or rejecting a transfer) will fail with an **authentication error**.
To avoid runtime failures, make sure you configure your email settings before using the transfer features.

## How to Run

1. Clone the repository: 

```
   git clone https://github.com/ma-dimopoulos/vehicle-transfer-app.git
   cd vehicle-transfer-app
```

2. Start the PostgreSQL Database (Docker):

Make sure you have Docker and Docker Compose installed. Run the database container:

```
  docker-compose up -d
```
This will start a PostgreSQL instance with the correct credentials and persistent storage.

3. Run the Spring Boot Application:

```
  ./mvnw spring-boot:run
```

Windows users:

```
  mvnw.cmd spring-boot:run
```

4. Open a browser and navigate to http://localhost:8080 

## Connecting to the Database (Debian/Ubuntu)

1. Install psql (if not already installed):

```
  sudo apt install postgresql-client
```

2. Ensure the PostgreSQL container is running: 

```
  docker ps
```

If you see the PostgreSQL container, you can proceed to the next step. 
if not, start it using the same instructions from the How to Run section:

```
  docker-compose up -d
```

3. Connect to the database: 

```
  psql -h localhost -p 5432 -d transferdb -U postgres -W
```

Password (as defined in application.properties): **pass123**

4. Exploring the database: 

List all tables:

```
  \dt
```

Query the data: 

```
  SELECT * FROM users;
  SELECT * FROM vehicles; 
  SELECT * FROM transfers; 
```

After connecting to the PostgreSQL database, you will see that the application automatically initializes admin account and 5 demo users (Generated with Java Faker):

| Username            | Password  | Role       |
|---------------------|-----------|------------|
| `admin`             | `pass123` | ROLE_ADMIN |
| `<faker_username>`  | `pass123` | ROLE_USER  |

5. Resetting the Database:

If you want to clear all existing data and start with a fresh database state, you can remove both the PostgreSQL container and its associated volume.

Run: 

```
  docker compose down
  docker volume rm postgres_data
```

This will delete the entire database (including the admin and Faker-generated demo users).
When you start the application again, a clean PostgreSQL instance will be created and will automatically re-seed the admin account and the five random demo users.

## License
This project is licensed under the [MIT License](./LICENSE).