# Technical Decision Log

## Purpose
This document records all significant technical decisions made during the development of the Family League Platform, along with justifications and alternatives considered.

---

## Decision 1: PostgreSQL over MySQL

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need to choose a relational database for the application.

### Decision
Use PostgreSQL as the primary database.

### Rationale
1. **Better JSON Support**: PostgreSQL has native JSON/JSONB data types with advanced querying capabilities
2. **Full-Text Search**: Built-in full-text search is more powerful than MySQL
3. **Standards Compliance**: PostgreSQL adheres more strictly to SQL standards
4. **Advanced Features**: Better support for arrays, custom data types, and window functions
5. **Performance**: Generally better performance for complex queries
6. **Open Source**: Fully open-source with no commercial restrictions (unlike MySQL with Oracle)

### Alternatives Considered
- **MySQL**: Popular, widely supported, but less advanced features
- **H2**: Good for development, not suitable for production

### Consequences
- Team needs PostgreSQL knowledge
- Slightly more complex setup than MySQL
- Better long-term scalability

---

## Decision 2: Soft Delete Pattern

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need to handle deletion of records while maintaining audit trail and data integrity.

### Decision
Implement soft delete across all entities using `is_deleted`, `deleted_at`, `deleted_by` fields.

### Rationale
1. **Business Requirement**: Explicitly stated in requirements - "No records get deleted permanently"
2. **Audit Trail**: Maintains complete history for compliance
3. **Data Recovery**: Allows undelete operations if needed
4. **Referential Integrity**: Prevents cascade delete issues
5. **Analytics**: Historical data remains available for reporting

### Implementation
```java
// BaseEntity.java
@Column(name = "is_deleted", nullable = false)
private Boolean deleted = false;

@Column(name = "deleted_at")
private LocalDateTime deletedAt;

@Column(name = "deleted_by", length = 100)
private String deletedBy;

public void markAsDeleted(String deletedBy) {
    this.deleted = true;
    this.deletedAt = LocalDateTime.now();
    this.deletedBy = deletedBy;
}
```

### Consequences
- Queries must always include `WHERE deleted = false`
- Slightly more storage required
- Unique constraints must account for deleted records

---

## Decision 3: Separate SeasonTeam Entity

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Teams participate in multiple seasons with different statistics and final positions.

### Decision
Create a separate `SeasonTeam` entity to represent team participation in a specific season.

### Rationale
1. **Normalization**: Properly normalizes many-to-many relationship between Season and Team
2. **Season-Specific Data**: Each season has unique team statistics (points, wins, losses)
3. **Historical Tracking**: Maintains team performance across different seasons
4. **Data Integrity**: Teams can exist independently of seasons
5. **Flexibility**: Easy to add/remove teams from seasons

### Alternatives Considered
- Embedded collection in Season/Team
- Separate statistics table with complex relationships

### Consequences
- Additional entity to manage
- Clear separation of concerns
- Better query performance for season-specific data

---

## Decision 4: JWT for Authentication

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need stateless authentication for RESTful APIs.

### Decision
Use JWT (JSON Web Tokens) for authentication with Spring Security.

### Rationale
1. **Stateless**: No server-side session storage required
2. **Scalability**: Easy to scale horizontally across multiple servers
3. **Mobile-Friendly**: Standard approach for mobile and SPA applications
4. **Self-Contained**: Token contains all necessary user information
5. **Industry Standard**: Widely adopted and well-supported

### Implementation Details
- Token expiration: 24 hours (configurable)
- HS512 algorithm for signing
- Includes userId, username, email, roles in payload

### Alternatives Considered
- Session-based authentication: Requires session storage, not stateless
- OAuth 2.0: Overkill for this use case, added as "good to have"

### Consequences
- Cannot revoke tokens before expiration (implement token blacklist if needed)
- Tokens can become large with many claims
- Secret key must be secured

---

## Decision 5: Async Leaderboard Calculation

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Leaderboard recalculation after match results can be time-consuming.

