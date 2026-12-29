create schema if not exists shopping;

CREATE TABLE shopping.shop (
    id              BIGSERIAL      PRIMARY KEY,
    user_identifier VARCHAR(100)   NOT NULL,
    date            TIMESTAMP      NOT NULL,
    total           NUMERIC(10, 2) NOT NULL
);
