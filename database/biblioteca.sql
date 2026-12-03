CREATE DATABASE IF NOT EXISTS biblioteca;
USE biblioteca;

DROP TABLE IF EXISTS libros;
CREATE TABLE libros (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    titulo  VARCHAR(100) NOT NULL,
    autor   VARCHAR(100) NOT NULL,
    isbn    VARCHAR(150) NOT NULL UNIQUE,
    stock   INT          NOT NULL CHECK (stock >= 0)
);

INSERT INTO libros (titulo, autor, isbn, stock) VALUES
  ('Clean Code', 'Robert C. Martin', '9780132350884', 10),
  ('Effective Java', 'Joshua Bloch', '9780134685991', 5),
  ('Refactoring', 'Martin Fowler', '9780134757599', 0);

SELECT * FROM libros;
