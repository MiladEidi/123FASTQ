package Eidi._123Fastq.GUI;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicButtonUI;

public final class WorkspaceStyle {
    public static final Color CANVAS = new Color(0xF2F5FA);
    public static final Color SURFACE = Color.WHITE;
    public static final Color INK = new Color(0x172742);
    public static final Color MUTED = new Color(0x52647C);
    public static final Color LINE = new Color(0xDCE4EF);
    public static final Color ACCENT = new Color(0x08786E);
    public static final Color ACCENT_SOFT = new Color(0xE2F4F0);
    public static final Color WARNING = new Color(0xA63342);
    static final Color NAV = new Color(0x14233B);
    static final Color NAV_TEXT = new Color(0xD5DFEC);
    static final Color NAV_MUTED = new Color(0xA6B6CE);
    static final Color NAV_HOVER = new Color(0x223653);
    static final Color NAV_ACTIVE = new Color(0x264452);
    private static final Color ACCENT_HOVER = new Color(0x05645C);

    private WorkspaceStyle() {
    }

    public static Font font(int size, int weight) {
        return new Font(Font.SANS_SERIF, weight, size);
    }

    public static JLabel label(String text, int size, int weight, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, weight));
        label.setForeground(color);
        return label;
    }

    static void install() {
        for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
                try {
                    UIManager.setLookAndFeel(info.getClassName());
                } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
                    // The JRE look and feel can still supply standard form controls.
                }
                break;
            }
        }
        UIManager.put("defaultFont", font(13, Font.PLAIN));
        UIManager.put("Panel.background", CANVAS);
        UIManager.put("Label.foreground", INK);
        UIManager.put("control", CANVAS);
        UIManager.put("nimbusLightBackground", SURFACE);
        UIManager.put("nimbusBase", new Color(0x9EBCD0));
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusBlueGrey", LINE);
        UIManager.put("nimbusSelectionBackground", ACCENT);
    }

    public static void card(JPanel panel, int padding) {
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)));
    }

    public static JScrollPane scroll(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CANVAS);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    public static void button(JButton button, boolean primary) {
        button.setFont(font(13, Font.BOLD));
        button.setForeground(primary ? Color.WHITE : INK);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics graphics, JComponent component) {
                Graphics2D g = antialias(graphics);
                int width = component.getWidth();
                int height = component.getHeight();
                boolean hover = button.getModel().isRollover() || button.getModel().isPressed();
                Color fill = primary ? (hover ? ACCENT_HOVER : ACCENT) : (hover ? CANVAS : SURFACE);
                g.setColor(button.isEnabled() ? fill : CANVAS);
                g.fillRoundRect(0, 0, width - 1, height - 1, 10, 10);
                if (!primary || !button.isEnabled() || button.hasFocus()) {
                    g.setColor(button.hasFocus() ? (primary ? Color.WHITE : ACCENT) : LINE);
                    g.drawRoundRect(0, 0, width - 1, height - 1, 10, 10);
                }
                g.dispose();
                super.paint(graphics, component);
            }

            @Override
            protected void paintFocus(Graphics g, javax.swing.AbstractButton b, java.awt.Rectangle view,
                    java.awt.Rectangle text, java.awt.Rectangle icon) {
                if (primary) {
                    g.setColor(Color.WHITE);
                    g.drawRoundRect(3, 3, b.getWidth() - 7, b.getHeight() - 7, 7, 7);
                }
            }
        });
    }

    static Graphics2D antialias(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }
}
