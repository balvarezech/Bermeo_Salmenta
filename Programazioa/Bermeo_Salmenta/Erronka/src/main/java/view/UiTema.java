package view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.util.Comparator;
import java.util.Locale;

/**
 * Aplikazio osoko estilo bateratuak, gai argia/iluna, ikono bektorialak, logo karga eta taula/txartel laguntzaileak.
 */
public class UiTema {

    public static final Color NAVY = new Color(0, 51, 102);
    public static final Color NAVY_HOVER = new Color(0, 68, 136);
    public static final Color SLATE_DARK = new Color(15, 23, 42);
    public static final Color SLATE_HOVER = new Color(30, 41, 59);
    public static final Color SIDEBAR_ACTIVE = new Color(30, 58, 95);
    public static final Color SLATE_MUTED = new Color(148, 163, 184);
    public static final Color SKY = new Color(2, 132, 199);
    public static final Color SKY_BRIGHT = new Color(56, 189, 248);
    public static final Color SKY_SOFT = new Color(224, 242, 254);
    public static final Color BG_APP = new Color(241, 245, 249);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color EMERALD = new Color(16, 185, 129);
    public static final Color EMERALD_DARK = new Color(22, 163, 74);
    public static final Color EMERALD_SOFT = new Color(220, 252, 231);
    public static final Color AMBER = new Color(245, 158, 11);
    public static final Color AMBER_SOFT = new Color(254, 243, 199);
    public static final Color AMBER_TEXT = new Color(180, 83, 9);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_SOFT = new Color(254, 226, 226);
    public static final Color ZEBRA_ROW = new Color(248, 250, 252);
    public static final Color SURFACE_MUTED = new Color(248, 250, 252);
    public static final Color SELECTION_BG = new Color(219, 234, 254);
    public static final Color BTN_SECONDARY = new Color(71, 85, 105);
    public static final Color BTN_NEUTRAL = new Color(100, 116, 139);

    private static volatile boolean moduIluna = false;

    public static boolean isModuIluna() {
        return moduIluna;
    }

