/**
 * Datu basearen sorrera
 */
 -- Urruneko sarbideko rolen sorrera.
CREATE ROLE IF NOT EXISTS 'rol_admin';
CREATE ROLE IF NOT EXISTS 'rol_kudeatzaile';
CREATE ROLE IF NOT EXISTS 'rol_saltzaile';
CREATE USER IF NOT EXISTS 'administraria'@'%' IDENTIFIED BY 'berme0_2026';
CREATE USER IF NOT EXISTS 'kudeatzailea'@'%' IDENTIFIED BY 'berme0_2025';
CREATE USER IF NOT EXISTS 'saltzailea'@'%' IDENTIFIED BY 'berme0_2024';

DROP DATABASE IF EXISTS salmentak_bermeo;
CREATE DATABASE IF NOT EXISTS salmentak_bermeo;
USE salmentak_bermeo;

CREATE TABLE IF NOT EXISTS erabiltzailea (
    idErabiltzailea INT AUTO_INCREMENT PRIMARY KEY,
    erabiltzaileIzena VARCHAR(50) NOT NULL,
    abizena VARCHAR(50) NOT NULL,
    erabiltzailea VARCHAR(50) NOT NULL,
    email VARCHAR(50) NOT NULL UNIQUE,
    pasahitza VARCHAR(255) NOT NULL,
    rola ENUM('administraria', 'kudeatzailea', 'salmenta_erabiltzailea') NOT NULL,
    idAdministraria INT,
    FOREIGN KEY (idAdministraria) REFERENCES erabiltzailea(idErabiltzailea)
);

CREATE TABLE IF NOT EXISTS salmenta (
    idSalmenta INT AUTO_INCREMENT PRIMARY KEY,
    idSaltzailea INT NOT NULL,
    totala DECIMAL(10, 2) NOT NULL,
    data DATE NOT NULL,
    bukatuta BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (idSaltzailea) REFERENCES erabiltzailea(idErabiltzailea)
);

CREATE TABLE IF NOT EXISTS produktua (
    idProduktua VARCHAR(30) PRIMARY KEY,
    produktuIzena VARCHAR(100) NOT NULL,
    deskribapena TEXT,
    prezioa DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL,
    stock_minimoa INT NOT NULL DEFAULT 10,
    mota VARCHAR(50) NOT NULL,
    irudia MEDIUMBLOB NULL,
    irudia_mota VARCHAR(50) NULL,
    CONSTRAINT chk_produktua_prezioa CHECK (prezioa >= 0),
    CONSTRAINT chk_produktua_stock CHECK (stock >= 0),
    CONSTRAINT chk_produktua_stock_min CHECK (stock_minimoa >= 0)
);

CREATE TABLE IF NOT EXISTS saldu_da (
    idProduktua VARCHAR(30) NOT NULL,
    idSalmenta INT NOT NULL,
    kantitatea INT NOT NULL,
    prezioa DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (idProduktua, idSalmenta),
    CONSTRAINT chk_saldu_da_kantitatea CHECK (kantitatea > 0),
    FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE,
    FOREIGN KEY (idSalmenta) REFERENCES salmenta(idSalmenta)
);

CREATE TABLE IF NOT EXISTS kudeatzen_du_produktua (
    idProduktua VARCHAR(30) NOT NULL,
    idKudeatzailea INT NOT NULL,
    PRIMARY KEY (idProduktua, idKudeatzailea),
    FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE,
    FOREIGN KEY (idKudeatzailea) REFERENCES erabiltzailea(idErabiltzailea)
);

CREATE TABLE IF NOT EXISTS stockmugimendua (
    idMugimendua INT AUTO_INCREMENT PRIMARY KEY,
    idProduktua VARCHAR(30) NOT NULL,
    idKudeatzailea INT NOT NULL,
    data DATE NOT NULL,
    kantitatea INT NOT NULL,
    mota ENUM('sartu', 'irten') NOT NULL,
    CONSTRAINT chk_stockmugimendua_kantitatea CHECK (kantitatea > 0),
    FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE,
    FOREIGN KEY (idKudeatzailea) REFERENCES erabiltzailea(idErabiltzailea)
);

