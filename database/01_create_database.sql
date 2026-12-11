

CREATE DATABASE IF NOT EXISTS drivedesk_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE drivedesk_db;



CREATE TABLE roles (
                       role_id INT AUTO_INCREMENT PRIMARY KEY,
                       role_name VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;


CREATE TABLE users (
                       user_id INT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role_id INT NOT NULL,
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,

                       CONSTRAINT fk_users_roles
                           FOREIGN KEY (role_id)
                               REFERENCES roles(role_id)
                               ON UPDATE CASCADE
                               ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE instructors (
                             instructor_id INT AUTO_INCREMENT PRIMARY KEY,
                             user_id INT NOT NULL UNIQUE,
                             first_name VARCHAR(50) NOT NULL,
                             last_name VARCHAR(50) NOT NULL,
                             phone VARCHAR(30),
                             email VARCHAR(100),

                             CONSTRAINT fk_instructors_users
                                 FOREIGN KEY (user_id)
                                     REFERENCES users(user_id)
                                     ON UPDATE CASCADE
                                     ON DELETE RESTRICT
) ENGINE=InnoDB;



CREATE TABLE categories (
                            category_id INT AUTO_INCREMENT PRIMARY KEY,
                            category_code VARCHAR(10) NOT NULL UNIQUE,
                            category_name VARCHAR(50) NOT NULL
) ENGINE=InnoDB;



CREATE TABLE candidates (
                            candidate_id INT AUTO_INCREMENT PRIMARY KEY,
                            instructor_id INT NOT NULL,
                            first_name VARCHAR(50) NOT NULL,
                            last_name VARCHAR(50) NOT NULL,
                            jmbg VARCHAR(13) NOT NULL UNIQUE,
                            date_of_birth DATE,
                            address VARCHAR(255),
                            phone VARCHAR(30),
                            email VARCHAR(100),
                            training_status ENUM('ACTIVE', 'COMPLETED', 'DROPPED')
        NOT NULL DEFAULT 'ACTIVE',
                            total_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_candidates_instructors
                                FOREIGN KEY (instructor_id)
                                    REFERENCES instructors(instructor_id)
                                    ON UPDATE CASCADE
                                    ON DELETE RESTRICT,

                            INDEX idx_candidates_name (last_name, first_name)
) ENGINE=InnoDB;



CREATE TABLE candidate_categories (
                                      candidate_id INT NOT NULL,
                                      category_id INT NOT NULL,
                                      enrollment_date DATE NOT NULL,
                                      status ENUM('ACTIVE', 'COMPLETED', 'DROPPED')
        NOT NULL DEFAULT 'ACTIVE',

                                      PRIMARY KEY (candidate_id, category_id),

                                      CONSTRAINT fk_candidate_categories_candidate
                                          FOREIGN KEY (candidate_id)
                                              REFERENCES candidates(candidate_id)
                                              ON UPDATE CASCADE
                                              ON DELETE RESTRICT,

                                      CONSTRAINT fk_candidate_categories_category
                                          FOREIGN KEY (category_id)
                                              REFERENCES categories(category_id)
                                              ON UPDATE CASCADE
                                              ON DELETE RESTRICT
) ENGINE=InnoDB;



CREATE TABLE lessons (
                         lesson_id INT AUTO_INCREMENT PRIMARY KEY,
                         candidate_id INT NOT NULL,
                         instructor_id INT NOT NULL,
                         category_id INT NOT NULL,
                         lesson_date DATETIME NOT NULL,
                         lesson_type ENUM('THEORY', 'PRACTICAL') NOT NULL,
                         lesson_status ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED')
        NOT NULL DEFAULT 'SCHEDULED',

                         CONSTRAINT fk_lessons_candidate_category
                             FOREIGN KEY (candidate_id, category_id)
                                 REFERENCES candidate_categories(candidate_id, category_id)
                                 ON UPDATE CASCADE
                                 ON DELETE RESTRICT,

                         CONSTRAINT fk_lessons_instructors
                             FOREIGN KEY (instructor_id)
                                 REFERENCES instructors(instructor_id)
                                 ON UPDATE CASCADE
                                 ON DELETE RESTRICT,

                         INDEX idx_lessons_date (lesson_date),
                         INDEX idx_lessons_candidate (candidate_id),
                         INDEX idx_lessons_instructor (instructor_id)
) ENGINE=InnoDB;



CREATE TABLE payments (
                          payment_id INT AUTO_INCREMENT PRIMARY KEY,
                          candidate_id INT NOT NULL,
                          amount DECIMAL(10,2) NOT NULL,
                          payment_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          description VARCHAR(255),

                          CONSTRAINT fk_payments_candidates
                              FOREIGN KEY (candidate_id)
                                  REFERENCES candidates(candidate_id)
                                  ON UPDATE CASCADE
                                  ON DELETE RESTRICT,

                          INDEX idx_payments_date (payment_date),
                          INDEX idx_payments_candidate (candidate_id)
) ENGINE=InnoDB;



CREATE TABLE exams (
                       exam_id INT AUTO_INCREMENT PRIMARY KEY,
                       candidate_id INT NOT NULL,
                       category_id INT NOT NULL,
                       exam_type ENUM('THEORY', 'PRACTICAL') NOT NULL,
                       exam_date DATETIME NOT NULL,
                       result ENUM('PASSED', 'FAILED') NOT NULL,
                       score DECIMAL(5,2),

                       CONSTRAINT fk_exams_candidates
                           FOREIGN KEY (candidate_id)
                               REFERENCES candidates(candidate_id)
                               ON UPDATE CASCADE
                               ON DELETE RESTRICT,

                       CONSTRAINT fk_exams_categories
                           FOREIGN KEY (category_id)
                               REFERENCES categories(category_id)
                               ON UPDATE CASCADE
                               ON DELETE RESTRICT,

                       INDEX idx_exams_candidate (candidate_id)
) ENGINE=InnoDB;


CREATE TABLE document_types (
                                document_type_id INT AUTO_INCREMENT PRIMARY KEY,
                                document_name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;


CREATE TABLE candidate_documents (
                                     candidate_document_id INT AUTO_INCREMENT PRIMARY KEY,
                                     candidate_id INT NOT NULL,
                                     document_type_id INT NOT NULL,
                                     status ENUM('SUBMITTED', 'MISSING')
        NOT NULL DEFAULT 'MISSING',
                                     submission_date DATE,

                                     CONSTRAINT fk_candidate_documents_candidates
                                         FOREIGN KEY (candidate_id)
                                             REFERENCES candidates(candidate_id)
                                             ON UPDATE CASCADE
                                             ON DELETE RESTRICT,

                                     CONSTRAINT fk_candidate_documents_types
                                         FOREIGN KEY (document_type_id)
                                             REFERENCES document_types(document_type_id)
                                             ON UPDATE CASCADE
                                             ON DELETE RESTRICT,

                                     UNIQUE KEY uq_candidate_document (candidate_id, document_type_id)
) ENGINE=InnoDB;