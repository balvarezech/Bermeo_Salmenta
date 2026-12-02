package util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasahitzaZifratzaileaTest {

    @Test
    void zifratuEtaEgiaztatuTest() {
        String hash1 = PasahitzaZifratzailea.zifratu("Bermeo2026!");
        String hash2 = PasahitzaZifratzailea.zifratu("Bermeo2026!");

        assertTrue(hash1.startsWith(PasahitzaZifratzailea.AURRIZKIA));
        assertTrue(PasahitzaZifratzailea.zifratutaDago(hash1));
        assertNotEquals(hash1, hash2, "Gatz aleatorioak hash desberdinak sortu behar ditu");

        assertTrue(PasahitzaZifratzailea.egiaztatu("Bermeo2026!", hash1));
        assertTrue(PasahitzaZifratzailea.egiaztatu("Bermeo2026!", hash2));
        assertFalse(PasahitzaZifratzailea.egiaztatu("okerra", hash1));
    }

    @Test
    void zifratuBeharBadaIdempotenteaDaTest() {
        String hasierakoHash = PasahitzaZifratzailea.zifratu("sekretua");
        assertEquals(hasierakoHash, PasahitzaZifratzailea.zifratuBeharBada(hasierakoHash));

        String berria = PasahitzaZifratzailea.zifratuBeharBada("sekretua");
        assertTrue(PasahitzaZifratzailea.zifratutaDago(berria));
        assertTrue(PasahitzaZifratzailea.egiaztatu("sekretua", berria));
        assertEquals("", PasahitzaZifratzailea.zifratuBeharBada(""));
        assertEquals("", PasahitzaZifratzailea.zifratuBeharBada(null));
    }

    @Test
    void legacyEtaBalioBaliogabeakTest() {
        // Testu lauko pasahitz zaharrarekin bateragarritasuna
        assertFalse(PasahitzaZifratzailea.zifratutaDago("1234"));
        assertTrue(PasahitzaZifratzailea.egiaztatu("1234", "1234"));
        assertFalse(PasahitzaZifratzailea.egiaztatu("1235", "1234"));

        // Balio hutsak edo hondatuak
        assertFalse(PasahitzaZifratzailea.egiaztatu(null, "1234"));
        assertFalse(PasahitzaZifratzailea.egiaztatu("1234", null));
        assertFalse(PasahitzaZifratzailea.egiaztatu("1234", ""));
        assertFalse(PasahitzaZifratzailea.egiaztatu("1234", "$pbkdf2-sha256$120000$ez_da_base64!$hondatua"));
        assertFalse(PasahitzaZifratzailea.zifratutaDago("$pbkdf2-sha256$10$salt$hash"));

        // Datu_Baserako_datuak hazi-hashak balioztatu
        assertTrue(PasahitzaZifratzailea.egiaztatu("1234", "$pbkdf2-sha256$120000$PeDQzXPiNQFXpCQ7ErPFrA==$05y+B/vax/Tmuo69SCWoYY4HwbgK8k9ZPEwGsCe+Aes="));
        assertTrue(PasahitzaZifratzailea.egiaztatu("abcd", "$pbkdf2-sha256$120000$lPGmIgDhXEqx0qfJnKNO2Q==$Ee1/kzdYRSZjvFtw0csrtyIXJ6V4DjSwfB4YrMMftsk="));
        assertTrue(PasahitzaZifratzailea.egiaztatu("5678", "$pbkdf2-sha256$120000$QyagoWg7nLQOhAArq91MNQ==$nard+U1gHanZVzT0pILVfdDbxYVfSEqsUcCP7AXcfDo="));
    }
}
