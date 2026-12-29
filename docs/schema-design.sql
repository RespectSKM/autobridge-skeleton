-- AutoBridge Ghana: target schema (PostgreSQL). The prototype still creates its two tables through JPA.
CREATE TABLE app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    mobile        VARCHAR(16)  NOT NULL UNIQUE,
    email         VARCHAR(254) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('IMPORTER','EXPORTER','BUYER','AGENT','ADMIN')),
    language      VARCHAR(5)   NOT NULL DEFAULT 'en' CHECK (language IN ('en','tw')),
    email_alerts  BOOLEAN      NOT NULL DEFAULT FALSE,
    active        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE consent (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id        BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    notice_version VARCHAR(20) NOT NULL,
    accepted_at    TIMESTAMPTZ NOT NULL
);

CREATE TABLE vehicles (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    make            VARCHAR(50) NOT NULL,
    model           VARCHAR(50) NOT NULL,
    year_made       INTEGER     NOT NULL CHECK (year_made BETWEEN 1950 AND 2100),
    identifier_type VARCHAR(10) NOT NULL CHECK (identifier_type IN ('VIN','CHASSIS')),
    identifier      VARCHAR(20) NOT NULL
);

CREATE TABLE import_records (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reference     VARCHAR(20) NOT NULL UNIQUE,
    owner_id      BIGINT NOT NULL REFERENCES app_user(id),
    vehicle_id    BIGINT NOT NULL REFERENCES vehicles(id),
    status        VARCHAR(20) NOT NULL DEFAULT 'REGISTERED' CHECK (status IN
                  ('REGISTERED','SHIPPED','ARRIVED_AT_PORT','DUTY_PAID','RELEASED','CLOSED')),
    registered_on DATE NOT NULL,
    closed_at     TIMESTAMPTZ,
    close_reason  VARCHAR(200),
    version       INTEGER NOT NULL DEFAULT 0,
    CHECK ((status = 'CLOSED') = (closed_at IS NOT NULL))
);

CREATE TABLE case_access (
    record_id  BIGINT NOT NULL REFERENCES import_records(id) ON DELETE CASCADE,
    user_id    BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    role       VARCHAR(10) NOT NULL CHECK (role IN ('AGENT','EXPORTER','BUYER')),
    granted_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (record_id, user_id)
);

CREATE TABLE shipment (
    record_id     BIGINT PRIMARY KEY REFERENCES import_records(id) ON DELETE CASCADE,
    shipping_line VARCHAR(100),
    bol_number    VARCHAR(40),
    vessel        VARCHAR(100),
    shipped_on    DATE,
    eta           DATE,
    consolidator        VARCHAR(100),
    manifest_divided_on DATE,
    free_period_start   DATE,
    free_days           INTEGER NOT NULL DEFAULT 7 CHECK (free_days >= 0),
    daily_rate          NUMERIC(12,2) CHECK (daily_rate >= 0)
);

CREATE TABLE consignee_change (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id     BIGINT NOT NULL REFERENCES import_records(id) ON DELETE CASCADE,
    old_consignee VARCHAR(150) NOT NULL,
    new_consignee VARCHAR(150) NOT NULL,
    amended_document_id BIGINT,
    recorded_at   TIMESTAMPTZ NOT NULL
);

CREATE TABLE milestone (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id    BIGINT NOT NULL REFERENCES import_records(id) ON DELETE CASCADE,
    type         VARCHAR(20) NOT NULL CHECK (type IN ('SHIPPED','ARRIVED_AT_PORT','DUTY_PAID','RELEASED')),
    occurred_on  DATE NOT NULL,
    evidence_ref VARCHAR(100),
    recorded_by  BIGINT REFERENCES app_user(id) ON DELETE SET NULL,
    UNIQUE (record_id, type)
);

CREATE TABLE import_document (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id     BIGINT NOT NULL REFERENCES import_records(id) ON DELETE CASCADE,
    document_type VARCHAR(30) NOT NULL,
    storage_key   VARCHAR(100) NOT NULL UNIQUE,
    size_bytes    INTEGER NOT NULL CHECK (size_bytes > 0 AND size_bytes <= 10485760),
    uploaded_by   BIGINT REFERENCES app_user(id) ON DELETE SET NULL,
    uploaded_at   TIMESTAMPTZ NOT NULL
);

CREATE TABLE import_expense (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id   BIGINT NOT NULL REFERENCES import_records(id) ON DELETE CASCADE,
    cost_group  VARCHAR(20) NOT NULL CHECK (cost_group IN ('GOVERNMENT','THIRD_PARTY','SERVICE_FEE')),
    description VARCHAR(200) NOT NULL,
    amount_ghs  NUMERIC(12,2) NOT NULL CHECK (amount_ghs >= 0),
    label       VARCHAR(10) NOT NULL CHECK (label IN ('ESTIMATE','CONFIRMED'))
);

CREATE TABLE deadline (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id    BIGINT NOT NULL REFERENCES import_records(id) ON DELETE CASCADE,
    due_date     DATE NOT NULL,
    source       VARCHAR(100) NOT NULL,
    completed_at TIMESTAMPTZ
);

CREATE TABLE notification_outbox (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    record_id       BIGINT REFERENCES import_records(id) ON DELETE CASCADE,
    user_id         BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    dedupe_key      VARCHAR(120) NOT NULL UNIQUE,
    channel         VARCHAR(10) NOT NULL CHECK (channel IN ('IN_APP','EMAIL','SMS')),
    message         VARCHAR(300) NOT NULL,
    status          VARCHAR(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','SENT','FAILED')),
    attempts        INTEGER NOT NULL DEFAULT 0 CHECK (attempts BETWEEN 0 AND 4),
    next_attempt_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE rule_setting (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    setting_key VARCHAR(50) NOT NULL,
    value       VARCHAR(50) NOT NULL,
    source      VARCHAR(200) NOT NULL,
    valid_from  DATE NOT NULL,
    UNIQUE (setting_key, valid_from)
);

CREATE TABLE audit_log (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT REFERENCES app_user(id) ON DELETE SET NULL,
    record_id   BIGINT REFERENCES import_records(id) ON DELETE SET NULL,
    action      VARCHAR(50) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_consignee_record ON consignee_change (record_id);
CREATE INDEX ix_records_owner ON import_records (owner_id);
CREATE INDEX ix_records_vehicle ON import_records (vehicle_id);
CREATE INDEX ix_access_user ON case_access (user_id);
CREATE INDEX ix_document_record ON import_document (record_id);
CREATE INDEX ix_expense_record ON import_expense (record_id);
CREATE INDEX ix_deadline_open ON deadline (due_date) WHERE completed_at IS NULL;
CREATE INDEX ix_outbox_due ON notification_outbox (next_attempt_at) WHERE status = 'PENDING';
CREATE INDEX ix_audit_record ON audit_log (record_id, occurred_at);