    /**
     * Modu argia edo iluna (FlatLightLaf / FlatDarkLaf) aplikatzen du UIManager ezarpenekin batera.
     */
    public static void aplikatuGaia(boolean iluna) {
        moduIluna = iluna;
        try {
            if (iluna) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("Component.innerFocusWidth", 0);
            UIManager.put("Component.focusColor", iluna ? SKY_BRIGHT : SKY);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            UIManager.put("TabbedPane.selectedBackground", bgCard());
            UIManager.put("TabbedPane.underlineColor", iluna ? SKY_BRIGHT : SKY);
            UIManager.put("TabbedPane.hoverColor", zebraRow());
            UIManager.put("ToolTip.background", iluna ? new Color(15, 23, 42) : SLATE_DARK);
            UIManager.put("ToolTip.foreground", Color.WHITE);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("TableHeader.background", tableHeaderBg());
            UIManager.put("TableHeader.foreground", Color.WHITE);
            UIManager.put("OptionPane.background", bgCard());
            UIManager.put("Panel.background", bgApp());
            FlatLaf.updateUI();
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }

    // --- Gai dinamikoaren kolore-getterrak ---
    public static Color bgApp() { return moduIluna ? new Color(15, 23, 42) : BG_APP; }
    public static Color bgCard() { return moduIluna ? new Color(30, 41, 59) : Color.WHITE; }
    public static Color bgHeader() { return moduIluna ? new Color(30, 41, 59) : Color.WHITE; }
    public static Color surfaceMuted() { return moduIluna ? new Color(39, 52, 73) : SURFACE_MUTED; }
    public static Color bgReadOnlyField() { return moduIluna ? new Color(51, 65, 85) : new Color(226, 232, 240); }
    public static Color borderLight() { return moduIluna ? new Color(51, 65, 85) : BORDER_LIGHT; }
    public static Color textPrimary() { return moduIluna ? new Color(241, 245, 249) : TEXT_DARK; }
    public static Color textHeading() { return moduIluna ? new Color(125, 211, 252) : NAVY; }
    public static Color textMuted() { return moduIluna ? new Color(148, 163, 184) : TEXT_MUTED; }
    public static Color zebraRow() { return moduIluna ? new Color(36, 49, 68) : ZEBRA_ROW; }
    public static Color selectionBg() { return moduIluna ? new Color(30, 58, 95) : SELECTION_BG; }
    public static Color selectionFg() { return moduIluna ? new Color(248, 250, 252) : SLATE_DARK; }
    public static Color tableHeaderBg() { return moduIluna ? new Color(11, 21, 38) : NAVY; }
    public static Color sidebarBg() { return moduIluna ? new Color(9, 15, 28) : SLATE_DARK; }
    public static Color sidebarHover() { return moduIluna ? new Color(22, 32, 51) : SLATE_HOVER; }
    public static Color primaryActionBg() { return moduIluna ? SKY : NAVY; }

    public static Color emeraldSoft() { return moduIluna ? new Color(20, 83, 45) : EMERALD_SOFT; }
    public static Color emeraldText() { return moduIluna ? new Color(74, 222, 128) : EMERALD_DARK; }
    public static Color amberSoft() { return moduIluna ? new Color(120, 53, 15) : AMBER_SOFT; }
    public static Color amberText() { return moduIluna ? new Color(252, 211, 77) : AMBER_TEXT; }
    public static Color dangerSoft() { return moduIluna ? new Color(127, 29, 29) : DANGER_SOFT; }
    public static Color dangerText() { return moduIluna ? new Color(252, 165, 165) : DANGER; }
    public static Color skySoft() { return moduIluna ? new Color(12, 74, 110) : SKY_SOFT; }
    public static Color skyText() { return moduIluna ? new Color(125, 211, 252) : NAVY; }

    public enum Ikonoa {
        HASIERA,
        GEHITU,
        EDITATU,
        BILATU,
        MUGIMENDUAK,
        MUGIMENDU_BERRIA,
        TXOSTENAK,
        ERABILTZAILEAK,
        SALMENTA,
        IRTEN,
        EGUNERATU,
        EGUTEGIA,
        EXCEL,
        PDF,
        INPRIMATU,
        GARBITU,
        KONTUZ,
        ONDO,
        ITZULI,
        EZARPENAK,
        KENDU,
        GAIA_ILUNA,
        GAIA_ARGIA,
        HIZKUNTZA,
        PROFILA,
        ITXARONEAN,
        GRAFIKOA
    }

    /**
     * Bermeoko Udalaren logoa kargatzen du classpath-etik (JAR barrutik) edo diskotik.
     */
    public static ImageIcon kargatuLogoa(int maxWidth, int maxHeight) {
        try {
            URL res = UiTema.class.getResource("/img/bermeo_logo.jpg");
            ImageIcon original = null;
            if (res != null) {
                original = new ImageIcon(res);
            } else {
                String[] fallbackPaths = {
                        "src/main/resources/img/bermeo_logo.jpg",
                        "src/img/bermeo_logo.jpg",
                        "img/bermeo_logo.jpg"
                };
                for (String p : fallbackPaths) {
                    File f = new File(p);
                    if (f.exists()) {
                        original = new ImageIcon(f.getAbsolutePath());
                        break;
                    }
                }
            }
            if (original != null && original.getIconWidth() > 0) {
                Image img = original.getImage().getScaledInstance(maxWidth, maxHeight, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * Modu ilunean JPEG logo zuriak inguru garbia izan dezan kaxa biribildu leun batean biltzen du.
     */
    public static JComponent bilduLogoa(JLabel lblLogo) {
        if (!moduIluna || lblLogo == null || lblLogo.getIcon() == null) {
            return lblLogo;
        }
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        wrap.setOpaque(false);
        wrap.add(lblLogo);
        return wrap;
    }

    /**
     * Sistema osoan garbi marrazten den ikono bektorial bat sortzen du (Java2D).
     */
    public static Icon sortuIkonoa(Ikonoa mota, int tamaina, Color kolorea) {
        final int size = Math.max(12, tamaina);
        final Color fg = kolorea != null ? kolorea : textPrimary();
        final Ikonoa iconType = mota != null ? mota : Ikonoa.ONDO;

        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                float s = size / 16f;
                g2.setColor(fg);
                g2.setStroke(new BasicStroke(Math.max(1.35f, 1.55f * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (iconType) {
                    case HASIERA: {
                        GeneralPath roof = new GeneralPath();
                        roof.moveTo(2 * s, 8 * s);
                        roof.lineTo(8 * s, 2.5f * s);
                        roof.lineTo(14 * s, 8 * s);
                        g2.draw(roof);
                        GeneralPath body = new GeneralPath();
                        body.moveTo(4 * s, 7 * s);
                        body.lineTo(4 * s, 13.5f * s);
                        body.lineTo(12 * s, 13.5f * s);
                        body.lineTo(12 * s, 7 * s);
                        g2.draw(body);
                        g2.draw(new RoundRectangle2D.Float(6.7f * s, 9.5f * s, 2.6f * s, 4 * s, 0.8f * s, 0.8f * s));
                        break;
                    }
                    case GEHITU: {
                        g2.draw(new Line2D.Float(8 * s, 3 * s, 8 * s, 13 * s));
                        g2.draw(new Line2D.Float(3 * s, 8 * s, 13 * s, 8 * s));
                        break;
                    }
                    case KENDU: {
                        g2.draw(new Line2D.Float(3.5f * s, 8 * s, 12.5f * s, 8 * s));
                        break;
                    }
                    case EDITATU: {
                        GeneralPath pen = new GeneralPath();
                        pen.moveTo(10.5f * s, 2.5f * s);
                        pen.lineTo(13.5f * s, 5.5f * s);
                        pen.lineTo(6 * s, 13 * s);
                        pen.lineTo(2.5f * s, 13.5f * s);
                        pen.lineTo(3 * s, 10 * s);
                        pen.closePath();
                        g2.draw(pen);
                        g2.draw(new Line2D.Float(9 * s, 4 * s, 12 * s, 7 * s));
                        break;
                    }
                    case BILATU: {
                        g2.draw(new Ellipse2D.Float(2.5f * s, 2.5f * s, 8.2f * s, 8.2f * s));
                        g2.draw(new Line2D.Float(9.5f * s, 9.5f * s, 13.5f * s, 13.5f * s));
                        break;
                    }
                    case MUGIMENDUAK: {
                        g2.draw(new Line2D.Float(3 * s, 5.5f * s, 13 * s, 5.5f * s));
                        g2.draw(new Line2D.Float(10.2f * s, 3 * s, 13 * s, 5.5f * s));
                        g2.draw(new Line2D.Float(10.2f * s, 8 * s, 13 * s, 5.5f * s));
                        g2.draw(new Line2D.Float(13 * s, 11 * s, 3 * s, 11 * s));
                        g2.draw(new Line2D.Float(5.8f * s, 8.5f * s, 3 * s, 11 * s));
                        g2.draw(new Line2D.Float(5.8f * s, 13.5f * s, 3 * s, 11 * s));
                        break;
                    }
                    case MUGIMENDU_BERRIA: {
                        g2.draw(new RoundRectangle2D.Float(2.5f * s, 4.5f * s, 8.5f * s, 9 * s, 1.5f * s, 1.5f * s));
                        g2.draw(new Line2D.Float(2.5f * s, 7.5f * s, 11 * s, 7.5f * s));
                        g2.draw(new Line2D.Float(12.5f * s, 2.5f * s, 12.5f * s, 6.5f * s));
                        g2.draw(new Line2D.Float(10.5f * s, 4.5f * s, 14.5f * s, 4.5f * s));
                        break;
                    }
                    case TXOSTENAK: {
                        g2.draw(new RoundRectangle2D.Float(3 * s, 2 * s, 10 * s, 12 * s, 1.6f * s, 1.6f * s));
                        g2.draw(new Line2D.Float(5.5f * s, 5.5f * s, 10.5f * s, 5.5f * s));
                        g2.draw(new Line2D.Float(5.5f * s, 8.2f * s, 10.5f * s, 8.2f * s));
                        g2.draw(new Line2D.Float(5.5f * s, 10.9f * s, 8.8f * s, 10.9f * s));
                        break;
                    }
                    case ERABILTZAILEAK:
                    case PROFILA: {
                        g2.draw(new Ellipse2D.Float(5.3f * s, 2.5f * s, 5.4f * s, 5.4f * s));
                        g2.draw(new Arc2D.Float(2.5f * s, 9 * s, 11 * s, 7 * s, 15, 150, Arc2D.OPEN));
                        break;
                    }
                    case SALMENTA: {
                        GeneralPath cart = new GeneralPath();
                        cart.moveTo(1.8f * s, 3 * s);
                        cart.lineTo(3.8f * s, 3 * s);
                        cart.lineTo(5.3f * s, 10 * s);
                        cart.lineTo(12.8f * s, 10 * s);
                        cart.lineTo(14.2f * s, 5 * s);
                        cart.lineTo(4.4f * s, 5 * s);
                        g2.draw(cart);
                        g2.fill(new Ellipse2D.Float(5.3f * s, 11.7f * s, 2 * s, 2 * s));
                        g2.fill(new Ellipse2D.Float(11.2f * s, 11.7f * s, 2 * s, 2 * s));
                        break;
                    }
                    case IRTEN: {
                        GeneralPath door = new GeneralPath();
                        door.moveTo(8 * s, 2.5f * s);
                        door.lineTo(3 * s, 2.5f * s);
                        door.lineTo(3 * s, 13.5f * s);
                        door.lineTo(8 * s, 13.5f * s);
                        g2.draw(door);
                        g2.draw(new Line2D.Float(6.5f * s, 8 * s, 13.5f * s, 8 * s));
                        g2.draw(new Line2D.Float(10.8f * s, 5.3f * s, 13.5f * s, 8 * s));
                        g2.draw(new Line2D.Float(10.8f * s, 10.7f * s, 13.5f * s, 8 * s));
                        break;
                    }
                    case EGUNERATU: {
                        g2.draw(new Arc2D.Float(2.8f * s, 2.8f * s, 10.4f * s, 10.4f * s, 35, 280, Arc2D.OPEN));
                        g2.draw(new Line2D.Float(10.5f * s, 2.8f * s, 13.2f * s, 4.5f * s));
                        g2.draw(new Line2D.Float(13.2f * s, 4.5f * s, 10.6f * s, 6.2f * s));
                        break;
                    }
                    case EGUTEGIA: {
                        g2.draw(new RoundRectangle2D.Float(2.2f * s, 3.3f * s, 11.6f * s, 10.5f * s, 1.5f * s, 1.5f * s));
                        g2.draw(new Line2D.Float(2.2f * s, 6.6f * s, 13.8f * s, 6.6f * s));
                        g2.draw(new Line2D.Float(5.2f * s, 2 * s, 5.2f * s, 4.5f * s));
                        g2.draw(new Line2D.Float(10.8f * s, 2 * s, 10.8f * s, 4.5f * s));
                        g2.fill(new Ellipse2D.Float(5 * s, 8.8f * s, 1.6f * s, 1.6f * s));
                        g2.fill(new Ellipse2D.Float(9.4f * s, 8.8f * s, 1.6f * s, 1.6f * s));
                        break;
                    }
                    case EXCEL: {
                        g2.draw(new RoundRectangle2D.Float(2.5f * s, 2.5f * s, 11 * s, 11 * s, 1.5f * s, 1.5f * s));
                        g2.draw(new Line2D.Float(2.5f * s, 6 * s, 13.5f * s, 6 * s));
                        g2.draw(new Line2D.Float(2.5f * s, 9.8f * s, 13.5f * s, 9.8f * s));
                        g2.draw(new Line2D.Float(7.5f * s, 2.5f * s, 7.5f * s, 13.5f * s));
                        break;
                    }
                    case PDF: {
                        GeneralPath doc = new GeneralPath();
                        doc.moveTo(3 * s, 2 * s);
                        doc.lineTo(10 * s, 2 * s);
                        doc.lineTo(13 * s, 5 * s);
                        doc.lineTo(13 * s, 14 * s);
                        doc.lineTo(3 * s, 14 * s);
                        doc.closePath();
                        g2.draw(doc);
                        g2.draw(new Line2D.Float(5.2f * s, 8 * s, 10.8f * s, 8 * s));
                        g2.draw(new Line2D.Float(5.2f * s, 11 * s, 10.8f * s, 11 * s));
                        break;
                    }
                    case INPRIMATU: {
                        g2.draw(new RoundRectangle2D.Float(4.2f * s, 2 * s, 7.6f * s, 3.2f * s, 0.8f * s, 0.8f * s));
                        g2.draw(new RoundRectangle2D.Float(2.2f * s, 5.2f * s, 11.6f * s, 5.2f * s, 1.4f * s, 1.4f * s));
                        g2.draw(new RoundRectangle2D.Float(4.4f * s, 9.2f * s, 7.2f * s, 4.6f * s, 0.8f * s, 0.8f * s));
                        break;
                    }
                    case GARBITU: {
                        g2.draw(new Line2D.Float(3.5f * s, 3.5f * s, 12.5f * s, 12.5f * s));
                        g2.draw(new Line2D.Float(12.5f * s, 3.5f * s, 3.5f * s, 12.5f * s));
                        break;
                    }
                    case KONTUZ: {
                        GeneralPath tri = new GeneralPath();
                        tri.moveTo(8 * s, 2.2f * s);
                        tri.lineTo(14 * s, 13.2f * s);
                        tri.lineTo(2 * s, 13.2f * s);
                        tri.closePath();
                        g2.draw(tri);
                        g2.draw(new Line2D.Float(8 * s, 6.2f * s, 8 * s, 9.5f * s));
                        g2.fill(new Ellipse2D.Float(7.15f * s, 10.7f * s, 1.7f * s, 1.7f * s));
                        break;
                    }
                    case ONDO: {
                        GeneralPath chk = new GeneralPath();
                        chk.moveTo(3 * s, 8.2f * s);
                        chk.lineTo(6.5f * s, 11.8f * s);
                        chk.lineTo(13 * s, 4.2f * s);
                        g2.draw(chk);
                        break;
                    }
                    case ITZULI: {
                        g2.draw(new Line2D.Float(13 * s, 8 * s, 3.2f * s, 8 * s));
                        g2.draw(new Line2D.Float(6.8f * s, 4.4f * s, 3.2f * s, 8 * s));
                        g2.draw(new Line2D.Float(6.8f * s, 11.6f * s, 3.2f * s, 8 * s));
                        break;
                    }
                    case EZARPENAK: {
                        g2.draw(new Ellipse2D.Float(5.2f * s, 5.2f * s, 5.6f * s, 5.6f * s));
                        for (int i = 0; i < 8; i++) {
                            double angle = i * Math.PI / 4.0;
                            float x1 = (float) (8 * s + Math.cos(angle) * 4.4f * s);
                            float y1 = (float) (8 * s + Math.sin(angle) * 4.4f * s);
                            float x2 = (float) (8 * s + Math.cos(angle) * 6.4f * s);
                            float y2 = (float) (8 * s + Math.sin(angle) * 6.4f * s);
                            g2.draw(new Line2D.Float(x1, y1, x2, y2));
                        }
                        break;
                    }
                    case GAIA_ILUNA: {
                        Area moon = new Area(new Ellipse2D.Float(2.5f * s, 2.5f * s, 10.8f * s, 10.8f * s));
                        moon.subtract(new Area(new Ellipse2D.Float(6.4f * s, 1.5f * s, 9.6f * s, 9.6f * s)));
                        g2.fill(moon);
                        break;
                    }
                    case GAIA_ARGIA: {
                        g2.draw(new Ellipse2D.Float(5.2f * s, 5.2f * s, 5.6f * s, 5.6f * s));
                        for (int i = 0; i < 8; i++) {
                            double angle = i * Math.PI / 4.0;
                            float x1 = (float) (8 * s + Math.cos(angle) * 4.7f * s);
                            float y1 = (float) (8 * s + Math.sin(angle) * 4.7f * s);
                            float x2 = (float) (8 * s + Math.cos(angle) * 6.4f * s);
                            float y2 = (float) (8 * s + Math.sin(angle) * 6.4f * s);
                            g2.draw(new Line2D.Float(x1, y1, x2, y2));
                        }
                        break;
                    }
                    case HIZKUNTZA: {
                        g2.draw(new Ellipse2D.Float(2.2f * s, 2.2f * s, 11.6f * s, 11.6f * s));
                        g2.draw(new Ellipse2D.Float(5.6f * s, 2.2f * s, 4.8f * s, 11.6f * s));
                        g2.draw(new Line2D.Float(2.4f * s, 8 * s, 13.6f * s, 8 * s));
                        break;
                    }
                    case ITXARONEAN: {
                        g2.draw(new Ellipse2D.Float(2.2f * s, 2.2f * s, 11.6f * s, 11.6f * s));
                        g2.draw(new Line2D.Float(8 * s, 4.6f * s, 8 * s, 8.2f * s));
                        g2.draw(new Line2D.Float(8 * s, 8.2f * s, 10.8f * s, 9.8f * s));
                        break;
                    }
                    case GRAFIKOA: {
                        g2.draw(new Line2D.Float(2.5f * s, 13 * s, 13.5f * s, 13 * s));
                        g2.fill(new RoundRectangle2D.Float(3.5f * s, 8 * s, 2.2f * s, 4.2f * s, 0.8f * s, 0.8f * s));
                        g2.fill(new RoundRectangle2D.Float(6.9f * s, 5 * s, 2.2f * s, 7.2f * s, 0.8f * s, 0.8f * s));
                        g2.fill(new RoundRectangle2D.Float(10.3f * s, 3 * s, 2.2f * s, 9.2f * s, 0.8f * s, 0.8f * s));
                        break;
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /**
     * Testu eremuei itxura modernoa, placeholder testua eta garbitzeko botoia aplikatzen dizkie.
     */
    public static void estiloaEmanTestuEremuari(JTextField field, String placeholder, boolean showClear) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(textPrimary());
        field.setBackground(bgCard());
        Dimension pref = field.getPreferredSize();
        if (pref.height < 36) {
            field.setPreferredSize(new Dimension(pref.width, 36));
        }
        Dimension min = field.getMinimumSize();
        if (min.height < 36) {
            field.setMinimumSize(new Dimension(min.width, 36));
        }
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_PADDING, new Insets(2, 8, 2, 8));
        if (placeholder != null && !placeholder.isEmpty()) {
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, showClear);
    }

    /**
     * Bilatzaile eremuei luparen ikonoa, placeholder-a eta garbitzeko botoia gehitzen dizkie.
     */
    public static void estiloaEmanBilatzaileari(JTextField field, String placeholder) {
        estiloaEmanTestuEremuari(field, placeholder, true);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                sortuIkonoa(Ikonoa.BILATU, 15, textMuted()));
    }

    /**
     * Pasahitz eremuei placeholder-a eta ikusteko botoia (begia) gehitzen dizkie.
     */
    public static void estiloaEmanPasahitzari(JPasswordField field, String placeholder) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(textPrimary());
        field.setBackground(bgCard());
        Dimension pref = field.getPreferredSize();
        if (pref.height < 36) {
            field.setPreferredSize(new Dimension(pref.width, 36));
        }
        Dimension min = field.getMinimumSize();
        if (min.height < 36) {
            field.setMinimumSize(new Dimension(min.width, 36));
        }
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_PADDING, new Insets(2, 8, 2, 8));
        if (placeholder != null && !placeholder.isEmpty()) {
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        field.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
    }

    /**
     * Konbo kutxei itxura eta altuera bateratua ematen die.
     */
    public static void estiloaEmanComboari(JComboBox<?> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(bgCard());
        cb.setForeground(textPrimary());
        Dimension pref = cb.getPreferredSize();
        if (pref.height < 36) {
            cb.setPreferredSize(new Dimension(pref.width, 36));
        }
    }

    /**
     * Taula bateratu eta moderno bat konfiguratzen du: goiburu iluna testu zuriarekin,
     * zebra errenkadak, zenbakizko ordenazio zuzena zutabeka eta stock/mugimendu semaforoa.
     */
    public static void estiloaEmanTaulari(JTable taula, int stockColIndex, int stockMinColIndex, int motaMugimenduColIndex) {
        taula.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        taula.setRowHeight(36);
        taula.setForeground(textPrimary());
        taula.setBackground(bgCard());
        taula.setSelectionBackground(selectionBg());
        taula.setSelectionForeground(selectionFg());
        taula.setGridColor(borderLight());
        taula.setShowHorizontalLines(true);
        taula.setShowVerticalLines(false);
        taula.setIntercellSpacing(new Dimension(8, 1));
        taula.setFillsViewportHeight(true);
        taula.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableModel model = taula.getModel();
        if (model != null) {
            TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
            Comparator<Object> comp = sortuBalioKonparatzailea();
            for (int c = 0; c < model.getColumnCount(); c++) {
                sorter.setComparator(c, comp);
            }
            taula.setRowSorter(sorter);
        } else {
            taula.setAutoCreateRowSorter(true);
        }

        Color headerBg = tableHeaderBg();
        JTableHeader header = taula.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(headerBg);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(headerBg);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerRenderer.setBorder(new EmptyBorder(0, 10, 0, 10));
        header.setDefaultRenderer(headerRenderer);

        taula.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                int modelCol = table.convertColumnIndexToModel(column);
                String colName = table.getColumnName(column);
                String colLower = colName != null ? colName.toLowerCase(Locale.ROOT) : "";

                if (colLower.contains("€") || colLower.contains("prezioa") || colLower.contains("precio")
                        || colLower.contains("subtotal") || colLower.contains("total")
                        || colLower.contains("kantitatea") || colLower.contains("cantidad")
                        || colLower.equals("kant.") || colLower.equals("cant.")) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (colLower.equals("stock")
                        || colLower.equals("st.min") || colLower.equals("st. min")
                        || colLower.equals("st.mín") || colLower.equals("st. mín")
                        || colLower.equals("minimoa") || colLower.equals("mínimo")
                        || colLower.equals("id salmenta") || colLower.equals("id venta")
                        || colLower.equals("id mugimendua") || colLower.equals("id movimiento")
                        || colLower.equals("lerroak") || colLower.equals("líneas")
                        || colLower.equals("unitateak") || colLower.equals("unidades")
                        || (motaMugimenduColIndex >= 0 && modelCol == motaMugimenduColIndex)) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                if (motaMugimenduColIndex >= 0 && modelCol == motaMugimenduColIndex && value != null) {
                    String m = value.toString().trim().toLowerCase(Locale.ROOT);
                    if ("sartu".equals(m) || "sarrera".equals(m) || "entrada".equals(m)) {
                        setText(I18n.t("mov.in.badge"));
                    } else if ("irten".equals(m) || "irteera".equals(m) || "salida".equals(m)) {
                        setText(I18n.t("mov.out.badge"));
                    }
                }

                if (!isSelected) {
                    c.setBackground(row % 2 == 1 ? zebraRow() : bgCard());
                    c.setForeground(textPrimary());
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));

                    int modelRow = table.convertRowIndexToModel(row);

                    if (stockColIndex >= 0 && modelCol == stockColIndex && value != null) {
                        try {
                            int st = Integer.parseInt(value.toString().trim());
                            int min = 0;
                            if (stockMinColIndex >= 0 && stockMinColIndex < table.getModel().getColumnCount()) {
                                Object minObj = table.getModel().getValueAt(modelRow, stockMinColIndex);
                                if (minObj != null) {
                                    min = Integer.parseInt(minObj.toString().trim());
                                }
                            }
                            setFont(new Font("Segoe UI", Font.BOLD, 13));
                            if (st <= 0) {
                                c.setForeground(dangerText());
                                c.setBackground(dangerSoft());
                            } else if (stockMinColIndex >= 0 && st <= min) {
                                c.setForeground(amberText());
                                c.setBackground(amberSoft());
                            } else {
                                c.setForeground(emeraldText());
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }

                    if (motaMugimenduColIndex >= 0 && modelCol == motaMugimenduColIndex && value != null) {
                        String m = value.toString().trim().toLowerCase(Locale.ROOT);
                        setFont(new Font("Segoe UI", Font.BOLD, 13));
                        if ("sartu".equals(m) || "sarrera".equals(m) || "entrada".equals(m)) {
                            c.setForeground(emeraldText());
                            c.setBackground(emeraldSoft());
                        } else if ("irten".equals(m) || "irteera".equals(m) || "salida".equals(m)) {
                            c.setForeground(dangerText());
                            c.setBackground(dangerSoft());
                        }
                    }
                }
                return c;
            }
        });
    }

    private static Comparator<Object> sortuBalioKonparatzailea() {
        return (o1, o2) -> {
            String s1 = o1 == null ? "" : o1.toString().trim();
            String s2 = o2 == null ? "" : o2.toString().trim();
            Double d1 = saiatuZenbakia(s1);
            Double d2 = saiatuZenbakia(s2);
            if (d1 != null && d2 != null) {
                return Double.compare(d1, d2);
            }
            return s1.compareToIgnoreCase(s2);
        };
    }

    private static Double saiatuZenbakia(String s) {
        if (s == null || s.isEmpty() || "-".equals(s)) {
            return null;
        }
        String garbia = s.replace("\u20AC", "").replace(" ", "").replace(",", ".");
        try {
            double d = Double.parseDouble(garbia);
            return Double.isFinite(d) ? d : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Botoi nagusiei estilo garbia, FlatLaf hover/pressed efektuak eta kontraste altua ematen die.
     */
    public static void estiloaEmanBotoiari(JButton b, Color bg, Color fg) {
        Color hover = ilundu(bg, 0.88f);
        Color pressed = ilundu(bg, 0.78f);
        String disabledBg = moduIluna ? "#334155" : "#cbd5e1";
        String disabledFg = moduIluna ? "#64748b" : "#64748b";
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderWidth: 0; focusWidth: 1;"
                        + " background: " + toHex(bg) + ";"
                        + " foreground: " + toHex(fg) + ";"
                        + " hoverBackground: " + toHex(hover) + ";"
                        + " pressedBackground: " + toHex(pressed) + ";"
                        + " disabledBackground: " + disabledBg + ";"
                        + " disabledText: " + disabledFg);
    }

    /**
     * Botoi sekundario garbi bat estilozatzen du (uneko gaiaren arabera).
     */
    public static void estiloaEmanBotoiSekundarioari(JButton b) {
        Color bg = bgCard();
        Color fg = textPrimary();
        Color hover = surfaceMuted();
        Color pressed = borderLight();
        String border = toHex(moduIluna ? new Color(71, 85, 105) : new Color(203, 213, 225));
        String disBg = toHex(moduIluna ? new Color(30, 41, 59) : new Color(248, 250, 252));
        String disFg = toHex(textMuted());

        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderWidth: 1; focusWidth: 1;"
                        + " borderColor: " + border + ";"
                        + " background: " + toHex(bg) + ";"
                        + " foreground: " + toHex(fg) + ";"
                        + " hoverBackground: " + toHex(hover) + ";"
                        + " pressedBackground: " + toHex(pressed) + ";"
                        + " disabledBackground: " + disBg + ";"
                        + " disabledText: " + disFg);
    }

    /**
     * Data-preset edo iragazki azkarretarako txip-botoi trinkoa.
     */
    public static void estiloaEmanTxipBotoiari(JButton b) {
        estiloaEmanTxipBotoiari(b, false);
    }

    /**
     * Aukeratutako egoera erakusten duen txip-botoi trinkoa.
     */
    public static void estiloaEmanTxipBotoiari(JButton b, boolean aktibo) {
        Color bg = aktibo ? SKY : surfaceMuted();
        Color fg = aktibo ? Color.WHITE : textPrimary();
        Color border = aktibo ? SKY : (moduIluna ? new Color(71, 85, 105) : new Color(203, 213, 225));
        Color hover = aktibo ? NAVY_HOVER : skySoft();

        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setMargin(new Insets(4, 10, 4, 10));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; borderWidth: 1; focusWidth: 1;"
                        + " borderColor: " + toHex(border) + ";"
                        + " background: " + toHex(bg) + ";"
                        + " foreground: " + toHex(fg) + ";"
                        + " hoverBackground: " + toHex(hover) + ";"
                        + " pressedBackground: " + toHex(skySoft()));
    }

    /**
     * Egoera-etiketa biribildua (pill/badge) sortzen du.
     */
    public static JLabel sortuTxapaEtiketa(String testua, Color bg, Color fg) {
        JLabel lbl = new JLabel(testua, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setOpaque(false);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
        return lbl;
    }

    /**
     * Dashboard-erako KPI txartel moderno bat sortzen du.
     */
    public static JPanel sortuKpiTxartela(String izenburua, String hasierakoBalioa, Color azentua, JLabel[] balioErreferentziaOut) {
        return sortuKpiTxartela(izenburua, hasierakoBalioa, null, azentua, null, balioErreferentziaOut, null);
    }

    /**
     * Ikono, azpititulu eta klik-ekintza aukerakoa dituen KPI txartel modernoa sortzen du.
     */
    public static JPanel sortuKpiTxartela(String izenburua, String hasierakoBalioa, String azpititulua,
                                          Color azentua, Ikonoa ikonoa, JLabel[] balioErreferentziaOut, Runnable klikEkintza) {
        TxartelPanela container = new TxartelPanela(new BorderLayout(), 12);
        container.setBackground(bgCard());

        JPanel accentBar = new JPanel();
        accentBar.setBackground(azentua);
        accentBar.setPreferredSize(new Dimension(0, 4));
        container.add(accentBar, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(10, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel lblTitle = new JLabel(izenburua);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(textMuted());
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValue = new JLabel(hasierakoBalioa);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(textPrimary());
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (balioErreferentziaOut != null && balioErreferentziaOut.length > 0) {
            balioErreferentziaOut[0] = lblValue;
        }

        textCol.add(lblTitle);
        textCol.add(Box.createRigidArea(new Dimension(0, 4)));
        textCol.add(lblValue);

        if (azpititulua != null && !azpititulua.isEmpty()) {
            textCol.add(Box.createRigidArea(new Dimension(0, 3)));
            JLabel lblSub = new JLabel(azpititulua);
            lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblSub.setForeground(textMuted());
            lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);
            textCol.add(lblSub);
        }

        body.add(textCol, BorderLayout.CENTER);

        if (ikonoa != null) {
            Color badgeBg = nahastuKoloreak(azentua, bgCard(), moduIluna ? 0.24f : 0.14f);
            Color iconFg = (moduIluna && azentua.equals(NAVY)) ? SKY_BRIGHT : azentua;
            JLabel lblIcon = new JLabel(sortuIkonoa(ikonoa, 18, iconFg)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(badgeBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            lblIcon.setPreferredSize(new Dimension(38, 38));
            lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
            JPanel iconWrap = new JPanel(new GridBagLayout());
            iconWrap.setOpaque(false);
            iconWrap.add(lblIcon);
            body.add(iconWrap, BorderLayout.EAST);
        }

        container.add(body, BorderLayout.CENTER);

        if (klikEkintza != null) {
            container.setCursor(new Cursor(Cursor.HAND_CURSOR));
            container.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    klikEkintza.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    container.setBackground(surfaceMuted());
                    container.setBorderColor(moduIluna ? SKY_BRIGHT : SKY);
                    container.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    container.setBackground(bgCard());
                    container.setBorderColor(borderLight());
                    container.repaint();
                }
            });
        }

        return container;
    }

    /**
     * Modu argia/iluna aldatzeko botoi trinkoa sortzen du.
     */
    public static JButton sortuGaiaBotoia() {
        Ikonoa ik = moduIluna ? Ikonoa.GAIA_ARGIA : Ikonoa.GAIA_ILUNA;
        Color fg = moduIluna ? amberText() : textPrimary();
        JButton b = new JButton(sortuIkonoa(ik, 15, fg));
        estiloaEmanBotoiSekundarioari(b);
        b.setPreferredSize(new Dimension(36, 34));
        b.setToolTipText(I18n.t(moduIluna ? "theme.tooltip.to.light" : "theme.tooltip.to.dark"));
        return b;
    }

    /**
     * Euskara / Gaztelania aldatzeko botoi trinkoa sortzen du.
     */
    public static JButton sortuHizkuntzaBotoia() {
        JButton b = new JButton(I18n.t("lang.switch.label"), sortuIkonoa(Ikonoa.HIZKUNTZA, 14, textPrimary()));
        estiloaEmanBotoiSekundarioari(b);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setIconTextGap(5);
        b.setMargin(new Insets(2, 10, 2, 10));
        Dimension pref = b.getPreferredSize();
        b.setPreferredSize(new Dimension(Math.max(76, pref.width), 34));
        b.setToolTipText(I18n.t("lang.switch.tooltip"));
        return b;
    }

    /**
     * Datu-baserik gabeko egoeraren ohartarazpen-barra bateratua sortzen du.
     */
    public static JPanel sortuOfflineAbisuaPanela() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(amberSoft());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AMBER),
                new EmptyBorder(9, 28, 9, 28)
        ));
        JLabel lbl = new JLabel(
                I18n.t("app.offline.banner"),
                sortuIkonoa(Ikonoa.KONTUZ, 15, amberText()),
                SwingConstants.LEFT
        );
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(amberText());
        lbl.setIconTextGap(8);
        p.add(lbl, BorderLayout.CENTER);
        p.setVisible(false);
        return p;
    }

