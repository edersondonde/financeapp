CREATE TABLE recurring_transactions
(
    id              UUID           NOT NULL DEFAULT gen_random_uuid(),
    description     VARCHAR(255)   NOT NULL,
    amount          NUMERIC(19, 2) NOT NULL,
    type            VARCHAR(50)    NOT NULL,
    frequency       VARCHAR(50)    NOT NULL,
    start_date      DATE           NOT NULL,
    end_date        DATE,
    next_occurrence DATE           NOT NULL,
    account_id      UUID           NOT NULL,
    category_id     UUID           NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL,
    updated_at      TIMESTAMPTZ    NOT NULL,

    CONSTRAINT pk_recurring_transactions PRIMARY KEY (id),
    CONSTRAINT fk_recurring_transactions_account FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT fk_recurring_transactions_category FOREIGN KEY (category_id) REFERENCES categories (id)
);