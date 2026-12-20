INSERT INTO books (title, author, pub_year) VALUES
    ('Clean Code', 'Robert Martin', 2008),
    ('Effective Java', 'Joshua Bloch', 2018);

INSERT INTO users (username, password, role) VALUES
    ('student', '{disabled}', 'USER'),
    ('reader', '{disabled}', 'USER');

INSERT INTO comments (book_id, user_id, author, text)
SELECT b.id, u.id, u.username, 'Useful examples of clean code.'
FROM books b CROSS JOIN users u
WHERE b.title = 'Clean Code' AND u.username = 'student';

INSERT INTO comments (book_id, user_id, author, text)
SELECT b.id, u.id, u.username, 'A practical Java reference.'
FROM books b CROSS JOIN users u
WHERE b.title = 'Effective Java' AND u.username = 'student';
