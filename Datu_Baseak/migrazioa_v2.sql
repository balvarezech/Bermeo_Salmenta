-- Migrazio scripta: v1 (INT idProduktua) -> v2 (VARCHAR(30) idProduktua + stock >= 0 babesa)
-- Exekutatu MySQL 8.0 datu-base existente batean datuak galdu gabe eguneratzeko.

USE salmentak_bermeo;

SET FOREIGN_KEY_CHECKS = 0;

-- 1. Kendu produktua taulara doazen kanpo-gakoak dinamikoki (izenak kontuan hartu gabe)
DROP PROCEDURE IF EXISTS drop_fk_to_produktua;
DELIMITER //
CREATE PROCEDURE drop_fk_to_produktua()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE v_table VARCHAR(64);
    DECLARE v_constraint VARCHAR(64);
    DECLARE cur CURSOR FOR
        SELECT TABLE_NAME, CONSTRAINT_NAME
        FROM information_schema.KEY_COLUMN_USAGE
        WHERE TABLE_SCHEMA = DATABASE()
          AND REFERENCED_TABLE_NAME = 'produktua'
          AND REFERENCED_COLUMN_NAME = 'idProduktua';
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

    OPEN cur;
    read_loop: LOOP
        FETCH cur INTO v_table, v_constraint;
        IF done THEN
            LEAVE read_loop;
        END IF;
        SET @sql_stmt = CONCAT('ALTER TABLE `', v_table, '` DROP FOREIGN KEY `', v_constraint, '`');
        PREPARE stmt FROM @sql_stmt;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END LOOP;
    CLOSE cur;
END //
DELIMITER ;

CALL drop_fk_to_produktua();
DROP PROCEDURE IF EXISTS drop_fk_to_produktua;

-- 2. Ziurtatu ez dagoela stock negatiborik aurretik
UPDATE produktua SET stock = 0 WHERE stock < 0;
UPDATE produktua SET stock_minimoa = 0 WHERE stock_minimoa < 0;

-- 3. Aldatu zutabe motak INT -> VARCHAR(30) eta ENUM -> VARCHAR(50)
ALTER TABLE produktua
    MODIFY COLUMN idProduktua VARCHAR(30) NOT NULL,
    MODIFY COLUMN produktuIzena VARCHAR(100) NOT NULL,
    MODIFY COLUMN mota VARCHAR(50) NOT NULL;

ALTER TABLE saldu_da
    MODIFY COLUMN idProduktua VARCHAR(30) NOT NULL;

ALTER TABLE kudeatzen_du_produktua
    MODIFY COLUMN idProduktua VARCHAR(30) NOT NULL;

ALTER TABLE stockmugimendua
    MODIFY COLUMN idProduktua VARCHAR(30) NOT NULL;

ALTER TABLE produktu_historikoa
    MODIFY COLUMN idProduktua VARCHAR(30) NOT NULL,
    MODIFY COLUMN produktuIzena VARCHAR(100) NOT NULL,
    MODIFY COLUMN mota VARCHAR(50) NOT NULL;

-- 4. Berrezarri kanpo-gakoak ON UPDATE CASCADE aukerarekin (IDak aldatu ahal izateko)
ALTER TABLE saldu_da
    ADD CONSTRAINT fk_saldu_da_produktua FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE;

ALTER TABLE kudeatzen_du_produktua
    ADD CONSTRAINT fk_kudeatzen_produktua FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE;

ALTER TABLE stockmugimendua
    ADD CONSTRAINT fk_mugimendua_produktua FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE;

-- 5. Gehitu murrizketak (CHECK) stock negatiboa eragozteko
ALTER TABLE produktua
    ADD CONSTRAINT chk_produktua_prezioa CHECK (prezioa >= 0),
    ADD CONSTRAINT chk_produktua_stock CHECK (stock >= 0),
    ADD CONSTRAINT chk_produktua_stock_min CHECK (stock_minimoa >= 0);

ALTER TABLE saldu_da
    ADD CONSTRAINT chk_saldu_da_kantitatea CHECK (kantitatea > 0);

ALTER TABLE stockmugimendua
    ADD CONSTRAINT chk_stockmugimendua_kantitatea CHECK (kantitatea > 0);

-- 6. Eguneratu prozedurak
DROP PROCEDURE IF EXISTS inbentario_txostena;
DROP PROCEDURE IF EXISTS resumen_salmentak;

DELIMITER //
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

-- 7. Baimenak eguneratu rol_saltzaile-rako
GRANT SELECT ON salmentak_bermeo.produktua TO 'rol_saltzaile';
GRANT UPDATE (stock) ON salmentak_bermeo.produktua TO 'rol_saltzaile';
GRANT SELECT, INSERT ON salmentak_bermeo.saldu_da TO 'rol_saltzaile';
GRANT SELECT, INSERT ON salmentak_bermeo.stockmugimendua TO 'rol_saltzaile';

-- 8. Zabaldu pasahitza zutabea hash seguruak (PBKDF2-SHA256) gordetzeko
ALTER TABLE erabiltzailea
    MODIFY COLUMN pasahitza VARCHAR(255) NOT NULL;

ALTER TABLE erabiltzaile_historikoa
    MODIFY COLUMN pasahitza VARCHAR(255) NOT NULL;

SET FOREIGN_KEY_CHECKS = 1;
FLUSH PRIVILEGES;
