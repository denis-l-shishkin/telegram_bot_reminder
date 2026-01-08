-- liquibase formatted sql

-- changeset dshishkin:1
CREATE TABLE notification_task (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL,
    message_text TEXT NOT NULL,
    date_time TIMESTAMP NOT NULL
);
