-- Indexes for the columns the product search filters and sorts on.
-- (cart.user_id, cart.product_id and user.email already have one: foreign keys and UNIQUE make it.)
CREATE INDEX idx_product_category ON product (category);
CREATE INDEX idx_product_price ON product (price);
CREATE INDEX idx_product_name ON product (name);
