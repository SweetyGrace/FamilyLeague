-- Family League Platform - Initial Schema Creation
-- Migration Version: V1
-- Description: Creates all tables with audit fields, indexes, and foreign keys

-- Enable UUID extension (optional, for future use)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ================================
-- Users and Authentication
-- ================================

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    avatar_name VARCHAR(100),
    profile_pic_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    email_notifications_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_deleted ON users(is_deleted);
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);

-- ================================
-- League Structure
-- ================================

CREATE TABLE leagues (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    sport VARCHAR(50),
    country VARCHAR(100),
    logo_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_league_code ON leagues(code);
CREATE INDEX idx_league_deleted ON leagues(is_deleted);

CREATE TABLE seasons (
    id BIGSERIAL PRIMARY KEY,
    league_id BIGINT NOT NULL REFERENCES leagues(id),
    year INTEGER NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP,
    league_prediction_lock_time TIMESTAMP,
    team_count INTEGER,
    match_count INTEGER,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    league_predictions_locked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uc_league_year UNIQUE (league_id, year)
);

CREATE INDEX idx_season_league ON seasons(league_id);
CREATE INDEX idx_season_status ON seasons(status);
CREATE INDEX idx_season_deleted ON seasons(is_deleted);

-- ================================
-- Teams and Players
-- ================================

CREATE TABLE teams (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    short_name VARCHAR(50),
    city VARCHAR(100),
    home_ground VARCHAR(200),
    founded_year INTEGER,
    color_primary VARCHAR(7),
    color_secondary VARCHAR(7),
    logo_url VARCHAR(500),
    coach VARCHAR(100),
    captain VARCHAR(100),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_team_code ON teams(code);
CREATE INDEX idx_team_name ON teams(name);
CREATE INDEX idx_team_deleted ON teams(is_deleted);

CREATE TABLE players (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    team_id BIGINT REFERENCES teams(id),
    role VARCHAR(20),
    jersey_number INTEGER,
    batting_style VARCHAR(50),
    bowling_style VARCHAR(50),
    nationality VARCHAR(100),
    date_of_birth DATE,
    photo_url VARCHAR(500),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_player_team ON players(team_id);
CREATE INDEX idx_player_name ON players(name);
CREATE INDEX idx_player_deleted ON players(is_deleted);

CREATE TABLE season_teams (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    team_id BIGINT NOT NULL REFERENCES teams(id),
    final_position INTEGER,
    points INTEGER,
    matches_played INTEGER,
    matches_won INTEGER,
    matches_lost INTEGER,
    matches_tied INTEGER,
    net_run_rate NUMERIC(10, 2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uc_season_team UNIQUE (season_id, team_id)
);

CREATE INDEX idx_season_teams_season ON season_teams(season_id);
CREATE INDEX idx_season_teams_team ON season_teams(team_id);
CREATE INDEX idx_season_teams_deleted ON season_teams(is_deleted);

-- ================================
-- Matches
-- ================================

CREATE TABLE matches (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    match_number INTEGER NOT NULL,
    name VARCHAR(200) NOT NULL,
    team1_id BIGINT NOT NULL REFERENCES teams(id),
    team2_id BIGINT NOT NULL REFERENCES teams(id),
    start_time TIMESTAMP NOT NULL,
    venue VARCHAR(200),
    prediction_lock_time TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    match_type VARCHAR(50),
    description TEXT,
    predictions_locked BOOLEAN NOT NULL DEFAULT FALSE,
    result_published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_match_season ON matches(season_id);
CREATE INDEX idx_match_team1 ON matches(team1_id);
CREATE INDEX idx_match_team2 ON matches(team2_id);
CREATE INDEX idx_match_status ON matches(status);
CREATE INDEX idx_match_start_time ON matches(start_time);
CREATE INDEX idx_match_deleted ON matches(is_deleted);

-- ================================
-- Predictions
-- ================================

CREATE TABLE league_predictions (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    predicted_team_id BIGINT NOT NULL REFERENCES teams(id),
    position INTEGER NOT NULL,
    actual_position INTEGER,
    points_earned INTEGER NOT NULL DEFAULT 0,
    is_correct BOOLEAN,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uc_user_season_team_position UNIQUE (season_id, user_id, position),
    CONSTRAINT uc_user_season_team_predicted UNIQUE (season_id, user_id, predicted_team_id)
);

CREATE INDEX idx_league_pred_season ON league_predictions(season_id);
CREATE INDEX idx_league_pred_user ON league_predictions(user_id);
CREATE INDEX idx_league_pred_deleted ON league_predictions(is_deleted);

CREATE TABLE match_predictions (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL REFERENCES matches(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    predicted_winner_id BIGINT REFERENCES teams(id),
    predicted_toss_winner_id BIGINT REFERENCES teams(id),
    predicted_potm_id BIGINT REFERENCES players(id),
    points_winner INTEGER NOT NULL DEFAULT 0,
    points_toss INTEGER NOT NULL DEFAULT 0,
    points_potm INTEGER NOT NULL DEFAULT 0,
    total_points INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uc_user_match_prediction UNIQUE (match_id, user_id)
);

CREATE INDEX idx_match_pred_match ON match_predictions(match_id);
CREATE INDEX idx_match_pred_user ON match_predictions(user_id);
CREATE INDEX idx_match_pred_deleted ON match_predictions(is_deleted);

-- ================================
-- Results
-- ================================

CREATE TABLE match_results (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL UNIQUE REFERENCES matches(id),
    winner_id BIGINT REFERENCES teams(id),
    toss_winner_id BIGINT REFERENCES teams(id),
    potm_id BIGINT REFERENCES players(id),
    is_tied BOOLEAN NOT NULL DEFAULT FALSE,
    team1_score VARCHAR(50),
    team2_score VARCHAR(50),
    result_summary VARCHAR(500),
    notes TEXT,
    points_calculated BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_match_result_match ON match_results(match_id);
CREATE INDEX idx_match_result_deleted ON match_results(is_deleted);

-- ================================
-- Leaderboard
-- ================================

CREATE TABLE leaderboards (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    match_prediction_points INTEGER NOT NULL DEFAULT 0,
    league_prediction_points INTEGER NOT NULL DEFAULT 0,
    total_points INTEGER NOT NULL DEFAULT 0,
    rank INTEGER,
    previous_rank INTEGER,
    correct_match_predictions INTEGER NOT NULL DEFAULT 0,
    correct_toss_predictions INTEGER NOT NULL DEFAULT 0,
    correct_potm_predictions INTEGER NOT NULL DEFAULT 0,
    total_matches_predicted INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uc_season_user_leaderboard UNIQUE (season_id, user_id)
);

CREATE INDEX idx_leaderboard_season ON leaderboards(season_id);
CREATE INDEX idx_leaderboard_user ON leaderboards(user_id);
CREATE INDEX idx_leaderboard_rank ON leaderboards(rank);
CREATE INDEX idx_leaderboard_deleted ON leaderboards(is_deleted);

-- ================================
-- Email Logs
-- ================================

CREATE TABLE email_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    recipient_email VARCHAR(100) NOT NULL,
    email_type VARCHAR(50) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    body TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    sent_at TIMESTAMP,
    retry_count INTEGER NOT NULL DEFAULT 0,
    error_message TEXT,
    match_id BIGINT REFERENCES matches(id),
    season_id BIGINT REFERENCES seasons(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_email_log_recipient ON email_logs(recipient_email);
CREATE INDEX idx_email_log_status ON email_logs(status);
CREATE INDEX idx_email_log_type ON email_logs(email_type);
CREATE INDEX idx_email_log_sent_at ON email_logs(sent_at);
CREATE INDEX idx_email_log_deleted ON email_logs(is_deleted);

-- ================================
-- Initial Data (Default Admin User)
-- ================================

-- Password: admin123 (bcrypt encoded)
INSERT INTO users (username, email, password, avatar_name, created_by, is_active) 
VALUES ('admin', 'admin@familyleague.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrator', 'SYSTEM', TRUE);

-- Add ADMIN role
INSERT INTO user_roles (user_id, role) VALUES (1, 'ADMIN');
INSERT INTO user_roles (user_id, role) VALUES (1, 'USER');

COMMENT ON TABLE users IS 'User accounts with authentication details';
COMMENT ON TABLE user_roles IS 'User role assignments (ADMIN, USER)';
COMMENT ON TABLE leagues IS 'League definitions (IPL, World Cup, etc.)';
COMMENT ON TABLE seasons IS 'Specific season instances (IPL 2026)';
COMMENT ON TABLE teams IS 'Team entities (MI, CSK, RCB, etc.)';
COMMENT ON TABLE players IS 'Player information';
COMMENT ON TABLE matches IS 'Match schedule and details';
COMMENT ON TABLE league_predictions IS 'User predictions for final league standings';
COMMENT ON TABLE match_predictions IS 'User predictions for each match';
COMMENT ON TABLE match_results IS 'Actual match results';
COMMENT ON TABLE leaderboards IS 'User rankings and points';
COMMENT ON TABLE email_logs IS 'Audit trail of all sent emails';
