# Family League Platform - API Testing Guide

Complete guide with request body examples for testing all APIs in Swagger UI.

Access Swagger UI at: **http://localhost:8080/swagger-ui.html**

---

## Authentication Flow

### 1. Register New User
**Endpoint:** `POST /api/auth/register`

```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123",
  "confirmPassword": "SecurePass123"
}
```

### 2. Login
**Endpoint:** `POST /api/auth/login`

```json
{
  "username": "john_doe",
  "password": "SecurePass123"
}
```

**Response:** Copy the `token` value from response.

### 3. Login as Admin
**Endpoint:** `POST /api/auth/login`

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Note:** Default admin user is pre-created in database.

### 4. Set Authorization in Swagger
1. Click the 🔓 **Authorize** button at top right
2. Enter: `Bearer YOUR_TOKEN_HERE` (replace with actual token)
3. Click **Authorize**, then **Close**

---

## League Management (Admin Only)

### 1. Create League
**Endpoint:** `POST /api/leagues`

```json
{
  "name": "Indian Premier League",
  "description": "Premier Twenty20 cricket league in India",
  "sportType": "Cricket"
}
```

### 2. Update League
**Endpoint:** `PUT /api/leagues/{leagueId}`

```json
{
  "name": "Indian Premier League 2026",
  "description": "IPL Season 19 - bigger and better",
  "sportType": "Cricket"
}
```

### 3. Get All Leagues
**Endpoint:** `GET /api/leagues?page=0&size=20&sortBy=name&sortDir=ASC`

### 4. Search Leagues
**Endpoint:** `GET /api/leagues/search?query=Premier&page=0&size=20`

### 5. Get League by ID
**Endpoint:** `GET /api/leagues/{leagueId}`

### 6. Delete League
**Endpoint:** `DELETE /api/leagues/{leagueId}`

---

## Season Management (Admin Only)

### 1. Create Season
**Endpoint:** `POST /api/seasons`

```json
{
  "leagueId": 1,
  "name": "IPL 2026",
  "startDate": "2026-03-25",
  "endDate": "2026-05-31",
  "status": "UPCOMING"
}
```

**Status Options:** `UPCOMING`, `ONGOING`, `COMPLETED`

### 2. Update Season
**Endpoint:** `PUT /api/seasons/{seasonId}`

```json
{
  "leagueId": 1,
  "name": "IPL 2026 Season",
  "startDate": "2026-03-25",
  "endDate": "2026-05-31",
  "status": "ONGOING"
}
```

### 3. Get All Seasons
**Endpoint:** `GET /api/seasons?page=0&size=20&sortBy=startDate&sortDir=DESC`

### 4. Get Seasons by League
**Endpoint:** `GET /api/seasons/league/{leagueId}?page=0&size=20`

### 5. Get Season by ID
**Endpoint:** `GET /api/seasons/{seasonId}`

### 6. Delete Season
**Endpoint:** `DELETE /api/seasons/{seasonId}`

---

## Team Management (Admin Only)

### 1. Create Teams (Create multiple for IPL 2026)

**Mumbai Indians:**
```json
{
  "name": "Mumbai Indians",
  "code": "MI",
  "teamInfo": "Most successful IPL franchise with 5 titles",
  "logoUrl": "https://example.com/logos/mi.png"
}
```

**Chennai Super Kings:**
```json
{
  "name": "Chennai Super Kings",
  "code": "CSK",
  "teamInfo": "4-time IPL champions led by MS Dhoni",
  "logoUrl": "https://example.com/logos/csk.png"
}
```

**Royal Challengers Bangalore:**
```json
{
  "name": "Royal Challengers Bangalore",
  "code": "RCB",
  "teamInfo": "Bangalore-based franchise",
  "logoUrl": "https://example.com/logos/rcb.png"
}
```

