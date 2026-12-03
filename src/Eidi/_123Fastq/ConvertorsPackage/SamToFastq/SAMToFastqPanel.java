package Eidi._123Fastq.ConvertorsPackage.SamToFastq;

import static Eidi._123Fastq.GUI.App123Fastq.lastDirectory;
import Eidi._123Fastq.GUI.ConversionForm;
import Eidi._123Fastq.GUI.MyJPanel;
import Eidi._123Fastq.GUI.Statics;
import Eidi._123Fastq.GUI.TaskQueue;
import Eidi._123Fastq.QualityControlPackage.Sequence.SequenceFormatException;
import Eidi._123Fastq.TrimFactoryPackage.Pathways;
import Eidi._123Fastq.TrimFactoryPackage.TrimmingSequenceFileFilter;
import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class SAMToFastqPanel extends MyJPanel {

    private TaskQueue mainQueue;
    private boolean shouldRun;
    private Thread samToFastqPanelThread = new Thread();

    public SAMToFastqPanel(TaskQueue MainQueue, boolean ShouldRun) {
        this.mainQueue = MainQueue;
        this.shouldRun = ShouldRun;
        initComponents();
    }

    public void setShouldRun(boolean shouldRun) {
        this.shouldRun = shouldRun;
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JButton input = new JButton("Browse");
        input.addActionListener(this::btnBrowseSamActionPerformed);
        JButton output = new JButton("Browse");
        output.addActionListener(this::btnBrowseSaveFastqActionPerformed);
        btnLetsConvert.addActionListener(this::btnLetsConvertActionPerformed);
        btnStop.addActionListener(this::btnStopActionPerformed);
        btnStop.setEnabled(false);
        form = new ConversionForm("Convert a single-end SAM or BAM alignment to FASTQ.",
                "Input SAM or BAM", txtBrowseSam, input, txtSaveFastq, output, btnLetsConvert, btnStop);
        add(form, BorderLayout.CENTER);
    }

    public String getTxtBrowseSAM() {
        return txtBrowseSam.getText();
    }

    public String getTxtSaveFASTQ() {
        return txtSaveFastq.getText();
    }

    public Thread getThread() {
        return samToFastqPanelThread;
    }

    private void btnBrowseSamActionPerformed(java.awt.event.ActionEvent evt) {
        JFileChooser chooser;

        if (lastDirectory == null) {
            chooser = new JFileChooser();
        } else {
            chooser = new JFileChooser(lastDirectory);
        }

        chooser.setMultiSelectionEnabled(false);
        SAMBAMFileFilter sff = new SAMBAMFileFilter();
        chooser.addChoosableFileFilter(sff);
        chooser.setFileFilter(sff);

        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            txtBrowseSam.setText(file.getAbsolutePath());
            lastDirectory = file.getParent();
        }

    }

    private void btnBrowseSaveFastqActionPerformed(java.awt.event.ActionEvent evt) {
        JFileChooser SaveTo;
        if (lastDirectory == null) {
            SaveTo = new JFileChooser();
        } else {
            SaveTo = new JFileChooser(lastDirectory);
        }
        SaveTo.setMultiSelectionEnabled(false);
        TrimmingSequenceFileFilter sff = new TrimmingSequenceFileFilter();
        SaveTo.setFileFilter(sff);
        if (SaveTo.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = SaveTo.getSelectedFile();
            if (!file.getAbsolutePath().toLowerCase().endsWith(".fq") && !file.getAbsolutePath().toLowerCase().endsWith(".fastq")) {
                txtSaveFastq.setText(file.getAbsolutePath() + ".fq");
            } else {
                txtSaveFastq.setText(file.getAbsolutePath());
            }
            lastDirectory = file.getParent();
        }
    }

    public void convertComponentReset() {
        form.showProgress(null);
    }

    private void btnLetsConvertActionPerformed(java.awt.event.ActionEvent evt) {
        try {

            if (getTxtBrowseSAM().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Browse input SAM/BAM file.", "Warning", JOptionPane.OK_OPTION);
                return;
            }
            if (getTxtSaveFASTQ().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Set output Fastq file.", "Warning", JOptionPane.OK_OPTION);
                return;
            }

            File input = new File(getTxtBrowseSAM());
            File output = new File(getTxtSaveFASTQ());

            if (!input.isFile()) {
                JOptionPane.showMessageDialog(null, "Correct input SAM/BAM file!", "Warning", JOptionPane.OK_OPTION);
                return;
            }

            if (getTxtBrowseSAM().equals(getTxtSaveFASTQ())) {
                JOptionPane.showMessageDialog(null, "Your input and output files are same!", "Warning", JOptionPane.OK_OPTION);
                return;
            }
            if (output.exists() && !getTxtBrowseSAM().equals(getTxtSaveFASTQ())) {
                int dialogResult = JOptionPane.showConfirmDialog(null, output.getName() + " already exists." + "\nDo you want to replace it? ", "Warning", JOptionPane.YES_NO_OPTION);
                if (dialogResult == JOptionPane.NO_OPTION) {
                    return;
                }
                if (output.getUsableSpace() <= input.length()) {
                    int dialogResult2 = JOptionPane.showConfirmDialog(null, "Low free space in the selected directory.\n"
                            + "Free space there : " + (output.getUsableSpace() / Statics.mb) + " MB\n" + "Do you want to continue? (not recommended) ", "Warning", JOptionPane.YES_NO_OPTION);
                    if (dialogResult2 == JOptionPane.NO_OPTION) {
                        return;
                    }
                }
            }
            if (!output.exists()) {
                File tempFile = File.createTempFile("tempFile", ".sam", output.getParentFile());
                if (tempFile.getUsableSpace() <= input.length()) {
                    int dialogResult = JOptionPane.showConfirmDialog(null, "Low free space in the selected directory.\n"
                            + "Free space there : " + (tempFile.getUsableSpace() / Statics.mb) + " MB\n" + "Do you want to continue? (not recommended) ", "Warning", JOptionPane.YES_NO_OPTION);
                    if (dialogResult == JOptionPane.NO_OPTION) {
                        return;
                    }
                }
                tempFile.delete();
            }

            if (btnLetsConvert.getText().equals("Convert Again!")) {
                convertComponentReset();
            }

            progbar = new javax.swing.JProgressBar();
            progbar.setValue(0);
            progbar.setStringPainted(true);
            progbar.setFont(new java.awt.Font("Segoe UI", 1, 14));

            progbar.setString("Waiting To Start...");
            form.showProgress(progbar);
            btnLetsConvert.setEnabled(false);

            samToFastqPanelThread = new Thread() {
                @Override
                public void run() {
                    if (!shouldRun) {
                        return;
                    }
                    btnStop.setEnabled(true);
                    Pathways pathConvert = new Pathways(getTxtBrowseSAM(), getTxtSaveFASTQ());
                    try {
                        SAMToFASTQTerminal.run(pathConvert, progbar);
                    } catch (InterruptedException | IOException | SequenceFormatException ex) {
                        Logger.getLogger(SAMToFastqPanel.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    btnLetsConvert.setText("Convert Again!");
                    btnLetsConvert.setEnabled(true);
                    btnStop.setEnabled(false);
                }
            };

            mainQueue.AddToQueue(samToFastqPanelThread);

        } catch (IOException | NullPointerException ex) {
            java.util.logging.Logger.getLogger(SAMToFastqPanel.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void btnStopActionPerformed(java.awt.event.ActionEvent evt) {
        int dialogResult = JOptionPane.showConfirmDialog(null, "Do you want to stop conversion?", "Stop?", JOptionPane.YES_NO_OPTION);
        if (dialogResult == JOptionPane.NO_OPTION || dialogResult == JOptionPane.CLOSED_OPTION) {
            return;
        }
        btnStop.setEnabled(false);
        btnLetsConvert.setEnabled(true);
        progbar.setString("Conversion Stopped!");
        try {
            mainQueue.StopRunningTask();
        } catch (InterruptedException | RuntimeException ex) {
        }
    }

    private javax.swing.JProgressBar progbar;
    private final JButton btnLetsConvert = new JButton("Convert to FASTQ");
    private final JButton btnStop = new JButton("Stop");
    private final JTextField txtBrowseSam = new JTextField();
    private final JTextField txtSaveFastq = new JTextField();
    private ConversionForm form;
}