### Decision
Calculate leaderboards asynchronously after result publication.

### Rationale
1. **Performance**: Doesn't block result submission API
2. **User Experience**: Admin gets immediate confirmation
3. **Complexity**: Multiple predictions need evaluation
4. **Notification**: Email sent to admin after completion
5. **Scalability**: Can handle large number of users without timeout

### Implementation
```java
@Async
public void recalculateLeaderboard(Long seasonId) {
    // Calculate points for all users
    // Update leaderboard rankings
    // Send email notification
}
```

### Alternatives Considered
- Synchronous calculation: Blocks API, poor user experience
- Scheduled batch job: Delayed updates

### Consequences
- Slight delay between result publication and leaderboard update
- Need proper error handling and retry logic
- Email notification informs admin of completion

---

## Decision 6: Flyway for Database Migrations

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need version-controlled database schema management.

### Decision
Use Flyway for database migrations.

### Rationale
1. **Version Control**: SQL scripts tracked in Git
2. **Repeatability**: Same migrations run in all environments
3. **Team Collaboration**: Easy to see schema changes in PRs
4. **Rollback Support**: Can track and revert changes
5. **Spring Integration**: Built-in Spring Boot support

### Migration Strategy
```
src/main/resources/db/migration/
├── V1__create_tables.sql
├── V2__insert_ipl_2026_data.sql
└── V3__add_indexes.sql
```

### Alternatives Considered
- JPA DDL auto: Not suitable for production, no version control
- Liquibase: More complex XML/YAML syntax

### Consequences
- Schema changes require SQL scripts
- Cannot use JPA `ddl-auto=create`
- Clear audit trail of all database changes

---

## Decision 7: Interface-Driven Service Layer

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need clean separation between service contract and implementation.

### Decision
Create service interfaces with separate implementation classes.

### Rationale
1. **Testability**: Easy to mock services in unit tests
2. **Flexibility**: Can swap implementations without changing consumers
3. **Dependency Inversion**: Depend on abstractions, not concrete classes
4. **Documentation**: Interface serves as contract/documentation
5. **Best Practice**: Standard Spring pattern

### Structure
```
service/
├── AuthService.java (interface)
└── impl/
    └── AuthServiceImpl.java (implementation)
```

### Alternatives Considered
- Direct implementation classes: Less flexible, harder to test

### Consequences
- More files to maintain
- Clearer separation of concerns
- Better testability

---

## Decision 8: Lombok for Boilerplate Reduction

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Java entities and DTOs require significant boilerplate code.

### Decision
Use Lombok annotations to reduce boilerplate.

### Rationale
1. **Productivity**: Significant reduction in code volume
2. **Maintainability**: Less code to maintain
3. **Readability**: Focus on business logic, not getters/setters
4. **Builder Pattern**: Easy builder implementation with `@Builder`
5. **Industry Standard**: Widely adopted in Spring projects

### Annotations Used
- `@Getter`, `@Setter`: Property accessors
- `@Builder`: Builder pattern
- `@NoArgsConstructor`, `@AllArgsConstructor`: Constructors
- `@Data`: Combination of above (used sparingly)

### Consequences
- IDE plugin required for development
- Compile-time code generation
- Slightly harder debugging (generated code)

---

## Decision 9: Single Flat Score (1 Point Per Prediction)

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need simple, fair scoring system for predictions.

### Decision
Award 1 point for each correct prediction element.

### Rationale
1. **Simplicity**: Easy to understand for all users
2. **Fairness**: No prediction weighted more than others
3. **Business Requirement**: Explicitly stated in requirements
4. **Clarity**: No complex formulas or multipliers

### Scoring Breakdown
- Match winner: 1 point
- Toss winner: 1 point
- Player of the Match: 1 point
- League position: 1 point per correct position

### Alternatives Considered
- Weighted scoring: Match winner worth more
- Bonus points: Streaks, perfect rounds
- Difficulty multipliers: Underdogs worth more

