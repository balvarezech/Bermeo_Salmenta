package view;

import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DataAukeratzailea extends JDialog {

    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private LocalDate selectedDate;
    private YearMonth currentMonth;
    private final JTextField targetField;

    private JLabel lblMonthYear;
    private JPanel daysPanel;

    public DataAukeratzailea(JFrame parent, JTextField targetField) {
        this((Window) parent, targetField);
    }

    public DataAukeratzailea(Window parent, JTextField targetField) {
        super(parent, I18n.t("cal.title"), ModalityType.APPLICATION_MODAL);
        this.targetField = targetField;
        this.selectedDate = parseInitialDate(targetField != null ? targetField.getText() : null);
        this.currentMonth = YearMonth.from(this.selectedDate != null ? this.selectedDate : LocalDate.now());

        initUI();
        updateCalendar();

        setSize(340, 355);
        setLocationRelativeTo(targetField);
        setResizable(false);
    }

    private LocalDate parseInitialDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), ISO_FORMAT);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTema.bgCard());

        Color headerBg = UiTema.tableHeaderBg();
        JPanel headerPanel = new JPanel(new BorderLayout(4, 0));
        headerPanel.setBackground(headerBg);
        headerPanel.setBorder(new EmptyBorder(10, 8, 10, 8));

        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        leftNav.setOpaque(false);
        JButton btnPrevYear = new JButton("\u00AB");
        btnPrevYear.setToolTipText(I18n.t("cal.prev.year"));
        styleNavButton(btnPrevYear, headerBg);
        btnPrevYear.addActionListener(e -> {
            currentMonth = currentMonth.minusYears(1);
            updateCalendar();
        });
        JButton btnPrev = new JButton("<");
        btnPrev.setToolTipText(I18n.t("cal.prev.month"));
        styleNavButton(btnPrev, headerBg);
        btnPrev.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            updateCalendar();
        });
        leftNav.add(btnPrevYear);
        leftNav.add(btnPrev);

        lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setForeground(Color.WHITE);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        rightNav.setOpaque(false);
        JButton btnNext = new JButton(">");
        btnNext.setToolTipText(I18n.t("cal.next.month"));
        styleNavButton(btnNext, headerBg);
        btnNext.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            updateCalendar();
        });
        JButton btnNextYear = new JButton("\u00BB");
        btnNextYear.setToolTipText(I18n.t("cal.next.year"));
        styleNavButton(btnNextYear, headerBg);
        btnNextYear.addActionListener(e -> {
            currentMonth = currentMonth.plusYears(1);
            updateCalendar();
        });
        rightNav.add(btnNext);
        rightNav.add(btnNextYear);

        headerPanel.add(leftNav, BorderLayout.WEST);
        headerPanel.add(lblMonthYear, BorderLayout.CENTER);
        headerPanel.add(rightNav, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 6));
        centerPanel.setBackground(UiTema.bgCard());
        centerPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel weekdaysPanel = new JPanel(new GridLayout(1, 7));
        weekdaysPanel.setBackground(UiTema.bgCard());
        String[] weekdays = I18n.t("cal.weekdays").split(",");
        for (String w : weekdays) {
            JLabel lbl = new JLabel(w.trim(), SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(UiTema.textMuted());
            weekdaysPanel.add(lbl);
        }
        centerPanel.add(weekdaysPanel, BorderLayout.NORTH);

        daysPanel = new JPanel(new GridLayout(0, 7, 3, 3));
        daysPanel.setBackground(UiTema.bgCard());
        centerPanel.add(daysPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        footerPanel.setBackground(UiTema.surfaceMuted());
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTema.borderLight()));

        JButton btnGaur = new JButton(I18n.t("cal.today"));
        UiTema.estiloaEmanBotoiari(btnGaur, UiTema.SKY, Color.WHITE);
        btnGaur.setPreferredSize(new Dimension(110, 30));
        btnGaur.addActionListener(e -> {
            if (targetField != null) {
                targetField.setText(LocalDate.now().format(ISO_FORMAT));
            }
            dispose();
        });

        JButton btnGarbitu = new JButton(I18n.t("cal.clear"));
        UiTema.estiloaEmanBotoiSekundarioari(btnGarbitu);
        btnGarbitu.setPreferredSize(new Dimension(110, 30));
        btnGarbitu.addActionListener(e -> {
            if (targetField != null) {
                targetField.setText("");
            }
            dispose();
        });

        footerPanel.add(btnGaur);
        footerPanel.add(btnGarbitu);
        add(footerPanel, BorderLayout.SOUTH);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "itxi");
        getRootPane().getActionMap().put("itxi", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void styleNavButton(JButton btn, Color bg) {
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setMargin(new Insets(2, 6, 2, 6));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private void updateCalendar() {
        daysPanel.removeAll();
        String[] hilabeteak = I18n.t("cal.months").split(",");
        int idx = currentMonth.getMonthValue() - 1;
        String hilabeteIzena = (idx >= 0 && idx < hilabeteak.length) ? hilabeteak[idx].trim() : currentMonth.getMonth().name();
        lblMonthYear.setText(hilabeteIzena + " " + currentMonth.getYear());

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue();
        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate gaur = LocalDate.now();

        for (int i = 1; i < dayOfWeek; i++) {
            daysPanel.add(new JLabel(""));
        }

        for (int i = 1; i <= daysInMonth; i++) {
            LocalDate dayDate = currentMonth.atDay(i);
            boolean isSelectedDay = dayDate.equals(selectedDate);
            boolean isToday = dayDate.equals(gaur);

            JButton btnDay = new JButton(String.valueOf(i));
            btnDay.setFont(new Font("Segoe UI", (isSelectedDay || isToday) ? Font.BOLD : Font.PLAIN, 13));
            btnDay.setOpaque(true);
            btnDay.setFocusPainted(false);
            btnDay.setCursor(new Cursor(Cursor.HAND_CURSOR));

            Color baseBg;
            Color baseFg;
            if (isSelectedDay) {
                baseBg = UiTema.primaryActionBg();
                baseFg = Color.WHITE;
                btnDay.setBorder(BorderFactory.createEmptyBorder());
            } else if (isToday) {
                baseBg = UiTema.skySoft();
                baseFg = UiTema.skyText();
                btnDay.setBorder(BorderFactory.createLineBorder(UiTema.SKY, 1));
            } else {
                baseBg = UiTema.bgCard();
                baseFg = UiTema.textPrimary();
                btnDay.setBorder(BorderFactory.createEmptyBorder());
            }
            btnDay.setBackground(baseBg);
            btnDay.setForeground(baseFg);

            if (!isSelectedDay) {
                btnDay.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        btnDay.setBackground(UiTema.skySoft());
                    }

                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        btnDay.setBackground(baseBg);
                    }
                });
            }

            btnDay.addActionListener(e -> {
                selectedDate = dayDate;
                if (targetField != null) {
                    targetField.setText(selectedDate.format(ISO_FORMAT));
                }
                dispose();
            });

            daysPanel.add(btnDay);
        }

        daysPanel.revalidate();
        daysPanel.repaint();
    }
}
