CREATE TABLE accounts
(
    id         UUID           NOT NULL DEFAULT gen_random_uuid(),
    name       VARCHAR(255)   NOT NULL,
    type       VARCHAR(50)    NOT NULL,
    balance    NUMERIC(19, 2) NOT NULL DEFAULT 0,
    user_id    UUID           NOT NULL,
    created_at TIMESTAMPTZ    NOT NULL,
    updated_at TIMESTAMPTZ    NOT NULL,

    CONSTRAINT pk_accounts PRIMARY KEY (id),
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users (id)
);