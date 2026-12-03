package Eidi._123Fastq.GUI;

import static Eidi._123Fastq.GUI.WorkspaceStyle.*;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

final class WorkspaceHome extends JPanel {
    enum Tool {
        SINGLE_QC("Single-file QC", "Inspect read quality and<br>sequence composition.", Glyph.CHART, "Single-Mode QC Tab"),
        COMPARE_QC("Comparative QC", "Compare quality metrics across<br>two sequencing files.", Glyph.COMPARE, "Comparative-Mode QC Tab"),
        TRIM("Read trimming", "Clip adapters and filter reads<br>by length or quality.", Glyph.TRIM, "Trim Tab"),
        SAM("SAM/BAM to FASTQ", "Export reads from a SAM or<br>BAM alignment file.", Glyph.CONVERT, "SAM/BAM to Fastq Tab"),
        FAST5("FAST5 to FASTQ", "Extract reads from Oxford<br>Nanopore FAST5 files.", Glyph.CONVERT, "Fast5 to Fastq Tab"),
        SINGLE_CELL("Single-cell RNA-seq", "Generate gene counts from<br>paired reads with STARsolo.", Glyph.CELLS, "Single-cell analysis");

        final String title;
        final String description;
        final Glyph glyph;
        final String tabPrefix;

        Tool(String title, String description, Glyph glyph, String tabPrefix) {
            this.title = title;
            this.description = description;
            this.glyph = glyph;
            this.tabPrefix = tabPrefix;
        }

        static Tool forTab(String title) {
            for (Tool tool : values()) {
                if (title.startsWith(tool.tabPrefix)) {
                    return tool;
                }
            }
            return null;
        }
    }

    WorkspaceHome(Consumer<Tool> open) {
        setLayout(new BorderLayout());
        setBackground(CANVAS);
        setBorder(BorderFactory.createEmptyBorder(27, 30, 30, 30));
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JPanel hero = createHero(() -> open.accept(Tool.SINGLE_QC));
        hero.setAlignmentX(LEFT_ALIGNMENT);
        content.add(hero);
        content.add(Box.createVerticalStrut(24));
        JLabel tools = label("Available workflows", 21, Font.BOLD, INK);
        tools.setAlignmentX(LEFT_ALIGNMENT);
        content.add(tools);
        content.add(Box.createVerticalStrut(13));
        JPanel cards = new JPanel(new GridLayout(2, 3, 12, 12));
        cards.setOpaque(false);
        cards.setAlignmentX(LEFT_ALIGNMENT);
        for (Tool tool : Tool.values()) {
            cards.add(new ToolCard(tool, () -> open.accept(tool)));
        }
        content.add(cards);
        add(content, BorderLayout.NORTH);
    }

