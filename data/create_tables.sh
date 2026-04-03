-- Create Users table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    is_validator BOOLEAN NOT NULL
);

-- Create Events table
CREATE TABLE events (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    date TIMESTAMP NOT NULL 
);

-- Create Tickets table
CREATE TABLE tickets (
    id SERIAL PRIMARY KEY,
    event_id INTEGER NOT NULL REFERENCES events(id),
    seller_id VARCHAR(1024),
    owner_id INTEGER NOT NULL REFERENCES users(id),
    owner_name VARCHAR(255),
    owner_name_for_validator VARCHAR(1024),
    purchase_date TIMESTAMP,
    price VARCHAR(1024) NOT NULL,
    seat VARCHAR(255),
    validation_code VARCHAR(1024),
    is_on_sale BOOLEAN,
    data_hash VARCHAR(255),
    signature BYTEA,
    is_validated BOOLEAN,
    unusable BOOLEAN
);