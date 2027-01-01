--liquibase formatted sql

--changeset learner:011-strip-text-columns
-- Сначала проверяю, что после обрезки не появится дублей. Если появятся, миграция
-- останавливается (HALT) с «SQL Precondition failed. Expected '0' got '1'»:
-- какую из двух записей оставить, решает человек, а не SQL.
-- Найти дубли:  SELECT btrim(name), array_agg(id) FROM categories GROUP BY btrim(name) HAVING count(*) > 1;
--               SELECT btrim(sku),  array_agg(id) FROM products   GROUP BY btrim(sku)  HAVING count(*) > 1;
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT count(*) FROM (SELECT btrim(name) FROM categories GROUP BY btrim(name) HAVING count(*) > 1) AS duplicates
--precondition-sql-check expectedResult:0 SELECT count(*) FROM (SELECT btrim(sku) FROM products GROUP BY btrim(sku) HAVING count(*) > 1) AS duplicates
-- 1. Чищу то, что успело попасть в базу до 15.2
UPDATE categories SET name = btrim(name) WHERE name <> btrim(name);
UPDATE products SET sku = btrim(sku) WHERE sku <> btrim(sku);
UPDATE products SET name = btrim(name) WHERE name <> btrim(name);
UPDATE products SET description = NULLIF(btrim(description), '') WHERE description <> btrim(description) OR description = '';
UPDATE offers SET seller = btrim(seller) WHERE seller <> btrim(seller);

-- 2. Вторая линия защиты (как CHECK в 13.1): строки с пробелами по краям база больше не примет
ALTER TABLE categories ADD CONSTRAINT ck_categories_name_stripped CHECK (name = btrim(name));
ALTER TABLE products ADD CONSTRAINT ck_products_sku_stripped CHECK (sku = btrim(sku));
ALTER TABLE products ADD CONSTRAINT ck_products_name_stripped CHECK (name = btrim(name));
ALTER TABLE products ADD CONSTRAINT ck_products_description_stripped CHECK (description = btrim(description) AND description <> '');
ALTER TABLE offers ADD CONSTRAINT ck_offers_seller_stripped CHECK (seller = btrim(seller));
--rollback ALTER TABLE offers DROP CONSTRAINT ck_offers_seller_stripped;
--rollback ALTER TABLE products DROP CONSTRAINT ck_products_description_stripped;
--rollback ALTER TABLE products DROP CONSTRAINT ck_products_name_stripped;
--rollback ALTER TABLE products DROP CONSTRAINT ck_products_sku_stripped;
--rollback ALTER TABLE categories DROP CONSTRAINT ck_categories_name_stripped;
