CREATE TABLE ledger_entry (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    event_id      VARCHAR(64)  NOT NULL,
    creator_id    BIGINT       NOT NULL,
    gross_amount  BIGINT       NOT NULL,
    fee_amount    BIGINT       NOT NULL,
    net_amount    BIGINT       NOT NULL,
    recorded_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_ledger_event UNIQUE (event_id)
);
