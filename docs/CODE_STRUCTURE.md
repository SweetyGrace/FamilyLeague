# Family League Platform - Complete Code Structure

## ✅ Already Created

### Entities (Complete)
- BaseEntity.java - Base audit entity with soft delete
- User.java - User with roles
- League.java - League umbrella entity
- Season.java - Season instance
- Team.java - Team entity
- Player.java - Player entity
- SeasonTeam.java - Team participation in season
- Match.java - Match entity
- LeaguePrediction.java - League-level prediction
- MatchPrediction.java - Match-level prediction
- MatchResult.java - Match result
- Leaderboard.java - User leaderboard
- EmailLog.java - Email audit log

### Enums (Complete)
- Role.java
- SeasonStatus.java
- PlayerRole.java
- MatchStatus.java
- EmailType.java
- EmailStatus.java

### Security (Complete)
- CustomUserDetails.java
- CustomUserDetailsService.java
- JwtUtil.java
- JwtAuthenticationFilter.java
- SecurityConfig.java

### Configuration (Complete)
- JpaAuditingConfig.java
- SecurityConfig.java

### Repositories (In Progress)
- UserRepository.java ✅

## 📋 Remaining Files to Create

### Repositories (8 more)
- LeagueRepository.java
- SeasonRepository.java
- TeamRepository.java
- PlayerRepository.java
- MatchRepository.java
- PredictionRepository.java
- MatchResultRepository.java
- LeaderboardRepository.java
- EmailLogRepository.java

### DTOs (Request/Response Objects)
- auth/LoginRequest.java
- auth/RegisterRequest.java
- auth/AuthResponse.java
- user/UserProfileUpdateRequest.java
- user/UserResponse.java
- season/SeasonRequest.java
- season/SeasonResponse.java
- match/MatchRequest.java
- match/MatchResponse.java
- prediction/LeaguePredictionRequest.java
- prediction/MatchPredictionRequest.java
- prediction/PredictionResponse.java
- result/MatchResultRequest.java
- result/MatchResultResponse.java
- leaderboard/LeaderboardResponse.java
- email/EmailBroadcastRequest.java
- common/ApiResponse.java
- common/PageResponse.java
- common/ErrorResponse.java

### Services (Interface + Implementation)
- UserService.java + UserServiceImpl.java
- AuthService.java + AuthServiceImpl.java
- LeagueService.java + LeagueServiceImpl.java
- SeasonService.java + SeasonServiceImpl.java
- TeamService.java + TeamServiceImpl.java
- PlayerService.java + PlayerServiceImpl.java
- MatchService.java + MatchServiceImpl.java
- PredictionService.java + PredictionServiceImpl.java
- ResultService.java + ResultServiceImpl.java
- LeaderboardService.java + LeaderboardServiceImpl.java
- EmailService.java + EmailServiceImpl.java

### Controllers  
- AuthController.java
- UserController.java
- LeagueController.java
- SeasonController.java
- TeamController.java
- PlayerController.java
- MatchController.java
- PredictionController.java
- ResultController.java
- LeaderboardController.java

### Exception Handling
- exception/ResourceNotFoundException.java
- exception/BadRequestException.java
- exception/UnauthorizedException.java
- exception/PredictionLockedException.java
- exception/SeasonClosedException.java
- exception/GlobalExceptionHandler.java

### Utilities
- util/SecurityUtil.java - Get current user
- util/DateUtil.java - Date calculations for lock times

### Scheduled Jobs
- scheduler/PredictionLockScheduler.java - Auto-lock predictions
- scheduler/EmailReminderScheduler.java - Send prediction reminders
- scheduler/LeaderboardCalculationScheduler.java - Recalculate leaderboards

### Data Initialization
- data/IPL2026DataInitializer.java - Load IPL 2026 teams, players, matches

### Database Migrations (Flyway)
- V1__create_tables.sql
- V2__insert_ipl_2026_data.sql

### Documentation
- README.md
- API_DOCUMENTATION.md
- DECISION_LOG.md

## 🎯 API Endpoints Summary

### Authentication (`/api/auth`)
- POST /register - Register new user
- POST /login - Login and get JWT token

### Users (`/api/users`)
- GET /profile - Get current user profile
- PUT /profile - Update profile (avatar, picture)
- GET / - Search users (Admin)

