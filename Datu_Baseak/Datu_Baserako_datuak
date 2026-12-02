USE salmentak_bermeo;

-- 1. ERABILTZAILEAK (PBKDF2-SHA256 bidez zifratutako pasahitzak)
-- Garapen-kredentzialak: jartetxe / 1234 | amendi / abcd | mgoiko / 5678
-- Administrari nagusia
INSERT INTO erabiltzailea (erabiltzaileIzena, abizena, erabiltzailea, email, pasahitza, rola, idAdministraria) 
VALUES ('Jon', 'Artetxe', 'jartetxe', 'jon@bermeo.eus', '$pbkdf2-sha256$120000$PeDQzXPiNQFXpCQ7ErPFrA==$05y+B/vax/Tmuo69SCWoYY4HwbgK8k9ZPEwGsCe+Aes=', 'administraria', NULL);

-- Erabiltzaileak
INSERT INTO erabiltzailea (erabiltzaileIzena, abizena, erabiltzailea, email, pasahitza, rola, idAdministraria) 
VALUES 
('Ane', 'Mendizabal', 'amendi', 'ane@bermeo.eus', '$pbkdf2-sha256$120000$lPGmIgDhXEqx0qfJnKNO2Q==$Ee1/kzdYRSZjvFtw0csrtyIXJ6V4DjSwfB4YrMMftsk=', 'kudeatzailea', 1),
('Mikel', 'Goikoetxea', 'mgoiko', 'mikel@bermeo.eus', '$pbkdf2-sha256$120000$QyagoWg7nLQOhAArq91MNQ==$nard+U1gHanZVzT0pILVfdDbxYVfSEqsUcCP7AXcfDo=', 'salmenta_erabiltzailea', 1);

-- 2. PRODUKTUAK (ID pertsonalizatuak aurrizkiekin: LI, CD, SA, KO, AR)
INSERT INTO produktua (idProduktua, produktuIzena, deskribapena, prezioa, stock, stock_minimoa, mota) 
VALUES 
('LI-001', 'Bermeoko Historia', 'Bermeoko herriaren historia eta ondarea biltzen duen liburua', 18.50, 40, 5, 'liburua'),
('CD-001', 'Bermeoko Kantak CD', 'Bermeoko abesti tradizionalen bilduma musikala', 12.00, 35, 5, 'cd'),
('SA-001', 'Arrain Azoka Sarrera', 'Sarrera orokorra Arrain Azokarako', 5.00, 500, 50, 'sarrera'),
('KO-001', 'Hegaluzea kontserban', 'Bermeoko hegaluze hoberena, oliba oliotan', 12.50, 100, 20, 'kontserba'),
('KO-002', 'Sardina lata', 'Sardina zaharrak tomatearekin', 3.25, 200, 30, 'kontserba'),
('AR-001', 'Bermeo Kamiseta', 'Kotoi organikoko kamiseta urdina', 19.99, 50, 10, 'arropa');

-- 3. SALMENTAK
INSERT INTO salmenta (idSaltzailea, totala, data, bukatuta) 
VALUES 
(3, 25.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), TRUE),
(3, 58.48, DATE_SUB(CURDATE(), INTERVAL 1 DAY), TRUE),
(3, 17.00, CURDATE(), TRUE);

-- 4. SALDU_DA
INSERT INTO saldu_da (idProduktua, idSalmenta, kantitatea, prezioa) 
VALUES 
('KO-001', 1, 2, 12.50), 
('AR-001', 2, 2, 19.99),
('LI-001', 2, 1, 18.50),
('CD-001', 3, 1, 12.00),
('SA-001', 3, 1, 5.00);

-- 5. KUDEATZEN_DU_PRODUKTUA
INSERT INTO kudeatzen_du_produktua (idProduktua, idKudeatzailea) 
VALUES 
('LI-001', 2),
('CD-001', 2),
('SA-001', 2),
('KO-001', 2),
('AR-001', 2);

-- 6. STOCKMUGIMENDUA
INSERT INTO stockmugimendua (idProduktua, idKudeatzailea, data, kantitatea, mota) 
VALUES 
('KO-001', 2, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 50, 'sartu'),
('AR-001', 2, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 10, 'sartu'),
('LI-001', 2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 40, 'sartu'),
('KO-001', 2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 2, 'irten');

-- 7. HISTORIKOAK
INSERT INTO erabiltzaile_historikoa (idErabiltzailea, erabiltzaileIzena, abizena, erabiltzailea, email, pasahitza, rola, idAdministraria, data, ordua, ekintza)
VALUES (99, 'Zahar', 'Abizena', 'zaharra', 'zahar@test.com', '***', 'salmenta_erabiltzailea', 1, '2026-01-01', '10:00:00', 'ezabatu');

INSERT INTO produktu_historikoa (idProduktua, produktuIzena, deskribapena, prezioa, stock, stock_minimoa, mota, data, ordua, ekintza)
VALUES ('BE-000', 'Produktu Zaharra', 'Deskribapen zaharra', 1.00, 0, 5, 'bestelakoak', '2026-02-15', '12:30:00', 'eguneratu');
