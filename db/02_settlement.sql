CREATE TABLE settlement (
    id                BIGINT  NOT NULL AUTO_INCREMENT,
    creator_id        BIGINT  NOT NULL,
    settlement_month  DATE    NOT NULL,
    carried_in        BIGINT  NOT NULL,
    net_amount        BIGINT  NOT NULL,
    payout_amount     BIGINT  NOT NULL,
    carried_out       BIGINT  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_settlement_creator_month UNIQUE (creator_id, settlement_month)
);

CREATE INDEX idx_ledger_creator_recorded ON ledger_entry (creator_id, recorded_at);
