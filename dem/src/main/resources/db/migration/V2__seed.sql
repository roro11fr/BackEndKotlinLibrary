-- === USERS ===
INSERT INTO users (username, email, password_hash, created_at) VALUES
 ('alice', 'alice@example.com', 'hash_alice', NOW()),
 ('bob',   'bob@example.com',   'hash_bob',   NOW()),
 ('carol', 'carol@example.com', 'hash_carol', NOW());

-- === AUTHORS ===
INSERT INTO authors(name) VALUES
 ('J. R. R. Tolkien'),
 ('Isaac Asimov'),
 ('Frank Herbert'),
 ('Ursula K. Le Guin'),
 ('Arthur C. Clarke');

-- === BOOKS ===
INSERT INTO books(title, year, author_id) VALUES
 ('The Hobbit', 1937, (SELECT id FROM authors WHERE name='J. R. R. Tolkien')),
 ('The Lord of the Rings', 1954, (SELECT id FROM authors WHERE name='J. R. R. Tolkien')),
 ('Foundation', 1951, (SELECT id FROM authors WHERE name='Isaac Asimov')),
 ('I, Robot', 1950, (SELECT id FROM authors WHERE name='Isaac Asimov')),
 ('Dune', 1965, (SELECT id FROM authors WHERE name='Frank Herbert')),
 ('The Left Hand of Darkness', 1969, (SELECT id FROM authors WHERE name='Ursula K. Le Guin')),
 ('A Wizard of Earthsea', 1968, (SELECT id FROM authors WHERE name='Ursula K. Le Guin')),
 ('2001: A Space Odyssey', 1968, (SELECT id FROM authors WHERE name='Arthur C. Clarke'));