CREATE TABLE IF NOT EXISTS erabiltzaile_historikoa (
    idHistorikoaE INT AUTO_INCREMENT PRIMARY KEY,
    idErabiltzailea INT NOT NULL,
    erabiltzaileIzena VARCHAR(50) NOT NULL,
    abizena VARCHAR(50) NOT NULL,
    erabiltzailea VARCHAR(50) NOT NULL,
    email VARCHAR(50) NOT NULL, 
    pasahitza VARCHAR(255) NOT NULL,
    rola ENUM('administraria', 'kudeatzailea', 'salmenta_erabiltzailea') NOT NULL,
    idAdministraria INT, 
    data DATE NOT NULL,
    ordua TIME NOT NULL,
    ekintza ENUM('eguneratu', 'ezabatu') NOT NULL
);

CREATE TABLE IF NOT EXISTS produktu_historikoa (
    idHistorikoaP INT AUTO_INCREMENT PRIMARY KEY,
    idProduktua VARCHAR(30) NOT NULL,
    produktuIzena VARCHAR(100) NOT NULL,
    deskribapena TEXT,
    prezioa DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL,
    stock_minimoa INT NOT NULL,
    mota VARCHAR(50) NOT NULL,
    data DATE NOT NULL,
    ordua TIME NOT NULL,
    ekintza ENUM('eguneratu', 'ezabatu') NOT NULL
);


/**
 * Triggerrak eta Prozedurak
 */

DELIMITER //

CREATE TRIGGER IF NOT EXISTS erabiltzailea_ezabatu
    BEFORE DELETE ON erabiltzailea
    FOR EACH ROW
BEGIN
    INSERT INTO erabiltzaile_historikoa (idErabiltzailea, erabiltzaileIzena, abizena, erabiltzailea, email, pasahitza, rola, idAdministraria, data, ordua, ekintza)
    VALUES (OLD.idErabiltzailea, OLD.erabiltzaileIzena, OLD.abizena, OLD.erabiltzailea, OLD.email, OLD.pasahitza, OLD.rola, OLD.idAdministraria, CURDATE(), CURTIME(), 'ezabatu');
END //

CREATE TRIGGER IF NOT EXISTS erabiltzailea_eguneratu
    BEFORE UPDATE ON erabiltzailea
    FOR EACH ROW
BEGIN
    INSERT INTO erabiltzaile_historikoa (idErabiltzailea, erabiltzaileIzena, abizena, erabiltzailea, email, pasahitza, rola, idAdministraria, data, ordua, ekintza)
    VALUES (OLD.idErabiltzailea, OLD.erabiltzaileIzena, OLD.abizena, OLD.erabiltzailea, OLD.email, OLD.pasahitza, OLD.rola, OLD.idAdministraria, CURDATE(), CURTIME(), 'eguneratu');
END //

CREATE TRIGGER IF NOT EXISTS produktua_ezabatu
    BEFORE DELETE ON produktua
    FOR EACH ROW
BEGIN
    INSERT INTO produktu_historikoa (idProduktua, produktuIzena, deskribapena, prezioa, stock, stock_minimoa, mota, data, ordua, ekintza)
    VALUES (OLD.idProduktua, OLD.produktuIzena, OLD.deskribapena, OLD.prezioa, OLD.stock, OLD.stock_minimoa, OLD.mota, CURDATE(), CURTIME(), 'ezabatu');
END //

CREATE TRIGGER IF NOT EXISTS produktua_eguneratu
    BEFORE UPDATE ON produktua
    FOR EACH ROW
