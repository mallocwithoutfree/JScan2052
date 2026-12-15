/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui.preferences;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import net.sf.jscan2052.model.AppSettings;
import net.sf.jscan2052.model.scan2052.JSerialCommLink;
import net.sf.jscan2052.ui.Strings;

/** Serial port, bit rate and connect sound. Accepting the dialog (re)connects. */
public final class PreferencesDialog extends JDialog {

    private final JComboBox<String> port = new JComboBox<>();
    private final JComboBox<Integer> baud = new JComboBox<>(
            JSerialCommLink.SUPPORTED_BAUD_RATES.toArray(Integer[]::new));
    private final JTextField sound = new JTextField(28);
    private final Consumer<AppSettings> onConnect;

    public PreferencesDialog(Frame owner, AppSettings current, Consumer<AppSettings> onConnect) {
        super(owner, Strings.get("prefsString").replace("...", ""), true);
        this.onConnect = Objects.requireNonNull(onConnect, "onConnect");

        port.setEditable(true);
        fillPorts(current.portPath());
        baud.setSelectedItem(current.baudRate());
        sound.setText(current.alertSound());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        JButton refresh = new JButton(Strings.get("refreshString"));
        refresh.addActionListener(e -> fillPorts((String) port.getEditor().getItem()));
        addRow(form, c, 0, Strings.get("portString"), port, refresh);
        addRow(form, c, 1, Strings.get("baudString"), baud, null);
        addRow(form, c, 2, Strings.get("soundString"), sound, null);

        JButton connect = new JButton(Strings.get("connectString"));
        JButton cancel = new JButton(Strings.get("cancelString"));
        connect.addActionListener(e -> accept());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(connect);

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(connect);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static void addRow(JPanel form, GridBagConstraints c, int row, String label,
                               JComponent field, JComponent extra) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(field, c);
        if (extra != null) {
            c.gridx = 2;
            c.weightx = 0;
            form.add(extra, c);
        }
    }

    private void fillPorts(String keep) {
        port.removeAllItems();
        List<String> available = JSerialCommLink.availablePorts();
        for (String path : available) {
            port.addItem(path);
        }
        if (keep != null && !keep.isBlank() && !available.contains(keep)) {
            port.addItem(keep);
        }
        port.setSelectedItem(keep);
    }

    private void accept() {
        String path = ((String) port.getEditor().getItem()).strip();
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose a serial port.", getTitle(), JOptionPane.WARNING_MESSAGE);
            return;
        }
        AppSettings settings = new AppSettings(path, (Integer) baud.getSelectedItem(), sound.getText().strip());
        dispose();
        onConnect.accept(settings);
    }
}
