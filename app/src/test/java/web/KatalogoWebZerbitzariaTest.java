package web;

import dao.ProduktuaDAO;
import dao.SalmentaDAO;
import dao.TestDbSetup;
import model.OrgakoLerroa;
import model.ProduktuAukera;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import util.IrudiKudeatzailea;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KatalogoWebZerbitzariaTest {

    @TempDir
    Path tempDir;

    private ProduktuaDAO prodDao;
    private SalmentaDAO salmentaDao;

    @BeforeEach
    void setUp() throws Exception {
        TestDbSetup.initCleanDatabase();
        prodDao = new ProduktuaDAO();
        salmentaDao = new SalmentaDAO();
    }

    @Test
    void irudiKudeatzaileaOptimizazioEtaIkonoaTest() throws Exception {
        BufferedImage src = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = src.createGraphics();
        g2.setColor(new Color(0, 51, 102));
        g2.fillRect(0, 0, 1200, 800);
        g2.dispose();

        File imgFile = tempDir.resolve("bermeo_test.png").toFile();
        ImageIO.write(src, "png", imgFile);

        IrudiKudeatzailea.IrudiDatuak datuak = IrudiKudeatzailea.kargatuEtaOptimizatu(imgFile);
        assertNotNull(datuak);
        assertEquals("image/jpeg", datuak.getMimeType());
        assertTrue(datuak.getBytes().length > 0);

        BufferedImage scaled = ImageIO.read(new ByteArrayInputStream(datuak.getBytes()));
        assertNotNull(scaled);
        assertEquals(900, scaled.getWidth());
        assertEquals(600, scaled.getHeight());

        ImageIcon preview = IrudiKudeatzailea.sortuAurreikuspenIkonoa(datuak.getBytes(), 108, 76);
        assertNotNull(preview);
        assertTrue(preview.getIconWidth() <= 108);
        assertTrue(preview.getIconHeight() <= 76);
    }

    @Test
    void produktuIrudiaBizitzaZikloaDaoTest() throws Exception {
        byte[] sampleImg = sortuPngIrudiaBytes(new Color(2, 132, 199));

        assertTrue(prodDao.gehituProduktua(
                "BE-IMG-1", "Bermeo Irudia", "Argazki probakoa", 15.0, 12, 2, "bestelakoak", sampleImg, "image/png"
        ));

        ProduktuAukera p = prodDao.lortuProduktuaIdtik("BE-IMG-1");
        assertNotNull(p);
        assertTrue(p.isBaduIrudia());

        IrudiKudeatzailea.IrudiDatuak dbImg = prodDao.lortuProduktuIrudia("BE-IMG-1");
        assertNotNull(dbImg);
        assertEquals("image/png", dbImg.getMimeType());
        assertArrayEquals(sampleImg, dbImg.getBytes());

        // Irudia aldatu gabe eguneratzean, lehendik zegoen argazkia mantendu behar da
        assertTrue(prodDao.eguneratuProduktua(
                "BE-IMG-1", "BE-IMG-1", "Bermeo Irudia 2", "Eguneratua", 16.0, 12, 2,
                "bestelakoak", 2, false, null, null
        ));
        IrudiKudeatzailea.IrudiDatuak mantendua = prodDao.lortuProduktuIrudia("BE-IMG-1");
        assertNotNull(mantendua);
        assertArrayEquals(sampleImg, mantendua.getBytes());

        // Irudia kenduta eguneratzean (irudiaAldatuta = true, null), kendu egin behar da
        assertTrue(prodDao.eguneratuProduktua(
                "BE-IMG-1", "BE-IMG-1", "Bermeo Irudia 2", "Eguneratua", 16.0, 12, 2,
                "bestelakoak", 2, true, null, null
        ));
        assertNull(prodDao.lortuProduktuIrudia("BE-IMG-1"));
        assertFalse(prodDao.lortuProduktuaIdtik("BE-IMG-1").isBaduIrudia());
    }

    @Test
    void katalogoWebZerbitzariaApiEtaIrudiakTest() throws Exception {
        byte[] liImg = sortuPngIrudiaBytes(new Color(0, 51, 102));
        assertTrue(prodDao.eguneratuProduktuIrudia("LI-001", liImg, "image/png"));

        int draftId = salmentaDao.gordeItxaronean(null, 3, LocalDate.now().toString(), List.of(
                new OrgakoLerroa("LI-001", "Bermeoko Historia", 18.50, 2)
        ));
        assertTrue(draftId > 0);

        KatalogoWebZerbitzaria server = new KatalogoWebZerbitzaria(0, prodDao);
        server.start();
        try {
            String baseUrl = server.getBaseUrl();
            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> htmlResp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, htmlResp.statusCode());
            assertTrue(htmlResp.body().contains("Bermeoko Udala"));

            HttpResponse<String> cssResp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/styles.css")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, cssResp.statusCode());
            assertTrue(cssResp.headers().firstValue("Content-Type").orElse("").contains("text/css"));

            HttpResponse<String> jsResp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/app.js")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, jsResp.statusCode());
            assertTrue(jsResp.headers().firstValue("Content-Type").orElse("").contains("javascript"));

            HttpResponse<byte[]> logoResp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/assets/logo.jpg")).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray()
            );
            assertEquals(200, logoResp.statusCode());
            assertTrue(logoResp.headers().firstValue("Content-Type").orElse("").contains("image/jpeg"));
            assertTrue(logoResp.body().length > 0);

            HttpResponse<String> apiResp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/productos")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, apiResp.statusCode());
            assertTrue(apiResp.headers().firstValue("Content-Type").orElse("").contains("application/json"));
            String json = apiResp.body();
            assertTrue(json.contains("\"id\":\"LI-001\""), json);
            assertTrue(json.contains("\"hasImage\":true"), json);
            assertTrue(json.contains("\"reserved\":2"), json);
            assertTrue(json.contains("\"available\":13"), json);

            HttpResponse<byte[]> imgResp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/productos/LI-001/imagen")).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray()
            );
            assertEquals(200, imgResp.statusCode());
            assertArrayEquals(liImg, imgResp.body());

            HttpResponse<byte[]> missingImgResp = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/productos/CD-001/imagen")).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray()
            );
            assertEquals(404, missingImgResp.statusCode());
        } finally {
            server.stop();
        }
    }

    private byte[] sortuPngIrudiaBytes(Color color) throws Exception {
        BufferedImage img = new BufferedImage(80, 60, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, 80, 60);
        g.dispose();
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }
}
