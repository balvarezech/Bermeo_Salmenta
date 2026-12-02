package view;

import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Dashboard-ean txertatutako azken egunetako salmenten bilakaera grafikoa (Java2D).
 */
public class SalmentaGrafikoPanela extends UiTema.TxartelPanela {

    private static final DateTimeFormatter LABEL_FMT = DateTimeFormatter.ofPattern("dd/MM");

    private final JLabel lblTotalEpea;
    private final JButton btn7Egun;
    private final JButton btn30Egun;
    private final GrafikoOihala oihala;

    private int egunakHautatuta = 7;
    private Consumer<Integer> onEgunakAldatu;

    public SalmentaGrafikoPanela() {
        super(new BorderLayout(0, 12), 12);
        setBorder(new EmptyBorder(16, 20, 14, 20));
        setMaximumSize(new Dimension(1200, 265));
        setPreferredSize(new Dimension(1000, 250));
        setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JLabel lblTitulua = new JLabel(
                I18n.t("chart.title"),
                UiTema.sortuIkonoa(UiTema.Ikonoa.GRAFIKOA, 17, UiTema.textHeading()),
                SwingConstants.LEFT
        );
        lblTitulua.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulua.setForeground(UiTema.textPrimary());
        lblTitulua.setIconTextGap(8);
        header.add(lblTitulua, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        lblTotalEpea = UiTema.sortuTxapaEtiketa(I18n.tf("chart.total", 0.0), UiTema.skySoft(), UiTema.skyText());
        controls.add(lblTotalEpea);

        btn7Egun = new JButton(I18n.t("chart.range.7d"));
        btn30Egun = new JButton(I18n.t("chart.range.30d"));
        btn7Egun.addActionListener(e -> hautatuEgunak(7, true));
        btn30Egun.addActionListener(e -> hautatuEgunak(30, true));

        controls.add(btn7Egun);
        controls.add(btn30Egun);
        header.add(controls, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        oihala = new GrafikoOihala();
        add(oihala, BorderLayout.CENTER);

        eguneratuTxipEstiloak();
    }

    private void hautatuEgunak(int egunak, boolean jakinarazi) {
        this.egunakHautatuta = egunak;
        eguneratuTxipEstiloak();
        if (jakinarazi && onEgunakAldatu != null) {
            onEgunakAldatu.accept(egunak);
        }
    }

    private void eguneratuTxipEstiloak() {
        UiTema.estiloaEmanTxipBotoiari(btn7Egun, egunakHautatuta == 7);
        UiTema.estiloaEmanTxipBotoiari(btn30Egun, egunakHautatuta == 30);
    }

    public int getEgunakHautatuta() {
        return egunakHautatuta;
    }

    public void setOnEgunakAldatu(Consumer<Integer> onEgunakAldatu) {
        this.onEgunakAldatu = onEgunakAldatu;
    }

    public void eguneratuDatuak(Map<LocalDate, Double> datuak) {
        double batura = 0.0;
        List<PuntuDatua> puntuak = new ArrayList<>();
        if (datuak != null) {
            for (Map.Entry<LocalDate, Double> e : datuak.entrySet()) {
                double val = e.getValue() != null ? Math.max(0.0, e.getValue()) : 0.0;
                puntuak.add(new PuntuDatua(e.getKey(), val));
                batura += val;
            }
        }
        lblTotalEpea.setText(I18n.tf("chart.total", batura));
        oihala.setPuntuak(puntuak);
    }

    private static final class PuntuDatua {
        final LocalDate data;
        final double balioa;

        PuntuDatua(LocalDate data, double balioa) {
            this.data = data;
            this.balioa = balioa;
        }
    }

    private static final class GrafikoOihala extends JPanel {
        private List<PuntuDatua> puntuak = new ArrayList<>();
        private final List<Rectangle> barRects = new ArrayList<>();
        private int hoveredIdx = -1;

        GrafikoOihala() {
            setOpaque(false);
            setPreferredSize(new Dimension(0, 175));
            ToolTipManager.sharedInstance().registerComponent(this);

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int berria = -1;
                    for (int i = 0; i < barRects.size(); i++) {
                        Rectangle r = barRects.get(i);
                        if (e.getX() >= r.x - 3 && e.getX() <= r.x + r.width + 3 && e.getY() >= 10 && e.getY() <= getHeight() - 18) {
                            berria = i;
                            break;
                        }
                    }
                    if (berria != hoveredIdx) {
                        hoveredIdx = berria;
                        if (hoveredIdx >= 0 && hoveredIdx < puntuak.size()) {
                            PuntuDatua p = puntuak.get(hoveredIdx);
                            setToolTipText(I18n.tf("chart.day.tooltip", p.data.toString(), p.balioa));
                        } else {
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIdx != -1) {
                        hoveredIdx = -1;
                        setToolTipText(null);
                        repaint();
                    }
                }
            });
        }

        void setPuntuak(List<PuntuDatua> puntuak) {
            this.puntuak = puntuak != null ? puntuak : new ArrayList<>();
            this.hoveredIdx = -1;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int padLeft = 58;
            int padRight = 14;
            int padTop = 20;
            int padBottom = 26;
            int plotW = Math.max(40, w - padLeft - padRight);
            int plotH = Math.max(40, h - padTop - padBottom);

            double maxVal = 0.0;
            for (PuntuDatua p : puntuak) {
                if (p.balioa > maxVal) {
                    maxVal = p.balioa;
                }
            }
            double maxEskala = maxVal > 0 ? kalkulatuEskalaPolita(maxVal) : 100.0;

            Font axisFont = new Font("Segoe UI", Font.PLAIN, 10);
            g2.setFont(axisFont);
            FontMetrics fm = g2.getFontMetrics();

            // Sareta horizontala eta Y ardatzeko balioak
            int gridSteps = 4;
            for (int i = 0; i <= gridSteps; i++) {
                double frac = i / (double) gridSteps;
                int y = padTop + plotH - (int) Math.round(frac * plotH);
                g2.setColor(UiTema.borderLight());
                g2.setStroke(new BasicStroke(i == 0 ? 1.2f : 1f));
                g2.drawLine(padLeft, y, padLeft + plotW, y);

                double labelVal = maxEskala * frac;
                String lbl = labelVal >= 100
                        ? String.format(Locale.US, "%.0f \u20AC", labelVal)
                        : String.format(Locale.US, "%.1f \u20AC", labelVal);
                g2.setColor(UiTema.textMuted());
                g2.drawString(lbl, padLeft - fm.stringWidth(lbl) - 8, y + fm.getAscent() / 2 - 1);
            }

            barRects.clear();
            int n = puntuak.size();
            if (n == 0 || maxVal <= 0.0) {
                String emptyMsg = I18n.t("chart.empty");
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                FontMetrics efm = g2.getFontMetrics();
                int tw = efm.stringWidth(emptyMsg) + 28;
                int bx = padLeft + (plotW - tw) / 2;
                int by = padTop + (plotH - 30) / 2;
                g2.setColor(UiTema.surfaceMuted());
                g2.fillRoundRect(bx, by, tw, 30, 16, 16);
                g2.setColor(UiTema.textMuted());
                g2.drawString(emptyMsg, bx + 14, by + 20);

                if (n > 0) {
                    marraztuDataEtiketak(g2, padLeft, plotW, padTop + plotH, n);
                }
                g2.dispose();
                return;
            }

            double slotW = plotW / (double) n;
            int barW = (int) Math.max(4, Math.min(38, slotW * 0.62));
            Color topCol = UiTema.isModuIluna() ? UiTema.SKY_BRIGHT : UiTema.SKY;
            Color botCol = UiTema.isModuIluna() ? UiTema.SKY : UiTema.NAVY;

            for (int i = 0; i < n; i++) {
                PuntuDatua p = puntuak.get(i);
                int barH = (int) Math.round((p.balioa / maxEskala) * plotH);
                if (p.balioa > 0 && barH < 4) {
                    barH = 4;
                }
                int cx = padLeft + (int) Math.round((i + 0.5) * slotW);
                int x = cx - barW / 2;
                int y = padTop + plotH - barH;
                barRects.add(new Rectangle(x, y, barW, Math.max(4, barH)));

                boolean hover = (i == hoveredIdx);
                if (barH > 0) {
                    Paint paint = hover
                            ? new GradientPaint(x, y, UiTema.SKY_BRIGHT, x, y + barH, UiTema.SKY)
                            : new GradientPaint(x, y, topCol, x, y + barH, botCol);
                    g2.setPaint(paint);
                    int arc = Math.min(8, barW);
                    g2.fill(new RoundRectangle2D.Float(x, y, barW, barH, arc, arc));
                } else {
                    g2.setColor(UiTema.borderLight());
                    g2.fillRect(x, padTop + plotH - 2, barW, 2);
                }
            }

            marraztuDataEtiketak(g2, padLeft, plotW, padTop + plotH, n);

            // Hover txapa gainean
            if (hoveredIdx >= 0 && hoveredIdx < puntuak.size()) {
                PuntuDatua p = puntuak.get(hoveredIdx);
                Rectangle r = barRects.get(hoveredIdx);
                String tip = String.format(Locale.US, "%s: %.2f \u20AC", p.data.format(LABEL_FMT), p.balioa);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                FontMetrics tfm = g2.getFontMetrics();
                int tw = tfm.stringWidth(tip) + 14;
                int th = 22;
                int tx = Math.max(padLeft, Math.min(w - tw - 6, r.x + r.width / 2 - tw / 2));
                int ty = Math.max(2, r.y - th - 5);
                g2.setColor(UiTema.SLATE_DARK);
                g2.fillRoundRect(tx, ty, tw, th, 8, 8);
                g2.setColor(Color.WHITE);
                g2.drawString(tip, tx + 7, ty + 15);
            }

            g2.dispose();
        }

        private void marraztuDataEtiketak(Graphics2D g2, int padLeft, int plotW, int baseLineY, int n) {
            double slotW = plotW / (double) n;
            int step = n <= 9 ? 1 : (int) Math.ceil(n / 6.0);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(UiTema.textMuted());
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < n; i++) {
                if (i == 0 || i == n - 1 || i % step == 0) {
                    if (i != n - 1 && n - 1 - i < Math.max(1, step / 2) && n > 9) {
                        continue;
                    }
                    String lbl = puntuak.get(i).data.format(LABEL_FMT);
                    int cx = padLeft + (int) Math.round((i + 0.5) * slotW);
                    int sw = fm.stringWidth(lbl);
                    int lx = Math.max(padLeft, Math.min(padLeft + plotW - sw, cx - sw / 2));
                    g2.drawString(lbl, lx, baseLineY + 15);
                }
            }
        }

        private double kalkulatuEskalaPolita(double max) {
            double raw = max * 1.15;
            double exp = Math.pow(10, Math.floor(Math.log10(raw)));
            double norm = raw / exp;
            double nice;
            if (norm <= 1.2) nice = 1.2;
            else if (norm <= 2.0) nice = 2.0;
            else if (norm <= 2.5) nice = 2.5;
            else if (norm <= 5.0) nice = 5.0;
            else nice = 10.0;
            return Math.max(4.0, Math.ceil((nice * exp) / 4.0) * 4.0);
        }
    }
}
