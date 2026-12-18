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