### Consequences
- All prediction elements equally valuable
- Simple leaderboard calculation
- May not reward "risky" predictions

---

## Decision 10: Server-Side Points Calculation Only

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need to ensure points integrity and prevent manipulation.

### Decision
Points are NEVER accepted via API, only calculated server-side.

### Rationale
1. **Security**: Prevents cheating/manipulation
2. **Data Integrity**: Single source of truth for calculations
3. **Business Rule**: Explicitly required by specifications
4. **Auditability**: All calculations logged and traceable

### Implementation
```java
// Points fields in entities are never set via DTOs
// Always calculated in service layer
public void evaluatePrediction(MatchResult result) {
    // Server calculates points based on result
    this.pointsWinner = calculateWinnerPoints(result);
    this.totalPoints = this.pointsWinner + this.pointsToss + this.pointsPotm;
}
```

### Consequences
- API requests cannot include points fields
- All point updates go through service layer
- Clear audit trail for all point changes

---

## Decision 11: Prediction Locking at Database Level

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Predictions must lock at specific times to prevent late submissions.

### Decision
Implement prediction locking with database flags and scheduled jobs.

### Rationale
1. **Business Rule**: Core requirement (league: 4hrs, match: 1hr before)
2. **Data Integrity**: Enforced at database level
3. **Automation**: Scheduled job locks predictions automatically
4. **Verification**: Flag can be checked before accepting predictions

### Implementation
```java
// Match entity
@Column(name = "predictions_locked", nullable = false)
private Boolean predictionsLocked = false;

@Column(name = "prediction_lock_time")
private LocalDateTime predictionLockTime;

// Scheduled job
@Scheduled(fixedRate = 60000) // Every minute
public void lockPredictions() {
    List<Match> matches = matchRepository.findMatchesToLock(LocalDateTime.now());
    matches.forEach(match -> {
        match.lockPredictions();
        matchRepository.save(match);
    });
}
```

### Consequences
- System must run scheduled jobs
- Time zone handling is critical
- Clear indication when predictions close

---

## Decision 12: Email Audit Log

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need to track all email communications for compliance and debugging.

### Decision
Store all sent emails in `email_logs` table with full metadata.

### Rationale
1. **Business Requirement**: Explicitly required by specifications
2. **Audit Trail**: Complete record of all communications
3. **Debugging**: Track delivery issues
4. **Retry Logic**: Failed emails can be retried
5. **Compliance**: Proof of notification for disputes

### Data Stored
- Recipient, subject, body
- Status (PENDING, SENT, FAILED)
- Timestamps, retry count
- Error messages
- Related entities (match, season)

### Consequences
- Database storage for email content
- Privacy considerations for email content
- Regular cleanup may be needed for old emails

---

## Decision 13: Two-Level Prediction System

**Date**: April 25, 2026  
**Status**: Accepted

### Context
Need both league-wide and match-specific predictions.

### Decision
Implement separate entities: `LeaguePrediction` and `MatchPrediction`.

### Rationale
1. **Business Requirement**: Two distinct prediction types with different rules
2. **Different Timing**: League locks 4hrs before first match, matches lock 1hr before
3. **Different Scoring**: League positions vs match outcomes
4. **Data Model**: Clean separation of concerns

### League Predictions
- Full final standings (positions 1-10)
- Submitted once per season
- Locks before season starts

### Match Predictions
- Winner, toss, player of match
- Submitted for each match
- Locks before each match

### Consequences
- Two separate submission workflows
- Different leaderboard point sources
- Clear distinction for users

---

## Summary

These decisions reflect careful consideration of:
- Business requirements
- Technical best practices
- Scalability and maintainability
- Security and data integrity
- User experience

All decisions are open to review and can be revised if requirements change or better alternatives are discovered.

---

**Document Owner**: Development Team  
**Last Updated**: April 25, 2026  
**Review Frequency**: Per major release
