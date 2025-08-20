-- liquibase formatted sql
-- changeset codetest:1-initial-migration.sql

-- Write your database setup SQL here

CREATE TABLE insurances (
    -- UUID stored as VARCHAR in H2 database
                            id VARCHAR(36) NOT NULL,
    -- personal number (format: YYYYMMDD-XXXX)
                            personal_number VARCHAR(13) NOT NULL,
    -- fields to track when records are created/modified
                            created_at TIMESTAMP NOT NULL,
                            updated_at TIMESTAMP NOT NULL,
    -- Primary key constraint
                            CONSTRAINT pk_insurances PRIMARY KEY (id)
);

-- Index on personal_number for faster lookups
-- We'll often search for insurances by personal number
CREATE INDEX idx_insurances_personal_number ON insurances(personal_number);

-- Create the policies table
-- Stores individual policy periods with specific addresses and premiums
CREATE TABLE policies (
    -- UUID stored as VARCHAR in H2 database
                          id VARCHAR(36) NOT NULL,
    -- Foreign key to the insurance this policy belongs to
                          insurance_id VARCHAR(36) NOT NULL,
    -- Address information
                          address VARCHAR(255) NOT NULL,
                          postal_code VARCHAR(5) NOT NULL,
    -- Policy period
                          start_date DATE NOT NULL,
                          end_date DATE, -- NULL means currently active
    -- Monthly premium in SEK
                          monthly_premium DECIMAL(10,2) NOT NULL,
    -- Audit field
                          created_at TIMESTAMP NOT NULL,
    -- Primary key constraint
                          CONSTRAINT pk_policies PRIMARY KEY (id),
    -- Foreign key constraint - ensures policy always belongs to valid insurance
                          CONSTRAINT fk_policies_insurance
                              FOREIGN KEY (insurance_id)
                                  REFERENCES insurances(id)
                                  ON DELETE CASCADE -- If insurance is deleted, delete all its policies
);

-- Index on insurance_id for faster joins
CREATE INDEX idx_policies_insurance_id ON policies(insurance_id);
-- Index on dates for faster date-range queries
CREATE INDEX idx_policies_dates ON policies(start_date, end_date);

-- Add comment to tables for documentation
COMMENT ON TABLE insurances IS 'Stores insurance contracts between insurance provider and policyholders';
COMMENT ON TABLE policies IS 'Stores individual policy periods with coverage details';
COMMENT ON COLUMN policies.end_date IS 'NULL indicates currently active policy';