-- V1__create_refresh_tokens_table.sql
CREATE SEQUENCE IF NOT EXISTS refresh_tokens_seq START 1;

CREATE TABLE IF NOT EXISTS refresh_tokens (
                                              id BIGINT PRIMARY KEY DEFAULT nextval('refresh_tokens_seq'),
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
                             revoked BOOLEAN NOT NULL DEFAULT false,
                             user_agent VARCHAR(512),
    ip_address VARCHAR(128),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users(id)
    );

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user ON refresh_tokens(user_id);
