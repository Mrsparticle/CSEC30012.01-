CREATE TABLE IF NOT EXISTS t_user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(120) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    role_type ENUM('PLAYER','JUDGE','ADMIN') NOT NULL DEFAULT 'PLAYER',
    account_status ENUM('ENABLED','DISABLED') NOT NULL DEFAULT 'ENABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_role_template (
    template_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_name VARCHAR(80) NOT NULL,
    player_count INT NOT NULL,
    role_config_json JSON NOT NULL,
    created_by BIGINT NULL,
    is_public TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_template_created_by FOREIGN KEY (created_by) REFERENCES t_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_game_room (
    room_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_code VARCHAR(12) NOT NULL,
    room_name VARCHAR(80) NOT NULL,
    max_players INT NOT NULL,
    current_players INT NOT NULL DEFAULT 0,
    room_status ENUM('WAITING','FULL','PLAYING','FINISHED','CANCELLED') NOT NULL DEFAULT 'WAITING',
    judge_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_room_code (room_code),
    KEY idx_room_status (room_status),
    CONSTRAINT fk_room_judge FOREIGN KEY (judge_id) REFERENCES t_user(user_id),
    CONSTRAINT fk_room_template FOREIGN KEY (template_id) REFERENCES t_role_template(template_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_room_player (
    room_player_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_room_player (room_id, user_id),
    CONSTRAINT fk_room_player_room FOREIGN KEY (room_id) REFERENCES t_game_room(room_id),
    CONSTRAINT fk_room_player_user FOREIGN KEY (user_id) REFERENCES t_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_game_record (
    record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    winner_camp VARCHAR(40) NULL,
    start_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_time DATETIME NULL,
    record_status ENUM('PLAYING','FINISHED') NOT NULL DEFAULT 'PLAYING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_record_room FOREIGN KEY (room_id) REFERENCES t_game_room(room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_role (
    role_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    record_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role_name VARCHAR(40) NOT NULL,
    camp_name VARCHAR(40) NOT NULL,
    role_description VARCHAR(255) NULL,
    alive TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_record_user_role (record_id, user_id),
    CONSTRAINT fk_role_room FOREIGN KEY (room_id) REFERENCES t_game_room(room_id),
    CONSTRAINT fk_role_record FOREIGN KEY (record_id) REFERENCES t_game_record(record_id),
    CONSTRAINT fk_role_user FOREIGN KEY (user_id) REFERENCES t_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_round_event (
    event_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    record_id BIGINT NOT NULL,
    round_no INT NOT NULL,
    phase VARCHAR(20) NOT NULL,
    event_type VARCHAR(40) NOT NULL,
    actor_id BIGINT NULL,
    target_id BIGINT NULL,
    created_by BIGINT NULL,
    event_payload JSON NULL,
    result_text VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_event_record_round (record_id, round_no),
    CONSTRAINT fk_event_record FOREIGN KEY (record_id) REFERENCES t_game_record(record_id),
    CONSTRAINT fk_event_actor FOREIGN KEY (actor_id) REFERENCES t_user(user_id),
    CONSTRAINT fk_event_target FOREIGN KEY (target_id) REFERENCES t_user(user_id),
    CONSTRAINT fk_event_created_by FOREIGN KEY (created_by) REFERENCES t_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_player_game_status (
    status_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    record_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    alive TINYINT(1) NOT NULL DEFAULT 1,
    win TINYINT(1) NULL,
    death_round INT NULL,
    death_phase VARCHAR(20) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_status_record_user (record_id, user_id),
    CONSTRAINT fk_status_record FOREIGN KEY (record_id) REFERENCES t_game_record(record_id),
    CONSTRAINT fk_status_user FOREIGN KEY (user_id) REFERENCES t_user(user_id),
    CONSTRAINT fk_status_role FOREIGN KEY (role_id) REFERENCES t_role(role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
