CREATE TABLE shopping.item (
    id                 BIGSERIAL      PRIMARY KEY,
    shop_id            BIGINT         NOT NULL,
    product_identifier VARCHAR(100)   NOT NULL,
    price              NUMERIC(10, 2) NOT NULL,
    CONSTRAINT fk_item_shop FOREIGN KEY (shop_id) REFERENCES shopping.shop (id)
);
