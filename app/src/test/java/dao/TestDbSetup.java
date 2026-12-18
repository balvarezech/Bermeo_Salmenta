package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Testetarako H2 datu-base isolatua (MySQL moduan) sortu eta hasieratzen duen laguntzailea.
 */
public class TestDbSetup {

    public static final String H2_URL = "jdbc:h2:mem:salmentak_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
    public static final String H2_USER = "sa";
    public static final String H2_PASS = "";

    public static void initCleanDatabase() throws Exception {
        Class.forName("org.h2.Driver");
        Konexioa.setCustomJdbcUrl(H2_URL, H2_USER, H2_PASS);

        try (Connection con = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
             Statement st = con.createStatement()) {

            st.execute("DROP ALL OBJECTS");

            st.execute("CREATE TABLE erabiltzailea ("
                    + "idErabiltzailea INT AUTO_INCREMENT PRIMARY KEY,"
                    + "erabiltzaileIzena VARCHAR(50) NOT NULL,"
                    + "abizena VARCHAR(50) NOT NULL,"
                    + "erabiltzailea VARCHAR(50) NOT NULL,"
                    + "email VARCHAR(50) NOT NULL UNIQUE,"
                    + "pasahitza VARCHAR(255) NOT NULL,"
                    + "rola VARCHAR(30) NOT NULL,"
                    + "idAdministraria INT"
                    + ")");

            st.execute("CREATE TABLE salmenta ("
                    + "idSalmenta INT AUTO_INCREMENT PRIMARY KEY,"
                    + "idSaltzailea INT NOT NULL,"
                    + "totala DECIMAL(10, 2) NOT NULL,"
                    + "data DATE NOT NULL,"
                    + "bukatuta BOOLEAN NOT NULL DEFAULT FALSE,"
                    + "FOREIGN KEY (idSaltzailea) REFERENCES erabiltzailea(idErabiltzailea)"
                    + ")");

            st.execute("CREATE TABLE produktua ("
                    + "idProduktua VARCHAR(30) PRIMARY KEY,"
                    + "produktuIzena VARCHAR(100) NOT NULL,"
                    + "deskribapena TEXT,"
                    + "prezioa DECIMAL(10, 2) NOT NULL CHECK (prezioa >= 0),"
                    + "stock INT NOT NULL CHECK (stock >= 0),"
                    + "stock_minimoa INT NOT NULL DEFAULT 10 CHECK (stock_minimoa >= 0),"
                    + "mota VARCHAR(50) NOT NULL,"
                    + "irudia MEDIUMBLOB,"
                    + "irudia_mota VARCHAR(50)"
                    + ")");

            st.execute("CREATE TABLE saldu_da ("
                    + "idProduktua VARCHAR(30) NOT NULL,"
                    + "idSalmenta INT NOT NULL,"
                    + "kantitatea INT NOT NULL CHECK (kantitatea > 0),"
                    + "prezioa DECIMAL(10, 2) NOT NULL,"
                    + "PRIMARY KEY (idProduktua, idSalmenta),"
                    + "FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE,"
                    + "FOREIGN KEY (idSalmenta) REFERENCES salmenta(idSalmenta)"
                    + ")");

            st.execute("CREATE TABLE kudeatzen_du_produktua ("
                    + "idProduktua VARCHAR(30) NOT NULL,"
                    + "idKudeatzailea INT NOT NULL,"
                    + "PRIMARY KEY (idProduktua, idKudeatzailea),"
                    + "FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE,"
                    + "FOREIGN KEY (idKudeatzailea) REFERENCES erabiltzailea(idErabiltzailea)"
                    + ")");

            st.execute("CREATE TABLE stockmugimendua ("
                    + "idMugimendua INT AUTO_INCREMENT PRIMARY KEY,"
                    + "idProduktua VARCHAR(30) NOT NULL,"
                    + "idKudeatzailea INT NOT NULL,"
                    + "data DATE NOT NULL,"
                    + "kantitatea INT NOT NULL CHECK (kantitatea > 0),"
                    + "mota VARCHAR(10) NOT NULL,"
                    + "FOREIGN KEY (idProduktua) REFERENCES produktua(idProduktua) ON UPDATE CASCADE,"
                    + "FOREIGN KEY (idKudeatzailea) REFERENCES erabiltzailea(idErabiltzailea)"
                    + ")");

            st.execute("INSERT INTO erabiltzailea (erabiltzaileIzena, abizena, erabiltzailea, email, pasahitza, rola, idAdministraria) VALUES "
                    + "('Jon', 'Artetxe', 'jartetxe', 'jon@bermeo.eus', '1234', 'administraria', NULL),"
                    + "('Ane', 'Mendizabal', 'amendi', 'ane@bermeo.eus', 'abcd', 'kudeatzailea', 1),"
                    + "('Mikel', 'Goikoetxea', 'mgoiko', 'mikel@bermeo.eus', '5678', 'salmenta_erabiltzailea', 1)");

            st.execute("INSERT INTO produktua (idProduktua, produktuIzena, deskribapena, prezioa, stock, stock_minimoa, mota) VALUES "
                    + "('LI-001', 'Bermeoko Historia', 'Herriko historia liburua', 18.50, 15, 5, 'liburua'),"
                    + "('CD-001', 'Bermeoko Kantak', 'Musika tradizionala', 12.00, 10, 3, 'cd'),"
                    + "('SA-001', 'Arrain Azoka Sarrera', 'Sarrera orokorra', 5.00, 100, 20, 'sarrera'),"
                    + "('KO-001', 'Hegaluzea kontserban', 'Oliba oliotan', 12.50, 8, 10, 'kontserba')");
        }
    }
}
