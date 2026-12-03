package Eidi._123Fastq.GUI;

import static Eidi._123Fastq.GUI.WorkspaceStyle.*;
import Eidi._123Fastq.GUI.WorkspaceHome.Glyph;
import Eidi._123Fastq.GUI.WorkspaceHome.Tool;
import Eidi._123Fastq.ConvertorsPackage.Fast5ToFastq.Fast5ToFastqPanel;
import Eidi._123Fastq.ConvertorsPackage.SamToFastq.SAMToFastqPanel;
import Eidi._123Fastq.QualityControlPackage.Config;
import Eidi._123Fastq.QualityControlPackage.FileFilters.BAMFileFilter;
import Eidi._123Fastq.QualityControlPackage.FileFilters.CasavaFastQFileFilter;
import Eidi._123Fastq.QualityControlPackage.FileFilters.Fast5FileFilter;
import Eidi._123Fastq.QualityControlPackage.FileFilters.FastQFileFilter;
import Eidi._123Fastq.QualityControlPackage.FileFilters.MappedBAMFileFilter;
import Eidi._123Fastq.QualityControlPackage.FileFilters.SequenceFileFilter;
import Eidi._123Fastq.QualityControlPackage.Results.QcRunner;
import Eidi._123Fastq.QualityControlPackage.Results.ResultsPanel;
import Eidi._123Fastq.QualityControlPackage.Sequence.SequenceFactory;
import Eidi._123Fastq.QualityControlPackage.Sequence.SequenceFile;
import Eidi._123Fastq.QualityControlPackage.Sequence.SequenceFormatException;
import Eidi._123Fastq.QualityControlPackage.Utilities.NameFormatException;
import Eidi._123Fastq.SingleCellPackage.SingleCellPanel;
import Eidi._123Fastq.TrimFactoryPackage.TrimPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileFilter;

public class App123Fastq extends javax.swing.JFrame {

    private static final String HOME = "home";
    private static final String DOCUMENTATION = "documentation";
    private static final String WORK = "work";
    private static final String SINGLE_CELL_TAB = Tool.SINGLE_CELL.tabPrefix;
    private final CardLayout workspaceLayout = new CardLayout();
    private final JPanel workspace = new JPanel(workspaceLayout);
    private final MovableTabbedPane TabPane = new MovableTabbedPane();
    private final Map<Tool, JButton> navigation = new EnumMap<>(Tool.class);
    private final JLabel section = label("Overview", 16, Font.BOLD, INK);
    private final JButton resumeTabs = new JButton("Open tabs");
    private JButton homeButton;
    private JButton documentationButton;
    private boolean closing;
    public static int ClickedTrim;
    public static int ClickedAdapterTrim;
    public static int Single_ModeQC;
    public static int Comprative_ModeQC;
    public static int ClickedBarcode;
    public static int ClickedSamToFastq;
    public static int ClickedFast5ToFastq;
    public static String lastDirectory = null;
    public final TaskQueue mainQueue = new TaskQueue();
    public String OutputNameString1 = "";
    public String OutputNameString2 = "";

