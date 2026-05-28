USE forkboxd;

-- Insert a placeholder for user_id 1 if starting fresh
-- (skip this if you already have a personal account registered)
INSERT IGNORE INTO users (user_id, username, email, password_hash) VALUES
(1, 'admin', 'admin@forkboxd.com', '$2b$10$YtMeasOz5o5g5sVZp3Usy.7i9BX2p4Nsi1D4L/1g6arE/msB7KOPy');

INSERT INTO users (username, email, password_hash) VALUES
('alice', 'alice@example.com', '$2b$10$YtMeasOz5o5g5sVZp3Usy.7i9BX2p4Nsi1D4L/1g6arE/msB7KOPy'),
('bob',   'bob@example.com',   '$2b$10$YtMeasOz5o5g5sVZp3Usy.7i9BX2p4Nsi1D4L/1g6arE/msB7KOPy'),
('carol', 'carol@example.com', '$2b$10$YtMeasOz5o5g5sVZp3Usy.7i9BX2p4Nsi1D4L/1g6arE/msB7KOPy'),
('dave',  'dave@example.com',  '$2b$10$YtMeasOz5o5g5sVZp3Usy.7i9BX2p4Nsi1D4L/1g6arE/msB7KOPy');

-- alice (user_id 2)
INSERT INTO reviews (user_id, restaurant_id, rating, review_text, review_date) VALUES
(2, 1,  4, 'Great wings and pizza slices. Solid value for the price.',        DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(2, 7,  5, 'Best sushi in Birmingham. The rolls are fresh and creative.',      DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
(2, 19, 5, 'Amazing falafel. Everything is fresh and the staff are friendly.', DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(2, 6,  3, 'Good seafood but a bit pricey for the portion sizes.',             DATE_SUB(CURDATE(), INTERVAL 8 DAY));

-- bob (user_id 3)
INSERT INTO reviews (user_id, restaurant_id, rating, review_text, review_date) VALUES
(3, 5,  5, 'Best breakfast in the city. The pancakes are incredible.',         DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
(3, 7,  4, 'Very fresh fish. Service was quick and friendly.',                 DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
(3, 14, 4, 'Reliable Panera. Fast and consistent. Good for a quick lunch.',    DATE_SUB(CURDATE(), INTERVAL 6 DAY)),
(3, 20, 2, 'Overhyped. Burger was cold and bun was soggy. Would not return.',  DATE_SUB(CURDATE(), INTERVAL 3 DAY));

-- carol (user_id 4)
INSERT INTO reviews (user_id, restaurant_id, rating, review_text, review_date) VALUES
(4, 8,  5, 'Authentic Indian food. The curry is outstanding.',                 DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
(4, 5,  4, 'Good burgers and the staff really know their regulars. Cozy spot.',DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(4, 19, 4, 'Solid Mediterranean. The hummus is homemade and delicious.',       DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(4, 6,  4, 'Nice atmosphere for a date night. The steak was well-cooked.',     DATE_SUB(CURDATE(), INTERVAL 7 DAY));

-- dave (user_id 5)
INSERT INTO reviews (user_id, restaurant_id, rating, review_text, review_date) VALUES
(5, 1,  3, 'Decent pizza but nothing special. Fine for a casual night.',       DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
(5, 7,  5, 'Incredible sushi experience. Will be back every week.',            DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(5, 8,  4, 'Great vegetarian options. The dal makhani is a must-try.',         DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
(5, 14, 3, 'It is Panera. You know what you are getting. Fine for a quick bite.', DATE_SUB(CURDATE(), INTERVAL 6 DAY));

INSERT INTO meal_logs (user_id, item_id, log_date) VALUES
(2, 6,   DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r1:  Pepperoni Slice
(2, 11,  DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r1:  Wings 5pc
(2, 319, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),  -- r7:  Jinsei Sushi
(2, 320, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),  -- r7:  Jinsei Sushi
(2, 882, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),  -- r19: Falafel Cafe
(2, 287, DATE_SUB(CURDATE(), INTERVAL 5 DAY)),  -- r6:  Ocean Restaurant
(3, 221, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r5:  Nelson Brothers
(3, 222, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r5:  Nelson Brothers
(3, 319, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),  -- r7:  Jinsei Sushi
(3, 321, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),  -- r7:  Jinsei Sushi
(3, 548, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),  -- r14: Panera
(3, 883, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),  -- r19: Falafel Cafe
(4, 393, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r8:  Little India
(4, 394, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r8:  Little India
(4, 223, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),  -- r5:  Nelson Brothers
(4, 884, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),  -- r19: Falafel Cafe
(4, 288, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),  -- r6:  Ocean Restaurant
(4, 289, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),  -- r6:  Ocean Restaurant
(5, 1,   DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r1:  Meat Lovers Pizza
(5, 6,   DATE_SUB(CURDATE(), INTERVAL 1 DAY)),  -- r1:  Pepperoni Slice
(5, 319, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),  -- r7:  Jinsei Sushi
(5, 322, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),  -- r7:  Jinsei Sushi
(5, 395, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),  -- r8:  Little India
(5, 549, DATE_SUB(CURDATE(), INTERVAL 4 DAY));  -- r14: Panera

