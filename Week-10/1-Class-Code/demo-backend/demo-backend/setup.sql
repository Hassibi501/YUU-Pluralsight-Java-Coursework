-- Database setup script for Internship Platform
-- Run this to create the database and user

CREATE DATABASE IF NOT EXISTS internships;

USE internships;

USE internships;

CREATE TABLE IF NOT EXISTS internships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    company VARCHAR(255) NOT NULL,
    description TEXT,
    location VARCHAR(255),
    published BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS candidates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    field_of_study VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Optional: Insert sample data (uncomment to use)
-- Note: Run this AFTER starting the app once so tables are created

-- INSERT INTO internships (title, company, description, location, published) VALUES
-- ('Java Developer Intern', 'Tech Corp', 'Build amazing Spring Boot applications', 'Amsterdam', true),
-- ('Frontend Developer Intern', 'WebDev BV', 'Create responsive React applications', 'Rotterdam', true),
-- ('Data Analyst Intern', 'Data Solutions', 'Analyze datasets and create visualizations', 'Utrecht', true),
-- ('DevOps Intern', 'Cloud Systems', 'Learn CI/CD and cloud infrastructure', 'Eindhoven', false);

-- INSERT INTO candidates (name, email, field_of_study) VALUES
-- ('Jan de Vries', 'jan@example.com', 'Computer Science'),
-- ('Emma Jansen', 'emma@example.com', 'Data Science'),
-- ('Lucas van Dam', 'lucas@example.com', 'Software Engineering');
