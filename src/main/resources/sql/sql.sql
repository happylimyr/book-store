INSERT INTO EMPLOYEES (BIRTH_DATE, EMAIL, NAME, PASSWORD, PHONE, ROLE, ACCOUNT_NON_LOCKED)
VALUES
    ('1990-05-15', 'john.doe@email.com', 'John Doe', '$2a$12$ewYDdb.o4BLV8Ai0qV.wv.BFJmgBBk812UyVadDceEIr.l8jmCoH6', '555-123-4567','EMPLOYEE',true),
       ('1985-09-20', 'jane.smith@email.com', 'Jane Smith', '$2a$12$kYJDbjHFBlb263O3zGr/n.mD9aHY6231buhpluSchpqqfLEfKsh8a', '555-987-6543','EMPLOYEE',true),
       ('1978-03-08', 'bob.jones@email.com', 'Bob Jones', '$2a$12$.dngRpDrDbtyFhgH2LQyu.Du.D8F4sGijsBSmnpvHrjnXHg6SfOlW', '555-321-6789','EMPLOYEE',true),
       ('1982-11-25', 'alice.white@email.com', 'Alice White', '$2a$12$HIDsfAV5G1GQf10jT99G7edWDu/xkaAyo8kJYWzBEV8ThEvI0BMVG', '555-876-5432','EMPLOYEE',true),
       ('1995-07-12', 'mike.wilson@email.com', 'Mike Wilson', '$2a$12$MYAdFzbysBirylw2O.uBb.C7FikD8uebQ0KM.lA369bWwM3r9A1ua', '555-234-5678','EMPLOYEE',true),
       ('1989-01-30', 'sara.brown@email.com', 'Sara Brown', '$2a$12$o3FfuJ07.Xdq9ubGw8GCF.NTBrQJwviBhpYRHtFEfeBDNdvaK8VL6', '555-876-5433','EMPLOYEE',true),
       ('1975-06-18', 'tom.jenkins@email.com', 'Tom Jenkins', '$2a$12$BJnoDvp5bBNonsMU87aBxOE.49eYg59Fr9HRHUuzfA2qnv5qXr72C', '555-345-6789','ADMIN',true),
       ('1987-12-04', 'lisa.taylor@email.com', 'Lisa Taylor', '$2a$12$UWl0RGAAZHhIVzTSom2A5ugxyEXA4aHH2.yWRFSH6f4i1rkj8iO8G', '555-789-0123','ADMIN',true),
       ('1992-08-22', 'david.wright@email.com', 'David Wright', '$2a$12$AO8WvGbin7IWB5OvUBKmZOxiRMyghwySHq6Z7NXU24dFpjMM4r3ca', '555-456-7890','ADMIN',true),
       ('1980-04-10', 'emily.harris@email.com', 'Emily Harris', '$2a$12$Rymz4fTMR1OuphOuP3PV3O.Nn1xgaUAekKB7.S7ZvpMR08PILGxcS', '555-098-7654','EMPLOYEE',true),
       ('1980-04-10', 'epmloyee@email.com', 'Epm Empovich', '$2a$12$NbAMzB5ChdRPJl9BlD0F1eJO9kBrWImdM41Y01Aw0DbGHAkAHmixe', '555-098-7654','EMPLOYEE',true);
  --     ('1985-03-11', 'admin@email.com', 'Admin Admin', '$2a$12$XTN0uUh.qc.SDkNNi54JJu5IXOu/UKQkRmbJF3vLSTJ3JYYcaGBki', '555-098-7654','ADMIN',true);
