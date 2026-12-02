-- Migrazio scripta: pasahitza zutabea zabaltzea hash seguruak (PBKDF2-SHA256) gordetzeko.
-- Exekutatu behin lehendik dagoen v2 datu-base batean (eragiketa idempotentea).
-- Oharra: erabiltzaileek saioa hastean (edo administratzaileak sartzean), aplikazioak
-- testu lauko pasahitz zaharrak automatikoki migratuko ditu PBKDF2-SHA256 formatura.

USE salmentak_bermeo;

ALTER TABLE erabiltzailea
    MODIFY COLUMN pasahitza VARCHAR(255) NOT NULL;

ALTER TABLE erabiltzaile_historikoa
    MODIFY COLUMN pasahitza VARCHAR(255) NOT NULL;
