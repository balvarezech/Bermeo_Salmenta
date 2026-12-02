package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Erabiltzaileen pasahitzak modu seguruan hash/egiaztatzeko utilitatea
 * (PBKDF2WithHmacSHA256, gatz aleatorioa eta denbora konstanteko konparazioa).
 */
public final class PasahitzaZifratzailea {

    public static final String AURRIZKIA = "$pbkdf2-sha256$";
    private static final String ALGORITMOA = "PBKDF2WithHmacSHA256";
    private static final int ITERAZIOAK = 120_000;
    private static final int GATZ_LUZERA = 16;
    private static final int GAKO_LUZERA_BIT = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasahitzaZifratzailea() {
    }

    /**
     * Pasahitz garbi batetik PBKDF2-SHA256 hash zifratua sortzen du gatz aleatorio batekin.
     */
    public static String zifratu(String pasahitzaGarbia) {
        if (pasahitzaGarbia == null || pasahitzaGarbia.isEmpty()) {
            throw new IllegalArgumentException("Pasahitza ezin da hutsik egon.");
        }

        byte[] gatza = new byte[GATZ_LUZERA];
        RANDOM.nextBytes(gatza);
        byte[] hash = deribatuGakoa(pasahitzaGarbia.toCharArray(), gatza, ITERAZIOAK, GAKO_LUZERA_BIT);

        Base64.Encoder encoder = Base64.getEncoder();
        return AURRIZKIA + ITERAZIOAK + "$" + encoder.encodeToString(gatza) + "$" + encoder.encodeToString(hash);
    }

    /**
     * Balio bat dagoeneko PBKDF2-SHA256 formatuarekin zifratuta dagoen egiaztatzen du.
     */
    public static boolean zifratutaDago(String gordetakoBalioa) {
        if (gordetakoBalioa == null || !gordetakoBalioa.startsWith(AURRIZKIA)) {
            return false;
        }
        String[] zatiak = gordetakoBalioa.split("\\$", -1);
        if (zatiak.length != 5 || !"pbkdf2-sha256".equals(zatiak[1])) {
            return false;
        }
        if (zatiak[2].isEmpty() || zatiak[3].isEmpty() || zatiak[4].isEmpty()) {
            return false;
        }
        try {
            int iter = Integer.parseInt(zatiak[2]);
            return iter >= 1000 && iter <= 2_000_000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Pasahitza dagoeneko zifratuta ez badago zifratzen du (idempotentea).
     */
    public static String zifratuBeharBada(String pasahitza) {
        if (pasahitza == null || pasahitza.isEmpty()) {
            return "";
        }
        if (zifratutaDago(pasahitza)) {
            return pasahitza;
        }
        return zifratu(pasahitza);
    }

    /**
     * Sartutako pasahitza gordetako balioarekin bat datorren egiaztatzen du.
     * Zifratutako hashak eta aurreko bertsioetako testu lauko pasahitz zaharrak onartzen ditu.
     */
    public static boolean egiaztatu(String pasahitzaGarbia, String gordetakoBalioa) {
        if (pasahitzaGarbia == null || gordetakoBalioa == null || gordetakoBalioa.isEmpty()) {
            return false;
        }

        if (zifratutaDago(gordetakoBalioa)) {
            try {
                String[] zatiak = gordetakoBalioa.split("\\$", -1);
                int iterazioak = Integer.parseInt(zatiak[2]);
                if (iterazioak < 1000 || iterazioak > 2_000_000) {
                    return false;
                }
                Base64.Decoder decoder = Base64.getDecoder();
                byte[] gatza = decoder.decode(zatiak[3]);
                byte[] esperoZenHash = decoder.decode(zatiak[4]);
                if (gatza.length == 0 || esperoZenHash.length == 0) {
                    return false;
                }
                byte[] unekoHash = deribatuGakoa(pasahitzaGarbia.toCharArray(), gatza, iterazioak, esperoZenHash.length * 8);
                return MessageDigest.isEqual(esperoZenHash, unekoHash);
            } catch (Exception e) {
                return false;
            }
        }

        // Aurreko bertsioetako testu lauko pasahitz zaharrekin bateragarritasuna
        byte[] sarreraBytes = pasahitzaGarbia.getBytes(StandardCharsets.UTF_8);
        byte[] gordetaBytes = gordetakoBalioa.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(sarreraBytes, gordetaBytes);
    }

    private static byte[] deribatuGakoa(char[] pasahitza, byte[] gatza, int iterazioak, int luzeraBit) {
        PBEKeySpec spec = new PBEKeySpec(pasahitza, gatza, iterazioak, luzeraBit);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMOA);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Ezin izan da pasahitza zifratu: " + e.getMessage(), e);
        } finally {
            spec.clearPassword();
        }
    }
}
