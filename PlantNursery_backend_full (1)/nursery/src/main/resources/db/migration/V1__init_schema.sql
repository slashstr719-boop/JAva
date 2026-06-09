CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL
    );

CREATE TABLE IF NOT EXISTS species (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS plants (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    photo_url VARCHAR(255),
    planted_year INTEGER,
    bed_location VARCHAR(255),
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    species_id BIGINT REFERENCES species(id) ON DELETE SET NULL
    );

-- Індекси для прискорення фільтрації
CREATE INDEX IF NOT EXISTS idx_plant_year ON plants(planted_year);
CREATE INDEX IF NOT EXISTS idx_plant_species ON plants(species_id);

-- Стартові дані: види рослин
INSERT INTO species (name) VALUES ('Троянди'), ('Овочі'), ('Хвойні'), ('Трави')
    ON CONFLICT DO NOTHING;
