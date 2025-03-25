-- Create databases
CREATE DATABASE service_courses;
-- ...

-- Connect to service_courses database and create its schema
\c service_courses;

CREATE TABLE courses (
                         id SERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         description TEXT
);

INSERT INTO courses (name, description) VALUES
                                            ('Course 1', 'Description of Course 1'),
                                            ('Course 2', 'Description of Course 2'),
                                            ('Course 3', 'Description of Course 3');

-- ...