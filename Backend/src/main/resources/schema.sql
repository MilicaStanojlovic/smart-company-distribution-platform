-- ekstenzija za GIN (invertovane) indekse
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX IF NOT EXISTS idx_product_name_trgm ON products USING GIN (name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_factory_name_trgm ON factories USING GIN (name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_person_full_name_trgm
    ON persons USING GIN ((first_name || ' ' || last_name) gin_trgm_ops);

