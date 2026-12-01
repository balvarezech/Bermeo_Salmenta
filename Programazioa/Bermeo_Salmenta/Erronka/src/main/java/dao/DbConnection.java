package dao;

import java.sql.Connection;
import java.sql.SQLException;
import Logger.LoggerHtml;

/**
 * Datu-baserako konexioa kudeatzen duen klasea (Konexioa klaseari delegatzen dio).
 *
 * @author Beñat eta Jon Ander
 * @version 2026/05/01
 */
public class DbConnection {

    /**
     * Datu-basera konektatzen den metodoa.
     *
     * @return konexioa Itzultzen duen Connection objektua, edo null errorea badago.
     */
    public static Connection konexioa() {
        try {
            Connection con = Konexioa.getKonexioa();
            LoggerHtml.logActivity("Datu-basera ondo konektatuta! (DbConnection)");
            return con;
        } catch (SQLException e) {
            System.err.println("ERROREA: Ezin izan da datu-basera konektatu! " + e.getMessage());
            LoggerHtml.logError("Ezin izan da datu-basera konektatu! (DbConnection)", e);
            return null;
        }
    }
}