    private JPanel createHero(Runnable start) {
        JPanel hero = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = antialias(graphics);
                g.setPaint(new GradientPaint(0, 0, NAV, getWidth(), getHeight(), new Color(0x175960)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 27, 27);
                g.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.add(label("Sequencing workspace", 32, Font.BOLD, Color.WHITE));
        copy.add(Box.createVerticalStrut(8));
        copy.add(label("<html>Check read quality, prepare FASTQ files,<br>and run single-cell RNA analysis.</html>",
                15, Font.PLAIN, new Color(0xDBE9F1)));
        copy.add(Box.createVerticalStrut(17));
        JButton run = new JButton("Run a quality check");
        button(run, false);
        run.setIcon(Glyph.ARROW.icon(15, ACCENT));
        run.setHorizontalTextPosition(JButton.LEADING);
        run.setIconTextGap(10);
        run.addActionListener(event -> start.run());
        copy.add(run);
        hero.add(copy, BorderLayout.WEST);
        hero.add(new ReadTracks(), BorderLayout.CENTER);
        return hero;
    }

    private static final class ReadTracks extends JPanel {
        private static final int[][] READS = {{0, 96, 142, 60}, {28, 68, 109, 112}, {4, 58, 84, 105},
            {49, 112, 190, 43}, {17, 81, 132, 83}, {82, 71, 171, 53}};
        private static final Color TRACK = new Color(0x44717E);
        private static final Color READ = new Color(0x87CDBE);
        private static final Color ALT_READ = new Color(0x5D9EA3);

        ReadTracks() {
            setOpaque(false);
            setPreferredSize(new Dimension(264, 120));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (getWidth() < 220) {
                return;
            }
            Graphics2D g = antialias(graphics);
            int width = Math.min(290, getWidth() - 12);
            g.translate(getWidth() - width - 5, (getHeight() - 110) / 2);
            g.scale(width / 260.0, 1);
            g.setColor(TRACK);
            for (int x = 0; x <= 246; x += 41) {
                g.drawLine(x, 0, x, 111);
            }
            for (int i = 0; i < READS.length; i++) {
                int y = i * 18 + 7;
                g.setColor(TRACK);
                g.drawLine(0, y + 4, 246, y + 4);
                int[] row = READS[i];
                g.setColor(i % 2 == 0 ? READ : ALT_READ);
                g.fillRoundRect(row[0], y, row[1], 8, 8, 8);
                g.setColor(i % 2 == 0 ? ALT_READ : READ);
                g.fillRoundRect(row[2], y, row[3], 8, 8, 8);
            }
            g.dispose();
        }
    }

    private static final class ToolCard extends JButton {
        ToolCard(Tool tool, Runnable open) {
            setLayout(new BorderLayout(0, 7));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName(tool.title);
            getAccessibleContext().setAccessibleDescription(tool.description.replace("<br>", " "));
            setPreferredSize(new Dimension(204, 124));
            addActionListener(event -> open.run());

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel glyph = new JLabel(tool.glyph.icon(18, ACCENT), JLabel.CENTER) {
                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = antialias(graphics);
                    g.setColor(ACCENT_SOFT);
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g.dispose();
                    super.paintComponent(graphics);
                }
            };
            glyph.setPreferredSize(new Dimension(34, 34));
            top.add(glyph, BorderLayout.WEST);
            JPanel end = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            end.setOpaque(false);
            end.add(new JLabel(Glyph.ARROW.icon(16, ACCENT)));
            top.add(end, BorderLayout.EAST);
            add(top, BorderLayout.NORTH);
            JPanel copy = new JPanel();
            copy.setOpaque(false);
            copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
            copy.add(label(tool.title, 15, Font.BOLD, INK));
            copy.add(Box.createVerticalStrut(4));
            copy.add(label("<html>" + tool.description + "</html>", 13, Font.PLAIN, MUTED));
            add(copy, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = antialias(graphics);
            boolean highlighted = hasFocus() || getModel().isRollover();
            g.setColor(getModel().isPressed() ? ACCENT_SOFT : SURFACE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.setColor(highlighted ? ACCENT : LINE);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.dispose();
        }
    }

    enum Glyph {
        HOME, CHART, COMPARE, TRIM, CONVERT, CELLS, ARROW, HELIX, BOOK, LINK;

        Icon icon(final int size, final Color color) {
            return new Icon() {
                @Override
                public int getIconWidth() { return size; }

                @Override
                public int getIconHeight() { return size; }

                @Override
                public void paintIcon(Component component, Graphics graphics, int x, int y) {
                    Graphics2D g = antialias(graphics);
                    g.translate(x, y);
                    g.scale(size / 20.0, size / 20.0);
                    g.setStroke(new BasicStroke(1.65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setColor(color);
                    draw(g);
                    g.dispose();
                }
            };
        }

        private void draw(Graphics2D g) {
            switch (this) {
                case HOME:
                    g.drawPolyline(new int[]{2, 10, 18}, new int[]{9, 3, 9}, 3);
                    g.drawPolyline(new int[]{4, 4, 8, 8, 12, 12, 16, 16},
                            new int[]{8, 17, 17, 12, 12, 17, 17, 8}, 8);
                    break;
                case CHART:
                    g.drawPolyline(new int[]{3, 3, 17}, new int[]{3, 17, 17}, 3);
                    g.drawPolyline(new int[]{6, 10, 13, 17}, new int[]{12, 8, 10, 5}, 4);
                    break;
                case COMPARE:
                    g.drawLine(3, 17, 17, 17);
                    g.drawRect(5, 9, 3, 8);
                    g.drawRect(12, 4, 3, 13);
                    break;
                case TRIM:
                    g.drawOval(3, 3, 5, 5);
                    g.drawOval(3, 12, 5, 5);
                    g.drawLine(7, 7, 17, 15);
                    g.drawLine(7, 13, 17, 5);
                    break;
                case CONVERT:
                    g.drawPolyline(new int[]{3, 16, 13}, new int[]{7, 7, 4}, 3);
                    g.drawLine(16, 7, 13, 10);
                    g.drawPolyline(new int[]{17, 4, 7}, new int[]{13, 13, 10}, 3);
                    g.drawLine(4, 13, 7, 16);
                    break;
                case CELLS:
                    g.drawOval(7, 2, 6, 6);
                    g.drawOval(2, 11, 6, 6);
                    g.drawOval(12, 11, 6, 6);
                    break;
                case ARROW:
                    g.drawLine(3, 10, 16, 10);
                    g.drawPolyline(new int[]{11, 16, 11}, new int[]{5, 10, 15}, 3);
                    break;
                case HELIX:
                    g.drawPolyline(new int[]{5, 5, 15, 15}, new int[]{2, 6, 14, 18}, 4);
                    g.drawPolyline(new int[]{15, 15, 5, 5}, new int[]{2, 6, 14, 18}, 4);
                    g.drawLine(6, 5, 14, 5);
                    g.drawLine(6, 15, 14, 15);
                    break;
                case LINK:
                    g.drawPolyline(new int[]{9, 4, 4, 16, 16, 12}, new int[]{4, 4, 16, 16, 11, 11}, 6);
                    g.drawPolyline(new int[]{12, 17, 17}, new int[]{3, 3, 8}, 3);
                    g.drawLine(10, 10, 17, 3);
                    break;
                case BOOK:
                    g.drawRoundRect(4, 2, 12, 16, 3, 3);
                    g.drawLine(7, 2, 7, 18);
                    g.drawLine(10, 7, 13, 7);
                    g.drawLine(10, 10, 13, 10);
                    break;
                default:
                    throw new AssertionError(this);
            }
        }
    }
}