BEGIN
    INSERT INTO produktu_historikoa (idProduktua, produktuIzena, deskribapena, prezioa, stock, stock_minimoa, mota, data, ordua, ekintza)
    VALUES (OLD.idProduktua, OLD.produktuIzena, OLD.deskribapena, OLD.prezioa, OLD.stock, OLD.stock_minimoa, OLD.mota, CURDATE(), CURTIME(), 'eguneratu');
END //

CREATE PROCEDURE inbentario_txostena()
BEGIN
    SELECT 
        p.idProduktua,
        p.produktuIzena, 
        p.deskribapena,
        p.stock, 
        p.mota, 
        e.erabiltzaileIzena AS arduraduna,
        e.email AS kontaktua
    FROM produktua p
    LEFT JOIN kudeatzen_du_produktua kdp ON p.idProduktua = kdp.idProduktua
    LEFT JOIN erabiltzailea e ON kdp.idKudeatzailea = e.idErabiltzailea
    ORDER BY p.stock ASC;
END //

CREATE PROCEDURE resumen_salmentak()
BEGIN
    SELECT 
        p.idProduktua,
        p.produktuIzena,
        p.deskribapena,
        p.mota,
        SUM(sd.kantitatea) AS guztira_saldu_da,
        SUM(sd.kantitatea * sd.prezioa) AS diru_sarrera_totala
    FROM produktua p
    INNER JOIN saldu_da sd ON p.idProduktua = sd.idProduktua
    GROUP BY p.idProduktua, p.produktuIzena, p.deskribapena, p.mota
    ORDER BY guztira_saldu_da DESC;
END //

DELIMITER ;

/**
 * Rolei baimenak esleitu.
 */
GRANT ALL PRIVILEGES ON salmentak_bermeo.* TO 'rol_admin';

GRANT SELECT, INSERT, UPDATE, DELETE ON salmentak_bermeo.saldu_da TO 'rol_kudeatzaile';
GRANT SELECT, INSERT, UPDATE, DELETE ON salmentak_bermeo.produktua TO 'rol_kudeatzaile';
GRANT SELECT, INSERT, UPDATE, DELETE ON salmentak_bermeo.salmenta TO 'rol_kudeatzaile';
GRANT SELECT, INSERT, UPDATE, DELETE ON salmentak_bermeo.stockmugimendua TO 'rol_kudeatzaile';
GRANT SELECT, INSERT, UPDATE, DELETE ON salmentak_bermeo.kudeatzen_du_produktua TO 'rol_kudeatzaile';
GRANT SELECT ON salmentak_bermeo.produktu_historikoa TO 'rol_kudeatzaile';

GRANT SELECT ON salmentak_bermeo.produktua TO 'rol_saltzaile';
GRANT UPDATE (stock) ON salmentak_bermeo.produktua TO 'rol_saltzaile';
GRANT SELECT, INSERT, UPDATE, DELETE ON salmentak_bermeo.salmenta TO 'rol_saltzaile';
GRANT SELECT, INSERT, UPDATE, DELETE ON salmentak_bermeo.saldu_da TO 'rol_saltzaile';
GRANT SELECT ON salmentak_bermeo.produktu_historikoa TO 'rol_saltzaile';
GRANT SELECT, INSERT ON salmentak_bermeo.stockmugimendua TO 'rol_saltzaile';

/**
* Erabiltzaileei rolak esleitu eta lehenetsitako rola ezarri.
*/
GRANT 'rol_admin' TO 'administraria'@'%';
GRANT 'rol_kudeatzaile' TO 'kudeatzailea'@'%';
GRANT 'rol_saltzaile' TO 'saltzailea'@'%';

SET DEFAULT ROLE 'rol_admin' FOR 'administraria'@'%';
SET DEFAULT ROLE 'rol_kudeatzaile' FOR 'kudeatzailea'@'%';
SET DEFAULT ROLE 'rol_saltzaile' FOR 'saltzailea'@'%';

FLUSH PRIVILEGES;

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