-- employee password 1111
--  client password123
INSERT INTO CLIENTS (BALANCE, EMAIL, NAME, PASSWORD, ROLE, ACCOUNT_NON_LOCKED)
VALUES (1000.00, 'client1@example.com', 'Medelyn Wright', '$2a$12$mqcItRiGLtNfzi.zZELjEud/ao1fK2MICY3NTPaTYmOuwbocEpEny', 'CUSTOMER', true),
       (1500.50, 'client2@example.com', 'Landon Phillips', '$2a$12$My8jL4vHKxyeHpfnwOQfb.PJo7ImKueHv/3pYx3/Xuf2F.lrQVy2O', 'CUSTOMER', true),
       (800.75, 'client3@example.com', 'Harmony Mason', '$2a$12$w8leNk/F07IvK2f/mAudM.BLAlVZ0OcVsnrQQCty.BLbpwAMOKZDS', 'CUSTOMER',true),
       (1200.25, 'client4@example.com', 'Archer Harper', '$2a$12$dvcFD2KGU7iNq/MssmJ3suw3d2APLmXCIsxYiDCVZNY/E8jYrQkI6','CUSTOMER',true),
       (900.80, 'client5@example.com', 'Kira Jacobs', '$2a$12$HlFpYvIawPveHurnl0dxjOKBRewEmYCiVsEeUL8F0LMIxLkq9L/dG','CUSTOMER',true),
       (1100.60, 'client6@example.com', 'Maximus Kelly', '$2a$12$ljsgEtkO0vfGxMurPHnBbOvpC/QnqJM7hAQBDIJBaIcsTaQbhDEca','CUSTOMER',true),
       (1300.45, 'client7@example.com', 'Sierra Mitchell', '$2a$12$TprXYrrjiEKBA3N7ny3Qmeqh9CBbZALUgU5KVSXdAtMyiPCqWeh3u','CUSTOMER',true),
       (950.30, 'client8@example.com', 'Quinton Saunders', '$2a$12$wisoKApq.3DSWJ3SSObNoeAtdzPwwTuNgqbdUd8Y9zL8buIwuEPVO','CUSTOMER',true),
       (1050.90, 'client9@example.com', 'Amina Clarke', '$2a$12$oMO4kpMMqAjUCH9g8dPzAeuUV.N4AqN.psYQVrJSzX8gfqF3I.lkS','CUSTOMER',true),
       (880.20, 'client10@example.com', 'Bryson Chavez', '$2a$12$BLQpdmDOSEQXnSKStSOLt.LDCH5DdwZDANC/Y8zuwlqjyeLIWHYUG','CUSTOMER',true);

INSERT INTO BOOKS (name, genre, age_group, price, publication_year, author, number_of_pages, characteristics,description, language)
VALUES ('The Hidden Treasure', 'Adventure', 'ADULT', 24.99, '2018-05-15', 'Emily White', 400, 'Mysterious journey','An enthralling adventure of discovery', 'ENGLISH'),
       ('Echoes of Eternity', 'Fantasy', 'TEEN', 16.50, '2011-01-15', 'Daniel Black', 350, 'Magical realms', 'A spellbinding tale of magic and destiny', 'ENGLISH'),
       ('Whispers in the Shadows', 'Mystery', 'ADULT', 29.95, '2018-08-11', 'Sophia Green', 450, 'Intriguing suspense','A gripping mystery that keeps you guessing', 'ENGLISH'),
       ('The Starlight Sonata', 'Romance', 'ADULT', 21.75, '2011-05-15', 'Michael Rose', 320, 'Heartwarming love story','A beautiful journey of love and passion', 'ENGLISH'),
       ('Beyond the Horizon', 'Science Fiction', 'CHILD', 18.99, '2004-05-15', 'Alex Carter', 280,'Interstellar adventure', 'An epic sci-fi adventure beyond the stars', 'ENGLISH'),
       ('Dancing with Shadows', 'Thriller', 'ADULT', 26.50, '2015-05-15', 'Olivia Smith', 380, 'Suspenseful twists','A thrilling tale of danger and intrigue', 'ENGLISH'),
       ('Voices in the Wind', 'Historical Fiction', 'ADULT', 32.00, '2017-05-15', 'William Turner', 500,'Rich historical setting', 'A compelling journey through time', 'ENGLISH'),
       ('Serenade of Souls', 'Fantasy', 'TEEN', 15.99, '2013-05-15', 'Isabella Reed', 330, 'Enchanting realms','A magical fantasy filled with wonder', 'ENGLISH'),
       ('Silent Whispers', 'Mystery', 'ADULT', 27.50, '2021-05-15', 'Benjamin Hall', 420, 'Intricate detective work','A mystery that keeps you on the edge', 'ENGLISH'),
       ('Whirlwind Romance', 'Romance', 'OTHER', 23.25, '2022-05-15', 'Emma Turner', 360, 'Passionate love affair','A romance that sweeps you off your feet', 'ENGLISH'),