**Kolkata Knight Riders:**
```json
{
  "name": "Kolkata Knight Riders",
  "code": "KKR",
  "teamInfo": "3-time IPL champions",
  "logoUrl": "https://example.com/logos/kkr.png"
}
```

### 2. Update Team
**Endpoint:** `PUT /api/teams/{teamId}`

```json
{
  "name": "Mumbai Indians",
  "code": "MI",
  "teamInfo": "5-time IPL champions - defending title",
  "logoUrl": "https://example.com/logos/mi-updated.png"
}
```

### 3. Get All Teams
**Endpoint:** `GET /api/teams?page=0&size=20&sortBy=name&sortDir=ASC`

### 4. Search Teams
**Endpoint:** `GET /api/teams/search?query=Mumbai&page=0&size=20`

### 5. Get Team by ID
**Endpoint:** `GET /api/teams/{teamId}`

### 6. Delete Team
**Endpoint:** `DELETE /api/teams/{teamId}`

---

## Player Management (Admin Only)

### 1. Create Players

**Virat Kohli:**
```json
{
  "name": "Virat Kohli",
  "role": "BATSMAN",
  "jerseyNumber": "18",
  "photoUrl": "https://example.com/players/virat.jpg"
}
```

**Rohit Sharma:**
```json
{
  "name": "Rohit Sharma",
  "role": "BATSMAN",
  "jerseyNumber": "45",
  "photoUrl": "https://example.com/players/rohit.jpg"
}
```

**Jasprit Bumrah:**
```json
{
  "name": "Jasprit Bumrah",
  "role": "BOWLER",
  "jerseyNumber": "93",
  "photoUrl": "https://example.com/players/bumrah.jpg"
}
```

**Hardik Pandya:**
```json
{
  "name": "Hardik Pandya",
  "role": "ALL_ROUNDER",
  "jerseyNumber": "33",
  "photoUrl": "https://example.com/players/hardik.jpg"
}
```

**MS Dhoni:**
```json
{
  "name": "MS Dhoni",
  "role": "WICKET_KEEPER",
  "jerseyNumber": "7",
  "photoUrl": "https://example.com/players/dhoni.jpg"
}
```

**Role Options:** `BATSMAN`, `BOWLER`, `ALL_ROUNDER`, `WICKET_KEEPER`

### 2. Update Player
**Endpoint:** `PUT /api/players/{playerId}`

```json
{
  "name": "Virat Kohli",
  "role": "BATSMAN",
  "jerseyNumber": "18",
  "photoUrl": "https://example.com/players/virat-updated.jpg"
}
```

### 3. Get All Players
**Endpoint:** `GET /api/players?page=0&size=20&sortBy=name&sortDir=ASC`

### 4. Search Players
**Endpoint:** `GET /api/players/search?query=Kohli&page=0&size=20`

### 5. Get Player by ID
**Endpoint:** `GET /api/players/{playerId}`

### 6. Delete Player
**Endpoint:** `DELETE /api/players/{playerId}`

---

## Match Management (Admin Only)

### 1. Create Match
**Endpoint:** `POST /api/matches`

```json
{
  "seasonId": 1,
  "team1Id": 1,
  "team2Id": 2,
  "matchDateTime": "2026-03-26T19:30:00",
  "venue": "Wankhede Stadium, Mumbai",
  "status": "SCHEDULED"
}
```

**Status Options:** `SCHEDULED`, `LIVE`, `COMPLETED`, `CANCELLED`

**Note:** Use actual team IDs from created teams (MI vs CSK example above)

### 2. Create Multiple Matches

**Match 2:**
```json
{
  "seasonId": 1,
  "team1Id": 3,
  "team2Id": 4,
  "matchDateTime": "2026-03-27T15:30:00",
  "venue": "M. Chinnaswamy Stadium, Bangalore",
  "status": "SCHEDULED"
}
```

