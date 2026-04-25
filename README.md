# Family League Platform - Backend System

## 📖 Overview

Family League Platform is a comprehensive backend system for managing prediction-based games around real-world sports leagues (e.g., IPL 2026). Friends and family can predict match outcomes, league standings, and compete on leaderboards.

## 🏗️ Architecture

### Technology Stack
- **Framework**: Spring Boot 3.2.5
- **Language**: Java 17
- **Database**: PostgreSQL 
- **ORM**: Spring Data JPA with Hibernate
- **Security**: Spring Security + JWT
- **Migration**: Flyway
- **Documentation**: OpenAPI/Swagger
- **Build Tool**: Maven

### Project Structure
```
src/main/java/com/example/demo/
├── config/                 # Configuration classes
│   ├── JpaAuditingConfig.java
│   └── SecurityConfig.java
├── controller/             # REST controllers
│   └── AuthController.java
├── dto/                    # Data Transfer Objects
│   ├── auth/
│   └── common/
├── entity/                 # JPA entities
│   ├── base/BaseEntity.java
│   ├── User.java
│   ├── League.java, Season.java
│   ├── Team.java, Player.java
│   ├── Match.java, MatchResult.java
│   ├── MatchPrediction.java, LeaguePrediction.java
│   ├── Leaderboard.java
│   └── EmailLog.java
├── enums/                  # Enumerations
├── exception/              # Custom exceptions
├── repository/             # Spring Data repositories
├── security/               # JWT and security classes
├── service/                # Business logic services
│   └── impl/
└── JavaFinalApplication.java
```

## ⚙️ Setup Instructions

### Prerequisites
- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6+
- Git

### 1. Database Setup

Create a PostgreSQL database:
```sql
CREATE DATABASE family_league_db;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE family_league_db TO postgres;
```

### 2. Application Configuration

Update `src/main/resources/application.properties`:
```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/family_league_db
spring.datasource.username=postgres
spring.datasource.password=postgres

# Email (Update with your SMTP settings)
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

### 3. Build and Run

```bash
# Clone the repository
git clone <repository-url>
cd JavaFinal

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Access API Documentation

Once running, access Swagger UI:
```
http://localhost:8080/swagger-ui.html
```

## 🔑 Authentication

### Register a New User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "avatarName": "John"
  }'
```

Response:
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "userId": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "roles": ["USER"]
  },
  "timestamp": 1714061234567
}
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

### Using JWT Token

For all authenticated requests, include the token in the Authorization header:
```bash
curl -X GET http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

## 📋 API Endpoints

### Authentication (`/api/auth`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/register` | Register new user | No |
| POST | `/login` | Login user | No |

### Users (`/api/users`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/profile` | Get current user profile | Yes |
| PUT | `/profile` | Update user profile | Yes |

### Leagues (`/api/leagues`)
| Method | Endpoint | Description | Role Required |
|--------|----------|-------------|---------------|
| GET | `/` | List all leagues | USER |
| GET | `/{id}` | Get league by ID | USER |
| POST | `/` | Create league | ADMIN |
| PUT | `/{id}` | Update league | ADMIN |
| DELETE | `/{id}` | Delete league | ADMIN |

### Seasons (`/api/seasons`)
| Method | Endpoint | Description | Role Required |
|--------|----------|-------------|---------------|
| GET | `/` | List seasons | USER |
| GET | `/{id}` | Get season details | USER |
| POST | `/` | Create season | ADMIN |
| PUT | `/{id}` | Update season | ADMIN |

