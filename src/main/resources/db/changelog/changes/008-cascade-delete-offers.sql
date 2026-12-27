--liquibase formatted sql

--changeset learner:008-cascade-delete-offers
-- Предложения — часть товара: удаляем товар — база сама удаляет его предложения.
ALTER TABLE offers
    DROP CONSTRAINT fk_offers_product;

ALTER TABLE offers
    ADD CONSTRAINT fk_offers_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE;

--rollback ALTER TABLE offers DROP CONSTRAINT fk_offers_product;
--rollback ALTER TABLE offers ADD CONSTRAINT fk_offers_product FOREIGN KEY (product_id) REFERENCES products (id);