**Match 3:**
```json
{
  "seasonId": 1,
  "team1Id": 1,
  "team2Id": 3,
  "matchDateTime": "2026-03-28T19:30:00",
  "venue": "Wankhede Stadium, Mumbai",
  "status": "SCHEDULED"
}
```

### 3. Update Match
**Endpoint:** `PUT /api/matches/{matchId}`

```json
{
  "seasonId": 1,
  "team1Id": 1,
  "team2Id": 2,
  "matchDateTime": "2026-03-26T20:00:00",
  "venue": "Wankhede Stadium, Mumbai",
  "status": "LIVE"
}
```

### 4. Get All Matches
**Endpoint:** `GET /api/matches?page=0&size=20&sortBy=matchDateTime&sortDir=ASC`

### 5. Get Matches by Season
**Endpoint:** `GET /api/matches/season/{seasonId}?page=0&size=20`

### 6. Get Upcoming Matches
**Endpoint:** `GET /api/matches/upcoming?page=0&size=20`

### 7. Get Match by ID
**Endpoint:** `GET /api/matches/{matchId}`

### 8. Delete Match
**Endpoint:** `DELETE /api/matches/{matchId}`

---

## Prediction Management (User)

### 1. Submit League Prediction
**Endpoint:** `POST /api/predictions/league`

**Note:** Must be submitted before league lock time (default: 4 hours before season starts)

```json
{
  "seasonId": 1,
  "predictedWinnerTeamId": 1,
  "predictedRunnerUpTeamId": 2,
  "predictedOrangeCapPlayerId": 5,
  "predictedPurpleCapPlayerId": 7
}
```

**What to predict:**
- `predictedWinnerTeamId`: Team you think will win the league
- `predictedRunnerUpTeamId`: Team that will be runner-up (optional)
- `predictedOrangeCapPlayerId`: Player with most runs (optional)
- `predictedPurpleCapPlayerId`: Player with most wickets (optional)

### 2. Get My League Prediction
**Endpoint:** `GET /api/predictions/league/season/{seasonId}`

### 3. Get All League Predictions for Season
**Endpoint:** `GET /api/predictions/league/season/{seasonId}/all?page=0&size=20`

### 4. Submit Match Prediction
**Endpoint:** `POST /api/predictions/match`

**Note:** Must be submitted before match lock time (default: 1 hour before match starts)

```json
{
  "matchId": 1,
  "predictedWinnerTeamId": 1
}
```

**Important:** `predictedWinnerTeamId` must be either team1Id or team2Id from the match

### 5. Submit Multiple Match Predictions

**For Match 2:**
```json
{
  "matchId": 2,
  "predictedWinnerTeamId": 3
}
```

**For Match 3:**
```json
{
  "matchId": 3,
  "predictedWinnerTeamId": 1
}
```

### 6. Get My Match Prediction
**Endpoint:** `GET /api/predictions/match/{matchId}`

### 7. Get All My Match Predictions
**Endpoint:** `GET /api/predictions/match/my-predictions?page=0&size=20`

### 8. Get All Predictions for a Match
**Endpoint:** `GET /api/predictions/match/{matchId}/all?page=0&size=20`

---

## Leaderboard (All Users)

### 1. Get Leaderboard for Season
**Endpoint:** `GET /api/leaderboard/season/{seasonId}?page=0&size=20`

Shows rankings of all users in a season

### 2. Get My Position in Leaderboard
**Endpoint:** `GET /api/leaderboard/season/{seasonId}/my-position`

Shows your rank and points

### 3. Calculate Leaderboard (Admin Only)
**Endpoint:** `POST /api/leaderboard/season/{seasonId}/calculate`

Recalculates all points and rankings. Should be called after:
- Match results are declared
- Season is completed

---

## Complete Testing Workflow

### Phase 1: Setup (Admin)
1. **Login as Admin** (username: admin, password: admin123)
2. **Create League** (IPL 2026)
3. **Create Season** for the league
4. **Create Teams** (at least 4 teams: MI, CSK, RCB, KKR)
5. **Create Players** (at least 5-10 players for predictions)
6. **Create Matches** (schedule at least 5 matches)