    public App123Fastq() {
        setTitle("123Fastq " + Statics.VERSION);
        setIconImage(new ImageIcon(getClass().getResource("Image/Logo.png")).getImage());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeApplication();
            }
        });

        JPanel window = new JPanel(new BorderLayout());
        window.add(buildSidebar(), BorderLayout.WEST);
        JPanel main = new JPanel(new BorderLayout());
        main.add(buildHeader(), BorderLayout.NORTH);
        workspace.add(scroll(new WorkspaceHome(this::openTool)), HOME);
        workspace.add(new DocumentationPanel(), DOCUMENTATION);
        TabPane.setUI(new WorkspaceTabs());
        TabPane.setBackground(CANVAS);
        TabPane.setOpaque(true);
        workspace.setBackground(CANVAS);
        workspace.add(TabPane, WORK);
        TabPane.addChangeListener(event -> showSelectedTab());
        main.add(workspace, BorderLayout.CENTER);
        window.add(main, BorderLayout.CENTER);
        setContentPane(window);
        showHome();

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(960, screen.width), Math.min(625, screen.height)));
        setSize(Math.min(1216, screen.width), Math.min(768, screen.height));
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                BorderFactory.createEmptyBorder(0, 30, 0, 30)));
        header.setPreferredSize(new Dimension(0, 58));
        header.add(section, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        actions.setOpaque(false);
        button(resumeTabs, false);
        resumeTabs.addActionListener(event -> showSelectedTab());
        actions.add(resumeTabs);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel rail = new JPanel(new BorderLayout());
        rail.setBackground(NAV);
        rail.setBorder(BorderFactory.createEmptyBorder(20, 13, 14, 13));
        rail.setPreferredSize(new Dimension(212, 0));
        JPanel links = new JPanel();
        links.setOpaque(false);
        links.setLayout(new BoxLayout(links, BoxLayout.Y_AXIS));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
        JLabel logo = new JLabel(Glyph.HELIX.icon(22, new Color(0x9FE5D5)), JLabel.CENTER);
        logo.setPreferredSize(new Dimension(35, 35));
        logo.setOpaque(true);
        logo.setBackground(NAV_ACTIVE);
        brand.add(logo);
        brand.add(label("123Fastq", 22, Font.BOLD, Color.WHITE));
        links.add(brand);
        links.add(Box.createVerticalStrut(24));
        homeButton = navigationButton("Overview", Glyph.HOME, this::showHome);
        links.add(homeButton);
        addNavigationGroup(links, "Quality control", Tool.SINGLE_QC, Tool.COMPARE_QC);
        addNavigationGroup(links, "Read preparation", Tool.TRIM, Tool.SAM, Tool.FAST5);
        addNavigationGroup(links, "Single-cell analysis", Tool.SINGLE_CELL);
        rail.add(links, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(0, 7));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, NAV_HOVER),
                BorderFactory.createEmptyBorder(8, 0, 0, 0)));
        JPanel resources = new JPanel();
        resources.setOpaque(false);
        resources.setLayout(new BoxLayout(resources, BoxLayout.Y_AXIS));
        documentationButton = navigationButton("Documentation", Glyph.BOOK,
                () -> showPage(DOCUMENTATION, "Documentation", documentationButton));
        resources.add(documentationButton);
        resources.add(navigationButton("Project website", Glyph.LINK, this::openWebsite));
        footer.add(resources, BorderLayout.NORTH);
        JLabel version = label("Version " + Statics.VERSION, 12, Font.PLAIN, NAV_MUTED);
        version.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        footer.add(version, BorderLayout.SOUTH);
        rail.add(footer, BorderLayout.SOUTH);
        return rail;
    }

    private void addNavigationGroup(JPanel links, String title, Tool... tools) {
        links.add(Box.createVerticalStrut(17));
        JLabel heading = label(title, 12, Font.BOLD, NAV_MUTED);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 10, 4, 0));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        links.add(heading);
        for (Tool tool : tools) {
            JButton link = navigationButton(tool.title, tool.glyph, () -> openTool(tool));
            navigation.put(tool, link);
            links.add(link);
        }
    }

    private JButton navigationButton(String title, Glyph glyph, Runnable action) {
        JButton link = new JButton(title, glyph.icon(17, NAV_MUTED)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = antialias(graphics);
                if (isSelected() || getModel().isRollover() || hasFocus()) {
                    g.setColor(isSelected() ? NAV_ACTIVE : NAV_HOVER);
                    g.fillRoundRect(0, 2, getWidth(), getHeight() - 3, 10, 10);
                }
                if (isSelected()) {
                    g.setColor(new Color(0x71D8C1));
                    g.fillRoundRect(0, 10, 3, getHeight() - 20, 3, 3);
                }
                if (hasFocus()) {
                    g.setColor(NAV_MUTED);
                    g.drawRoundRect(1, 2, getWidth() - 3, getHeight() - 4, 10, 10);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        link.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        link.setSelectedIcon(glyph.icon(17, new Color(0x9FE5D5)));
        link.setIconTextGap(10);
        link.setFont(font(13, Font.BOLD));
        link.setForeground(NAV_TEXT);
        link.setMargin(new java.awt.Insets(0, 0, 0, 0));
        link.setHorizontalAlignment(JButton.LEADING);
        link.setAlignmentX(LEFT_ALIGNMENT);
        link.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        link.setPreferredSize(new Dimension(184, 36));
        link.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        link.setContentAreaFilled(false);
        link.setOpaque(false);
        link.setFocusPainted(false);
        link.setRolloverEnabled(true);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addActionListener(event -> action.run());
        return link;
    }

    private void showHome() {
        showPage(HOME, "Overview", homeButton);
    }

    private void showPage(String card, String title, JButton activeLink) {
        workspaceLayout.show(workspace, card);
        section.setText(title);
        selectNavigation(activeLink);
        resumeTabs.setVisible(TabPane.getTabCount() > 0);
    }

    private void showSelectedTab() {
        int index = TabPane.getSelectedIndex();
        if (index < 0) {
            showHome();
            return;
        }
        String title = TabPane.getTitleAt(index);
        Tool tool = Tool.forTab(title);
        workspaceLayout.show(workspace, WORK);
        resumeTabs.setVisible(false);
        section.setText(tool == null ? title : tool.title);
        selectNavigation(navigation.get(tool));
    }

    private void selectNavigation(JButton activeLink) {
        homeButton.setSelected(homeButton == activeLink);
        documentationButton.setSelected(documentationButton == activeLink);
        navigation.values().forEach(link -> link.setSelected(link == activeLink));
    }

    private void openTool(Tool tool) {
        try {
            switch (tool) {
                case SINGLE_QC:
                    Single_Mode_QC_OpenFile();
                    break;
                case COMPARE_QC:
                    Comparative_Mode_QC_OpenFile();
                    break;
                case TRIM:
                    TrimPanel trim = new TrimPanel(mainQueue, true, TabPane);
                    addTaskTab(tool.tabPrefix + " " + ++ClickedTrim, trim, trim.createScrollPane());
                    break;
                case SAM:
                    SAMToFastqPanel sam = new SAMToFastqPanel(mainQueue, true);
                    addTaskTab(tool.tabPrefix + " " + ++ClickedSamToFastq, sam, sam);
                    break;
                case FAST5:
                    Fast5ToFastqPanel fast5 = new Fast5ToFastqPanel(mainQueue, true);
                    addTaskTab(tool.tabPrefix + " " + ++ClickedFast5ToFastq, fast5, fast5);
                    break;
                case SINGLE_CELL:
                    int index = TabPane.indexOfTab(SINGLE_CELL_TAB);
                    if (index < 0) {
                        SingleCellPanel panel = new SingleCellPanel();
                        addTaskTab(SINGLE_CELL_TAB, panel, panel);
                    } else {
                        TabPane.setSelectedIndex(index);
                        showSelectedTab();
                    }
                    break;
                default:
                    throw new AssertionError(tool);
            }
        } catch (NameFormatException | SequenceFormatException | IOException ex) {
            Logger.getLogger(App123Fastq.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void addTaskTab(String title, MyJPanel task, Component view) {
        TabPane.addTab(title, view);
        int index = TabPane.indexOfComponent(view);
        TabPane.setTabComponentAt(index, new TabComponents(TabPane, task, mainQueue));
        TabPane.setSelectedIndex(index);
    }

    private void openWebsite() {
        try {
            java.awt.Desktop.getDesktop().browse(java.net.URI.create("https://sourceforge.net/projects/project-123ngs/"));
        } catch (IOException | UnsupportedOperationException ex) {
            JOptionPane.showMessageDialog(this, "The project is at sourceforge.net/projects/project-123ngs/.",
                    "Project website", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void closeApplication() {
        if (closing) {
            return;
        }
        int index = TabPane.indexOfTab(SINGLE_CELL_TAB);
        SingleCellPanel panel = index < 0 ? null : (SingleCellPanel) TabPane.getComponentAt(index);
        boolean running = panel != null && panel.isRunning();
        String message = running ? "Cancel single-cell analysis and close 123Fastq?" : "Close 123Fastq?";
        if (JOptionPane.showConfirmDialog(this, message, "Close 123Fastq",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.OK_OPTION) {
            closing = true;
            if (running && panel.isRunning()) {
                panel.cancelAndThen(() -> System.exit(0));
            } else {
                System.exit(0);
            }
        }
    }

    private int requestQcThreadCount() {
        int recommendedThreads = QcRunner.defaultThreadCount();
        JSpinner threadSpinner = new JSpinner(new SpinnerNumberModel(recommendedThreads, 1, null, 1));
        JPanel panel = new JPanel(new java.awt.BorderLayout(8, 8));
        panel.add(new JLabel("QC threads:"), java.awt.BorderLayout.WEST);
        panel.add(threadSpinner, java.awt.BorderLayout.CENTER);
        int result = JOptionPane.showConfirmDialog(this, panel, "QC Thread Count", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return -1;
        }
        Object value = threadSpinner.getValue();
        if (value instanceof Number) {
            return Math.max(1, ((Number) value).intValue());
        }
        return recommendedThreads;
    }

    public String getNanoporeBasename(String originalName) throws NameFormatException {
        // Files from nanopores look like: Computer_Samplename_number_chXXX_fileXXX_strand.fast5
        // We need to reduce this to Computer_Samplename_number
        String[] subNames = originalName.split("_");
        if (subNames.length < 5) {
            throw new NameFormatException();
        }
        String basename = subNames[0] + "_" + subNames[1] + "_" + subNames[2];
        return basename;
    }

    public void Comparative_Mode_QC_OpenFile() throws NameFormatException, SequenceFormatException, IOException {

        JFileChooser chooser1;
        if (lastDirectory == null) {
            chooser1 = new JFileChooser();
        } else {
            chooser1 = new JFileChooser(lastDirectory);
        }
        chooser1.setDialogTitle("Select First File");
        chooser1.setMultiSelectionEnabled(true);
        SequenceFileFilter sff = new SequenceFileFilter();
        chooser1.addChoosableFileFilter(sff);
        chooser1.addChoosableFileFilter(new FastQFileFilter());
        chooser1.addChoosableFileFilter(new CasavaFastQFileFilter());
        chooser1.addChoosableFileFilter(new BAMFileFilter());
        chooser1.addChoosableFileFilter(new MappedBAMFileFilter());
        chooser1.addChoosableFileFilter(new Fast5FileFilter());
        chooser1.setFileFilter(sff);
        int result = chooser1.showOpenDialog(this);
        if (result == JFileChooser.CANCEL_OPTION) {
            return;
        }
        lastDirectory = chooser1.getSelectedFile().getParent();
        JFileChooser chooser2;
        if (lastDirectory == null) {
            chooser2 = new JFileChooser();
        } else {
            chooser2 = new JFileChooser(lastDirectory);
        }
        chooser2.setDialogTitle("Select Second File");
        chooser2.setMultiSelectionEnabled(true);
        SequenceFileFilter sff2 = new SequenceFileFilter();
        chooser2.addChoosableFileFilter(sff2);
        chooser2.addChoosableFileFilter(new FastQFileFilter());
        chooser2.addChoosableFileFilter(new CasavaFastQFileFilter());
        chooser2.addChoosableFileFilter(new BAMFileFilter());
        chooser2.addChoosableFileFilter(new MappedBAMFileFilter());
        chooser2.addChoosableFileFilter(new Fast5FileFilter());
        chooser2.setFileFilter(sff);
        int result2 = chooser2.showOpenDialog(this);
        if (result2 == JFileChooser.CANCEL_OPTION) {
            return;
        }

        File[] files1 = chooser1.getSelectedFiles();
        File[] files2 = chooser2.getSelectedFiles();

        File[] filesToProcess1;
        File[] filesToProcess2;

        int status1 = 0;
        int status2 = 0;

        if (files1.length > 1 || files2.length > 1) {
            if (files1.length > 1) {
                int r = JOptionPane.showConfirmDialog(null, "You have selected more than one file as forward.\nAssemble them and make single report as the forward file?\nIf not, 123Fastq will analyse first selected file as the forward file.", "Assemble forward inputed files?", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    status1 = 1;
                }
            }
            if (files2.length > 1) {
                int r = JOptionPane.showConfirmDialog(null, "You have selected more than one file as reverse.\nAssemble them and make single report as the reverse file?\nIf not, 123Fastq will analyse first selected file as the reverse file.", "Assemble reverse inputed files?", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    status2 = 1;
                }
            }
        }

        if (status1 == 1) {
            filesToProcess1 = new File[files1.length];
            OutputNameString1 = "<html>";
            for (int i = 0; i < files1.length; i++) {
                filesToProcess1[i] = files1[i];
                if (i == 0) {
                    OutputNameString1 += filesToProcess1[i].getName();
                } else {
                    OutputNameString1 += "<br>" + filesToProcess1[i].getName();
                }
            }
            OutputNameString1 += "</html>";
        } else {
            filesToProcess1 = new File[1];
            filesToProcess1[0] = files1[0];
            OutputNameString1 = filesToProcess1[0].getName();
        }

        if (status2 == 1) {
            filesToProcess2 = new File[files2.length];
            OutputNameString2 = "<html>";
            for (int i = 0; i < files2.length; i++) {
                filesToProcess2[i] = files2[i];
                if (i == 0) {
                    OutputNameString2 += filesToProcess2[i].getName();
                } else {
                    OutputNameString2 += "<br>" + filesToProcess2[i].getName();
                }
            }
            OutputNameString2 += "</html>";
        } else {
            filesToProcess2 = new File[1];
            filesToProcess2[0] = files2[0];
            OutputNameString2 = filesToProcess2[0].getName();
        }
        int qcThreadCount = requestQcThreadCount();
        if (qcThreadCount < 1) {
            return;
        }
        ResultsPanel rp;
        SequenceFile sequenceFile1 = null;
        try {
            sequenceFile1 = SequenceFactory.getSequenceFile(filesToProcess1);
        } catch (SequenceFormatException e) {
            Comprative_ModeQC++;
            ErrorPanel errorPanel = new ErrorPanel("Selected file is NOT an output of a sequencing machine.");
            addTaskTab("Comparative-Mode QC Tab " + Comprative_ModeQC, errorPanel, errorPanel);
            throw e;
        } catch (IOException e) {
            Comprative_ModeQC++;
            ErrorPanel errorPanel = new ErrorPanel("Selected file is broken.");
            addTaskTab("Comparative-Mode QC Tab " + Comprative_ModeQC, errorPanel, errorPanel);
            throw e;
        }

        SequenceFile sequenceFile2 = null;
        try {
            sequenceFile2 = SequenceFactory.getSequenceFile(filesToProcess2);
        } catch (SequenceFormatException e) {
            Comprative_ModeQC++;
            ErrorPanel errorPanel = new ErrorPanel("<html>The selected file seems NOT an output of a sequencing machine.</html>");
            addTaskTab("Comparative-Mode QC Tab " + Comprative_ModeQC, errorPanel, errorPanel);
            throw e;
        } catch (IOException e) {
            Comprative_ModeQC++;
            ErrorPanel errorPanel = new ErrorPanel("the selected file is broken.");
            addTaskTab("Comparative-Mode QC Tab " + Comprative_ModeQC, errorPanel, errorPanel);
            throw e;
        }
        Comprative_ModeQC++;

        if (!sequenceFile1.hasNext() || !sequenceFile2.hasNext()) {
            ErrorPanel errorPanel;
            if (!sequenceFile1.hasNext()) {
                errorPanel = new ErrorPanel("Forward selected file is empty.");
            } else {
                errorPanel = new ErrorPanel("Reverse selected file is empty.");
            }
            addTaskTab("Comparative-Mode QC Tab " + Comprative_ModeQC, errorPanel, errorPanel);
            return;
        }

        int automaticStatus = 0;
        if (status1 == 1 || status2 == 1) {
            automaticStatus = 1;
        }
        rp = new ResultsPanel(sequenceFile1, sequenceFile2, filesToProcess1[0], filesToProcess2[0], mainQueue, true, TabPane, OutputNameString1, OutputNameString2, automaticStatus, qcThreadCount);
        addTaskTab("Comparative-Mode QC Tab " + Comprative_ModeQC, rp, rp);
    }

    public void Single_Mode_QC_OpenFile() throws NameFormatException, SequenceFormatException, IOException {
        JFileChooser chooser;
        if (lastDirectory == null) {
            chooser = new JFileChooser();
        } else {
            chooser = new JFileChooser(lastDirectory);
        }
        chooser.setMultiSelectionEnabled(true);
        SequenceFileFilter sff = new SequenceFileFilter();
        chooser.addChoosableFileFilter(sff);
        chooser.addChoosableFileFilter(new FastQFileFilter());
        chooser.addChoosableFileFilter(new CasavaFastQFileFilter());
        chooser.addChoosableFileFilter(new BAMFileFilter());
        chooser.addChoosableFileFilter(new MappedBAMFileFilter());
        chooser.addChoosableFileFilter(new Fast5FileFilter());
        chooser.setFileFilter(sff);
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.CANCEL_OPTION) {
            return;
        }
        FileFilter chosenFilter = chooser.getFileFilter();
        if (chosenFilter instanceof FastQFileFilter) {
            Config.getInstance().setSequenceFormat("fastq");
        }
        if (chosenFilter instanceof CasavaFastQFileFilter) {
            Config.getInstance().setSequenceFormat("fastq");
            Config.getInstance().setCasavaMode(true);
        } else if (chosenFilter instanceof BAMFileFilter) {
            Config.getInstance().setSequenceFormat("bam");
        } else if (chosenFilter instanceof MappedBAMFileFilter) {
            Config.getInstance().setSequenceFormat("bam_mapped");
            System.setProperty("123Fastq.sequence_format", "bam_mapped");
        }
        File[] files = chooser.getSelectedFiles();
        File[][] fileGroups;
        int status = 0;
        if (files.length > 1) {
            int r = JOptionPane.showConfirmDialog(null, "You selected more than one file.\nAssemble them and make single report?\n", "Assemble inputed files?", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                status = 1;
            }
        }
        if (status == 1) {
            fileGroups = new File[1][files.length];
            for (int i = 0; i < files.length; i++) {
                fileGroups[0][i] = files[i];
            }
        } else {
            fileGroups = new File[files.length][1];
            for (int i = 0; i < files.length; i++) {
                fileGroups[i][0] = files[i];
            }
        }
        lastDirectory = fileGroups[0][0].getParent();
        int qcThreadCount = requestQcThreadCount();
        if (qcThreadCount < 1) {
            return;
        }
        for (int i = 0; i < fileGroups.length; i++) {
            File[] filesToProcess = fileGroups[i];

            if (filesToProcess.length > 1) {
                OutputNameString1 = "<html>";
                for (int j = 0; j < filesToProcess.length; j++) {
                    if (j == 0) {
                        OutputNameString1 += filesToProcess[j].getName();

                    } else {
                        OutputNameString1 += "<br>" + filesToProcess[j].getName();
                    }
                }
                OutputNameString1 += "</html>";
            } else {
                OutputNameString1 = filesToProcess[0].getName();
            }
            SequenceFile sequenceFile = null;
            try {
                sequenceFile = SequenceFactory.getSequenceFile(filesToProcess);
            } catch (SequenceFormatException e) {
                Single_ModeQC++;
                ErrorPanel errorPanel = new ErrorPanel("<html>The selected file seems NOT an output of a sequencing machine.</html>");
                addTaskTab("Single-Mode QC Tab " + Single_ModeQC, errorPanel, errorPanel);
                throw e;
            } catch (IOException e) {
                Single_ModeQC++;
                ErrorPanel errorPanel = new ErrorPanel("The selected file is broken.");
                addTaskTab("Single-Mode QC Tab " + Single_ModeQC, errorPanel, errorPanel);
                throw e;
            }
            try {
                Single_ModeQC++;
                if (!sequenceFile.hasNext()) {
                    ErrorPanel errorPanel;
                    errorPanel = new ErrorPanel("The selected file is empty.");
                    addTaskTab("Single-Mode QC Tab " + Single_ModeQC, errorPanel, errorPanel);
                    return;
                }

                ResultsPanel rp = new ResultsPanel(sequenceFile, filesToProcess[0], mainQueue, true, TabPane, OutputNameString1, status, qcThreadCount);
                addTaskTab("Single-Mode QC Tab " + Single_ModeQC, rp, rp);
            } catch (Exception ex) {
                Logger.getLogger(TrimPanel.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            WorkspaceStyle.install();
            new App123Fastq().setVisible(true);
        });
    }
}
