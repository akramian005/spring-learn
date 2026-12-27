--liquibase formatted sql

--changeset learner:003-add-category-to-products
-- 1. Сначала колонка допускает NULL, иначе существующие товары не дадут её добавить.
ALTER TABLE products
    ADD COLUMN category_id BIGINT;

-- 2. Товарам, которые появились раньше категорий, назначаем категорию по умолчанию.
--    Создаём её, только если такие товары есть.
INSERT INTO categories (name)
SELECT 'Без категории'
WHERE EXISTS (SELECT 1 FROM products);

UPDATE products
SET category_id = (SELECT id FROM categories WHERE name = 'Без категории')
WHERE category_id IS NULL;

-- 3. Теперь у всех товаров есть категория: запрещаем NULL и добавляем внешний ключ.
ALTER TABLE products
    ALTER COLUMN category_id SET NOT NULL;

ALTER TABLE products
    ADD CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id);

-- 4. Postgres НЕ создаёт индекс для внешнего ключа сам.
CREATE INDEX idx_products_category_id ON products (category_id);

--rollback DROP INDEX idx_products_category_id;
--rollback ALTER TABLE products DROP CONSTRAINT fk_products_category;
--rollback ALTER TABLE products DROP COLUMN category_id;
--rollback DELETE FROM categories WHERE name = 'Без категории';