*See [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for complete API reference*

## 🏏 Business Rules

### Prediction Locking
- **League Predictions**: Lock 4 hours before first match
- **Match Predictions**: Lock 1 hour before each match
- Predictions cannot be modified after lock time

### Scoring System
Each correct prediction = 1 point
- Match winner: 1 point
- Toss winner: 1 point
- Player of the Match: 1 point
- Tied matches: Either prediction earns 1 point

### Data Integrity
- **Soft Delete**: All deletions are soft (records marked as deleted, not physically removed)
- **Audit Trail**: All entities track created_by, updated_by, timestamps
- **Server-Side Calculation**: Points are never accepted via API, always calculated server-side
- **Read-Only Closed Seasons**: Once closed, seasons cannot be modified

## 🔒 Security

### Role-Based Access Control (RBAC)

**ADMIN Role:**
- Create/manage leagues, seasons, teams, players, matches
- Publish match results
- Send bulk emails
- All USER permissions

**USER Role:**
- View leagues, seasons, teams, players, matches
- Submit predictions
- View leaderboards
- Update own profile

### JWT Configuration
- Secret key configured in `application.properties`
- Token expiration: 24 hours (configurable)
- Stateless authentication

## 📧 Email Notifications

The system sends automated emails for:
- Prediction reminders (before lock time)
- Result updates (to admin)
- Leaderboard updates (async after result publishing)
- Admin broadcasts

Configure email settings in `application.properties`:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

**Note**: For Gmail, use an [App Password](https://support.google.com/accounts/answer/185833)

## 🗄️ Database Schema

### Key Tables
- `users` - User accounts with roles
- `leagues` - League definitions (IPL, World Cup, etc.)
- `seasons` - Specific season instances (IPL 2026)
- `teams` - Teams (MI, CSK, RCB, etc.)
- `players` - Player information
- `matches` - Match schedule
- `match_predictions` - User match predictions
- `league_predictions` - User league standings predictions
- `match_results` - Actual match results
- `leaderboards` - User rankings and points
- `email_logs` - Email audit trail

All tables include audit fields:
- `created_at`, `created_by`
- `updated_at`, `updated_by`
- `deleted_at`, `deleted_by`, `is_deleted`

## 🧪 Testing

### Manual Testing with cURL

1. **Register a user**
2. **Login to get JWT token**
3. **Use token for authenticated endpoints**

Example workflow:
```bash
# 1. Register
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@test.com","password":"test123"}' \
  | jq -r '.data.token')

# 2. Get profile
curl -X GET http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer $TOKEN"
```

## 📝 Development Guide

### Adding a New Entity

1. Create entity class in `entity/` extending `BaseEntity`
2. Create repository interface extending `JpaRepository` and `JpaSpecificationExecutor`
3. Create DTOs in `dto/` for requests and responses
4. Create service interface in `service/`
5. Create service implementation in `service/impl/`
6. Create controller in `controller/`
7. Update `SecurityConfig.java` with endpoint permissions

**Example Template** (see `AuthController`, `AuthService`, `AuthServiceImpl`)

### Code Conventions
- Use Lombok annotations (`@Getter`, `@Setter`, `@Builder`)
- Document all public methods with JavaDoc
- Log important operations (INFO level)
- Use `@Transactional` for database operations
- Validate inputs with Jakarta Validation annotations
- Return `ApiResponse<T>` wrapper from all endpoints

## 🚀 Deployment

### Building for Production

```bash
mvn clean package -DskipTests
java -jar target/FamilyLeague-1.0.0.jar
```

### Environment Variables

Override properties using environment variables:
```bash
export DB_URL=jdbc:postgresql://prod-db:5432/family_league
export DB_USERNAME=prod_user
export DB_PASSWORD=prod_pass
export JWT_SECRET=your-production-secret-key
```

## 📊 Logging

Logs are written to:
- **Console**: All levels
- **File**: `logs/family-league.log`

Configure log levels in `application.properties`:
```properties
logging.level.com.example.demo=DEBUG
logging.level.org.springframework.security=INFO
```

## 🐛 Troubleshooting

### Database Connection Issues
- Verify PostgreSQL is running: `pg_isready`
- Check credentials in `application.properties`
- Ensure database exists: `psql -l`

### JWT Token Errors
- Verify token format: `Bearer <token>`
- Check token expiration
- Ensure secret key matches between issuer and validator

### Build Failures
- Update Maven: `mvn -version` (should be 3.6+)
- Clear Maven cache: `mvn clean`
- Check Java version: `java -version` (should be 17+)

## 📚 Additional Documentation

- [CODE_STRUCTURE.md](CODE_STRUCTURE.md) - Complete file structure
- [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Detailed API reference
- [DECISION_LOG.md](DECISION_LOG.md) - Technical decisions and justifications

## 👥 Contributors

- Primary Developer: [Your Name]
- Moderators: Gopal, Rama

## 📄 License

This project is intended for educational purposes.

## 🙏 Acknowledgments

- Spring Boot documentation
- PostgreSQL community
- JJWT library maintainers

---

**Note**: This is a backend-only application. No UI is provided in this scope. Use tools like Postman, cURL, or Swagger UI to interact with the APIs.
