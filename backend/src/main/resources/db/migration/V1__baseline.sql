-- The tables as Hibernate (ddl-auto=update) made them before Flyway was added.
-- On a database that already has these tables Flyway skips this file (baseline-on-migrate)
-- and starts from V2.
CREATE TABLE product (
    id INT NOT NULL AUTO_INCREMENT,
    category VARCHAR(255),
    description VARCHAR(255),
    image_path VARCHAR(255),
    name VARCHAR(255),
    price INT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE user (
    id INT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255),
    mobile VARCHAR(255),
    password VARCHAR(255),
    username VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uk_user_email UNIQUE (email)
);

CREATE TABLE user_roles (
    user_id INT NOT NULL,
    roles VARCHAR(255),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES user (id)
);

CREATE TABLE cart (
    id INT NOT NULL AUTO_INCREMENT,
    quantity INT NOT NULL,
    product_id INT,
    user_id INT,
    PRIMARY KEY (id),
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES user (id)
);
