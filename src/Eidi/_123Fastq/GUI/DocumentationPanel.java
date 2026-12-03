package Eidi._123Fastq.GUI;

import static Eidi._123Fastq.GUI.WorkspaceStyle.*;
import Eidi._123Fastq.GUI.WorkspaceHome.Tool;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.BadLocationException;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;

final class DocumentationPanel extends JPanel {
    private enum Topic {
        OVERVIEW("Overview", "overview"),
        SINGLE_QC(Tool.SINGLE_QC.title, "single-file-qc"),
        COMPARE_QC(Tool.COMPARE_QC.title, "comparative-qc"),
        TRIM(Tool.TRIM.title, "read-trimming"),
        SAM(Tool.SAM.title, "sam-to-fastq"),
        FAST5(Tool.FAST5.title, "fast5-to-fastq"),
        SINGLE_CELL(Tool.SINGLE_CELL.title, "single-cell"),
        CLI("Command line", "command-line");

        final String title;
        final String resource;

        Topic(String title, String fileName) {
            this.title = title;
            this.resource = "manual/" + fileName + ".html";
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private final HTMLEditorKit html = new HTMLEditorKit();
    private final JEditorPane article = new JEditorPane();
    private final JScrollPane reader = scroll(article);

    DocumentationPanel() {
        super(new BorderLayout(0, 14));
        setBackground(CANVAS);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        add(label("User manual", 26, Font.BOLD, INK), BorderLayout.NORTH);

        article.setEditorKit(html);
        article.setEditable(false);
        article.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        article.setFont(font(14, Font.PLAIN));
        article.setForeground(INK);
        article.setBackground(SURFACE);
        article.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        article.addHyperlinkListener(event -> {
            if (event.getEventType() == HyperlinkEvent.EventType.ACTIVATED && event.getURL() != null
                    && event.getDescription().startsWith("screenshots/")) {
                showScreenshot(event.getURL());
            }
        });
        html.getStyleSheet().addRule("h1 { font-size: 23pt; margin-top: 0; margin-bottom: 8px; }");
        html.getStyleSheet().addRule("h2 { font-size: 16pt; margin-top: 12px; margin-bottom: 4px; }");
        html.getStyleSheet().addRule("p { margin-top: 0; margin-bottom: 10px; }");
        html.getStyleSheet().addRule("ol, ul { margin-top: 5px; margin-bottom: 10px; margin-left: 24px; }");
        html.getStyleSheet().addRule("li { margin-bottom: 4px; }");
        html.getStyleSheet().addRule("code, pre { font-family: monospace; font-size: 13pt; }");
        html.getStyleSheet().addRule("a { color: #08786E; }");
        reader.setBorder(BorderFactory.createLineBorder(LINE));
        reader.getViewport().setBackground(SURFACE);

        JList<Topic> topics = new JList<>(Topic.values());
        topics.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        topics.setFixedCellHeight(35);
        topics.setFont(font(13, Font.BOLD));
        topics.setBackground(SURFACE);
        topics.setForeground(INK);
        topics.setSelectionBackground(ACCENT_SOFT);
        topics.setSelectionForeground(INK);
        topics.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(focused ? ACCENT : getBackground()),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)));
                return this;
            }
        });
        topics.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && topics.getSelectedValue() != null) {
                showTopic(topics.getSelectedValue());
            }
        });

        JPanel contents = new JPanel(new BorderLayout(0, 8));
        card(contents, 10);
        contents.setPreferredSize(new Dimension(185, 0));
        JLabel heading = label("Contents", 14, Font.BOLD, INK);
        heading.setBorder(BorderFactory.createEmptyBorder(3, 8, 2, 0));
        heading.setLabelFor(topics);
        contents.add(heading, BorderLayout.NORTH);
        contents.add(scroll(topics), BorderLayout.CENTER);

        JPanel manual = new JPanel(new BorderLayout(14, 0));
        manual.setOpaque(false);
        manual.add(contents, BorderLayout.WEST);
        manual.add(reader, BorderLayout.CENTER);
        add(manual, BorderLayout.CENTER);
        topics.setSelectedIndex(0);
    }

    private void showTopic(Topic topic) {
        HTMLDocument document = (HTMLDocument) html.createDefaultDocument();
        URL resource = getClass().getResource(topic.resource);
        try (InputStream input = resource == null ? null : resource.openStream()) {
            if (input == null) {
                throw new FileNotFoundException(topic.resource);
            }
            document.setBase(resource);
            html.read(new InputStreamReader(input, StandardCharsets.UTF_8), document, 0);
            article.setDocument(document);
        } catch (IOException | BadLocationException ex) {
            Logger.getLogger(DocumentationPanel.class.getName()).log(Level.WARNING, "Could not load " + topic.resource, ex);
            article.setText("<html><p>This manual topic could not be loaded.</p></html>");
        }
        article.getAccessibleContext().setAccessibleName(topic.title + " manual topic");
        article.setCaretPosition(0);
        reader.getViewport().setViewPosition(new Point());
    }

    private void showScreenshot(URL source) {
        ImageIcon image = new ImageIcon(source);
        JLabel snapshot = new JLabel(image);
        snapshot.setHorizontalAlignment(JLabel.LEFT);
        snapshot.setVerticalAlignment(JLabel.TOP);
        JScrollPane preview = scroll(snapshot);
        Rectangle screen = getGraphicsConfiguration().getBounds();
        preview.setPreferredSize(new Dimension(Math.min(image.getIconWidth() + 16, screen.width - 80),
                Math.min(image.getIconHeight() + 16, screen.height - 120)));
        JOptionPane.showMessageDialog(this, preview, "123Fastq screenshot", JOptionPane.PLAIN_MESSAGE);
    }
}
