CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    telegram_chat_id BIGINT NOT NULL UNIQUE,
    timezone VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) WITH TIME ZONE
);

CREATE TABLE subscriptions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    name VARCHAR(255) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    billing_cycle VARCHAR(255) NOT NULL,
    anchor_day INTEGER NOT NULL,
    next_due_date DATE NOT NULL,
    remind_days_before INTEGER NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) WITH TIME ZONE
);

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    subscription_id BIGINT NOT NULL REFERENCES subscriptions(id),
    due_date DATE NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    paid_at TIMESTAMP(6) WITH TIME ZONE,
    UNIQUE (subscription_id, due_date)
);

CREATE TABLE reminders (
    id BIGSERIAL PRIMARY KEY,
    subscription_id BIGINT NOT NULL REFERENCES subscriptions(id),
    due_date DATE NOT NULL,
    status VARCHAR(255) NOT NULL,
    attempts INTEGER NOT NULL,
    sent_at TIMESTAMP(6) WITH TIME ZONE,
    UNIQUE (subscription_id, due_date)
);