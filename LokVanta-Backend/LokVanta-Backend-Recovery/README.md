# LokVanta Backend (recovery copy)

Spring Boot REST API for Citizen, Contractor, and Official registration, login, and profile retrieval.

## Requirements
- Java 21
- Maven (or included Maven wrapper)
- MySQL running locally
- Database named `lokvanta_db`

## Configure the database password safely
Set the `DB_PASSWORD` environment variable before starting the app. Do not commit your real database password.

PowerShell example (current terminal only):
```powershell
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
.\mvnw.cmd spring-boot:run
```

If running from Eclipse, add an environment variable in Run Configurations:
- Name: `DB_PASSWORD`
- Value: your local MySQL password

## Endpoints
- `POST /api/auth/register/citizen`
- `POST /api/auth/register/contractor`
- `POST /api/auth/register/official`
- `POST /api/auth/login`
- `GET /api/users/{userId}`

## Important notes
- This is a reconstructed recovery copy based on the code details available in the conversation, not a byte-for-byte recovery of the missing original files.
- Login currently validates credentials but does not issue a JWT or create a server-side session. Add authentication/authorization before production use.
- The `lokvanta.official.approved-emails` property is reference-only in this implementation and is not enforced as an allowlist.
- For production, avoid exposing stack traces in logs and use a controlled logging strategy.
