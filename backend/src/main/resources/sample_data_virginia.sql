-- Create tables if they do not exist
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    region VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS products_virginia (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    price BIGINT NOT NULL,
    stock INT NOT NULL,
    image_url VARCHAR(255),
    description VARCHAR(1000),
    region VARCHAR(255)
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
        'US'
    );

INSERT IGNORE INTO
    products_virginia (
        name,
        price,
        stock,
        image_url,
        description,
        region
    )
VALUES (
        'Virginia Tech Tee',
        25000,
        150,
        '/images/sample/tshirt.png',
        'Official Virginia Tech t-shirt.',
        'Virginia'
    ),
    (
        'Appalachian Trail Boots',
        140000,
        40,
        '/images/sample/shoes.png',
        'Rugged boots for hiking the AT.',
        'Virginia'
    ),
    (
        'Blue Ridge Jacket',
        98000,
        60,
        '/images/sample/jacket.png',
        'Perfect for cool mountain evenings.',
        'Virginia'
    ),
    (
        'Richmond Street Sneakers',
        72000,
        55,
        '/images/sample/shoes.png',
        'Stylish sneakers for city walking.',
        'Virginia'
    ),
    (
        'Shenandoah Denim',
        65000,
        80,
        '/images/sample/jeans.png',
        'Durable denim inspired by the valley.',
        'Virginia'
    ),
    (
        'Norfolk Naval Coat',
        180000,
        15,
        '/images/sample/jacket.png',
        'Classic heavy coat for seaport weather.',
        'Virginia'
    ),
    (
        'Charlottesville Casual Pant',
        52000,
        90,
        '/images/sample/jeans.png',
        'Smart casual pants for everyday.',
        'Virginia'
    ),
    (
        'Roanoke Running Shoes',
        85000,
        35,
        '/images/sample/shoes.png',
        'Shoes designed for the Star City.',
        'Virginia'
    ),
    (
        'Commonwealth Hoodie',
        68000,
        70,
        '/images/sample/tshirt.png',
        'Cozy hoodie representing the Commonwealth.',
        'Virginia'
    ),
    (
        'Alexandria Dress Shirt',
        59000,
        45,
        '/images/sample/tshirt.png',
        'Crisp white shirt for formal occasions.',
        'Virginia'
    );