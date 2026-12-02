
-- V1: Initial E-commerce Database Schema

-- 1. Products
CREATE TABLE products (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          name VARCHAR(255) DEFAULT NULL,
                          price DOUBLE NOT NULL,
                          stock INT NOT NULL,
                          PRIMARY KEY (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- 2. Roles
CREATE TABLE roles (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       name VARCHAR(255) NOT NULL,
                       PRIMARY KEY (id),
                       UNIQUE KEY UKofx66keruapi6vyqpv6f2or37 (name)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- 3. Users
CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       enabled BIT(1) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       username VARCHAR(255) NOT NULL,
                       PRIMARY KEY (id),
                       UNIQUE KEY UKr43af9ap4edm43mmtq01oddj6 (username)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- 4. Orders
CREATE TABLE orders (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        status ENUM('CANCELLED','CONFIRMED','PENDING') DEFAULT NULL,
                        total_amount DECIMAL(38,2) DEFAULT NULL,
                        PRIMARY KEY (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- 5. User Roles (Many-to-Many)
CREATE TABLE user_roles (
                            user_id BIGINT NOT NULL,
                            role_id BIGINT NOT NULL,
                            PRIMARY KEY (user_id, role_id),
                            KEY FKh8ciramu9cc9q3qcqiv4ue8a6 (role_id),
                            CONSTRAINT FKh8ciramu9cc9q3qcqiv4ue8a6
                                FOREIGN KEY (role_id) REFERENCES roles (id),
                            CONSTRAINT FKhfh9dx7w3ubf1co1vdev94g3f
                                FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- 6. Order Items
CREATE TABLE order_items (
                             id BIGINT NOT NULL AUTO_INCREMENT,
                             price DECIMAL(38,2) DEFAULT NULL,
                             quantity INT NOT NULL,
                             order_id BIGINT NOT NULL,
                             product_id BIGINT NOT NULL,
                             PRIMARY KEY (id),
                             KEY FKbioxgbv59vetrxe0ejfubep1w (order_id),
                             KEY FKocimc7dtr037rh4ls4l95nlfi (product_id),
                             CONSTRAINT FKbioxgbv59vetrxe0ejfubep1w
                                 FOREIGN KEY (order_id) REFERENCES orders (id),
                             CONSTRAINT FKocimc7dtr037rh4ls4l95nlfi
                                 FOREIGN KEY (product_id) REFERENCES products (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
