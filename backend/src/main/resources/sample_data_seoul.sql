-- Create tables if they do not exist
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    region VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS products_seoul (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    price BIGINT NOT NULL,
    stock INT NOT NULL,
    image_url VARCHAR(255),
    description VARCHAR(1000),
    region VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    product_id BIGINT NOT NULL,
    product_region VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(50),
    order_date DATETIME(6),
    FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Admin User (Password: Admin12#$)
INSERT IGNORE INTO
    users (
        username,
        password,
        role,
        region
    )
VALUES (
        'admin01',
        '$2b$12$mdyw83TqiCBmbNb47lTsN.g4EHjTz3xGJC.7mA24fsGq9Era5wc5e',
        'ROLE_ADMIN',
        'KR'
    );

INSERT IGNORE INTO
    products_seoul (
        name,
        price,
        stock,
        image_url,
        description,
        region
    )
VALUES (
        'Classic White T-Shirt',
        29000,
        100,
        '/images/sample/tshirt.png',
        'A comfortable and stylish classic white t-shirt made from 100% cotton.',
        'Seoul'
    ),
    (
        'Urban Graphic Tee',
        35000,
        50,
        '/images/sample/tshirt.png',
        'Stand out with this urban style graphic tee. Perfect for casual wear.',
        'Seoul'
    ),
    (
        'Sporty Running Shoes',
        89000,
        30,
        '/images/sample/shoes.png',
        'High-performance running shoes designed for comfort and speed.',
        'Seoul'
    ),
    (
        'Casual Sneakers',
        59000,
        45,
        '/images/sample/shoes.png',
        'Versatile casual sneakers that go well with any outfit.',
        'Seoul'
    ),
    (
        'Vintage Denim Jacket',
        120000,
        20,
        '/images/sample/jacket.png',
        'A timeless vintage denim jacket that adds character to your look.',
        'Seoul'
    ),
    (
        'Modern Denim Jacket',
        115000,
        25,
        '/images/sample/jacket.png',
        'Sleek and modern denim jacket design for a contemporary style.',
        'Seoul'
    ),
    (
        'Slim Fit Jeans',
        49000,
        80,
        '/images/sample/jeans.png',
        'Perfectly tailored slim fit jeans for a sharp silhouette.',
        'Seoul'
    ),
    (
        'Relaxed Fit Denim',
        49000,
        75,
        '/images/sample/jeans.png',
        'Comfortable relaxed fit denim for everyday wear.',
        'Seoul'
    ),
    (
        'Canvas Street Shoes',
        45000,
        60,
        '/images/sample/shoes.png',
        'Durable and trendy canvas shoes for the street fashion enthusiast.',
        'Seoul'
    ),
    (
        'Essential Black T-Shirt',
        29000,
        90,
        '/images/sample/tshirt.png',
        ' The must-have essential black t-shirt for your wardrobe.',
        'Seoul'
    );