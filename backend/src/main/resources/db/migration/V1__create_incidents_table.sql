-- Initial schema creation for incidents table with proper indexing

CREATE TABLE IF NOT EXISTS incidents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    service VARCHAR(100) NOT NULL,
    severity VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    owner VARCHAR(100),
    summary VARCHAR(2000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Composite indexes for filtering and sorting
CREATE INDEX IF NOT EXISTS idx_status_created_at ON incidents(status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_service_status ON incidents(service, status);

-- Single column indexes for sorting and filtering
CREATE INDEX IF NOT EXISTS idx_created_at ON incidents(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_severity ON incidents(severity);

-- Partial index for active incidents (OPEN and MITIGATED)
CREATE INDEX IF NOT EXISTS idx_active_incidents ON incidents(created_at DESC) 
WHERE status IN ('OPEN', 'MITIGATED');
