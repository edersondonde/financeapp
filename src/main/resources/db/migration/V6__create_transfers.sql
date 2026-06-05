CREATE TABLE transfers
(
    id                         UUID           NOT NULL DEFAULT gen_random_uuid(),
    amount                     NUMERIC(19, 2) NOT NULL,
    date                       DATE           NOT NULL,
    description                VARCHAR(255),
    user_id                    UUID           NOT NULL,
    origin_transaction_id      UUID           NOT NULL,
    destination_transaction_id UUID           NOT NULL,
    created_at                 TIMESTAMPTZ    NOT NULL,
    updated_at                 TIMESTAMPTZ    NOT NULL,

    CONSTRAINT pk_transfers PRIMARY KEY (id),
    CONSTRAINT fk_transfers_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_transfers_origin_transaction FOREIGN KEY (origin_transaction_id) REFERENCES transactions (id),
    CONSTRAINT fk_transfers_destination_transaction FOREIGN KEY (destination_transaction_id) REFERENCES transactions (id)
);