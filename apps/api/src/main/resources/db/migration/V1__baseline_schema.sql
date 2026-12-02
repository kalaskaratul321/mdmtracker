-- Baseline schema ported from the PocketBase prototype collections
-- (mdm_tenants, users, mdm_devices, mdm_policies, mdm_commands, mdm_audit, mdm_tracker).
--
-- Every tenant-owned table carries tenant_id. Tenant isolation is enforced in the
-- Spring service layer (tenant taken from the authenticated principal, never from
-- the request body); row-level security can be layered on later as defence in depth.

CREATE TABLE tenant (
    id          UUID PRIMARY KEY,
    name        VARCHAR(160) NOT NULL,
    region      VARCHAR(100),
    quota       INTEGER CHECK (quota IS NULL OR quota >= 1),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    version     BIGINT NOT NULL DEFAULT 0
);

-- Users are provisioned by an administrator (closed signup). external_subject is
-- the OIDC "sub" claim, bound on first sign-in by verified email.
CREATE TABLE app_user (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenant (id),
    email             VARCHAR(320) NOT NULL,
    name              VARCHAR(160),
    role              VARCHAR(20) NOT NULL
        CHECK (role IN ('OWNER', 'ADMIN', 'SECURITY', 'HELPDESK', 'AUDITOR', 'EMPLOYEE')),
    external_subject  VARCHAR(255),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    version           BIGINT NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX ux_app_user_email ON app_user (lower(email));
CREATE UNIQUE INDEX ux_app_user_subject ON app_user (external_subject) WHERE external_subject IS NOT NULL;
CREATE INDEX ix_app_user_tenant ON app_user (tenant_id);

CREATE TABLE device (
    id             UUID PRIMARY KEY,
    tenant_id      UUID NOT NULL REFERENCES tenant (id),
    name           VARCHAR(160) NOT NULL,
    model          VARCHAR(160),
    platform       VARCHAR(30)  NOT NULL DEFAULT 'Android',
    os             VARCHAR(30),
    ownership      VARCHAR(20)  NOT NULL CHECK (ownership IN ('CORPORATE', 'BYOD')),
    assigned_user  VARCHAR(160),
    group_name     VARCHAR(100),
    status         VARCHAR(30)  NOT NULL
        CHECK (status IN ('PENDING_ENROLLMENT', 'COMPLIANT', 'NON_COMPLIANT', 'OFFLINE', 'UNKNOWN')),
    last_seen      TIMESTAMPTZ,
    policy_name    VARCHAR(160),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    version        BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_device_tenant_name ON device (tenant_id, name);

CREATE TABLE policy (
    id                UUID PRIMARY KEY,
    tenant_id         UUID NOT NULL REFERENCES tenant (id),
    name              VARCHAR(160) NOT NULL,
    description       VARCHAR(1500),
    platform          VARCHAR(40)  NOT NULL DEFAULT 'Android Enterprise',
    ownership         VARCHAR(20)  NOT NULL CHECK (ownership IN ('CORPORATE', 'BYOD')),
    status            VARCHAR(20)  NOT NULL CHECK (status IN ('DRAFT', 'PUBLISHED')),
    policy_version    INTEGER      NOT NULL CHECK (policy_version >= 1),
    min_os            INTEGER      NOT NULL CHECK (min_os BETWEEN 10 AND 30),
    require_password  BOOLEAN      NOT NULL DEFAULT FALSE,
    disable_camera    BOOLEAN      NOT NULL DEFAULT FALSE,
    source_policy_id  UUID REFERENCES policy (id),
    published_at      TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    version           BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_policy_tenant_created ON policy (tenant_id, created_at DESC);

-- Published policy versions are immutable. The service rejects edits with a 409;
-- this trigger is the database-level backstop.
CREATE FUNCTION policy_published_is_immutable() RETURNS trigger AS $$
BEGIN
    IF OLD.status = 'PUBLISHED' THEN
        RAISE EXCEPTION 'Published policies are immutable. Create a new version.'
            USING ERRCODE = 'check_violation';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_policy_published_immutable
    BEFORE UPDATE OR DELETE ON policy
    FOR EACH ROW EXECUTE FUNCTION policy_published_is_immutable();

CREATE TABLE device_command (
    id               UUID PRIMARY KEY,
    tenant_id        UUID NOT NULL REFERENCES tenant (id),
    device_id        UUID NOT NULL REFERENCES device (id),
    device_name      VARCHAR(160) NOT NULL,
    action           VARCHAR(30)  NOT NULL CHECK (action IN ('LOCK', 'REBOOT', 'RETIRE_WORK_PROFILE')),
    reason           VARCHAR(1500) NOT NULL,
    state            VARCHAR(30)  NOT NULL
        CHECK (state IN ('AWAITING_APPROVAL', 'QUEUED', 'DISPATCHED', 'PROVIDER_ACCEPTED',
                         'ACKNOWLEDGED', 'SUCCEEDED', 'FAILED', 'EXPIRED')),
    requested_by     UUID NOT NULL REFERENCES app_user (id),
    approved_by      UUID REFERENCES app_user (id),
    approved_at      TIMESTAMPTZ,
    idempotency_key  VARCHAR(100),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    version          BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_device_command_tenant_created ON device_command (tenant_id, created_at DESC);
CREATE UNIQUE INDEX ux_device_command_idempotency
    ON device_command (tenant_id, idempotency_key) WHERE idempotency_key IS NOT NULL;

CREATE TABLE tracker_item (
    id          UUID PRIMARY KEY,
    tenant_id   UUID NOT NULL REFERENCES tenant (id),
    item_key    VARCHAR(60) NOT NULL,
    status      VARCHAR(20) NOT NULL
        CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'BLOCKED', 'DONE', 'OPEN', 'RESOLVED')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    version     BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_tracker_item_tenant ON tracker_item (tenant_id);

-- Append-only audit trail, written by the API in the same transaction as the change.
CREATE TABLE audit_event (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenant (id),
    actor           VARCHAR(320) NOT NULL,
    action          VARCHAR(200) NOT NULL,
    target          VARCHAR(200),
    target_id       UUID,
    outcome         VARCHAR(60)  NOT NULL,
    correlation_id  VARCHAR(100),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_audit_event_tenant_created ON audit_event (tenant_id, created_at DESC, id DESC);

CREATE FUNCTION audit_event_is_append_only() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'audit_event is append-only' USING ERRCODE = 'insufficient_privilege';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_audit_event_append_only
    BEFORE UPDATE OR DELETE ON audit_event
    FOR EACH ROW EXECUTE FUNCTION audit_event_is_append_only();
