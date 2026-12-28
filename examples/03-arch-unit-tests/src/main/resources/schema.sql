CREATE TABLE IF NOT EXISTS station (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL CHECK (length(trim(name)) > 0),
    kapazitaet INTEGER NOT NULL CHECK (kapazitaet >= 0)
);

CREATE TABLE IF NOT EXISTS rad (
    id BIGSERIAL PRIMARY KEY,
    nummer VARCHAR(100) NOT NULL UNIQUE CHECK (length(trim(nummer)) > 0),
    zustand VARCHAR(20) NOT NULL CHECK (zustand IN ('verfuegbar', 'reserviert', 'ausgeliehen', 'defekt', 'wartung')),
    station_id BIGINT REFERENCES station(id) ON DELETE RESTRICT,
    CHECK ((zustand = 'ausgeliehen' AND station_id IS NULL) OR
           (zustand <> 'ausgeliehen' AND station_id IS NOT NULL))
);

CREATE TABLE IF NOT EXISTS kunde (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL CHECK (length(trim(name)) > 0),
    guthaben INTEGER NOT NULL DEFAULT 0 CHECK (guthaben >= 0)
);

CREATE TABLE IF NOT EXISTS ausleihe (
    id BIGSERIAL PRIMARY KEY,
    kunde_id BIGINT NOT NULL REFERENCES kunde(id),
    rad_id BIGINT NOT NULL REFERENCES rad(id),
    beginn INTEGER NOT NULL CHECK (beginn BETWEEN 0 AND 1439),
    ende INTEGER CHECK (ende BETWEEN beginn AND 1439),
    aktiv BOOLEAN NOT NULL,
    CHECK ((aktiv AND ende IS NULL) OR (NOT aktiv AND ende IS NOT NULL))
);

CREATE UNIQUE INDEX IF NOT EXISTS one_active_rental_per_bike
    ON ausleihe(rad_id) WHERE aktiv;
