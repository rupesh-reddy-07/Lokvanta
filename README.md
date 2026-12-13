# LokVanta

LokVanta is a civic issue reporting platform that connects citizens, officials, and contractors. A citizen can report a pothole or another local issue, attach evidence, and follow the complaint through contractor assignment, work completion, and official verification.

## Live Demo

[Open LokVanta](https://lokvanta-production.up.railway.app/lokvanta/home)

## Features

| Role | What you can do |
| --- | --- |
| Citizen | Submit complaints with location details and optional photo or video evidence. Track your complaints, the assigned contractor, work progress, and the verification result. |
| Official | Review complaints assigned to you, select a contractor with a matching specialization, and approve completed work or return it with remarks. |
| Contractor | View assigned complaints, update work progress, submit completed work for verification, and resubmit after addressing the Official’s remarks. |

- Role-based registration and session-based login
- Complaint and attachment storage in MySQL
- Evidence downloads for authorized complaint participants
- Homepage statistics calculated from saved complaints and approvals
- Support for up to three JPEG, PNG, or MP4 attachments per complaint, with a 5 MB limit per file

## Complaint lifecycle

1. A **Citizen** submits a complaint and selects a registered Official.
2. The **Official** reviews the complaint and assigns a contractor with the matching specialization.
3. The **Contractor** updates progress and submits completed work for verification.
4. The **Official** approves the work and resolves the complaint, or rejects the submission with remarks so the Contractor can make corrections and resubmit.
5. The **Citizen** sees the latest saved status in **My Complaints**.

## Tech stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring MVC, REST APIs |
| Database | MySQL, Spring Data JPA, Hibernate |
| Frontend | Thymeleaf, HTML, CSS, vanilla JavaScript |
| Build and runtime | Maven, embedded Apache Tomcat |

## Run locally

### Prerequisites

- Java 21
- MySQL Server
- Eclipse with Maven support, or Maven installed on your machine

### 1. Create the database

Run this in MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS lokvanta_db
    CHARACTER SET utf8mb4;
```

The local configuration uses `localhost:3306`, the `lokvanta_db` database, and the `root` user by default. Hibernate creates or updates the tables on startup.

### 2. Set the database password and run

**In Eclipse**

1. Import the folder using **File → Import → Maven → Existing Maven Projects**.
2. Open **Run Configurations** for `LokvantaApplication`.
3. In the **Environment** tab, add `DB_PASSWORD` with your MySQL password.
4. Run `LokvantaApplication` as a Java application.

**In Windows PowerShell**

From the folder containing `pom.xml`, run:

```powershell
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
mvn spring-boot:run
```

### 3. Open LokVanta

Visit [http://localhost:8080/lokvanta/home](http://localhost:8080/lokvanta/home).

To try the full workflow, create one local test account for each role. For a **Roads & Pothole** complaint, choose a Contractor with the **Road Repair** specialization. Submit a complaint as the Citizen, assign it as the Official, submit the work as the Contractor, then approve it as the Official. Open **My Complaints** as the Citizen and confirm the status is **RESOLVED**.

## Configuration

| Environment variable | Purpose | Local default |
| --- | --- | --- |
| `DB_URL` | MySQL JDBC connection URL | `jdbc:mysql://localhost:3306/lokvanta_db` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | Set in your environment |
| `PORT` | Application HTTP port | `8080` |
| `SHOW_SQL` | Enable Hibernate SQL logging | `false` |

For Railway deployment, configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the application service’s environment and point them to the hosted MySQL instance. Keep database credentials and local data exports out of the repository.

## Project structure

```text
src/main/
├── java/com/lokvanta/
│   ├── controller/     REST endpoints and web page routes
│   ├── dto/            Request and response objects
│   ├── exception/      API error handling
│   ├── model/          JPA entities
│   ├── repository/     Database queries
│   └── service/        Complaint, account, and evidence workflows
└── resources/
    ├── static/         Stylesheets, JavaScript, and favicon
    ├── templates/      Thymeleaf pages
    └── application.properties
```

## Author

**Rupesh Reddy Bhumana** · [GitHub](https://github.com/rupesh-reddy-07)

© 2026 Rupesh Reddy Bhumana. All rights reserved.
