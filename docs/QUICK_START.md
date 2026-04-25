# Family League Platform - Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Step 1: Start PostgreSQL

```bash
# Using Docker (Recommended)
docker run --name family-db -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:14

# OR install PostgreSQL locally and create database
createdb family_league_db
```

### Step 2: Clone & Configure

```bash
cd JavaFinal

# Update database credentials if needed (src/main/resources/application.properties)
# Default: localhost:5432/family_league_db, user: postgres, pass: postgres
```

### Step 3: Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

Wait for: `Family League Platform Started Successfully!`

### Step 4: Test the API

Open browser: **http://localhost:8080/swagger-ui.html**

## 🎯 First API Calls

### 1. Register a User

**Endpoint**: POST `/api/auth/register`

```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "avatarName": "John"
}
```

**Response**: You'll get a JWT token

### 2. Login (Default Admin)

**Endpoint**: POST `/api/auth/login`

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response**: Copy the `token` value

### 3. Authorize in Swagger

1. Click the **"Authorize"** button (🔒 icon) at the top
2. Enter: `Bearer YOUR_TOKEN_HERE`
3. Click "Authorize"
4. Now you can test all APIs!

## 📊 Sample Workflow

### Create League → Season → Teams → Matches → Predictions

```
1. POST /api/leagues - Create "IPL" league (Admin)
2. POST /api/seasons - Create "IPL 2026" season (Admin)
3. POST /api/teams - Create teams like MI, CSK (Admin)
4. POST /api/matches - Add match schedule (Admin)
5. POST /api/predictions/league - Users predict final standings
6. POST /api/predictions/match - Users predict match outcomes
7. POST /api/results/match/{id} - Admin publishes results
8. GET /api/leaderboard/season/{id} - View leaderboard
```

## 🔑 Default Credentials

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN, USER |

## 💡 Pro Tips

**Testing with cURL:**
```bash
# Get token
TOKEN=$(curl -s POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.data.token')

# Use token
curl GET http://localhost:8080/api/leagues \
  -H "Authorization: Bearer $TOKEN"
```

**Check Logs:**
- Console: Real-time logs
- File: `logs/family-league.log`

**Stop Application:**
- Press `Ctrl + C` in terminal

## 🐛 Common Issues

**Port 8080 already in use**
```properties
# Change in application.properties
server.port=8081
```

**Database connection failed**
```bash
# Verify PostgreSQL is running
pg_isready

# Check database exists
psql -l | grep family_league_db
```

**Build errors**
```bash
# Clean and rebuild
mvn clean
mvn install -U
```

## 📚 Next Steps

1. Read [README.md](README.md) for complete documentation
2. Check [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md) to add more features
3. Review [DECISION_LOG.md](DECISION_LOG.md) for technical decisions
4. See [CODE_STRUCTURE.md](CODE_STRUCTURE.md) for complete file list

## 🤝 Need Help?

- Check Swagger UI for API documentation
- View logs for error details
- Ensure all prerequisites are installed
- Verify database connection settings

---

**Happy Coding! 🎉**