### Phase 2: User Predictions
1. **Register as User** (create new account)
2. **Login as User**
3. **Submit League Prediction** (predict winner, runner-up, orange/purple cap)
4. **Submit Match Predictions** (for each upcoming match)
5. **View My Predictions** (check submitted predictions)

### Phase 3: View Rankings
1. **Get Leaderboard** (check current rankings)
2. **Get My Position** (see your rank and points)

### Phase 4: Admin Updates (After matches)
1. **Login as Admin**
2. **Update Match Status** to COMPLETED
3. **Calculate Leaderboard** (recalculate points)

---

## Important Notes

### Authentication
- All endpoints except `/api/auth/*` require authentication
- Always set Bearer token in Swagger Authorize button
- Token format: `Bearer eyJhbGciOiJIUz...` (including "Bearer " prefix)

### Admin vs User Access
- **Admin Only:** League, Season, Team, Player, Match CRUD + Calculate Leaderboard
- **All Users:** View all data, Submit predictions, View leaderboard
- **Own Data Only:** User can only submit/view their own predictions

### Prediction Locking
- **League Predictions:** Lock 4 hours before season start (configurable)
- **Match Predictions:** Lock 1 hour before match time (configurable)
- Cannot submit/update after lock time

### Points System
- Points are calculated server-side only
- Admin must trigger leaderboard calculation after results
- Points shown in prediction and leaderboard responses

### Date/Time Format
- Use ISO 8601 format: `YYYY-MM-DDTHH:mm:ss`
- Example: `2026-03-26T19:30:00`
- Timezone: Server local time

### Pagination Parameters
- `page`: Page number (0-indexed, default: 0)
- `size`: Items per page (default: 20, max: 100)
- `sortBy`: Field name to sort by
- `sortDir`: `ASC` or `DESC`

---

## Sample Test Sequence

**Step-by-Step complete test:**

1. **Admin Setup:**
   ```
   POST /api/auth/login (admin)
   POST /api/leagues (create IPL)
   POST /api/seasons (create IPL 2026)
   POST /api/teams (create MI)
   POST /api/teams (create CSK)
   POST /api/teams (create RCB)
   POST /api/teams (create KKR)
   POST /api/players (create Virat)
   POST /api/players (create Rohit)
   POST /api/players (create Bumrah)
   POST /api/matches (MI vs CSK)
   POST /api/matches (RCB vs KKR)
   ```

2. **User Registration & Predictions:**
   ```
   POST /api/auth/register (create john_doe)
   POST /api/auth/login (john_doe)
   POST /api/predictions/league (predict MI to win)
   POST /api/predictions/match (predict MI for match 1)
   POST /api/predictions/match (predict RCB for match 2)
   GET /api/predictions/match/my-predictions
   ```

3. **Leaderboard:**
   ```
   GET /api/leaderboard/season/1
   GET /api/leaderboard/season/1/my-position
   ```

4. **Admin Calculate (after matches):**
   ```
   POST /api/auth/login (admin)
   PUT /api/matches/1 (set status=COMPLETED)
   POST /api/leaderboard/season/1/calculate
   GET /api/leaderboard/season/1 (view updated rankings)
   ```

---

## Troubleshooting

### 401 Unauthorized
- Token expired (login again)
- Token not set in Authorize button
- Missing `Bearer ` prefix

### 403 Forbidden
- Trying to access admin endpoint as user
- Trying to access other user's data

### 400 Bad Request
- Prediction locked (too close to start time)
- Invalid input (check validation messages)
- Teams in match must be different

### 404 Not Found
- Resource deleted or doesn't exist
- Wrong ID in path parameter

---

**Happy Testing! 🚀**

Access your API documentation at: http://localhost:8080/swagger-ui.html