    /**
     * Produktu salduenen zerrendarako gelaxka-errendatzaile bateratua sortzen du.
     */
    public static ListCellRenderer<? super String> sortuSalduenakRenderer() {
        return (list, value, index, isSelected, cellHasFocus) -> {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setBackground(bgCard());
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, borderLight()),
                    new EmptyBorder(6, 4, 6, 4)
            ));

            if (value != null && value.startsWith("#")) {
                int spaceIdx = value.indexOf(' ');
                String rank = spaceIdx > 0 ? value.substring(0, spaceIdx) : ("#" + (index + 1));
                String text = spaceIdx > 0 ? value.substring(spaceIdx + 1) : value;

                Color badgeBg = index == 0 ? amberSoft() : skySoft();
                Color badgeFg = index == 0 ? amberText() : skyText();
                JLabel badge = sortuTxapaEtiketa(rank, badgeBg, badgeFg);
                badge.setPreferredSize(new Dimension(38, 24));
                row.add(badge, BorderLayout.WEST);

                JLabel lbl = new JLabel(text);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setForeground(textPrimary());
                row.add(lbl, BorderLayout.CENTER);
            } else {
                JLabel lbl = new JLabel(value != null ? value : "");
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                lbl.setForeground(textMuted());
                row.add(lbl, BorderLayout.CENTER);
            }
            return row;
        };
    }

    /**
     * Ertz biribilduak eta ertz-kolore pertsonalizagarria dituen txartel-panela.
     */
    public static class TxartelPanela extends JPanel {
        private final int arc;
        private Color borderColor;

        public TxartelPanela() {
            this(new BorderLayout(), 12);
        }

        public TxartelPanela(LayoutManager layout, int arc) {
            super(layout);
            this.arc = arc;
            this.borderColor = borderLight();
            setOpaque(false);
            setBackground(bgCard());
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor != null ? borderColor : borderLight();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static Color nahastuKoloreak(Color fg, Color bg, float alphaFg) {
        float inv = 1f - alphaFg;
        int r = Math.round(fg.getRed() * alphaFg + bg.getRed() * inv);
        int g = Math.round(fg.getGreen() * alphaFg + bg.getGreen() * inv);
        int b = Math.round(fg.getBlue() * alphaFg + bg.getBlue() * inv);
        return new Color(Math.max(0, Math.min(255, r)),
                Math.max(0, Math.min(255, g)),
                Math.max(0, Math.min(255, b)));
    }

    private static String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static Color ilundu(Color c, float factor) {
        int r = Math.max(0, Math.min(255, Math.round(c.getRed() * factor)));
        int g = Math.max(0, Math.min(255, Math.round(c.getGreen() * factor)));
        int b = Math.max(0, Math.min(255, Math.round(c.getBlue() * factor)));
        return new Color(r, g, b);
    }
}