-------------------------------
       ('El Susurro de las Sombras', 'Mystery', 'ADULT', 28.50, '2019-02-20', 'Sofía Verde', 460, 'Suspenso intrigante', 'Un misterio que te mantiene adivinando', 'SPANISH'),
       ('La Sonata de la Luz Estelar', 'Romance', 'TEEN', 20.75, '2012-06-10', 'Miguel Rosa', 310, 'Historia de amor conmovedora', 'Un viaje hermoso de amor y pasión', 'SPANISH'),
       ('Más Allá del Horizonte', 'Science Fiction', 'CHILD', 17.99, '2005-07-22', 'Alejandro Carter', 290, 'Aventura interestelar', 'Una aventura épica de ciencia ficción más allá de las estrellas', 'SPANISH'),
       ('Tanz der Schatten', 'Thriller', 'ADULT', 27.00, '2016-03-12', 'Olivia Schmidt', 370, 'Spannende Wendungen', 'Eine packende Geschichte voller Gefahr und Intrigen', 'GERMAN'),
       ('Voix dans le Vent', 'Historical Fiction', 'ADULT', 33.00, '2018-09-05', 'William Turner', 510, 'Cadre historique riche', 'Un voyage captivant à travers le temps', 'FRENCH'),
       ('幻想のセレナーデ', 'Fantasy', 'TEEN', 16.50, '2014-11-18', 'Isabella Reed', 340, '魅惑の世界', '驚きに満ちた魔法のファンタジー', 'JAPANESE'),
       ('Тихі Шепоти', 'Mystery', 'ADULT', 28.75, '2020-01-10', 'Бенжамін Холл', 430, 'Складна детективна робота', 'Містерія, яка тримає у напрузі', 'UKRAINIAN'),
       ('Amour Tourbillonnant', 'Romance', 'OTHER', 24.50, '2023-04-15', 'Emma Turner', 365, 'Affaire amoureuse passionnée', 'Une romance qui vous emporte', 'FRENCH'),
       ('Otro Susurro', 'Mystery', 'TEEN', 22.50, '2021-10-05', 'Lucía Moreno', 410, 'Misterio intrigante', 'Una historia misteriosa que mantiene la tensión', 'SPANISH');


INSERT INTO orders (client_id, employee_id, order_date, price, status)
VALUES
    (1, 1, '2025-11-01 10:30:00', 41.49, 'PROCESSING'),
    (2, 2, '2025-11-02 14:20:00', 29.95, 'PROCESSING'),
    (3, 3, '2025-11-03 09:15:00', 56.49, 'COMPLETED'),

    (4, 4, '2025-11-04 11:10:00', 45.75, 'PROCESSING'),
    (5, 5, '2025-11-05 13:45:00', 72.99, 'COMPLETED');
--    (8, 8, '2025-11-08 10:30:00', 33.25, 'COMPLETED'),
--(6, 6, '2025-11-06 16:20:00', 19.99, 'CANCELLED'),
--    (7, 7, '2025-11-07 09:55:00', 84.50, 'PROCESSING'),
--    (9, 9, '2025-11-09 15:00:00', 58.49, 'PROCESSING'),
--    (10, 10, '2025-11-10 18:40:00', 120.75, 'COMPLETED'),
--    (3, 2, '2025-11-11 12:05:00', 27.99, 'PROCESSING'),
--    (1, 5, '2025-11-12 14:15:00', 66.80, 'COMPLETED'),
--   (2, 7, '2025-11-13 17:45:00', 39.50, 'PROCESSING');

INSERT INTO book_items (order_id, book_id, quantity)
VALUES
    (1, 1, 1),
    (1, 2, 1),
    (2, 3, 1),
    (3, 4, 2),

    (4, 5, 1),
    (4, 12, 1),
    (5, 3, 1);
--    (5, 7, 2),
--    (6, 10, 1),
--    (7, 14, 1),
--    (7, 8, 1),
--    (7, 1, 1),
--    (8, 9, 1),
--    (9, 9, 1),
--    (9, 7, 1),
--    (10, 4, 2),
--    (10, 11, 1),
--    (11, 2, 1),
--    (12, 11, 1),
--    (12, 6, 1),
--    (13, 14, 1),
--    (13, 3, 1);
--