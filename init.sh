#!/bin/bash

# Database Configuration
DB_NAME="ticketist"
DB_USER="username"
DB_PASSWORD="password"

# Create database if it doesn't exist
echo "Creating PostgreSQL database..."
psql -U $DB_USER -c "CREATE DATABASE $DB_NAME;"

# Run schema and data population scripts
echo "Creating schema..."
psql -U $DB_USER -d $DB_NAME -f create_database.sql

echo "Populating database..."
psql -U $DB_USER -d $DB_NAME -f populate_database.sql

echo "Database setup completed successfully."
