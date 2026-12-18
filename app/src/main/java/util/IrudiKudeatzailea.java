package util;

import view.UiTema;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;

/**
 * Produktuen irudiak kargatzeko, eskalatzeko, optimizatzeko eta aurreikuspenak sortzeko laguntzailea.
 */
public final class IrudiKudeatzailea {

    public static final int MAX_DIM = 900;
    public static final long MAX_RAW_BYTES = 10L * 1024L * 1024L;

    private IrudiKudeatzailea() {
    }

    /**
     * Prozesatutako irudi baten byte-ak eta MIME mota biltzen dituen objektua.
     */
    public static final class IrudiDatuak {
        private final byte[] bytes;
        private final String mimeType;

        public IrudiDatuak(byte[] bytes, String mimeType) {
            this.bytes = bytes != null ? bytes.clone() : new byte[0];
            this.mimeType = (mimeType != null && !mimeType.isBlank()) ? mimeType : "image/jpeg";
        }

        public byte[] getBytes() {
            return bytes.clone();
        }

        public String getMimeType() {
            return mimeType;
        }

        public int getTamainaKb() {
            return Math.max(1, (bytes.length + 512) / 1024);
        }
    }

    /**
     * Irudi fitxategi bat irakurtzen du, gehienez 900px-ra eskalatzen du erlazioa mantenduz
     * eta PNG (gardentasunarekin) edo JPEG (0.85 kalitatearekin) formatuan optimizatzen du.
     */
    public static IrudiDatuak kargatuEtaOptimizatu(File fitxategia) throws IOException {
        if (fitxategia == null || !fitxategia.exists() || !fitxategia.isFile()) {
            throw new IOException(I18n.t("art.img.err.invalid"));
        }
        if (fitxategia.length() > MAX_RAW_BYTES) {
            throw new IOException(I18n.t("art.img.err.size"));
        }

        BufferedImage orig = ImageIO.read(fitxategia);
        if (orig == null || orig.getWidth() <= 0 || orig.getHeight() <= 0) {
            throw new IOException(I18n.t("art.img.err.invalid"));
        }

        int origW = orig.getWidth();
        int origH = orig.getHeight();
        double ratio = Math.min(1.0, (double) MAX_DIM / Math.max(origW, origH));
        int newW = Math.max(1, (int) Math.round(origW * ratio));
        int newH = Math.max(1, (int) Math.round(origH * ratio));

        boolean hasAlpha = orig.getColorModel() != null && orig.getColorModel().hasAlpha();
        BufferedImage scaled = new BufferedImage(
                newW, newH, hasAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB
        );
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!hasAlpha) {
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, newW, newH);
        }
        g2.drawImage(orig, 0, 0, newW, newH, null);
        g2.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        if (hasAlpha) {
            ImageIO.write(scaled, "png", baos);
            return new IrudiDatuak(baos.toByteArray(), "image/png");
        }

        if (!idatziJpegKalitatearekin(scaled, baos, 0.85f)) {
            ImageIO.write(scaled, "jpg", baos);
        }
        return new IrudiDatuak(baos.toByteArray(), "image/jpeg");
    }

    private static boolean idatziJpegKalitatearekin(BufferedImage img, ByteArrayOutputStream baos, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            return false;
        }
        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
            }
            writer.write(null, new IIOImage(img, null, null), param);
            ios.flush();
            return true;
        } finally {
            writer.dispose();
        }
    }

    /**
     * Swing paneletan erakusteko miniatura biribildua sortzen du emandako byte array-tik.
     */
    public static ImageIcon sortuAurreikuspenIkonoa(byte[] bytes, int maxW, int maxH) {
        if (bytes == null || bytes.length == 0 || maxW <= 0 || maxH <= 0) {
            return null;
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) {
                return null;
            }
            double ratio = Math.min((double) maxW / img.getWidth(), (double) maxH / img.getHeight());
            int w = Math.max(1, (int) Math.round(img.getWidth() * ratio));
            int h = Math.max(1, (int) Math.round(img.getHeight() * ratio));

            BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = canvas.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));
            g2.drawImage(img, 0, 0, w, h, null);
            g2.dispose();
            return new ImageIcon(canvas);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Irudi fitxategia hautatzeko JFileChooser elkarrizketa irekitzen du.
     */
    public static File aukeratuIrudiFitxategia(Component parent) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(I18n.t("art.img.choose.title"));
        fc.setAcceptAllFileFilterUsed(false);
        fc.setFileFilter(new FileNameExtensionFilter(
                I18n.t("art.img.filter"), "jpg", "jpeg", "png", "gif", "bmp"
        ));
        UiTema.aplikatuLeihoEstiloa(SwingUtilities.getWindowAncestor(parent));
        if (fc.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile();
        }
        return null;
    }
}
