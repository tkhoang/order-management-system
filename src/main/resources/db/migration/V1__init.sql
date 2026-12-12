-- Migration initiale : le schéma métier arrive à l'étape 3.
CREATE TABLE app_info (
    key   VARCHAR(64) PRIMARY KEY,
    value VARCHAR(255) NOT NULL
);

INSERT INTO app_info (key, value) VALUES ('schema_version', '1');