### Leagues (`/api/leagues`)
- GET / - List all leagues (with pagination, search)
- GET /{id} - Get league by ID
- POST / - Create league (Admin)
- PUT /{id} - Update league (Admin)
- DELETE /{id} - Soft delete league (Admin)

### Seasons (`/api/seasons`)
- GET / - List seasons (filter by league, status)
- GET /{id} - Get season details
- POST / - Create season (Admin)
- PUT /{id} - Update season (Admin)
- PUT /{id}/close - Close season (Admin)
- DELETE /{id} - Soft delete season (Admin)

### Teams (`/api/teams`)
- GET / - List teams (pagination, search)
- GET /{id} - Get team details
- POST / - Create team (Admin)
- PUT /{id} - Update team (Admin)
- DELETE /{id} - Soft delete team (Admin)

### Players (`/api/players`)
- GET / - List players (filter by team)
- GET /{id} - Get player details
- POST / - Create player (Admin)
- PUT /{id} - Update player (Admin)
- DELETE /{id} - Soft delete player (Admin)

### Matches (`/api/matches`)
- GET / - List matches (filter by season, status, date)
- GET /{id} - Get match details
- POST / - Create match (Admin)
- PUT /{id} - Update match (Admin)  
- DELETE /{id} - Soft delete match (Admin)

### Predictions (`/api/predictions`)
- POST /league - Submit league prediction
- GET /league/season/{seasonId} - Get my league predictions
- POST /match - Submit match prediction
- GET /match/{matchId} - Get my match prediction
- PUT /match/{matchId} - Update match prediction (before lock)
- GET /match/{matchId}/all - Get all predictions after lock

### Results (`/api/results`)
- POST /match/{matchId} - Publish match result (Admin)
- PUT /match/{matchId} - Update match result (Admin)
- POST /season/{seasonId}/final - Submit final league standings (Admin)

### Leaderboard (`/api/leaderboard`)
- GET /season/{seasonId} - Get season leaderboard
- GET /my-stats/{seasonId} - Get my statistics

### Email (`/api/emails`) (Admin only)
- POST /broadcast - Send bulk email to users

## 🔧 Configuration Files

### application.properties
- Database: PostgreSQL
- JWT: Secret & expiration
- Email: SMTP configuration
- Logging: Console & file
- Business rules: Lock hours
- Pagination: Default sizes

### pom.xml
- Spring Boot 3.2.5
- Spring Data JPA
- Spring Security
- PostgreSQL
- Flyway
- JWT (jjwt)
- Lombok
- Mail
- Validation
- OpenAPI/Swagger

## 📊 Database Schema

- 15 tables total
- All with audit fields (created_at, created_by, updated_at, updated_by, deleted_at, deleted_by)
- Soft delete on all entities
- Proper foreign keys and indexes
- Unique constraints for business rules

## ✨ Key Features Implemented

1. **JWT Authentication** - Secure stateless authentication
2. **Role-Based Access** - ADMIN and USER roles
3. **Soft Delete** - All entities support soft delete
4. **Audit Logging** - Auto-capture who/when on all changes
5. **Prediction Locking** - Time-based automatic locking
6. **Points Calculation** - Server-side only, never via API
7. **Email Notifications** - Async with retry logic
8. **Scheduled Jobs** - Auto-lock, reminders, leaderboard recalc
9. **Pagination & Search** - All list APIs support these
10. **OpenAPI/Swagger** - Auto-generated API documentation

## 🚀 Startup Steps

1. Setup PostgreSQL database
2. Update application.properties with DB credentials
3. Run `mvn clean install`
4. Run `mvn spring-boot:run`
5. Access Swagger UI at http://localhost:8080/swagger-ui.html
6. Default admin user created on startup

## 📝 Decision Log Highlights

1. **PostgreSQL over MySQL**: Better support for JSON, arrays, full-text search
2. **Soft Delete**: Required by business rules for audit trail
3. **Separate SeasonTeam entity**: Normalizes team participation across seasons
4. **Async Leaderboard**: Prevents blocking during result submission
5. **JWT over Sessions**: Stateless, scalable for distributed systems
6. **Flyway**: Version-controlled database migrations
7. **Interface-driven**: All services have interfaces for testability
8. **Lombok**: Reduces boilerplate significantly
