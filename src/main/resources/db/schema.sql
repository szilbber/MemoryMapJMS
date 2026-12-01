-- Таблица мест захоронения
CREATE TABLE burial_locations (
                                  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                  latitude DOUBLE PRECISION,
                                  longitude DOUBLE PRECISION,
                                  is_exact BOOLEAN NOT NULL DEFAULT FALSE,
                                  description TEXT

                                      CONSTRAINT chk_latitude
                                          CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90),

                                  CONSTRAINT chk_longitude
                                      CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180)
);

-- Таблица персон
CREATE TABLE persons (
                         id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         first_name VARCHAR(100) NOT NULL,
                         last_name VARCHAR(100) NOT NULL,
                         birth_date DATE,
                         death_date DATE,
                         description TEXT,
                         burial_location_id BIGINT,

                         CONSTRAINT fk_person_burial_location
                             FOREIGN KEY (burial_location_id)
                                 REFERENCES burial_locations(id)
);

-- Таблица изменений
CREATE TABLE change_log (
                            id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            created_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            operation   VARCHAR(20) NOT NULL,
                            entity_type VARCHAR(50) NOT NULL,
                            entity_id   BIGINT      NOT NULL,
                            details     TEXT,

                            CONSTRAINT chk_change_log_operation
                                CHECK (operation IN ('CREATE', 'UPDATE', 'DELETE'))
);

-- Тестовые места захоронения
INSERT INTO burial_locations
(latitude, longitude, is_exact, description)
VALUES
    (53.1959, 50.1002, TRUE, 'Точные координаты для примера'),
    (53.2000, 50.1100, FALSE, 'Приблизительное расположение');

-- Тестовые персоны
INSERT INTO persons
(first_name, last_name, birth_date, death_date, description, burial_location_id)
VALUES
    ('Иван', 'Иванов', '1940-03-15', '2010-08-21',
     'Пример записи для проверки приложения', 1),
    ('Мария', 'Петрова', '1952-11-02', '2020-05-14',
     'Место захоронения известно', 1),
    ('Алина', 'Метрова', '1952-11-02', '2020-05-14',
     'Место захоронения известно приблизительно', 2),
    ('Алексей', 'Сидоров', '1935-06-10', '2001-12-30',
     'Тестовая запись без указанного места захоронения', null);
