/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui.main;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import net.sf.jscan2052.controller.ScannerController;
import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.model.scan2052.BackupService;
import net.sf.jscan2052.ui.Strings;

/** Backs up scanner memory to a text file and restores it. */
final class BackupPanel extends JPanel {

    private final ScannerState state;
    private final ScannerController controller;
    private final JButton backup = new JButton(Strings.get("backupButtonString"));
    private final JButton restore = new JButton(Strings.get("restoreButtonString"));
    private final JProgressBar progress = new JProgressBar();
    private final JTextArea output = new JTextArea(16, 60);
    private final BackupService.Listener listener = new BackupService.Listener() {
        @Override
        public void progress(int done, int total) {
            progress.setMaximum(total);
            progress.setValue(done);
        }

        @Override
        public void message(String text) {
            output.append(text + "\n");
            output.setCaretPosition(output.getDocument().getLength());
        }
    };

    BackupPanel(ScannerState state, ScannerController controller) {
        super(new BorderLayout(0, 12));
        this.state = state;
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        progress.setStringPainted(true);
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, output.getFont().getSize()));
        backup.addActionListener(e -> chooseBackupFile());
        restore.addActionListener(e -> chooseRestoreFile());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(backup);
        top.add(restore);
        top.add(progress);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);

        state.addListener(e -> refresh());
        refresh();
    }

    private void chooseBackupFile() {
        JFileChooser chooser = chooser();
        chooser.setSelectedFile(new File("jscan2052-backup-"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                file.getName() + " exists. Replace it?", "Backup",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        start();
        controller.backup(file.toPath(), listener);
    }

    private void chooseRestoreFile() {
        JFileChooser chooser = chooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = chooser.getSelectedFile().toPath();
        int answer = JOptionPane.showConfirmDialog(this,
                "Restoring overwrites the scanner's channels with the contents of "
                        + file.getFileName() + ". Continue?",
                "Restore", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        start();
        controller.restore(file, listener);
    }

    private static JFileChooser chooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(Strings.get("backupFilesString"), "txt"));
        return chooser;
    }

    private void start() {
        output.setText("");
        progress.setValue(0);
    }

    private void refresh() {
        boolean ready = state.isConnected() && !state.isBusy();
        backup.setEnabled(ready);
        restore.setEnabled(ready);
    }
}
