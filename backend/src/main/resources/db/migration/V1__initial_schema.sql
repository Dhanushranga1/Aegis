-- =============================================================================
-- V1: Initial Aegis Schema
-- Creates all core tables for shadow API detection and traffic analysis.
-- =============================================================================

-- Users (for dashboard authentication)
CREATE TABLE users (
    id            BIGSERIAL    PRIMARY KEY,
    username      VARCHAR(50)  UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE  users              IS 'Dashboard users for authentication';
COMMENT ON COLUMN users.username     IS 'Unique login name';
COMMENT ON COLUMN users.password_hash IS 'BCrypt-hashed password';


-- API Specifications (uploaded OpenAPI 3.0 files)
CREATE TABLE api_specs (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    version     VARCHAR(50),
    content     TEXT         NOT NULL,             -- Raw YAML/JSON content
    uploaded_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE
);

COMMENT ON TABLE  api_specs          IS 'Uploaded OpenAPI specifications that define the approved API surface';
COMMENT ON COLUMN api_specs.content  IS 'Full raw YAML or JSON content of the OpenAPI specification';
COMMENT ON COLUMN api_specs.is_active IS 'Whether this spec is used for reconciliation; only active specs are checked';


-- Parsed Endpoints (extracted from OpenAPI specs)
CREATE TABLE endpoints (
    id            BIGSERIAL    PRIMARY KEY,
    spec_id       BIGINT       NOT NULL REFERENCES api_specs(id) ON DELETE CASCADE,
    method        VARCHAR(10)  NOT NULL,           -- HTTP method: GET, POST, PUT, DELETE, PATCH
    path          VARCHAR(500) NOT NULL,            -- OpenAPI path pattern e.g. /users/{id}
    is_deprecated BOOLEAN NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (spec_id, method, path)
);

CREATE INDEX idx_endpoints_method_path ON endpoints(method, path);

COMMENT ON TABLE  endpoints               IS 'Individual HTTP endpoints parsed from uploaded OpenAPI specifications';
COMMENT ON COLUMN endpoints.path          IS 'Path pattern as defined in OpenAPI spec, e.g. /users/{id}';
COMMENT ON COLUMN endpoints.is_deprecated IS 'True if the endpoint is marked deprecated: true in the OpenAPI spec';


-- Traffic Logs (forwarded from Kong HTTP log plugin)
CREATE TABLE traffic_logs (
    id              BIGSERIAL    PRIMARY KEY,
    method          VARCHAR(10)  NOT NULL,          -- HTTP method from Kong log
    path            VARCHAR(500) NOT NULL,           -- Raw request path, e.g. /users/123
    normalized_path VARCHAR(500),                    -- Path with IDs replaced, e.g. /users/{id}
    status_code     INTEGER,
    client_ip       VARCHAR(50),
    timestamp       TIMESTAMP    NOT NULL,           -- When Kong processed the request
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_traffic_logs_timestamp ON traffic_logs(timestamp DESC);
CREATE INDEX idx_traffic_logs_normalized_path ON traffic_logs(normalized_path);

COMMENT ON TABLE  traffic_logs                  IS 'Raw HTTP traffic logs forwarded from Kong Gateway HTTP log plugin';
COMMENT ON COLUMN traffic_logs.path             IS 'Raw request path as sent by client, e.g. /users/123';
COMMENT ON COLUMN traffic_logs.normalized_path  IS 'Path with numeric IDs and UUIDs replaced, used for endpoint matching';
COMMENT ON COLUMN traffic_logs.timestamp        IS 'Request timestamp from Kong (started_at field)';


-- Shadow API Alerts (undocumented endpoints detected from traffic)
CREATE TABLE shadow_apis (
    id         BIGSERIAL    PRIMARY KEY,
    method     VARCHAR(10)  NOT NULL,
    path       VARCHAR(500) NOT NULL,
    first_seen TIMESTAMP    NOT NULL,
    last_seen  TIMESTAMP    NOT NULL,
    hit_count  INTEGER      NOT NULL DEFAULT 1,
    severity   VARCHAR(20)  NOT NULL DEFAULT 'HIGH', -- HIGH, MEDIUM, LOW
    resolved   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE (method, path)
);

CREATE INDEX idx_shadow_apis_resolved ON shadow_apis(resolved);

COMMENT ON TABLE  shadow_apis           IS 'Discovered API endpoints not present in any active OpenAPI specification';
COMMENT ON COLUMN shadow_apis.path      IS 'Normalized path where the shadow API was detected';
COMMENT ON COLUMN shadow_apis.hit_count IS 'Number of times this undocumented endpoint has been called';
COMMENT ON COLUMN shadow_apis.severity  IS 'Risk classification: HIGH (default), MEDIUM, or LOW';
COMMENT ON COLUMN shadow_apis.resolved  IS 'True when the shadow API has been documented and acknowledged';


-- Deprecated API Usage (calls to deprecated endpoints)
CREATE TABLE deprecated_usage (
    id              BIGSERIAL PRIMARY KEY,
    endpoint_id     BIGINT    NOT NULL REFERENCES endpoints(id),
    traffic_log_id  BIGINT    NOT NULL REFERENCES traffic_logs(id),
    detected_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_deprecated_usage_endpoint ON deprecated_usage(endpoint_id);

COMMENT ON TABLE deprecated_usage IS 'Records of traffic hitting endpoints marked as deprecated in the OpenAPI spec';
