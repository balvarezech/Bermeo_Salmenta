USE salmentak_bermeo;

ALTER TABLE produktua
    ADD COLUMN irudia MEDIUMBLOB NULL,
    ADD COLUMN irudia_mota VARCHAR(50) NULL;
