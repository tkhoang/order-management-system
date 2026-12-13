-- Initial migration: the business schema arrives with the first features.
CREATE TABLE app_info (
    key   VARCHAR(64) PRIMARY KEY,
    value VARCHAR(255) NOT NULL
);

INSERT INTO app_info (key, value) VALUES ('schema_version', '1');
