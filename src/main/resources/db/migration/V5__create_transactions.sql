CREATE TABLE transactions
(
    id                       UUID           NOT NULL DEFAULT gen_random_uuid(),
    amount                   NUMERIC(19, 2) NOT NULL,
    date                     DATE           NOT NULL,
    description              VARCHAR(255),
    type                     VARCHAR(50)    NOT NULL,
    status                   VARCHAR(50)    NOT NULL,
    account_id               UUID           NOT NULL,
    category_id              UUID           NOT NULL,
    recurring_transaction_id UUID,
    created_at               TIMESTAMPTZ    NOT NULL,
    updated_at               TIMESTAMPTZ    NOT NULL,

    CONSTRAINT pk_transactions PRIMARY KEY (id),
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT fk_transactions_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_transactions_recurring_transaction FOREIGN KEY (recurring_transaction_id) REFERENCES recurring_transactions (id)
);