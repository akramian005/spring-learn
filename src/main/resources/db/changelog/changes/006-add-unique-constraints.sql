--liquibase formatted sql

--changeset learner:006-add-unique-sku
ALTER TABLE products
    ADD CONSTRAINT uk_products_sku UNIQUE (sku);
--rollback ALTER TABLE products DROP CONSTRAINT uk_products_sku;

--changeset learner:006-add-unique-category-name
ALTER TABLE categories
    ADD CONSTRAINT uk_categories_name UNIQUE (name);
--rollback ALTER TABLE categories DROP CONSTRAINT uk_categories_name;
