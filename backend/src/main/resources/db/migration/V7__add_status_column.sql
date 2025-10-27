-- V7: Ensure agreements have status metadata

ALTER TABLE agreements
    ALTER COLUMN status SET DEFAULT 'active';

UPDATE agreements
SET status = COALESCE(status, 'active');


