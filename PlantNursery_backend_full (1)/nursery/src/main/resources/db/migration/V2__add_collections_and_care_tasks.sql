-- V2: Додаємо Колекції та Завдання з догляду

CREATE TABLE IF NOT EXISTS collections (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    planting_date DATE,
    harvest_date  DATE,
    -- вид необов'язковий (NULL = без виду)
    species_id    BIGINT REFERENCES species(id) ON DELETE SET NULL
);

-- Зв'язок Many-to-Many між колекцією і рослинами
CREATE TABLE IF NOT EXISTS collection_plants (
    collection_id BIGINT NOT NULL REFERENCES collections(id) ON DELETE CASCADE,
    plant_id      BIGINT NOT NULL REFERENCES plants(id)      ON DELETE CASCADE,
    PRIMARY KEY (collection_id, plant_id)
);

-- CareTaskType: WATERING — полив, FERTILIZING — удобрення
CREATE TABLE IF NOT EXISTS care_tasks (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    scheduled_at  TIMESTAMP   NOT NULL,
    -- Тип догляду: чітко розмежовуємо полив від удобрення
    type          VARCHAR(20) NOT NULL CHECK (type IN ('WATERING', 'FERTILIZING')),
    collection_id BIGINT NOT NULL REFERENCES collections(id) ON DELETE CASCADE
);

-- Індекси для типових запитів
CREATE INDEX IF NOT EXISTS idx_collection_species ON collections(species_id);
CREATE INDEX IF NOT EXISTS idx_care_task_collection ON care_tasks(collection_id);
CREATE INDEX IF NOT EXISTS idx_care_task_type       ON care_tasks(type);

-- Стартові дані: приклад двох колекцій
INSERT INTO collections (name, description, planting_date, harvest_date)
VALUES
    ('Весняна клумба', 'Сезонні квіти для весняного висаджування.', '2025-03-15', '2025-06-30'),
    ('Овочеві грядки 2025', 'Розсада томатів, перцю та зелені.', '2025-04-01', NULL)
ON CONFLICT DO NOTHING;
